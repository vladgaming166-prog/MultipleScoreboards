package ro.blazemc.multiplescoreboards.animation;

import java.util.List;
import java.util.Locale;

public final class AnimationDefinition {

    private final String name;
    private final int changeIntervalMs;
    private final List<String> texts;

    public AnimationDefinition(String name, int changeIntervalMs, List<String> texts) {
        this.name = name;
        this.changeIntervalMs = Math.max(50, changeIntervalMs);
        this.texts = texts == null || texts.isEmpty() ? List.of("") : List.copyOf(texts);
    }

    public String name() {
        return name;
    }

    public String key() {
        return name.toLowerCase(Locale.ROOT);
    }

    public int changeIntervalMs() {
        return changeIntervalMs;
    }

    public List<String> texts() {
        return texts;
    }
}
