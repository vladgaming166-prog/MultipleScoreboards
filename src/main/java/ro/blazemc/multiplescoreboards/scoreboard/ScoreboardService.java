package ro.blazemc.multiplescoreboards.scoreboard;

import org.bukkit.entity.Player;
import ro.blazemc.multiplescoreboards.config.PluginConfiguration;
import ro.blazemc.multiplescoreboards.config.PluginSettings;
import ro.blazemc.multiplescoreboards.config.ScoreboardDefinition;
import ro.blazemc.multiplescoreboards.player.PlayerSession;
import ro.blazemc.multiplescoreboards.player.SessionRegistry;

import java.util.Locale;
import java.util.Set;
import java.util.function.Supplier;
import java.util.logging.Logger;

public final class ScoreboardService {

    private final Logger logger;
    private final SessionRegistry sessions;
    private final ScoreboardRenderer renderer;
    private final ConditionEvaluator conditions;
    private final Supplier<PluginConfiguration> configuration;

    public ScoreboardService(
            Logger logger,
            SessionRegistry sessions,
            ScoreboardRenderer renderer,
            ConditionEvaluator conditions,
            Supplier<PluginConfiguration> configuration
    ) {
        this.logger = logger;
        this.sessions = sessions;
        this.renderer = renderer;
        this.conditions = conditions;
        this.configuration = configuration;
    }

    public PlayerSession session(Player player) {
        PlayerSession existing = sessions.get(player);
        if (existing != null) {
            existing.player(player);
            return existing;
        }
        PlayerSession created = renderer.createSession(player);
        sessions.put(created);
        return created;
    }

    public void handleJoin(Player player) {
        PluginConfiguration config = configuration.get();
        if (config == null || !config.settings().enabled()) {
            return;
        }
        PlayerSession session = session(player);
        session.invalidateConditionCheck();
        assign(session, true);
    }

    public void handleWorldChange(Player player) {
        PlayerSession session = sessions.get(player);
        if (session == null) {
            handleJoin(player);
            return;
        }
        session.player(player);
        session.invalidateConditionCheck();
        assign(session, true);
    }

    public void handleQuit(Player player) {
        PlayerSession session = sessions.remove(player);
        if (session != null) {
            renderer.destroy(session);
        }
    }

    public void assign(PlayerSession session, boolean forceRender) {
        PluginConfiguration config = configuration.get();
        if (config == null || session == null) {
            return;
        }
        PluginSettings settings = config.settings();
        if (!settings.enabled()) {
            renderer.hide(session);
            session.definition(null);
            return;
        }
        ScoreboardDefinition next = select(session);
        ScoreboardDefinition previous = session.definition();
        boolean switched = previous == null ? next != null : next == null || !previous.key().equals(next.key());
        session.definition(next);
        if (next == null) {
            renderer.hide(session);
            return;
        }
        if (switched) {
            session.invalidateRenderCache();
        }
        if (forceRender || switched) {
            renderer.render(session, next, settings, true);
        }
    }

    public void refresh(PlayerSession session, Set<String> changedAnimations, boolean placeholderTick, boolean conditionTick) {
        PluginConfiguration config = configuration.get();
        if (config == null || session == null) {
            return;
        }
        PluginSettings settings = config.settings();
        if (!settings.enabled()) {
            return;
        }
        Player player = session.player();
        if (player == null || !player.isOnline()) {
            return;
        }
        if (conditionTick && !session.forced()) {
            assign(session, false);
        }
        ScoreboardDefinition definition = session.definition();
        if (definition == null) {
            return;
        }
        boolean animationHit = definition.usesAnimation(changedAnimations);
        boolean due = placeholderTick || animationHit;
        if (!due) {
            return;
        }
        renderer.render(session, definition, settings, false);
    }

    public boolean force(Player player, String scoreboardId) {
        PluginConfiguration config = configuration.get();
        if (config == null) {
            return false;
        }
        ScoreboardDefinition definition = config.scoreboard(scoreboardId);
        if (definition == null) {
            return false;
        }
        PlayerSession session = session(player);
        session.force(definition.id());
        assign(session, true);
        return true;
    }

    public void reset(Player player) {
        PlayerSession session = sessions.get(player);
        if (session == null) {
            handleJoin(player);
            return;
        }
        session.clearForce();
        session.invalidateConditionCheck();
        assign(session, true);
    }

    public void reapplyAll(boolean log) {
        PluginConfiguration config = configuration.get();
        int applied = 0;
        for (PlayerSession session : sessions.all()) {
            Player player = session.player();
            if (player == null || !player.isOnline()) {
                continue;
            }
            session.invalidateConditionCheck();
            session.invalidateRenderCache();
            assign(session, true);
            applied++;
        }
        if (log) {
            logger.info("Reapplied scoreboards to " + applied + " player(s). Configured boards: "
                    + (config == null ? 0 : config.scoreboards().size()));
        }
    }

    public void shutdown() {
        for (PlayerSession session : sessions.all()) {
            renderer.destroy(session);
        }
        sessions.clear();
    }

    public ScoreboardDefinition select(PlayerSession session) {
        PluginConfiguration config = configuration.get();
        if (config == null) {
            return null;
        }
        Player player = session.player();
        if (player == null) {
            return null;
        }
        if (session.forced()) {
            ScoreboardDefinition forced = config.scoreboard(session.forcedId());
            if (forced != null) {
                return forced;
            }
            session.clearForce();
        }
        for (ScoreboardDefinition definition : config.orderedScoreboards()) {
            if (conditions.matches(player, definition)) {
                return definition;
            }
        }
        String fallback = config.settings().fallbackScoreboard();
        if (fallback != null && !fallback.isBlank()) {
            ScoreboardDefinition defined = config.scoreboard(fallback.toLowerCase(Locale.ROOT));
            if (defined != null) {
                return defined;
            }
        }
        if ((config.settings().keepLastWhenNoMatch() || !config.settings().hideWhenNoMatch())
                && session.definition() != null) {
            return session.definition();
        }
        return null;
    }
}
