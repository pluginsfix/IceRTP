package pluginsfix.icertp.text;

import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Messages {
    private static final String MESSAGE_PREFIX = "[message] ";
    private static final String ACTIONBAR_PREFIX = "[actionbar] ";
    private static final String SOUND_PREFIX = "[sound] ";

    private final JavaPlugin plugin;
    private final Map<String, List<String>> actionMessages = new HashMap<>();
    private final Map<String, String> rawStrings = new HashMap<>();

    public Messages(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        if (!Files.exists(file.toPath())) {
            plugin.saveResource("messages.yml", false);
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        actionMessages.clear();
        rawStrings.clear();
        for (String key : yaml.getKeys(true)) {
            if (yaml.isList(key)) {
                actionMessages.put(key, List.copyOf(yaml.getStringList(key)));
            } else if (yaml.isString(key)) {
                rawStrings.put(key, yaml.getString(key));
            }
        }
    }

    public void send(CommandSender sender, String key) {
        send(sender, key, Map.of());
    }

    public void send(CommandSender sender, String key, Map<String, String> placeholders) {
        List<String> lines = actionMessages.get(key);
        if (lines == null) {
            plugin.getLogger().warning("Missing message key in messages.yml: " + key);
            return;
        }
        for (String line : lines) {
            String resolved = applyPlaceholders(line, placeholders);
            if (resolved.startsWith(MESSAGE_PREFIX)) {
                sender.sendMessage(TextFormatter.parse(resolved.substring(MESSAGE_PREFIX.length())));
            } else if (resolved.startsWith(ACTIONBAR_PREFIX)) {
                if (sender instanceof Player player) {
                    player.sendActionBar(TextFormatter.parse(resolved.substring(ACTIONBAR_PREFIX.length())));
                }
            } else if (resolved.startsWith(SOUND_PREFIX)) {
                if (sender instanceof Player player) {
                    playSound(player, resolved.substring(SOUND_PREFIX.length()).trim());
                }
            } else {
                sender.sendMessage(TextFormatter.parse(resolved));
            }
        }
    }

    public String raw(String key, Map<String, String> placeholders) {
        String value = rawStrings.get(key);
        if (value == null) {
            plugin.getLogger().warning("Missing raw string key in messages.yml: " + key);
            return key;
        }
        return applyPlaceholders(value, placeholders);
    }

    private String applyPlaceholders(String text, Map<String, String> placeholders) {
        String result = text;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            result = result.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return result;
    }

    private void playSound(Player player, String soundName) {
        try {
            Sound sound = Sound.valueOf(soundName);
            player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid sound in messages.yml: " + soundName);
        }
    }
}
