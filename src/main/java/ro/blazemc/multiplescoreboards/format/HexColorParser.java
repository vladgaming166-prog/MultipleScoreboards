package ro.blazemc.multiplescoreboards.format;

/**
 * Converts TAB-compatible RGB notations into MiniMessage {@code <#RRGGBB>} tags.
 * Invalid hex sequences are left unchanged.
 */
public final class HexColorParser {

    public String apply(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder(input.length() + 16);
        int index = 0;
        while (index < input.length()) {
            char current = input.charAt(index);
            if (current == '<') {
                int end = FormatSupport.tagEnd(input, index);
                out.append(input, index, end);
                index = end;
                continue;
            }

            int consumed = convertLegacyX(input, index, out);
            if (consumed > 0) {
                index += consumed;
                continue;
            }
            consumed = convertAmpersandHash(input, index, out);
            if (consumed > 0) {
                index += consumed;
                continue;
            }
            consumed = convertBraceHash(input, index, out);
            if (consumed > 0) {
                index += consumed;
                continue;
            }
            consumed = convertHashAngle(input, index, out);
            if (consumed > 0) {
                index += consumed;
                continue;
            }
            consumed = convertBareHash(input, index, out);
            if (consumed > 0) {
                index += consumed;
                continue;
            }

            out.append(current);
            index++;
        }
        return out.toString();
    }

    private static int convertLegacyX(String input, int index, StringBuilder out) {
        if (index + 13 >= input.length()) {
            return 0;
        }
        char prefix = input.charAt(index);
        if (prefix != '&' && prefix != '§') {
            return 0;
        }
        if (Character.toLowerCase(input.charAt(index + 1)) != 'x') {
            return 0;
        }
        StringBuilder hex = new StringBuilder(6);
        int cursor = index + 2;
        for (int digit = 0; digit < 6; digit++) {
            if (cursor + 1 >= input.length()) {
                return 0;
            }
            char marker = input.charAt(cursor);
            if (marker != '&' && marker != '§') {
                return 0;
            }
            char value = input.charAt(cursor + 1);
            if (!FormatSupport.isHexChar(value)) {
                return 0;
            }
            hex.append(value);
            cursor += 2;
        }
        out.append("<#").append(hex.toString().toUpperCase()).append('>');
        return cursor - index;
    }

    private static int convertAmpersandHash(String input, int index, StringBuilder out) {
        if (index + 7 >= input.length()) {
            return 0;
        }
        char prefix = input.charAt(index);
        if ((prefix != '&' && prefix != '§') || input.charAt(index + 1) != '#') {
            return 0;
        }
        String hex = FormatSupport.readHex(input, index + 2, 6);
        if (hex == null) {
            return 0;
        }
        out.append("<#").append(hex).append('>');
        return 8;
    }

    private static int convertBraceHash(String input, int index, StringBuilder out) {
        if (index + 8 >= input.length() || input.charAt(index) != '{' || input.charAt(index + 1) != '#') {
            return 0;
        }
        String hex = FormatSupport.readHex(input, index + 2, 6);
        if (hex == null) {
            return 0;
        }
        char closer = input.charAt(index + 8);
        if (closer == '>' || closer == '<') {
            return 0;
        }
        if (closer != '}') {
            return 0;
        }
        out.append("<#").append(hex).append('>');
        return 9;
    }

    private static int convertHashAngle(String input, int index, StringBuilder out) {
        if (index + 8 >= input.length() || input.charAt(index) != '#' || input.charAt(index + 1) != '<') {
            return 0;
        }
        String hex = FormatSupport.readHex(input, index + 2, 6);
        if (hex == null || input.charAt(index + 8) != '>') {
            return 0;
        }
        out.append("<#").append(hex).append('>');
        return 9;
    }

    private static int convertBareHash(String input, int index, StringBuilder out) {
        if (index + 6 >= input.length() || input.charAt(index) != '#') {
            return 0;
        }
        char previous = index == 0 ? 0 : input.charAt(index - 1);
        if (previous == '<' || previous == '&' || previous == '§' || previous == '{') {
            return 0;
        }
        String hex = FormatSupport.readHex(input, index + 1, 6);
        if (hex == null) {
            return 0;
        }
        out.append("<#").append(hex).append('>');
        return 7;
    }
}
