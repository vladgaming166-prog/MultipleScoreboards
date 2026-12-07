package ro.blazemc.multiplescoreboards.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import ro.blazemc.multiplescoreboards.MultipleScoreboards;
import ro.blazemc.multiplescoreboards.animation.AnimationDefinition;
import ro.blazemc.multiplescoreboards.scoreboard.LineTemplate;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

public final class ConfigManager {

    private final MultipleScoreboards plugin;
    private final File animationsFile;
    private final File dataFile;
    private volatile PluginConfiguration current = PluginConfiguration.empty();
    private volatile boolean dimensionSync;

    public ConfigManager(MultipleScoreboards plugin) {
        this.plugin = plugin;
        this.animationsFile = new File(plugin.getDataFolder(), "animations.yml");
        this.dataFile = new File(plugin.getDataFolder(), "data.yml");
    }

    public PluginConfiguration current() {
        return current;
    }

    public void createDefaults() {
        plugin.saveDefaultConfig();
        if (!animationsFile.exists()) {
            plugin.saveResource("animations.yml", false);
        }
    }

    public boolean load() {
        try {
            plugin.reloadConfig();
            FileConfiguration yaml = plugin.getConfig();
            YamlConfiguration animationsYaml = loadAnimations();
            current = parse(yaml, animationsYaml);
            dimensionSync = loadDimensionSync(current.settings().dimensionSync());
            return true;
        } catch (Exception exception) {
            plugin.getLogger().log(Level.SEVERE, "Failed to load configuration. Keeping the previous snapshot.", exception);
            return false;
        }
    }

    private YamlConfiguration loadAnimations() throws IOException, InvalidConfigurationException {
        if (!animationsFile.exists()) {
            plugin.saveResource("animations.yml", false);
        }
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.load(animationsFile);
        return yaml;
    }

    private PluginConfiguration parse(FileConfiguration yaml, YamlConfiguration animationsYaml) {
        PluginSettings settings = parseSettings(yaml);
        Messages messages = parseMessages(yaml);
        Map<String, NamedCondition> conditions = parseConditions(yaml.getConfigurationSection("conditions"));
        Map<String, ScoreboardDefinition> scoreboards = parseScoreboards(yaml.getConfigurationSection("scoreboards"), settings);
        Map<String, AnimationDefinition> animations = parseAnimations(animationsYaml);
        return new PluginConfiguration(settings, messages, scoreboards, conditions, animations);
    }

    private PluginSettings parseSettings(FileConfiguration yaml) {
        ConfigurationSection section = yaml.getConfigurationSection("settings");
        if (section == null) {
            section = yaml.createSection("settings");
        }
        boolean warnTab = section.getBoolean("warn-if-tab-present", yaml.getBoolean("compatibility.tab-conflict-warning", true));
        return new PluginSettings(
                section.getBoolean("enabled", true),
                section.getString("server-name", "BlazeMC"),
                section.getInt("update-interval-ticks", 20),
                section.getInt("condition-check-interval-ticks", 20),
                section.getInt("max-lines", 15),
                section.getString("fallback-scoreboard", ""),
                section.getBoolean("hide-when-no-match", true),
                section.getBoolean("keep-last-when-no-match", false),
                section.getInt("delay-on-join-milliseconds", 0),
                section.getBoolean("hide-score-numbers", true),
                section.getBoolean("reclaim-stolen-scoreboards", false),
                warnTab,
                section.getBoolean("dimension-sync", false)
        );
    }

    private Messages parseMessages(FileConfiguration yaml) {
        ConfigurationSection section = yaml.getConfigurationSection("messages");
        Map<String, String> values = new LinkedHashMap<>();
        if (section != null) {
            for (String key : section.getKeys(false)) {
                if ("prefix".equals(key)) {
                    continue;
                }
                values.put(key, section.getString(key, ""));
            }
        }
        String prefix = section == null ? "&8[&aMSB&8]&r " : section.getString("prefix", "&8[&aMSB&8]&r ");
        Messages defaults = Messages.defaults();
        Map<String, String> merged = new LinkedHashMap<>(defaults.values());
        merged.putAll(values);
        return new Messages(prefix, merged);
    }

    private Map<String, NamedCondition> parseConditions(ConfigurationSection section) {
        Map<String, NamedCondition> conditions = new LinkedHashMap<>();
        if (section == null) {
            return conditions;
        }
        for (String id : section.getKeys(false)) {
            ConfigurationSection node = section.getConfigurationSection(id);
            if (node == null) {
                continue;
            }
            List<String> expressions = node.getStringList("conditions");
            if (expressions.isEmpty() && node.isString("conditions")) {
                expressions = List.of(node.getString("conditions", ""));
            }
            NamedCondition condition = new NamedCondition(
                    id,
                    expressions,
                    node.getString("type", "AND"),
                    node.getString("true", "true"),
                    node.getString("false", "false")
            );
            conditions.put(condition.key(), condition);
        }
        return conditions;
    }

    private Map<String, ScoreboardDefinition> parseScoreboards(ConfigurationSection section, PluginSettings settings) {
        Map<String, ScoreboardDefinition> scoreboards = new LinkedHashMap<>();
        if (section == null) {
            return scoreboards;
        }
        int order = 0;
        int implicitPriority = section.getKeys(false).size() * 10;
        for (String id : section.getKeys(false)) {
            ConfigurationSection node = section.getConfigurationSection(id);
            if (node == null) {
                continue;
            }
            List<String> conditions = readConditions(node);
            List<LineTemplate> lines = new ArrayList<>();
            for (String line : node.getStringList("lines")) {
                lines.add(LineTemplate.parse(line));
            }
            int priority = node.getInt("priority", implicitPriority);
            ScoreboardDefinition definition = new ScoreboardDefinition(
                    id,
                    priority,
                    order,
                    conditions,
                    node.getString("permission", ""),
                    node.getString("title", ""),
                    lines,
                    node.getInt("update-interval-ticks", settings.updateIntervalTicks())
            );
            scoreboards.put(definition.key(), definition);
            order++;
            implicitPriority -= 10;
        }
        return scoreboards;
    }

    private List<String> readConditions(ConfigurationSection node) {
        List<String> conditions = new ArrayList<>();
        if (node.isList("display-condition")) {
            conditions.addAll(node.getStringList("display-condition"));
            return conditions;
        }
        if (node.isString("display-condition")) {
            String value = node.getString("display-condition", "");
            if (value != null && !value.isBlank()) {
                conditions.add(value);
            }
            return conditions;
        }
        ConfigurationSection nested = node.getConfigurationSection("display-condition");
        if (nested != null) {
            conditions.addAll(nested.getStringList("conditions"));
            String type = nested.getString("type", "AND");
            if ("OR".equalsIgnoreCase(type) && conditions.size() > 1) {
                return List.of(String.join("|", conditions));
            }
        }
        return conditions;
    }

    private Map<String, AnimationDefinition> parseAnimations(YamlConfiguration yaml) {
        Map<String, AnimationDefinition> animations = new LinkedHashMap<>();
        ConfigurationSection root = yaml.getConfigurationSection("animations");
        if (root == null) {
            root = yaml;
        }
        for (String id : root.getKeys(false)) {
            ConfigurationSection node = root.getConfigurationSection(id);
            if (node == null) {
                continue;
            }
            List<String> texts = node.getStringList("texts");
            if (texts.isEmpty() && node.isString("texts")) {
                texts = List.of(node.getString("texts", ""));
            }
            AnimationDefinition definition = new AnimationDefinition(
                    id,
                    node.getInt("change-interval", 1000),
                    texts
            );
            animations.put(definition.key(), definition);
        }
        return animations;
    }

    public boolean dimensionSync() {
        return dimensionSync;
    }

    public boolean setDimensionSync(boolean enabled) {
        this.dimensionSync = enabled;
        YamlConfiguration yaml = new YamlConfiguration();
        if (dataFile.exists()) {
            try {
                yaml.load(dataFile);
            } catch (Exception exception) {
                plugin.getLogger().log(Level.WARNING, "Could not read data.yml before saving dimension-sync.", exception);
            }
        }
        yaml.set("dimension-sync", enabled);
        try {
            yaml.save(dataFile);
            return true;
        } catch (IOException exception) {
            plugin.getLogger().log(Level.SEVERE, "Could not save dimension-sync to data.yml.", exception);
            return false;
        }
    }

    private boolean loadDimensionSync(boolean configDefault) {
        if (!dataFile.exists()) {
            return configDefault;
        }
        try {
            YamlConfiguration yaml = new YamlConfiguration();
            yaml.load(dataFile);
            if (!yaml.contains("dimension-sync")) {
                return configDefault;
            }
            return yaml.getBoolean("dimension-sync");
        } catch (Exception exception) {
            plugin.getLogger().log(Level.WARNING, "Could not read data.yml. Using config.yml dimension-sync.", exception);
            return configDefault;
        }
    }
}
