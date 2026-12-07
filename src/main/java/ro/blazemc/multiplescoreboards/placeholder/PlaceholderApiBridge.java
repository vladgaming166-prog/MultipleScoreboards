package ro.blazemc.multiplescoreboards.placeholder;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;

/**
 * Isolated PlaceholderAPI calls. This class is only loaded after PlaceholderAPI is detected,
 * so the plugin still starts when the expansion plugin is absent.
 */
public final class PlaceholderApiBridge {

    private PlaceholderApiBridge() {
    }

    public static String apply(Player player, String text) {
        if (player == null || text == null || text.indexOf('%') < 0) {
            return text;
        }
        try {
            String resolved = PlaceholderAPI.setPlaceholders(player, text);
            return resolved == null ? text : resolved;
        } catch (Throwable ignored) {
            return text;
        }
    }
}
