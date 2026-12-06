package pluginsfix.icertp.config;

import org.bukkit.Material;

import java.util.List;

public record RtpModeConfig(
        RtpType type,
        int slot,
        Material material,
        String name,
        List<String> lore,
        int minRange,
        int maxRange,
        int cooldownSeconds,
        String permission
) {
}
