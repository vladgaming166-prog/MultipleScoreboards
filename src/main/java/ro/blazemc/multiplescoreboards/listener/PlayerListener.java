package ro.blazemc.multiplescoreboards.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import ro.blazemc.multiplescoreboards.MultipleScoreboards;
import ro.blazemc.multiplescoreboards.config.PluginConfiguration;
import ro.blazemc.multiplescoreboards.scoreboard.ScoreboardService;

public final class PlayerListener implements Listener {

    private final MultipleScoreboards plugin;
    private final ScoreboardService scoreboards;

    public PlayerListener(MultipleScoreboards plugin, ScoreboardService scoreboards) {
        this.plugin = plugin;
        this.scoreboards = scoreboards;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        int delay = 0;
        PluginConfiguration config = plugin.configuration();
        if (config != null) {
            delay = config.settings().delayOnJoinTicks();
        }
        if (delay <= 0) {
            scoreboards.handleJoin(player);
            return;
        }
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) {
                scoreboards.handleJoin(player);
            }
        }, delay);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        scoreboards.handleQuit(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onWorldChange(PlayerChangedWorldEvent event) {
        scoreboards.handleWorldChange(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                scoreboards.handleWorldChange(player);
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        if (event.getTo() == null || event.getFrom().getWorld() == null || event.getTo().getWorld() == null) {
            return;
        }
        if (event.getFrom().getWorld().equals(event.getTo().getWorld())) {
            return;
        }
        Player player = event.getPlayer();
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                scoreboards.handleWorldChange(player);
            }
        });
    }
}
