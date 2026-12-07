package ro.blazemc.multiplescoreboards.scheduler;

import org.bukkit.scheduler.BukkitRunnable;
import ro.blazemc.multiplescoreboards.animation.AnimationEngine;
import ro.blazemc.multiplescoreboards.config.PluginConfiguration;
import ro.blazemc.multiplescoreboards.player.PlayerSession;
import ro.blazemc.multiplescoreboards.player.SessionRegistry;
import ro.blazemc.multiplescoreboards.scoreboard.ScoreboardService;

import java.util.Set;
import java.util.function.Supplier;

/**
 * Single global task. Animations tick every 50ms; placeholder and condition
 * refreshes use the configured intervals. No per-player repeating tasks.
 */
public final class BoardUpdateTask extends BukkitRunnable {

    private final AnimationEngine animations;
    private final SessionRegistry sessions;
    private final ScoreboardService scoreboards;
    private final Supplier<PluginConfiguration> configuration;
    private long tick;

    public BoardUpdateTask(
            AnimationEngine animations,
            SessionRegistry sessions,
            ScoreboardService scoreboards,
            Supplier<PluginConfiguration> configuration
    ) {
        this.animations = animations;
        this.sessions = sessions;
        this.scoreboards = scoreboards;
        this.configuration = configuration;
    }

    @Override
    public void run() {
        tick++;
        PluginConfiguration config = configuration.get();
        if (config == null || !config.settings().enabled()) {
            animations.tick();
            return;
        }
        boolean animationChanged = animations.tick();
        Set<String> changed = animationChanged ? animations.changedThisTick() : Set.of();
        int conditionInterval = config.settings().conditionCheckIntervalTicks();
        for (PlayerSession session : sessions.all()) {
            if (session.player() == null || !session.player().isOnline()) {
                continue;
            }
            int placeholderInterval = session.definition() == null
                    ? config.settings().updateIntervalTicks()
                    : session.definition().updateIntervalTicks();
            boolean conditionTick = !session.forced() && session.shouldCheckConditions(tick, conditionInterval);
            boolean placeholderTick = session.shouldRefreshPlaceholders(tick, placeholderInterval);
            if (!conditionTick && !placeholderTick && !animationChanged) {
                continue;
            }
            if (animationChanged && session.definition() != null && !placeholderTick && !conditionTick
                    && !session.definition().usesAnimation(changed)) {
                continue;
            }
            scoreboards.refresh(session, changed, placeholderTick, conditionTick);
        }
    }
}
