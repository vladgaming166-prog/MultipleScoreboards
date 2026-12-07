package ro.blazemc.multiplescoreboards.util;

import net.kyori.adventure.text.Component;
import ro.blazemc.multiplescoreboards.format.TextFormatter;

/**
 * Compatibility facade over {@link TextFormatter}. Existing call sites keep working.
 */
public final class ColorUtil {

    private ColorUtil() {
    }

    public static Component parse(String input) {
        return TextFormatter.instance().format(input);
    }

    public static String strip(String input) {
        return TextFormatter.instance().strip(input);
    }

    public static boolean isVisuallyEmpty(String input) {
        return TextFormatter.instance().isVisuallyEmpty(input);
    }
}
