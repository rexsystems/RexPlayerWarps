package me.rexsystems.rexPlayerWarps.util;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TextParserTest {

    private static String plain(String input, Map<String, String> placeholders) {
        return PlainTextComponentSerializer.plainText().serialize(TextParser.parse(TextParser.apply(input, placeholders)));
    }

    @Test
    void prefixColorsAreParsed() {
        String out = plain("{prefix}<red>Warps are still loading.",
                Map.of("prefix", "<gray>[<gold>Warps<gray>] <reset>"));
        assertEquals("[Warps] Warps are still loading.", out);
    }

    @Test
    void playerValuesStayEscaped() {
        String out = plain("{prefix}<green>Created <white>{warp}",
                Map.of("prefix", "<gray>[<gold>Warps<gray>] ", "warp", "<red>shop"));
        assertEquals("[Warps] Created <red>shop", out);
    }
}
