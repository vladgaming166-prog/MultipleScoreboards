package ro.blazemc.multiplescoreboards.format;

/**
 * Converts TAB two-color gradient syntax into MiniMessage {@code <gradient>} tags.
 */
public final class GradientParser {

    public String apply(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        String text = convertBraceGradients(input);
        text = convertDollarGradients(text);
        return convertAngleHexGradients(text);
    }

    private String convertBraceGradients(String input) {
        StringBuilder out = new StringBuilder(input.length() + 16);
        int index = 0;
        while (index < input.length()) {
            int open = indexOfBraceOpen(input, index);
            if (open < 0) {
                out.append(input, index, input.length());
                break;
            }
            out.append(input, index, open);
            String start = FormatSupport.readHex(input, open + 2, 6);
            int innerStart = open + 10;
            int close = indexOfBraceClose(input, innerStart);
            if (start == null || close < 0) {
                out.append(input.charAt(open));
                index = open + 1;
                continue;
            }
            String end = FormatSupport.readHex(input, close + 2, 6);
            if (end == null) {
                out.append(input.charAt(open));
                index = open + 1;
                continue;
            }
            String inner = convertBraceGradients(input.substring(innerStart, close));
            appendGradient(out, start, end, inner);
            index = close + 10;
        }
        return out.toString();
    }

    private String convertDollarGradients(String input) {
        StringBuilder out = new StringBuilder(input.length() + 16);
        int index = 0;
        while (index < input.length()) {
            int open = indexOfDollar(input, index);
            if (open < 0) {
                out.append(input, index, input.length());
                break;
            }
            out.append(input, index, open);
            String start = FormatSupport.readHex(input, open + 3, 6);
            int innerStart = open + 10;
            int close = indexOfDollar(input, innerStart);
            if (start == null || close < 0) {
                out.append(input.charAt(open));
                index = open + 1;
                continue;
            }
            String end = FormatSupport.readHex(input, close + 3, 6);
            if (end == null) {
                out.append(input.charAt(open));
                index = open + 1;
                continue;
            }
            String inner = convertDollarGradients(input.substring(innerStart, close));
            appendGradient(out, start, end, inner);
            index = close + 10;
        }
        return out.toString();
    }

    private String convertAngleHexGradients(String input) {
        StringBuilder out = new StringBuilder(input.length() + 16);
        int index = 0;
        while (index < input.length()) {
            if (input.charAt(index) != '<') {
                out.append(input.charAt(index));
                index++;
                continue;
            }
            HexTag open = readOpenHex(input, index);
            if (open == null) {
                int end = FormatSupport.tagEnd(input, index);
                out.append(input, index, end);
                index = end;
                continue;
            }
            Match close = findMatchingClose(input, open.end);
            if (close == null) {
                out.append(input, index, open.end);
                index = open.end;
                continue;
            }
            String inner = convertAngleHexGradients(input.substring(open.end, close.start));
            if (open.hex.equalsIgnoreCase(close.hex)) {
                out.append("<#").append(open.hex).append('>').append(inner).append("</#").append(close.hex).append('>');
            } else {
                appendGradient(out, open.hex, close.hex, inner);
            }
            index = close.end;
        }
        return out.toString();
    }

    private static void appendGradient(StringBuilder out, String start, String end, String inner) {
        out.append("<gradient:#").append(start).append(":#").append(end).append('>')
                .append(inner)
                .append("</gradient>");
    }

    private static int indexOfBraceOpen(String input, int from) {
        int index = from;
        while (index + 8 < input.length()) {
            if (index + 9 < input.length()
                    && input.charAt(index) == '{' && input.charAt(index + 1) == '#'
                    && FormatSupport.readHex(input, index + 2, 6) != null
                    && input.charAt(index + 8) == '>'
                    && input.charAt(index + 9) == '}') {
                return index;
            }
            index++;
        }
        return -1;
    }

    private static int indexOfBraceClose(String input, int from) {
        int index = from;
        while (index + 8 < input.length()) {
            if (index + 9 < input.length()
                    && input.charAt(index) == '{' && input.charAt(index + 1) == '#'
                    && FormatSupport.readHex(input, index + 2, 6) != null
                    && input.charAt(index + 8) == '<'
                    && input.charAt(index + 9) == '}') {
                return index;
            }
            index++;
        }
        return -1;
    }

    private static int indexOfDollar(String input, int from) {
        int index = from;
        while (index + 9 < input.length()) {
            if (input.startsWith("<$#", index)
                    && FormatSupport.readHex(input, index + 3, 6) != null
                    && input.charAt(index + 9) == '>') {
                return index;
            }
            index++;
        }
        return -1;
    }

    private static HexTag readOpenHex(String input, int index) {
        if (index + 8 >= input.length() || input.charAt(index) != '<' || input.charAt(index + 1) != '#') {
            return null;
        }
        String hex = FormatSupport.readHex(input, index + 2, 6);
        if (hex == null || input.charAt(index + 8) != '>') {
            return null;
        }
        return new HexTag(hex, index + 9);
    }

    private static Match findMatchingClose(String input, int from) {
        int depth = 1;
        int index = from;
        while (index < input.length()) {
            if (input.charAt(index) != '<') {
                index++;
                continue;
            }
            if (index + 8 < input.length() && input.charAt(index + 1) == '#'
                    && FormatSupport.readHex(input, index + 2, 6) != null
                    && input.charAt(index + 8) == '>') {
                depth++;
                index += 9;
                continue;
            }
            if (index + 9 < input.length() && input.charAt(index + 1) == '/' && input.charAt(index + 2) == '#'
                    && FormatSupport.readHex(input, index + 3, 6) != null
                    && input.charAt(index + 9) == '>') {
                depth--;
                String hex = FormatSupport.readHex(input, index + 3, 6);
                int end = index + 10;
                if (depth == 0) {
                    return new Match(hex, index, end);
                }
                index = end;
                continue;
            }
            index = FormatSupport.tagEnd(input, index);
        }
        return null;
    }

    private record HexTag(String hex, int end) {
    }

    private record Match(String hex, int start, int end) {
    }
}
