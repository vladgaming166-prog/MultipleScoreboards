package ro.blazemc.multiplescoreboards.config;

import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import ro.blazemc.multiplescoreboards.util.ColorUtil;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class Messages {

    private final String prefix;
    private final Map<String, String> values;

    public Messages(String prefix, Map<String, String> values) {
        this.prefix = prefix == null ? "" : prefix;
        this.values = values == null ? Map.of() : Map.copyOf(values);
    }

    public static Messages defaults() {
        Map<String, String> values = new HashMap<>();
        values.put("no-permission", "&cYou do not have permission to do that.");
        values.put("player-only", "&cThis command can only be used by a player.");
        values.put("player-not-found", "&cPlayer &f{player} &cwas not found.");
        values.put("reload-success", "&aConfiguration reloaded.");
        values.put("reload-failed", "&cReload failed. Check console.");
        values.put("unknown-subcommand", "&cUnknown subcommand. Use &f/msb&c.");
        values.put("scoreboard-missing", "&cScoreboard &f{scoreboard} &cdoes not exist.");
        values.put("show-success", "&aForced scoreboard &f{scoreboard} &afor &f{player}&a.");
        values.put("reset-success", "&aCleared forced scoreboard for &f{player}&a.");
        values.put("list-header", "&aConfigured scoreboards:");
        values.put("list-entry", "&8- &f{name}");
        values.put("list-empty", "&cNo scoreboards are configured.");
        values.put("disabled", "&cScoreboards are disabled.");
        values.put("usage-show", "&eUsage: &f/msb show <player> <scoreboard>");
        values.put("usage-reset", "&eUsage: &f/msb reset <player>");
        values.put("usage-dimension-sync", "&eUsage: &f/msb enabledimensionsync <true|false>");
        values.put("dimension-sync-enabled", "&aDimension sync enabled. world_nether and world_the_end now use the overworld scoreboard.");
        values.put("dimension-sync-disabled", "&eDimension sync disabled. Nether and end use their own conditions again.");
        values.put("dimension-sync-status", "&7Dimension sync is currently &f{state}&7.");
        return new Messages("&8[&aMSB&8]&r ", values);
    }

    public void send(CommandSender sender, String key, String... replacements) {
        sender.sendMessage(component(key, replacements));
    }

    public Component component(String key, String... replacements) {
        return ColorUtil.parse(prefix + apply(raw(key), replacements));
    }

    public Component rawComponent(String text) {
        return ColorUtil.parse(prefix + text);
    }

    public String raw(String key) {
        return values.getOrDefault(key, key);
    }

    public Map<String, String> values() {
        return Collections.unmodifiableMap(values);
    }

    private static String apply(String template, String... replacements) {
        String text = template;
        if (replacements == null) {
            return text;
        }
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            text = text.replace("{" + replacements[i] + "}", replacements[i + 1]);
        }
        return text;
    }
}
