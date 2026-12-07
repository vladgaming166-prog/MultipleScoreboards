package ro.blazemc.multiplescoreboards;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import ro.blazemc.multiplescoreboards.animation.AnimationEngine;
import ro.blazemc.multiplescoreboards.command.MsbCommand;
import ro.blazemc.multiplescoreboards.compatibility.CompatibilityMonitor;
import ro.blazemc.multiplescoreboards.config.ConfigManager;
import ro.blazemc.multiplescoreboards.config.PluginConfiguration;
import ro.blazemc.multiplescoreboards.listener.CompatibilityListener;
import ro.blazemc.multiplescoreboards.listener.PlayerListener;
import ro.blazemc.multiplescoreboards.placeholder.PlaceholderService;
import ro.blazemc.multiplescoreboards.player.SessionRegistry;
import ro.blazemc.multiplescoreboards.scheduler.BoardUpdateTask;
import ro.blazemc.multiplescoreboards.scoreboard.ConditionEvaluator;
import ro.blazemc.multiplescoreboards.scoreboard.ScoreboardRenderer;
import ro.blazemc.multiplescoreboards.scoreboard.ScoreboardService;

public final class MultipleScoreboards extends JavaPlugin {

    private ConfigManager configManager;
    private AnimationEngine animationEngine;
    private PlaceholderService placeholders;
    private ConditionEvaluator conditions;
    private SessionRegistry sessions;
    private ScoreboardRenderer renderer;
    private ScoreboardService scoreboards;
    private CompatibilityMonitor compatibility;
    private BukkitTask updateTask;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.configManager.createDefaults();
        if (!this.configManager.load()) {
            getLogger().severe("Could not load configuration. Disabling MultipleScoreboards.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        this.animationEngine = new AnimationEngine();
        this.animationEngine.reload(configuration().animations());

        this.placeholders = new PlaceholderService(getLogger(), animationEngine, this::configuration);
        this.conditions = new ConditionEvaluator(placeholders, this::configuration, this::dimensionSync);
        this.placeholders.setConditionEvaluator(conditions);

        this.sessions = new SessionRegistry();
        this.renderer = new ScoreboardRenderer(getLogger(), placeholders);
        this.scoreboards = new ScoreboardService(getLogger(), sessions, renderer, conditions, this::configuration);
        this.compatibility = new CompatibilityMonitor(this);
        this.compatibility.logStartupWarnings(configuration().settings().warnIfTabPresent());

        Bukkit.getPluginManager().registerEvents(new PlayerListener(this, scoreboards), this);
        Bukkit.getPluginManager().registerEvents(new CompatibilityListener(this), this);

        MsbCommand command = new MsbCommand(this);
        PluginCommand msb = getCommand("msb");
        if (msb != null) {
            msb.setExecutor(command);
            msb.setTabCompleter(command);
        } else {
            getLogger().severe("Command /msb is missing from plugin.yml");
        }

        this.updateTask = new BoardUpdateTask(animationEngine, sessions, scoreboards, this::configuration)
                .runTaskTimer(this, 1L, 1L);

        for (Player player : Bukkit.getOnlinePlayers()) {
            scoreboards.handleJoin(player);
        }

        getLogger().info("MultipleScoreboards enabled with " + configuration().scoreboards().size()
                + " scoreboard(s) and " + configuration().animations().size() + " animation(s).");
    }

    @Override
    public void onDisable() {
        if (updateTask != null) {
            updateTask.cancel();
            updateTask = null;
        }
        if (scoreboards != null) {
            scoreboards.shutdown();
        }
        if (animationEngine != null) {
            animationEngine.clear();
        }
        if (sessions != null) {
            sessions.clear();
        }
    }

    public boolean reloadPlugin() {
        boolean loaded = configManager.load();
        if (!loaded) {
            return false;
        }
        animationEngine.reload(configuration().animations());
        placeholders.refreshHook();
        compatibility.refresh();
        compatibility.logStartupWarnings(configuration().settings().warnIfTabPresent());
        scoreboards.reapplyAll(true);
        return true;
    }

    public void refreshCompatibility() {
        if (placeholders != null) {
            placeholders.refreshHook();
        }
        if (compatibility != null) {
            compatibility.refresh();
        }
    }

    public PluginConfiguration configuration() {
        return configManager == null ? null : configManager.current();
    }

    public SessionRegistry sessions() {
        return sessions;
    }

    public ScoreboardService scoreboards() {
        return scoreboards;
    }

    public CompatibilityMonitor compatibility() {
        return compatibility;
    }

    public PlaceholderService placeholders() {
        return placeholders;
    }

    public AnimationEngine animations() {
        return animationEngine;
    }

    public boolean dimensionSync() {
        return configManager != null && configManager.dimensionSync();
    }

    public boolean setDimensionSync(boolean enabled) {
        if (configManager == null) {
            return false;
        }
        boolean saved = configManager.setDimensionSync(enabled);
        if (scoreboards != null) {
            scoreboards.reapplyAll(true);
        }
        return saved;
    }
}
