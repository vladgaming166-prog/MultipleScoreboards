package ro.blazemc.multiplescoreboards.format;

/**
 * Converts {@code &} / {@code §} legacy codes into MiniMessage tags without touching existing tags.
 */
public final class LegacyColorParser {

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
            if ((current == '&' || current == '§') && index + 1 < input.length()) {
                char code = Character.toLowerCase(input.charAt(index + 1));
                String tag = tagFor(code);
                if (tag != null) {
                    out.append('<').append(tag).append('>');
                    index += 2;
                    continue;
                }
            }
            out.append(current);
            index++;
        }
        return out.toString();
    }

    private static String tagFor(char code) {
        return switch (code) {
            case '0' -> "black";
            case '1' -> "dark_blue";
            case '2' -> "dark_green";
            case '3' -> "dark_aqua";
            case '4' -> "dark_red";
            case '5' -> "dark_purple";
            case '6' -> "gold";
            case '7' -> "gray";
            case '8' -> "dark_gray";
            case '9' -> "blue";
            case 'a' -> "green";
            case 'b' -> "aqua";
            case 'c' -> "red";
            case 'd' -> "light_purple";
            case 'e' -> "yellow";
            case 'f' -> "white";
            case 'k' -> "obfuscated";
            case 'l' -> "bold";
            case 'm' -> "strikethrough";
            case 'n' -> "underlined";
            case 'o' -> "italic";
            case 'r' -> "reset";
            default -> null;
        };
    }
}
