package ro.blazemc.multiplescoreboards.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Converts TAB-style legacy, hex and {@code <#RRGGBB>} colors into Adventure components.
 */
public final class ColorUtil {

    private static final Pattern ANGLE_HEX = Pattern.compile("<#([A-Fa-f0-9]{6})>");
    private static final Pattern ANGLE_HEX_CLOSE = Pattern.compile("</#([A-Fa-f0-9]{6})>");
    private static final Pattern HASH_HEX = Pattern.compile("(?<![A-Za-z0-9_&])#([A-Fa-f0-9]{6})");

    private static final LegacyComponentSerializer AMPERSAND = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private static final LegacyComponentSerializer SECTION = LegacyComponentSerializer.builder()
            .character('§')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    private ColorUtil() {
    }

    public static Component parse(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }
        String prepared = prepare(input);
        if (prepared.indexOf('§') >= 0 && prepared.indexOf('&') < 0) {
            return SECTION.deserialize(prepared);
        }
        return AMPERSAND.deserialize(prepared.replace('§', '&'));
    }

    public static String strip(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        return PLAIN.serialize(parse(input));
    }

    public static boolean isVisuallyEmpty(String input) {
        return strip(input).isBlank();
    }

    public static String prepare(String input) {
        String text = ANGLE_HEX_CLOSE.matcher(input).replaceAll("");
        Matcher angle = ANGLE_HEX.matcher(text);
        StringBuilder angled = new StringBuilder();
        while (angle.find()) {
            angle.appendReplacement(angled, "&#" + angle.group(1));
        }
        angle.appendTail(angled);
        text = angled.toString();

        Matcher hash = HASH_HEX.matcher(text);
        StringBuilder hashed = new StringBuilder();
        while (hash.find()) {
            hash.appendReplacement(hashed, "&#" + hash.group(1));
        }
        hash.appendTail(hashed);
        return hashed.toString();
    }
}
