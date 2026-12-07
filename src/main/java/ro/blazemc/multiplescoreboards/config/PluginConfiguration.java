package ro.blazemc.multiplescoreboards.config;

import ro.blazemc.multiplescoreboards.animation.AnimationDefinition;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class PluginConfiguration {

    private final PluginSettings settings;
    private final Messages messages;
    private final Map<String, ScoreboardDefinition> scoreboards;
    private final List<ScoreboardDefinition> ordered;
    private final Map<String, NamedCondition> conditions;
    private final Map<String, AnimationDefinition> animations;

    public PluginConfiguration(
            PluginSettings settings,
            Messages messages,
            Map<String, ScoreboardDefinition> scoreboards,
            Map<String, NamedCondition> conditions,
            Map<String, AnimationDefinition> animations
    ) {
        this.settings = settings;
        this.messages = messages;
        this.scoreboards = Map.copyOf(scoreboards);
        this.conditions = Map.copyOf(conditions);
        this.animations = Map.copyOf(animations);
        List<ScoreboardDefinition> sorted = new ArrayList<>(scoreboards.values());
        sorted.sort(Comparator
                .comparingInt(ScoreboardDefinition::priority).reversed()
                .thenComparingInt(ScoreboardDefinition::order));
        this.ordered = List.copyOf(sorted);
    }

    public PluginSettings settings() {
        return settings;
    }

    public Messages messages() {
        return messages;
    }

    public Map<String, ScoreboardDefinition> scoreboards() {
        return scoreboards;
    }

    public List<ScoreboardDefinition> orderedScoreboards() {
        return ordered;
    }

    public ScoreboardDefinition scoreboard(String id) {
        if (id == null) {
            return null;
        }
        return scoreboards.get(id.toLowerCase(Locale.ROOT));
    }

    public NamedCondition condition(String name) {
        if (name == null) {
            return null;
        }
        return conditions.get(name.toLowerCase(Locale.ROOT));
    }

    public Map<String, NamedCondition> conditions() {
        return conditions;
    }

    public Map<String, AnimationDefinition> animations() {
        return animations;
    }

    public Collection<String> scoreboardNames() {
        List<String> names = new ArrayList<>();
        for (ScoreboardDefinition definition : ordered) {
            names.add(definition.id());
        }
        return names;
    }

    public static PluginConfiguration empty() {
        return new PluginConfiguration(
                new PluginSettings(true, "Server", 20, 20, 15, "", true, false, 0, true, false, true, false),
                Messages.defaults(),
                new LinkedHashMap<>(),
                new LinkedHashMap<>(),
                new LinkedHashMap<>()
        );
    }
}
