package ro.blazemc.multiplescoreboards.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.event.server.PluginEnableEvent;
import ro.blazemc.multiplescoreboards.MultipleScoreboards;

public final class CompatibilityListener implements Listener {

    private final MultipleScoreboards plugin;

    public CompatibilityListener(MultipleScoreboards plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPluginEnable(PluginEnableEvent event) {
        String name = event.getPlugin().getName();
        if (isTracked(name)) {
            plugin.refreshCompatibility();
        }
    }

    @EventHandler
    public void onPluginDisable(PluginDisableEvent event) {
        String name = event.getPlugin().getName();
        if (isTracked(name)) {
            plugin.refreshCompatibility();
        }
    }

    private static boolean isTracked(String name) {
        return "PlaceholderAPI".equals(name) || "TAB".equals(name) || "LuckPerms".equals(name) || "Vault".equals(name);
    }
}
