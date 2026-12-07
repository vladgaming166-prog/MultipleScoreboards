package ro.blazemc.multiplescoreboards.format;

import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.ShadowColor;
import net.kyori.adventure.text.format.TextColor;

/**
 * Normalizes {@code <shadow>} tags to MiniMessage form that maps to Adventure {@link ShadowColor}.
 * Invalid shadow tags are stripped so they never appear in-game.
 */
public final class ShadowParser {

    public String apply(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder(input.length() + 16);
        int index = 0;
        while (index < input.length()) {
            if (!FormatSupport.startsWithIgnoreCase(input, index, "<shadow")) {
                if (input.charAt(index) == '<') {
                    int end = FormatSupport.tagEnd(input, index);
                    out.append(input, index, end);
                    index = end;
                    continue;
                }
                out.append(input.charAt(index));
                index++;
                continue;
            }
            int tagEnd = FormatSupport.tagEnd(input, index);
            String body = input.substring(index + 1, tagEnd - 1);
            int close = findShadowClose(input, tagEnd);
            if (close < 0) {
                String normalized = normalizeOpen(body);
                if (normalized == null) {
                    index = tagEnd;
                    continue;
                }
                out.append(normalized);
                index = tagEnd;
                continue;
            }
            String inner = apply(input.substring(tagEnd, close));
            String normalized = normalizeOpen(body);
            if (normalized == null) {
                out.append(inner);
            } else {
                out.append(normalized).append(inner).append("</shadow>");
            }
            index = close + 9;
        }
        return out.toString();
    }

    /**
     * Builds the Adventure shadow color for a MiniMessage-style argument list, or {@code null} if invalid.
     */
    public ShadowColor parseShadowColor(String colorToken, String opacityToken) {
        TextColor color = resolveColor(colorToken);
        if (color == null) {
            return null;
        }
        float alpha = 1.0f;
        if (opacityToken != null && !opacityToken.isBlank()) {
            try {
                alpha = Float.parseFloat(opacityToken.trim());
            } catch (NumberFormatException exception) {
                return null;
            }
        }
        if (alpha < 0.0f || alpha > 1.0f) {
            return null;
        }
        return ShadowColor.shadowColor(color, Math.round(alpha * 255.0f));
    }

    private String normalizeOpen(String body) {
        String[] parts = body.split(":");
        if (parts.length == 0 || !parts[0].equalsIgnoreCase("shadow")) {
            return null;
        }
        if (parts.length == 1) {
            return null;
        }
        String color = FormatSupport.normalizeColorToken(parts[1]);
        if (color == null) {
            return null;
        }
        String opacity = parts.length >= 3 ? parts[2].trim() : null;
        if (parseShadowColor(color, opacity) == null && opacity != null) {
            return null;
        }
        if (opacity == null || opacity.isEmpty()) {
            return "<shadow:" + color + ">";
        }
        return "<shadow:" + color + ":" + opacity + ">";
    }

    private static TextColor resolveColor(String token) {
        String normalized = FormatSupport.normalizeColorToken(token);
        if (normalized == null) {
            return null;
        }
        if (normalized.charAt(0) == '#') {
            return TextColor.fromHexString(normalized.length() > 7 ? normalized.substring(0, 7) : normalized);
        }
        return named(normalized);
    }

    private static NamedTextColor named(String normalized) {
        return switch (normalized) {
            case "black" -> NamedTextColor.BLACK;
            case "dark_blue" -> NamedTextColor.DARK_BLUE;
            case "dark_green" -> NamedTextColor.DARK_GREEN;
            case "dark_aqua" -> NamedTextColor.DARK_AQUA;
            case "dark_red" -> NamedTextColor.DARK_RED;
            case "dark_purple" -> NamedTextColor.DARK_PURPLE;
            case "gold" -> NamedTextColor.GOLD;
            case "gray", "grey" -> NamedTextColor.GRAY;
            case "dark_gray", "dark_grey" -> NamedTextColor.DARK_GRAY;
            case "blue" -> NamedTextColor.BLUE;
            case "green" -> NamedTextColor.GREEN;
            case "aqua" -> NamedTextColor.AQUA;
            case "red" -> NamedTextColor.RED;
            case "light_purple" -> NamedTextColor.LIGHT_PURPLE;
            case "yellow" -> NamedTextColor.YELLOW;
            case "white" -> NamedTextColor.WHITE;
            default -> null;
        };
    }

    private static int findShadowClose(String input, int from) {
        int depth = 1;
        int index = from;
        while (index < input.length()) {
            if (FormatSupport.startsWithIgnoreCase(input, index, "<shadow")) {
                char next = index + 7 < input.length() ? input.charAt(index + 7) : 0;
                if (next == '>' || next == ':' || next == '!') {
                    depth++;
                }
                index = FormatSupport.tagEnd(input, index);
                continue;
            }
            if (FormatSupport.startsWithIgnoreCase(input, index, "</shadow>")) {
                depth--;
                if (depth == 0) {
                    return index;
                }
                index += 9;
                continue;
            }
            if (input.charAt(index) == '<') {
                index = FormatSupport.tagEnd(input, index);
            } else {
                index++;
            }
        }
        return -1;
    }
}
