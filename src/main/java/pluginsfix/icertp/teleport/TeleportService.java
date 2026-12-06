package pluginsfix.icertp.teleport;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import pluginsfix.icertp.config.RtpModeConfig;
import pluginsfix.icertp.config.RtpType;
import pluginsfix.icertp.config.Settings;
import pluginsfix.icertp.text.Messages;
import pluginsfix.icertp.text.TextFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class TeleportService implements Listener {
    private final JavaPlugin plugin;
    private final Settings settings;
    private final Messages messages;
    private final CooldownTracker cooldowns;
    private final Set<UUID> searching = ConcurrentHashMap.newKeySet();

    public TeleportService(JavaPlugin plugin, Settings settings, Messages messages, CooldownTracker cooldowns) {
        this.plugin = plugin;
        this.settings = settings;
        this.messages = messages;
        this.cooldowns = cooldowns;
    }

    public void teleport(Player player, RtpType type) {
        RtpModeConfig mode = settings.mode(type);
        if (mode == null) {
            return;
        }
        if (mode.permission() != null && !mode.permission().isEmpty() && !player.hasPermission(mode.permission())) {
            messages.send(player, "rtp.no-mode-permission");
            return;
        }
        long now = System.currentTimeMillis();
        if (!player.hasPermission("icertp.bypass.cooldown")) {
            long remaining = cooldowns.remainingSeconds(player.getUniqueId(), type, now);
            if (remaining > 0) {
                messages.send(player, "rtp.cooldown", Map.of("time", TextFormatter.formatDuration(remaining)));
                return;
            }
        }
        if (!searching.add(player.getUniqueId())) {
            messages.send(player, "rtp.already-searching");
            return;
        }

        World world = Bukkit.getWorld(settings.targetWorld());
        if (world == null) {
            searching.remove(player.getUniqueId());
            messages.send(player, "rtp.world-not-found", Map.of("world", String.valueOf(settings.targetWorld())));
            return;
        }

        int originX = 0;
        int originZ = 0;
        if (type == RtpType.NEAR) {
            Player target = pickRandomTarget(player, world);
            if (target == null) {
                searching.remove(player.getUniqueId());
                messages.send(player, "rtp.no-players-nearby");
                return;
            }
            Location targetLoc = target.getLocation();
            originX = targetLoc.getBlockX();
            originZ = targetLoc.getBlockZ();
        }

        messages.send(player, "rtp.searching");
        attemptFind(player.getUniqueId(), world, mode, originX, originZ, 1);
    }

    private Player pickRandomTarget(Player requester, World world) {
        List<Player> candidates = new ArrayList<>();
        for (Player candidate : world.getPlayers()) {
            if (candidate.getUniqueId().equals(requester.getUniqueId())) {
                continue;
            }
            if (candidate.getGameMode() == GameMode.SPECTATOR || !requester.canSee(candidate)) {
                continue;
            }
            candidates.add(candidate);
        }
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
    }

    private void attemptFind(UUID playerId, World world, RtpModeConfig mode, int originX, int originZ, int attempt) {
        Player online = Bukkit.getPlayer(playerId);
        if (online == null || !online.isOnline()) {
            searching.remove(playerId);
            return;
        }
        if (attempt > settings.maxAttempts()) {
            searching.remove(playerId);
            online.getScheduler().run(plugin, task -> messages.send(online, "rtp.failed"), null);
            return;
        }

        WorldBorder border = world.getWorldBorder();
        double halfSize = Math.max(16.0, border.getSize() / 2.0 - settings.borderMargin());
        Location center = border.getCenter();
        double minBorderX = center.getX() - halfSize;
        double maxBorderX = center.getX() + halfSize;
        double minBorderZ = center.getZ() - halfSize;
        double maxBorderZ = center.getZ() + halfSize;

        CoordinateGenerator.Point point = CoordinateGenerator.randomInAnnulus(
                originX,
                originZ,
                mode.minRange(),
                mode.maxRange(),
                minBorderX,
                maxBorderX,
                minBorderZ,
                maxBorderZ
        );

        int chunkX = point.x() >> 4;
        int chunkZ = point.z() >> 4;

        world.getChunkAtAsync(chunkX, chunkZ, true).thenAccept(chunk -> {
            if (chunk == null) {
                attemptFind(playerId, world, mode, originX, originZ, attempt + 1);
                return;
            }
            Bukkit.getRegionScheduler().execute(plugin, world, chunkX, chunkZ, () ->
                    inspectChunkAndTeleport(playerId, world, chunk, point.x(), point.z(), mode, originX, originZ, attempt)
            );
        }).exceptionally(ex -> {
            plugin.getLogger().warning("Async chunk load failed during RTP world=" + world.getName() + " error=" + ex.getMessage());
            attemptFind(playerId, world, mode, originX, originZ, attempt + 1);
            return null;
        });
    }

    private void inspectChunkAndTeleport(
            UUID playerId,
            World world,
            Chunk chunk,
            int x,
            int z,
            RtpModeConfig mode,
            int originX,
            int originZ,
            int attempt
    ) {
        int localX = x & 15;
        int localZ = z & 15;
        int minY = world.getMinHeight() + 1;
        int maxY = world.getEnvironment() == World.Environment.NETHER
                ? Math.min(120, world.getMaxHeight() - 3)
                : world.getMaxHeight() - 3;

        int safeY = findSafeY(chunk, localX, localZ, minY, maxY, world.getEnvironment() == World.Environment.NETHER);
        if (safeY == Integer.MIN_VALUE) {
            attemptFind(playerId, world, mode, originX, originZ, attempt + 1);
            return;
        }

        Player player = Bukkit.getPlayer(playerId);
        if (player == null || !player.isOnline()) {
            searching.remove(playerId);
            return;
        }

        Location destination = new Location(world, x + 0.5, safeY + 1.0, z + 0.5, player.getLocation().getYaw(), 0.0f);
        player.teleportAsync(destination).thenAccept(success -> {
            searching.remove(playerId);
            if (!success) {
                Player current = Bukkit.getPlayer(playerId);
                if (current != null && current.isOnline()) {
                    current.getScheduler().run(plugin, task -> messages.send(current, "rtp.failed"), null);
                }
                return;
            }
            cooldowns.markUsed(playerId, mode.type(), mode.cooldownSeconds(), System.currentTimeMillis());
            Player current = Bukkit.getPlayer(playerId);
            if (current != null && current.isOnline()) {
                current.getScheduler().run(plugin, task -> {
                    if (settings.resistanceSeconds() > 0) {
                        current.addPotionEffect(new PotionEffect(
                                PotionEffectType.RESISTANCE,
                                settings.resistanceSeconds() * 20,
                                4,
                                false,
                                false,
                                false
                        ));
                    }
                    messages.send(current, "rtp.teleported", Map.of(
                            "x", String.valueOf(x),
                            "y", String.valueOf(safeY + 1),
                            "z", String.valueOf(z)
                    ));
                }, null);
            }
        });
    }

    private int findSafeY(Chunk chunk, int localX, int localZ, int minY, int maxY, boolean nether) {
        if (nether) {
            for (int y = maxY; y >= minY; y--) {
                if (BlockSafety.isSafeSpot(
                        chunk.getBlock(localX, y, localZ).getType(),
                        chunk.getBlock(localX, y + 1, localZ).getType(),
                        chunk.getBlock(localX, y + 2, localZ).getType()
                )) {
                    return y;
                }
            }
            return Integer.MIN_VALUE;
        }

        for (int y = maxY; y >= minY; y--) {
            var block = chunk.getBlock(localX, y, localZ).getType();
            if (block.isAir()) {
                continue;
            }
            if (BlockSafety.isSafeSpot(
                    block,
                    chunk.getBlock(localX, y + 1, localZ).getType(),
                    chunk.getBlock(localX, y + 2, localZ).getType()
            )) {
                return y;
            }
            return Integer.MIN_VALUE;
        }
        return Integer.MIN_VALUE;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        searching.remove(event.getPlayer().getUniqueId());
    }
}
