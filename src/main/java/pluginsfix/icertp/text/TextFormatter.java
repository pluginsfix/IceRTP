package pluginsfix.icertp.text;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TextFormatter {
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([0-9a-fA-F]{6})");

    private TextFormatter() {
    }

    public static Component parse(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty().decoration(TextDecoration.ITALIC, false);
        }
        List<Component> parts = new ArrayList<>();
        TextColor currentColor = NamedTextColor.WHITE;
        boolean bold = false;
        boolean underlined = false;
        boolean strikethrough = false;
        boolean obfuscated = false;

        StringBuilder buffer = new StringBuilder();
        int i = 0;
        while (i < input.length()) {
            char ch = input.charAt(i);
            if (ch == '&' && i + 7 < input.length() && input.charAt(i + 1) == '#') {
                String candidate = input.substring(i, i + 8);
                Matcher matcher = HEX_PATTERN.matcher(candidate);
                if (matcher.matches()) {
                    flush(parts, buffer, currentColor, bold, underlined, strikethrough, obfuscated);
                    currentColor = TextColor.fromHexString("#" + matcher.group(1));
                    bold = false;
                    underlined = false;
                    strikethrough = false;
                    obfuscated = false;
                    i += 8;
                    continue;
                }
            }
            if ((ch == '&' || ch == '§') && i + 1 < input.length()) {
                char code = Character.toLowerCase(input.charAt(i + 1));
                TextColor legacy = legacyColor(code);
                if (legacy != null) {
                    flush(parts, buffer, currentColor, bold, underlined, strikethrough, obfuscated);
                    currentColor = legacy;
                    bold = false;
                    underlined = false;
                    strikethrough = false;
                    obfuscated = false;
                    i += 2;
                    continue;
                }
                if (code == 'l') {
                    flush(parts, buffer, currentColor, bold, underlined, strikethrough, obfuscated);
                    bold = true;
                    i += 2;
                    continue;
                }
                if (code == 'n') {
                    flush(parts, buffer, currentColor, bold, underlined, strikethrough, obfuscated);
                    underlined = true;
                    i += 2;
                    continue;
                }
                if (code == 'm') {
                    flush(parts, buffer, currentColor, bold, underlined, strikethrough, obfuscated);
                    strikethrough = true;
                    i += 2;
                    continue;
                }
                if (code == 'k') {
                    flush(parts, buffer, currentColor, bold, underlined, strikethrough, obfuscated);
                    obfuscated = true;
                    i += 2;
                    continue;
                }
                if (code == 'r') {
                    flush(parts, buffer, currentColor, bold, underlined, strikethrough, obfuscated);
                    currentColor = NamedTextColor.WHITE;
                    bold = false;
                    underlined = false;
                    strikethrough = false;
                    obfuscated = false;
                    i += 2;
                    continue;
                }
                if (code == 'o') {
                    i += 2;
                    continue;
                }
            }
            buffer.append(ch);
            i++;
        }
        flush(parts, buffer, currentColor, bold, underlined, strikethrough, obfuscated);
        if (parts.isEmpty()) {
            return Component.empty().decoration(TextDecoration.ITALIC, false);
        }
        return Component.empty().decoration(TextDecoration.ITALIC, false).children(parts);
    }

    private static void flush(
            List<Component> parts,
            StringBuilder buffer,
            TextColor color,
            boolean bold,
            boolean underlined,
            boolean strikethrough,
            boolean obfuscated
    ) {
        if (buffer.isEmpty()) {
            return;
        }
        Component segment = Component.text(buffer.toString(), color)
                .decoration(TextDecoration.ITALIC, false)
                .decoration(TextDecoration.BOLD, bold)
                .decoration(TextDecoration.UNDERLINED, underlined)
                .decoration(TextDecoration.STRIKETHROUGH, strikethrough)
                .decoration(TextDecoration.OBFUSCATED, obfuscated);
        parts.add(segment);
        buffer.setLength(0);
    }

    private static TextColor legacyColor(char code) {
        return switch (code) {
            case '0' -> NamedTextColor.BLACK;
            case '1' -> NamedTextColor.DARK_BLUE;
            case '2' -> NamedTextColor.DARK_GREEN;
            case '3' -> NamedTextColor.DARK_AQUA;
            case '4' -> NamedTextColor.DARK_RED;
            case '5' -> NamedTextColor.DARK_PURPLE;
            case '6' -> NamedTextColor.GOLD;
            case '7' -> NamedTextColor.GRAY;
            case '8' -> NamedTextColor.DARK_GRAY;
            case '9' -> NamedTextColor.BLUE;
            case 'a' -> NamedTextColor.GREEN;
            case 'b' -> NamedTextColor.AQUA;
            case 'c' -> NamedTextColor.RED;
            case 'd' -> NamedTextColor.LIGHT_PURPLE;
            case 'e' -> NamedTextColor.YELLOW;
            case 'f' -> NamedTextColor.WHITE;
            default -> null;
        };
    }

    public static String formatDuration(long totalSeconds) {
        if (totalSeconds <= 0) {
            return "0 сек.";
        }
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        if (minutes > 0 && seconds > 0) {
            return minutes + " мин. " + seconds + " сек.";
        }
        if (minutes > 0) {
            return minutes + " мин.";
        }
        return seconds + " сек.";
    }
}
