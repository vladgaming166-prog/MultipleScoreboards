package ro.blazemc.multiplescoreboards.util;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TextUtil {

    public static final Pattern ANIMATION = Pattern.compile("%animation:([A-Za-z0-9_\\-]+)%", Pattern.CASE_INSENSITIVE);
    public static final Pattern CONDITION = Pattern.compile("%condition:([A-Za-z0-9_\\-]+)%", Pattern.CASE_INSENSITIVE);
    public static final Pattern PLACEHOLDER = Pattern.compile("%([^%]+)%");

    private TextUtil() {
    }

    public static Set<String> animationNames(String... parts) {
        Set<String> names = new LinkedHashSet<>();
        if (parts == null) {
            return names;
        }
        for (String part : parts) {
            if (part == null || part.isEmpty()) {
                continue;
            }
            Matcher matcher = ANIMATION.matcher(part);
            while (matcher.find()) {
                names.add(matcher.group(1).toLowerCase(Locale.ROOT));
            }
        }
        return names;
    }

    public static Set<String> animationNames(Iterable<String> parts) {
        Set<String> names = new LinkedHashSet<>();
        if (parts == null) {
            return names;
        }
        for (String part : parts) {
            names.addAll(animationNames(part));
        }
        return names;
    }

    public static boolean containsPlaceholder(String text) {
        return text != null && text.indexOf('%') >= 0;
    }

    public static boolean isPlaceholderOnly(String text) {
        if (text == null) {
            return false;
        }
        String trimmed = text.trim();
        return !trimmed.isEmpty() && trimmed.startsWith("%") && trimmed.endsWith("%") && trimmed.indexOf('%', 1) == trimmed.length() - 1;
    }

    public static List<String> splitKeepEmpty(String input, String literalDelimiter) {
        List<String> parts = new ArrayList<>();
        if (input == null) {
            parts.add("");
            return parts;
        }
        int start = 0;
        int index;
        while ((index = input.indexOf(literalDelimiter, start)) >= 0) {
            parts.add(input.substring(start, index));
            start = index + literalDelimiter.length();
        }
        parts.add(input.substring(start));
        return parts;
    }

    public static String emptyToSpace(String text) {
        if (text == null || text.isEmpty()) {
            return " ";
        }
        return text;
    }
}
