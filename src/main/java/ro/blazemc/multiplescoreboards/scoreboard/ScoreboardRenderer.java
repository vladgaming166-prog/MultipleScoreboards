package ro.blazemc.multiplescoreboards.scoreboard;

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.scoreboard.Team;
import ro.blazemc.multiplescoreboards.config.PluginSettings;
import ro.blazemc.multiplescoreboards.config.ScoreboardDefinition;
import ro.blazemc.multiplescoreboards.placeholder.PlaceholderService;
import ro.blazemc.multiplescoreboards.player.PlayerSession;
import ro.blazemc.multiplescoreboards.util.ColorUtil;
import ro.blazemc.multiplescoreboards.util.TextUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;

/**
 * Per-player Bukkit scoreboards. Teams and entries are created once; only changed
 * prefix / number-format / score values are written afterwards to avoid flicker.
 */
public final class ScoreboardRenderer {

    public static final String OBJECTIVE_NAME = "msb_side";
    public static final String TEAM_PREFIX = "msbL";

    private final Logger logger;
    private final PlaceholderService placeholders;

    public ScoreboardRenderer(Logger logger, PlaceholderService placeholders) {
        this.logger = logger;
        this.placeholders = placeholders;
    }

    public PlayerSession createSession(Player player) {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager == null) {
            throw new IllegalStateException("Scoreboard manager is not available yet");
        }
        Scoreboard board = manager.getNewScoreboard();
        Objective objective = board.registerNewObjective(OBJECTIVE_NAME, Criteria.DUMMY, Component.empty());
        try {
            objective.numberFormat(NumberFormat.blank());
        } catch (Throwable ignored) {
            // Paper 26.1.2 supports blank number format; keep a fallback if a fork differs.
        }

        Team[] teams = new Team[PlayerSession.MAX_LINES];
        String[] entries = new String[PlayerSession.MAX_LINES];
        for (int i = 0; i < PlayerSession.MAX_LINES; i++) {
            String entry = uniqueEntry(i);
            Team team = board.registerNewTeam(TEAM_PREFIX + (i < 10 ? "0" : "") + i);
            team.addEntry(entry);
            team.prefix(Component.empty());
            team.suffix(Component.empty());
            teams[i] = team;
            entries[i] = entry;
        }
        return new PlayerSession(player, board, objective, teams, entries);
    }

    public void applyScoreboard(Player player, PlayerSession session, boolean reclaim) {
        if (player == null || session == null || !player.isOnline()) {
            return;
        }
        Scoreboard current = player.getScoreboard();
        if (current == session.scoreboard()) {
            session.externalConflict(false);
            return;
        }
        Scoreboard main = Bukkit.getScoreboardManager() == null
                ? current
                : Bukkit.getScoreboardManager().getMainScoreboard();
        boolean oursOrMain = current == null || current == main;
        if (oursOrMain || reclaim) {
            player.setScoreboard(session.scoreboard());
            session.externalConflict(false);
            return;
        }
        session.externalConflict(true);
        if (!session.conflictLogged()) {
            session.conflictLogged(true);
            logger.warning("Scoreboard for " + player.getName()
                    + " is owned by another plugin. MultipleScoreboards will not overwrite it. "
                    + "Use /msb debug or enable settings.reclaim-stolen-scoreboards.");
        }
    }

    public void hide(PlayerSession session) {
        if (session == null) {
            return;
        }
        try {
            if (session.objective().getDisplaySlot() != null) {
                session.objective().setDisplaySlot(null);
            }
        } catch (IllegalStateException ignored) {
            // Objective already unregistered during shutdown.
        }
        session.sidebarVisible(false);
        Player player = session.player();
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (player != null && player.isOnline() && manager != null && player.getScoreboard() == session.scoreboard()) {
            player.setScoreboard(manager.getMainScoreboard());
        }
    }

    public void show(PlayerSession session) {
        if (session == null) {
            return;
        }
        if (session.objective().getDisplaySlot() != DisplaySlot.SIDEBAR) {
            session.objective().setDisplaySlot(DisplaySlot.SIDEBAR);
        }
        session.sidebarVisible(true);
    }

    public void render(PlayerSession session, ScoreboardDefinition definition, PluginSettings settings, boolean force) {
        if (session == null || definition == null || settings == null) {
            return;
        }
        Player player = session.player();
        if (player == null || !player.isOnline()) {
            return;
        }
        applyScoreboard(player, session, settings.reclaimStolenScoreboards());
        if (session.externalConflict()) {
            return;
        }

        String title = placeholders.resolve(player, definition.title());
        if (force || !Objects.equals(title, session.lastTitle())) {
            session.objective().displayName(ColorUtil.parse(title.isEmpty() ? " " : title));
            session.lastTitle(title);
        }

        List<RenderedLine> lines = resolveLines(player, definition, settings);
        int max = Math.min(settings.maxLines(), PlayerSession.MAX_LINES);
        int shown = 0;
        for (int i = 0; i < max; i++) {
            RenderedLine line = i < lines.size() ? lines.get(i) : RenderedLine.skipped();
            updateLine(session, i, line, settings, force);
            if (!line.hidden()) {
                shown++;
            }
        }
        for (int i = max; i < PlayerSession.MAX_LINES; i++) {
            updateLine(session, i, RenderedLine.skipped(), settings, force);
        }
        session.lastRenderedCount(shown);
        show(session);
    }

    private List<RenderedLine> resolveLines(Player player, ScoreboardDefinition definition, PluginSettings settings) {
        List<RenderedLine> resolved = new ArrayList<>(definition.lines().size());
        int fallbackScore = settings.maxLines();
        for (LineTemplate template : definition.lines()) {
            String left = placeholders.resolve(player, template.left());
            String right = placeholders.resolve(player, template.right());
            String scoreRaw = placeholders.resolve(player, template.score());
            if (template.hideWhenPlaceholderEmpty() && ColorUtil.isVisuallyEmpty(left) && ColorUtil.isVisuallyEmpty(right)) {
                continue;
            }
            int score = fallbackScore;
            if (!scoreRaw.isBlank()) {
                try {
                    score = Integer.parseInt(scoreRaw.trim());
                } catch (NumberFormatException ignored) {
                    score = fallbackScore;
                }
            }
            String displayLeft = template.configuredBlank() ? " " : TextUtil.emptyToSpace(left);
            resolved.add(new RenderedLine(displayLeft, right, score, false));
            fallbackScore--;
        }
        if (resolved.size() > settings.maxLines()) {
            return new ArrayList<>(resolved.subList(0, settings.maxLines()));
        }
        return resolved;
    }

    private void updateLine(PlayerSession session, int index, RenderedLine line, PluginSettings settings, boolean force) {
        String entry = session.entry(index);
        Scoreboard board = session.scoreboard();
        if (line.hidden()) {
            if (force || session.visible(index)) {
                board.resetScores(entry);
                session.visible(index, false);
                session.lastLeft(index, null);
                session.lastRight(index, null);
                session.lastScore(index, Integer.MIN_VALUE);
            }
            return;
        }

        if (force || !session.visible(index) || session.lastScore(index) != line.score()) {
            Score score = session.objective().getScore(entry);
            score.setScore(line.score());
            session.lastScore(index, line.score());
            session.visible(index, true);
        }

        if (force || !Objects.equals(line.left(), session.lastLeft(index))) {
            session.team(index).prefix(ColorUtil.parse(line.left()));
            session.lastLeft(index, line.left());
        }

        if (force || !Objects.equals(line.right(), session.lastRight(index))) {
            applyNumberFormat(session, index, line.right(), settings);
            session.lastRight(index, line.right());
        }
    }

    private void applyNumberFormat(PlayerSession session, int index, String right, PluginSettings settings) {
        try {
            Score score = session.objective().getScore(session.entry(index));
            if (right == null || right.isEmpty()) {
                if (settings.hideScoreNumbers()) {
                    score.numberFormat(NumberFormat.blank());
                    session.team(index).suffix(Component.empty());
                } else {
                    score.numberFormat(null);
                    session.team(index).suffix(Component.empty());
                }
                return;
            }
            Component component = ColorUtil.parse(right);
            try {
                score.numberFormat(NumberFormat.fixed(component));
                session.team(index).suffix(Component.empty());
            } catch (NoSuchMethodError | NoClassDefFoundError missingFixed) {
                session.team(index).suffix(component);
                if (settings.hideScoreNumbers()) {
                    score.numberFormat(NumberFormat.blank());
                }
            }
        } catch (Throwable ignored) {
            session.team(index).suffix(right == null || right.isEmpty() ? Component.empty() : ColorUtil.parse(right));
        }
    }

    public void destroy(PlayerSession session) {
        if (session == null) {
            return;
        }
        Player player = session.player();
        if (player != null && player.isOnline() && player.getScoreboard() == session.scoreboard()) {
            ScoreboardManager manager = Bukkit.getScoreboardManager();
            if (manager != null) {
                player.setScoreboard(manager.getMainScoreboard());
            }
        }
        try {
            session.objective().unregister();
        } catch (IllegalStateException ignored) {
            // Already unregistered.
        }
        for (int i = 0; i < PlayerSession.MAX_LINES; i++) {
            Team team = session.team(i);
            if (team != null) {
                try {
                    team.unregister();
                } catch (IllegalStateException ignored) {
                    // Already unregistered.
                }
            }
        }
    }

    private static String uniqueEntry(int index) {
        return "§" + Integer.toHexString(index) + "§r";
    }
}
