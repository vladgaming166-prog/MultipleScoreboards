package ro.blazemc.multiplescoreboards.placeholder;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import ro.blazemc.multiplescoreboards.config.PluginSettings;

import java.util.Locale;

public final class InternalPlaceholders {

    private InternalPlaceholders() {
    }

    public static String apply(Player player, String input, PluginSettings settings) {
        if (player == null || input == null || input.indexOf('%') < 0) {
            return input == null ? "" : input;
        }
        String text = input;
        text = replace(text, "%player%", player.getName());
        text = replace(text, "%player_name%", player.getName());
        text = replace(text, "%displayname%", player.getName());
        text = replace(text, "%uuid%", player.getUniqueId().toString());
        text = replace(text, "%world%", player.getWorld().getName());
        text = replace(text, "%online%", Integer.toString(Bukkit.getOnlinePlayers().size()));
        text = replace(text, "%max_players%", Integer.toString(Bukkit.getMaxPlayers()));
        text = replace(text, "%ping%", Integer.toString(player.getPing()));
        String serverName = settings == null || settings.serverName().isEmpty()
                ? Bukkit.getName()
                : settings.serverName();
        text = replace(text, "%server%", serverName);
        text = replace(text, "%server_name%", serverName);
        if (text.indexOf('%') < 0) {
            return text;
        }
        text = replace(text, "%gamemode%", player.getGameMode().name().toLowerCase(Locale.ROOT));
        text = replace(text, "%health%", Integer.toString((int) Math.ceil(player.getHealth())));
        text = replace(text, "%food%", Integer.toString(player.getFoodLevel()));
        text = replace(text, "%level%", Integer.toString(player.getLevel()));
        text = replace(text, "%x%", Integer.toString(player.getLocation().getBlockX()));
        text = replace(text, "%y%", Integer.toString(player.getLocation().getBlockY()));
        text = replace(text, "%z%", Integer.toString(player.getLocation().getBlockZ()));
        return text;
    }

    private static String replace(String haystack, String needle, String value) {
        if (haystack.indexOf(needle) < 0) {
            return haystack;
        }
        return haystack.replace(needle, value == null ? "" : value);
    }
}
