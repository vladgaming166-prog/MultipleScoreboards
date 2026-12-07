package ro.blazemc.multiplescoreboards.format;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates and normalizes MiniMessage-style multi-stop {@code <gradient>} tags.
 * Invalid color stops are dropped; a gradient with fewer than two valid colors is unwrapped.
 */
public final class CustomGradientParser {

    public String apply(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder(input.length() + 16);
        int index = 0;
        while (index < input.length()) {
            if (!FormatSupport.startsWithIgnoreCase(input, index, "<gradient:")) {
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
            String rawArgs = input.substring(index + 10, tagEnd - 1);
            int close = findGradientClose(input, tagEnd);
            if (close < 0) {
                out.append(input, index, tagEnd);
                index = tagEnd;
                continue;
            }
            String inner = apply(input.substring(tagEnd, close));
            String normalized = normalize(rawArgs);
            if (normalized == null) {
                out.append(inner);
            } else {
                out.append("<gradient:").append(normalized).append('>').append(inner).append("</gradient>");
            }
            index = close + 11;
        }
        return out.toString();
    }

    private String normalize(String rawArgs) {
        String[] parts = rawArgs.split(":");
        List<String> colors = new ArrayList<>();
        String phase = null;
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i].trim();
            if (part.isEmpty()) {
                continue;
            }
            String color = FormatSupport.normalizeColorToken(part);
            if (color != null) {
                colors.add(color);
                continue;
            }
            if (i == parts.length - 1 && isPhase(part)) {
                phase = part;
                continue;
            }
        }
        if (colors.size() < 2) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < colors.size(); i++) {
            if (i > 0) {
                builder.append(':');
            }
            builder.append(colors.get(i));
        }
        if (phase != null) {
            builder.append(':').append(phase);
        }
        return builder.toString();
    }

    private static boolean isPhase(String value) {
        try {
            double parsed = Double.parseDouble(value);
            return parsed >= -1.0d && parsed <= 1.0d;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    private static int findGradientClose(String input, int from) {
        int depth = 1;
        int index = from;
        while (index < input.length()) {
            if (FormatSupport.startsWithIgnoreCase(input, index, "<gradient")) {
                depth++;
                index = FormatSupport.tagEnd(input, index);
                continue;
            }
            if (FormatSupport.startsWithIgnoreCase(input, index, "</gradient>")) {
                depth--;
                if (depth == 0) {
                    return index;
                }
                index += 11;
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
