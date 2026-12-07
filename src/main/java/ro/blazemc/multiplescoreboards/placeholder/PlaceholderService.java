package ro.blazemc.multiplescoreboards.placeholder;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import ro.blazemc.multiplescoreboards.animation.AnimationEngine;
import ro.blazemc.multiplescoreboards.config.PluginConfiguration;
import ro.blazemc.multiplescoreboards.scoreboard.ConditionEvaluator;
import ro.blazemc.multiplescoreboards.util.TextUtil;

import java.util.Locale;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.logging.Logger;

/**
 * Resolves animations, named conditions, PlaceholderAPI and built-in placeholders per player.
 */
public final class PlaceholderService {

    private final Logger logger;
    private final AnimationEngine animations;
    private final Supplier<PluginConfiguration> configuration;
    private volatile boolean placeholderApi;
    private ConditionEvaluator conditions;

    public PlaceholderService(Logger logger, AnimationEngine animations, Supplier<PluginConfiguration> configuration) {
        this.logger = logger;
        this.animations = animations;
        this.configuration = configuration;
        refreshHook();
    }

    public void setConditionEvaluator(ConditionEvaluator conditions) {
        this.conditions = conditions;
    }

    public void refreshHook() {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("PlaceholderAPI");
        boolean available = plugin != null && plugin.isEnabled();
        if (available && !placeholderApi) {
            logger.info("Hooked into PlaceholderAPI. Installed expansions will resolve per-player.");
        } else if (!available && placeholderApi) {
            logger.info("PlaceholderAPI is no longer available. Built-in placeholders remain active.");
        }
        this.placeholderApi = available;
    }

    public boolean placeholderApi() {
        return placeholderApi;
    }

    public String resolve(Player player, String input) {
        if (input == null) {
            return "";
        }
        if (input.isEmpty() || player == null) {
            return input;
        }
        try {
            String text = animations.replace(input);
            text = replaceConditions(player, text);
            if (placeholderApi && text.indexOf('%') >= 0) {
                text = PlaceholderApiBridge.apply(player, text);
            }
            PluginConfiguration config = configuration.get();
            text = InternalPlaceholders.apply(player, text, config == null ? null : config.settings());
            return text;
        } catch (Throwable ignored) {
            return input;
        }
    }

    private String replaceConditions(Player player, String input) {
        if (conditions == null || input.indexOf('%') < 0) {
            return input;
        }
        Matcher matcher = TextUtil.CONDITION.matcher(input);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            String name = matcher.group(1).toLowerCase(Locale.ROOT);
            String replacement = conditions.placeholderValue(player, name);
            matcher.appendReplacement(out, Matcher.quoteReplacement(replacement == null ? matcher.group(0) : replacement));
        }
        matcher.appendTail(out);
        return out.toString();
    }
}
