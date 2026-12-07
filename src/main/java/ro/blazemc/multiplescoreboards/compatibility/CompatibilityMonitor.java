package ro.blazemc.multiplescoreboards.compatibility;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import ro.blazemc.multiplescoreboards.MultipleScoreboards;

import java.util.ArrayList;
import java.util.List;

public final class CompatibilityMonitor {

    private final MultipleScoreboards plugin;
    private volatile boolean tabPresent;
    private volatile boolean placeholderApiPresent;
    private volatile boolean luckPermsPresent;
    private volatile boolean vaultPresent;

    public CompatibilityMonitor(MultipleScoreboards plugin) {
        this.plugin = plugin;
        refresh();
    }

    public void refresh() {
        tabPresent = enabled("TAB");
        placeholderApiPresent = enabled("PlaceholderAPI");
        luckPermsPresent = enabled("LuckPerms");
        vaultPresent = enabled("Vault");
    }

    public void logStartupWarnings(boolean warnIfTabPresent) {
        if (tabPresent && warnIfTabPresent) {
            plugin.getLogger().warning("TAB is installed. TAB and MultipleScoreboards both provide a sidebar scoreboard.");
            plugin.getLogger().warning("They will compete if TAB's scoreboard feature is enabled. Disable one of them:");
            plugin.getLogger().warning("  - TAB: set scoreboard.enabled to false in TAB's config.yml");
            plugin.getLogger().warning("  - MultipleScoreboards: set settings.enabled to false, or restrict display-conditions.");
            plugin.getLogger().warning("LuckPerms/Vault prefixes and balances are resolved through PlaceholderAPI expansions, not through TAB.");
        }
        if (placeholderApiPresent) {
            plugin.getLogger().info("PlaceholderAPI detected. All installed expansions are available in titles, lines, animations and conditions.");
        } else {
            plugin.getLogger().info("PlaceholderAPI not installed. Built-in placeholders (%player%, %world%, %online%, %max_players%, %ping%, %server%) still work.");
        }
        if (luckPermsPresent && !placeholderApiPresent) {
            plugin.getLogger().warning("LuckPerms is installed but PlaceholderAPI is not. %luckperms_*% placeholders will not resolve until PlaceholderAPI and the LuckPerms expansion are installed.");
        }
        if (vaultPresent && !placeholderApiPresent) {
            plugin.getLogger().warning("Vault is installed but PlaceholderAPI is not. %vault_*% placeholders will not resolve until PlaceholderAPI and the Vault expansion are installed.");
        }
    }

    public boolean tabPresent() {
        return tabPresent;
    }

    public boolean placeholderApiPresent() {
        return placeholderApiPresent;
    }

    public boolean luckPermsPresent() {
        return luckPermsPresent;
    }

    public boolean vaultPresent() {
        return vaultPresent;
    }

    public List<String> debugLines() {
        List<String> lines = new ArrayList<>();
        lines.add("PlaceholderAPI: " + (placeholderApiPresent ? "hooked" : "absent"));
        lines.add("LuckPerms: " + (luckPermsPresent ? "present" : "absent"));
        lines.add("Vault: " + (vaultPresent ? "present" : "absent"));
        lines.add("TAB: " + (tabPresent ? "PRESENT - sidebar conflict risk" : "absent"));
        return lines;
    }

    private static boolean enabled(String name) {
        Plugin plugin = Bukkit.getPluginManager().getPlugin(name);
        return plugin != null && plugin.isEnabled();
    }
}
