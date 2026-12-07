package ro.blazemc.multiplescoreboards.command;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ro.blazemc.multiplescoreboards.MultipleScoreboards;
import ro.blazemc.multiplescoreboards.config.Messages;
import ro.blazemc.multiplescoreboards.config.PluginConfiguration;
import ro.blazemc.multiplescoreboards.config.ScoreboardDefinition;
import ro.blazemc.multiplescoreboards.player.PlayerSession;
import ro.blazemc.multiplescoreboards.util.ColorUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class MsbCommand implements CommandExecutor, TabCompleter {

    private final MultipleScoreboards plugin;

    public MsbCommand(MultipleScoreboards plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sendHelp(sender, label);
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        return switch (sub) {
            case "reload" -> reload(sender);
            case "debug" -> debug(sender, args);
            case "show" -> show(sender, args);
            case "reset" -> reset(sender, args);
            case "list" -> list(sender);
            case "enabledimensionsync" -> dimensionSync(sender, args);
            default -> {
                messages().send(sender, "unknown-subcommand");
                yield true;
            }
        };
    }

    private boolean reload(CommandSender sender) {
        if (!sender.hasPermission("multiplescoreboards.reload") && !sender.hasPermission("multiplescoreboards.admin")) {
            messages().send(sender, "no-permission");
            return true;
        }
        boolean ok = plugin.reloadPlugin();
        if (ok) {
            PluginConfiguration config = plugin.configuration();
            messages().send(sender, "reload-success",
                    "scoreboards", Integer.toString(config.scoreboards().size()),
                    "players", Integer.toString(plugin.sessions().size()));
        } else {
            messages().send(sender, "reload-failed");
        }
        return true;
    }

    private boolean debug(CommandSender sender, String[] args) {
        if (!sender.hasPermission("multiplescoreboards.debug") && !sender.hasPermission("multiplescoreboards.admin")) {
            messages().send(sender, "no-permission");
            return true;
        }
        Player target;
        if (args.length >= 2) {
            target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                messages().send(sender, "player-not-found", "player", args[1]);
                return true;
            }
        } else if (sender instanceof Player player) {
            target = player;
        } else {
            messages().send(sender, "player-only");
            return true;
        }
        PlayerSession session = plugin.sessions().get(target);
        PluginConfiguration config = plugin.configuration();
        sender.sendMessage(messages().rawComponent("&a--- MultipleScoreboards debug ---"));
        sender.sendMessage(line("&7Player: &f" + target.getName()));
        sender.sendMessage(line("&7World: &f" + target.getWorld().getName()));
        sender.sendMessage(line("&7Session: &f" + (session == null ? "none" : "active")));
        if (session == null) {
            sender.sendMessage(line("&7Assigned: &cnone"));
        } else {
            sender.sendMessage(line("&7Assigned: &f" + (session.assignedId().isEmpty() ? "none" : session.assignedId())));
            sender.sendMessage(line("&7Mode: &f" + (session.forced() ? "forced (" + session.forcedId() + ")" : "automatic")));
            sender.sendMessage(line("&7Visible: &f" + session.sidebarVisible()));
            sender.sendMessage(line("&7Rendered lines: &f" + Math.max(session.lastRenderedCount(), 0)));
            sender.sendMessage(line("&7Title: &f" + (session.lastTitle() == null ? "" : session.lastTitle())));
            sender.sendMessage(line("&7Our scoreboard applied: &f" + (target.getScoreboard() == session.scoreboard())));
            sender.sendMessage(line("&7External conflict: &f" + session.externalConflict()));
            if (session.definition() != null) {
                sender.sendMessage(line("&7Priority: &f" + session.definition().priority()));
                sender.sendMessage(line("&7Condition: &f" + session.definition().conditionSummary()));
            }
        }
        if (config != null) {
            sender.sendMessage(line("&7Enabled: &f" + config.settings().enabled()));
            sender.sendMessage(line("&7Fallback: &f" + (config.settings().fallbackScoreboard().isEmpty() ? "(hide)" : config.settings().fallbackScoreboard())));
            sender.sendMessage(line("&7Animations: &f" + config.animations().size()));
            sender.sendMessage(line("&7Configured boards: &f" + config.scoreboards().size()));
            sender.sendMessage(line("&7Dimension sync: &f" + plugin.dimensionSync()));
            sender.sendMessage(line("&7Logical world: &f" + ro.blazemc.multiplescoreboards.world.WorldDimensions.overworldName(target.getWorld().getName())));
        }
        for (String compatibility : plugin.compatibility().debugLines()) {
            sender.sendMessage(line("&7" + compatibility));
        }
        return true;
    }

    private boolean show(CommandSender sender, String[] args) {
        if (!sender.hasPermission("multiplescoreboards.show") && !sender.hasPermission("multiplescoreboards.admin")) {
            messages().send(sender, "no-permission");
            return true;
        }
        if (args.length < 3) {
            messages().send(sender, "usage-show");
            return true;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            messages().send(sender, "player-not-found", "player", args[1]);
            return true;
        }
        String board = args[2];
        if (!plugin.scoreboards().force(target, board)) {
            messages().send(sender, "scoreboard-missing", "scoreboard", board);
            return true;
        }
        messages().send(sender, "show-success", "scoreboard", board, "player", target.getName());
        return true;
    }

    private boolean reset(CommandSender sender, String[] args) {
        if (!sender.hasPermission("multiplescoreboards.show") && !sender.hasPermission("multiplescoreboards.admin")) {
            messages().send(sender, "no-permission");
            return true;
        }
        if (args.length < 2) {
            messages().send(sender, "usage-reset");
            return true;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            messages().send(sender, "player-not-found", "player", args[1]);
            return true;
        }
        plugin.scoreboards().reset(target);
        messages().send(sender, "reset-success", "player", target.getName());
        return true;
    }

    private boolean list(CommandSender sender) {
        if (!sender.hasPermission("multiplescoreboards.admin")
                && !sender.hasPermission("multiplescoreboards.reload")
                && !sender.hasPermission("multiplescoreboards.debug")
                && !sender.hasPermission("multiplescoreboards.show")) {
            messages().send(sender, "no-permission");
            return true;
        }
        PluginConfiguration config = plugin.configuration();
        if (config == null || config.scoreboards().isEmpty()) {
            messages().send(sender, "list-empty");
            return true;
        }
        messages().send(sender, "list-header", "count", Integer.toString(config.scoreboards().size()));
        for (ScoreboardDefinition definition : config.orderedScoreboards()) {
            messages().send(sender, "list-entry",
                    "name", definition.id(),
                    "priority", Integer.toString(definition.priority()),
                    "condition", definition.conditionSummary());
        }
        return true;
    }

    private boolean dimensionSync(CommandSender sender, String[] args) {
        if (!sender.hasPermission("multiplescoreboards.admin") && !sender.hasPermission("multiplescoreboards.reload")) {
            messages().send(sender, "no-permission");
            return true;
        }
        if (args.length < 2) {
            messages().send(sender, "dimension-sync-status", "state", plugin.dimensionSync() ? "true" : "false");
            return true;
        }
        Boolean value = parseToggle(args[1]);
        if (value == null) {
            messages().send(sender, "usage-dimension-sync");
            return true;
        }
        if (!plugin.setDimensionSync(value)) {
            messages().send(sender, "reload-failed");
            return true;
        }
        messages().send(sender, value ? "dimension-sync-enabled" : "dimension-sync-disabled");
        return true;
    }

    private static Boolean parseToggle(String raw) {
        if (raw == null) {
            return null;
        }
        return switch (raw.toLowerCase(Locale.ROOT)) {
            case "true", "on", "yes", "enable", "enabled", "1" -> true;
            case "false", "off", "no", "disable", "disabled", "0" -> false;
            default -> null;
        };
    }

    private void sendHelp(CommandSender sender, String label) {
        sender.sendMessage(messages().rawComponent("&aMultipleScoreboards &7commands"));
        sender.sendMessage(line("&e/" + label + " &8- &fHelp"));
        sender.sendMessage(line("&e/" + label + " reload &8- &fReload config.yml and animations.yml"));
        sender.sendMessage(line("&e/" + label + " list &8- &fList configured scoreboards"));
        sender.sendMessage(line("&e/" + label + " debug [player] &8- &fShow assignment diagnostics"));
        sender.sendMessage(line("&e/" + label + " show <player> <scoreboard> &8- &fForce a scoreboard"));
        sender.sendMessage(line("&e/" + label + " reset <player> &8- &fReturn to automatic selection"));
        sender.sendMessage(line("&e/" + label + " enabledimensionsync <true|false> &8- &fSync nether/end with overworld"));
    }

    private Messages messages() {
        PluginConfiguration config = plugin.configuration();
        return config == null ? Messages.defaults() : config.messages();
    }

    private Component line(String text) {
        return ColorUtil.parse(text);
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            List<String> allowed = new ArrayList<>();
            if (hasAdmin(sender, "multiplescoreboards.reload")) {
                allowed.add("reload");
                allowed.add("enabledimensionsync");
            }
            if (hasAdmin(sender, "multiplescoreboards.debug")) {
                allowed.add("debug");
            }
            if (hasAdmin(sender, "multiplescoreboards.show")) {
                allowed.add("show");
                allowed.add("reset");
            }
            if (hasAdmin(sender, "multiplescoreboards.admin")
                    || hasAdmin(sender, "multiplescoreboards.reload")
                    || hasAdmin(sender, "multiplescoreboards.debug")
                    || hasAdmin(sender, "multiplescoreboards.show")) {
                allowed.add("list");
                allowed.add("help");
            }
            return StringUtil.copyPartialMatches(args[0], allowed, new ArrayList<>());
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("debug") || args[0].equalsIgnoreCase("show") || args[0].equalsIgnoreCase("reset"))) {
            if (args[0].equalsIgnoreCase("debug") && !hasAdmin(sender, "multiplescoreboards.debug")) {
                return Collections.emptyList();
            }
            if ((args[0].equalsIgnoreCase("show") || args[0].equalsIgnoreCase("reset")) && !hasAdmin(sender, "multiplescoreboards.show")) {
                return Collections.emptyList();
            }
            List<String> names = Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList());
            return StringUtil.copyPartialMatches(args[1], names, new ArrayList<>());
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("enabledimensionsync") && hasAdmin(sender, "multiplescoreboards.reload")) {
            return StringUtil.copyPartialMatches(args[1], List.of("true", "false"), new ArrayList<>());
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("show") && hasAdmin(sender, "multiplescoreboards.show")) {
            PluginConfiguration config = plugin.configuration();
            List<String> boards = config == null ? List.of() : new ArrayList<>(config.scoreboardNames());
            return StringUtil.copyPartialMatches(args[2], boards, new ArrayList<>());
        }
        return Collections.emptyList();
    }

    private boolean hasAdmin(CommandSender sender, String permission) {
        return sender.hasPermission(permission) || sender.hasPermission("multiplescoreboards.admin");
    }
}
