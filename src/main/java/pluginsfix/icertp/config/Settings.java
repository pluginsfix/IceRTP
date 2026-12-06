package pluginsfix.icertp.config;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class Settings {
    public record FillerConfig(Material material, String name, List<Integer> slots) {
    }

    private final JavaPlugin plugin;
    private String targetWorld;
    private int maxAttempts;
    private int borderMargin;
    private int resistanceSeconds;
    private String menuTitle;
    private int menuSize;
    private final List<FillerConfig> fillers = new ArrayList<>();
    private final Map<RtpType, RtpModeConfig> modes = new EnumMap<>(RtpType.class);

    public Settings(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        plugin.reloadConfig();
        FileConfiguration cfg = plugin.getConfig();

        this.targetWorld = cfg.getString("target-world");
        this.maxAttempts = Math.max(1, cfg.getInt("max-attempts", 15));
        this.borderMargin = Math.max(0, cfg.getInt("border-margin", 32));
        this.resistanceSeconds = Math.max(0, cfg.getInt("resistance-seconds", 3));

        this.menuTitle = cfg.getString("menu.title");
        int rawSize = cfg.getInt("menu.size", 27);
        this.menuSize = Math.max(9, Math.min(54, ((rawSize + 8) / 9) * 9));

        this.fillers.clear();
        loadFiller(cfg.getConfigurationSection("menu.filler"));
        loadFiller(cfg.getConfigurationSection("menu.dark-filler"));

        this.modes.clear();
        loadMode(cfg, RtpType.NORMAL, "min-radius", "max-radius");
        loadMode(cfg, RtpType.FAR, "min-radius", "max-radius");
        loadMode(cfg, RtpType.NEAR, "min-distance", "max-distance");
    }

    private void loadFiller(ConfigurationSection section) {
        if (section == null) {
            return;
        }
        Material mat = Material.matchMaterial(String.valueOf(section.getString("material")));
        if (mat == null) {
            mat = Material.GRAY_STAINED_GLASS_PANE;
        }
        String name = section.getString("name");
        List<Integer> slots = section.getIntegerList("slots");
        this.fillers.add(new FillerConfig(mat, name, List.copyOf(slots)));
    }

    private void loadMode(FileConfiguration cfg, RtpType type, String minKey, String maxKey) {
        String base = "modes." + type.key();
        ConfigurationSection section = cfg.getConfigurationSection(base);
        if (section == null) {
            return;
        }
        Material mat = Material.matchMaterial(String.valueOf(section.getString("material")));
        if (mat == null) {
            mat = Material.COMPASS;
        }
        int minRange = Math.max(0, section.getInt(minKey));
        int maxRange = Math.max(minRange + 1, section.getInt(maxKey));
        int cooldown = Math.max(0, section.getInt("cooldown-seconds"));
        int slot = section.getInt("slot");
        String name = section.getString("name");
        List<String> lore = List.copyOf(section.getStringList("lore"));
        String permission = section.getString("permission");
        modes.put(type, new RtpModeConfig(type, slot, mat, name, lore, minRange, maxRange, cooldown, permission));
    }

    public String targetWorld() {
        return targetWorld;
    }

    public int maxAttempts() {
        return maxAttempts;
    }

    public int borderMargin() {
        return borderMargin;
    }

    public int resistanceSeconds() {
        return resistanceSeconds;
    }

    public String menuTitle() {
        return menuTitle;
    }

    public int menuSize() {
        return menuSize;
    }

    public List<FillerConfig> fillers() {
        return List.copyOf(fillers);
    }

    public RtpModeConfig mode(RtpType type) {
        return modes.get(type);
    }

    public Map<RtpType, RtpModeConfig> modes() {
        return Map.copyOf(modes);
    }
}
