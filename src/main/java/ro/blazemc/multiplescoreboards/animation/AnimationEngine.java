package ro.blazemc.multiplescoreboards.animation;

import ro.blazemc.multiplescoreboards.util.TextUtil;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;

/**
 * One server-wide animation clock. Frames advance independently of players.
 */
public final class AnimationEngine {

    private final Map<String, AnimationState> states = new HashMap<>();
    private final Set<String> changedThisTick = new HashSet<>();

    public void reload(Map<String, AnimationDefinition> definitions) {
        Map<String, AnimationState> next = new HashMap<>();
        if (definitions != null) {
            for (AnimationDefinition definition : definitions.values()) {
                AnimationState previous = states.get(definition.key());
                AnimationState state = previous == null ? new AnimationState(definition) : previous.withDefinition(definition);
                next.put(definition.key(), state);
            }
        }
        states.clear();
        states.putAll(next);
        changedThisTick.clear();
    }

    /**
     * Advances animations by one server tick (50ms). Returns true if any frame changed.
     */
    public boolean tick() {
        changedThisTick.clear();
        for (AnimationState state : states.values()) {
            if (state.advance(50)) {
                changedThisTick.add(state.definition().key());
            }
        }
        return !changedThisTick.isEmpty();
    }

    public Set<String> changedThisTick() {
        return Collections.unmodifiableSet(changedThisTick);
    }

    public String currentText(String name) {
        if (name == null) {
            return "";
        }
        AnimationState state = states.get(name.toLowerCase(Locale.ROOT));
        return state == null ? null : state.current();
    }

    public String replace(String input) {
        if (input == null || input.isEmpty() || input.indexOf('%') < 0) {
            return input == null ? "" : input;
        }
        Matcher matcher = TextUtil.ANIMATION.matcher(input);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            String replacement = currentText(matcher.group(1));
            if (replacement == null) {
                matcher.appendReplacement(out, Matcher.quoteReplacement(matcher.group(0)));
            } else {
                matcher.appendReplacement(out, Matcher.quoteReplacement(replacement));
            }
        }
        matcher.appendTail(out);
        return out.toString();
    }

    public int size() {
        return states.size();
    }

    public void clear() {
        states.clear();
        changedThisTick.clear();
    }

    private static final class AnimationState {
        private AnimationDefinition definition;
        private int frame;
        private int elapsedMs;

        private AnimationState(AnimationDefinition definition) {
            this.definition = definition;
            this.frame = 0;
            this.elapsedMs = 0;
        }

        private AnimationState withDefinition(AnimationDefinition next) {
            this.definition = next;
            if (next.texts().isEmpty()) {
                frame = 0;
            } else {
                frame = Math.floorMod(frame, next.texts().size());
            }
            return this;
        }

        private boolean advance(int millis) {
            ListHolder texts = new ListHolder(definition.texts().size());
            if (texts.size <= 1) {
                return false;
            }
            elapsedMs += millis;
            boolean changed = false;
            int interval = definition.changeIntervalMs();
            while (elapsedMs >= interval) {
                elapsedMs -= interval;
                frame = (frame + 1) % texts.size;
                changed = true;
            }
            return changed;
        }

        private String current() {
            java.util.List<String> texts = definition.texts();
            if (texts.isEmpty()) {
                return "";
            }
            return texts.get(Math.floorMod(frame, texts.size()));
        }

        private AnimationDefinition definition() {
            return definition;
        }
    }

    private record ListHolder(int size) {
    }
}
