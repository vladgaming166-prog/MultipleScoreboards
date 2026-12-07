package ro.blazemc.multiplescoreboards.format;

import java.util.Locale;
import java.util.Set;

final class FormatSupport {

    static final Set<String> NAMED_COLORS = Set.of(
            "black", "dark_blue", "dark_green", "dark_aqua", "dark_red", "dark_purple",
            "gold", "gray", "grey", "dark_gray", "dark_grey", "blue", "green", "aqua",
            "red", "light_purple", "yellow", "white"
    );

    private FormatSupport() {
    }

    static int tagEnd(String input, int start) {
        if (start < 0 || start >= input.length() || input.charAt(start) != '<') {
            return start;
        }
        int end = input.indexOf('>', start + 1);
        return end < 0 ? input.length() : end + 1;
    }

    static boolean isHexChar(char character) {
        return (character >= '0' && character <= '9')
                || (character >= 'a' && character <= 'f')
                || (character >= 'A' && character <= 'F');
    }

    static String readHex(String input, int offset, int length) {
        if (offset < 0 || length <= 0 || offset + length > input.length()) {
            return null;
        }
        for (int i = 0; i < length; i++) {
            if (!isHexChar(input.charAt(offset + i))) {
                return null;
            }
        }
        return input.substring(offset, offset + length).toUpperCase(Locale.ROOT);
    }

    static boolean namedColor(String value) {
        return value != null && NAMED_COLORS.contains(value.toLowerCase(Locale.ROOT));
    }

    static String normalizeColorToken(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim();
        if (value.isEmpty()) {
            return null;
        }
        if (value.charAt(0) == '#') {
            String hex = readHex(value, 1, 6);
            if (hex == null) {
                return null;
            }
            if (value.length() == 7) {
                return "#" + hex;
            }
            if (value.length() == 9 && readHex(value, 7, 2) != null) {
                return "#" + value.substring(1).toUpperCase(Locale.ROOT);
            }
            return null;
        }
        if (namedColor(value)) {
            return value.toLowerCase(Locale.ROOT);
        }
        return null;
    }

    static boolean startsWithIgnoreCase(String input, int offset, String token) {
        if (offset < 0 || offset + token.length() > input.length()) {
            return false;
        }
        return input.regionMatches(true, offset, token, 0, token.length());
    }
}
