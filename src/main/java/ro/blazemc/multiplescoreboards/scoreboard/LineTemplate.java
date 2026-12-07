package ro.blazemc.multiplescoreboards.scoreboard;

import ro.blazemc.multiplescoreboards.util.TextUtil;

import java.util.List;
import java.util.Set;

/**
 * TAB line syntax: {@code left}, {@code left||right} or {@code left||right||score}.
 */
public final class LineTemplate {

    private final String raw;
    private final String left;
    private final String right;
    private final String score;
    private final boolean configuredBlank;
    private final boolean hideWhenPlaceholderEmpty;
    private final Set<String> animationNames;

    private LineTemplate(String raw, String left, String right, String score, boolean configuredBlank, boolean hideWhenPlaceholderEmpty) {
        this.raw = raw;
        this.left = left;
        this.right = right;
        this.score = score;
        this.configuredBlank = configuredBlank;
        this.hideWhenPlaceholderEmpty = hideWhenPlaceholderEmpty;
        this.animationNames = Set.copyOf(TextUtil.animationNames(left, right, score));
    }

    public static LineTemplate parse(String raw) {
        if (raw == null) {
            return new LineTemplate("", "", "", "", true, false);
        }
        List<String> parts = TextUtil.splitKeepEmpty(raw, "||");
        String left = parts.isEmpty() ? "" : parts.get(0);
        String right = parts.size() > 1 ? parts.get(1) : "";
        String score = parts.size() > 2 ? parts.get(2) : "";
        boolean blank = raw.isEmpty();
        boolean hide = !blank && TextUtil.isPlaceholderOnly(raw.trim());
        return new LineTemplate(raw, left, right, score, blank, hide);
    }

    public String raw() {
        return raw;
    }

    public String left() {
        return left;
    }

    public String right() {
        return right;
    }

    public String score() {
        return score;
    }

    public boolean configuredBlank() {
        return configuredBlank;
    }

    public boolean hideWhenPlaceholderEmpty() {
        return hideWhenPlaceholderEmpty;
    }

    public Set<String> animationNames() {
        return animationNames;
    }
}
