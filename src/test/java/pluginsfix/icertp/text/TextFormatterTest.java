package pluginsfix.icertp.text;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

final class TextFormatterTest {
    @Test
    void parsesHexAndLegacyWithoutItalic() {
        Component component = TextFormatter.parse("&#FFFF00◆ &fОбычный РТП");
        String plain = PlainTextComponentSerializer.plainText().serialize(component);
        assertThat(plain).isEqualTo("◆ Обычный РТП");
        assertThat(component.decoration(TextDecoration.ITALIC)).isEqualTo(TextDecoration.State.FALSE);
    }

    @Test
    void formatsDurationsReadable() {
        assertThat(TextFormatter.formatDuration(45)).isEqualTo("45 сек.");
        assertThat(TextFormatter.formatDuration(120)).isEqualTo("2 мин.");
        assertThat(TextFormatter.formatDuration(135)).isEqualTo("2 мин. 15 сек.");
    }
}
