package ro.blazemc.multiplescoreboards.config;

import ro.blazemc.multiplescoreboards.scoreboard.LineTemplate;
import ro.blazemc.multiplescoreboards.util.TextUtil;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class ScoreboardDefinition {

    private final String id;
    private final int priority;
    private final int order;
    private final List<String> displayConditions;
    private final String permission;
    private final String title;
    private final List<LineTemplate> lines;
    private final int updateIntervalTicks;
    private final Set<String> animationNames;

    public ScoreboardDefinition(
            String id,
            int priority,
            int order,
            List<String> displayConditions,
            String permission,
            String title,
            List<LineTemplate> lines,
            int updateIntervalTicks
    ) {
        this.id = id;
        this.priority = priority;
        this.order = order;
        this.displayConditions = displayConditions == null ? List.of() : List.copyOf(displayConditions);
        this.permission = permission == null ? "" : permission;
        this.title = title == null ? "" : title;
        this.lines = lines == null ? List.of() : List.copyOf(lines);
        this.updateIntervalTicks = Math.max(1, updateIntervalTicks);
        Set<String> animations = new LinkedHashSet<>(TextUtil.animationNames(this.title));
        for (LineTemplate line : this.lines) {
            animations.addAll(line.animationNames());
        }
        this.animationNames = Set.copyOf(animations);
    }

    public String id() {
        return id;
    }

    public String key() {
        return id.toLowerCase(Locale.ROOT);
    }

    public int priority() {
        return priority;
    }

    public int order() {
        return order;
    }

    public List<String> displayConditions() {
        return displayConditions;
    }

    public boolean hasConditions() {
        return !displayConditions.isEmpty();
    }

    public String permission() {
        return permission;
    }

    public String title() {
        return title;
    }

    public List<LineTemplate> lines() {
        return lines;
    }

    public int updateIntervalTicks() {
        return updateIntervalTicks;
    }

    public Set<String> animationNames() {
        return animationNames;
    }

    public boolean usesAnimation(Set<String> changed) {
        if (changed == null || changed.isEmpty() || animationNames.isEmpty()) {
            return false;
        }
        for (String name : animationNames) {
            if (changed.contains(name)) {
                return true;
            }
        }
        return false;
    }

    public String conditionSummary() {
        if (displayConditions.isEmpty()) {
            return permission.isEmpty() ? "always" : "permission:" + permission;
        }
        List<String> parts = new ArrayList<>(displayConditions);
        if (!permission.isEmpty()) {
            parts.add("permission:" + permission);
        }
        return String.join("; ", parts);
    }
}
