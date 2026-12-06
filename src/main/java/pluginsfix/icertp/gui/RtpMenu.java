package pluginsfix.icertp.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import pluginsfix.icertp.config.RtpModeConfig;
import pluginsfix.icertp.config.RtpType;
import pluginsfix.icertp.config.Settings;
import pluginsfix.icertp.teleport.CooldownTracker;
import pluginsfix.icertp.teleport.TeleportService;
import pluginsfix.icertp.text.Messages;
import pluginsfix.icertp.text.TextFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class RtpMenu implements Listener {
    private static final long CLICK_DEBOUNCE_MS = 250L;

    private final JavaPlugin plugin;
    private final Settings settings;
    private final Messages messages;
    private final CooldownTracker cooldowns;
    private final TeleportService teleportService;
    private final Map<UUID, Long> lastClickAt = new ConcurrentHashMap<>();

    public RtpMenu(
            JavaPlugin plugin,
            Settings settings,
            Messages messages,
            CooldownTracker cooldowns,
            TeleportService teleportService
    ) {
        this.plugin = plugin;
        this.settings = settings;
        this.messages = messages;
        this.cooldowns = cooldowns;
        this.teleportService = teleportService;
    }

    public void open(Player player) {
        RtpMenuHolder holder = new RtpMenuHolder(player.getUniqueId());
        Inventory inventory = Bukkit.createInventory(holder, settings.menuSize(), TextFormatter.parse(settings.menuTitle()));
        holder.bind(inventory);

        for (Settings.FillerConfig filler : settings.fillers()) {
            ItemStack fillerItem = createSimpleItem(filler.material(), filler.name());
            for (int slot : filler.slots()) {
                if (slot >= 0 && slot < inventory.getSize()) {
                    inventory.setItem(slot, fillerItem);
                }
            }
        }

        long now = System.currentTimeMillis();
        for (RtpModeConfig mode : settings.modes().values()) {
            if (mode.slot() >= 0 && mode.slot() < inventory.getSize()) {
                inventory.setItem(mode.slot(), createModeItem(player, mode, now));
            }
        }

        player.openInventory(inventory);
    }

    private ItemStack createSimpleItem(org.bukkit.Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(TextFormatter.parse(name));
            meta.addItemFlags(ItemFlag.values());
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createModeItem(Player player, RtpModeConfig mode, long now) {
        ItemStack item = new ItemStack(mode.material());
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(TextFormatter.parse(mode.name()));
            String status = resolveStatus(player, mode, now);
            List<Component> loreComponents = new ArrayList<>(mode.lore().size());
            for (String line : mode.lore()) {
                loreComponents.add(TextFormatter.parse(line.replace("{status}", status)));
            }
            meta.lore(loreComponents);
            meta.addItemFlags(ItemFlag.values());
            item.setItemMeta(meta);
        }
        return item;
    }

    private String resolveStatus(Player player, RtpModeConfig mode, long now) {
        if (mode.permission() != null && !mode.permission().isEmpty() && !player.hasPermission(mode.permission())) {
            return messages.raw("status.no-permission", Map.of());
        }
        if (!player.hasPermission("icertp.bypass.cooldown")) {
            long remaining = cooldowns.remainingSeconds(player.getUniqueId(), mode.type(), now);
            if (remaining > 0) {
                return messages.raw("status.cooldown", Map.of("time", TextFormatter.formatDuration(remaining)));
            }
        }
        return messages.raw("status.ready", Map.of());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof RtpMenuHolder)) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (event.getClickedInventory() == null || !event.getClickedInventory().equals(event.getView().getTopInventory())) {
            return;
        }

        long now = System.currentTimeMillis();
        Long previous = lastClickAt.put(player.getUniqueId(), now);
        if (previous != null && (now - previous) < CLICK_DEBOUNCE_MS) {
            return;
        }

        int slot = event.getSlot();
        RtpType matched = null;
        for (RtpModeConfig mode : settings.modes().values()) {
            if (mode.slot() == slot) {
                matched = mode.type();
                break;
            }
        }
        if (matched == null) {
            return;
        }

        player.closeInventory();
        teleportService.teleport(player, matched);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof RtpMenuHolder) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastClickAt.remove(event.getPlayer().getUniqueId());
    }

    public void closeAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.getScheduler().run(plugin, task -> {
                if (player.getOpenInventory().getTopInventory().getHolder() instanceof RtpMenuHolder) {
                    player.closeInventory();
                }
            }, null);
        }
    }
}
