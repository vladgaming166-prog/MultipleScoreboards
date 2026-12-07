package ro.blazemc.multiplescoreboards.scoreboard;

public final class RenderedLine {

    private final String left;
    private final String right;
    private final int score;
    private final boolean hidden;

    public RenderedLine(String left, String right, int score, boolean hidden) {
        this.left = left == null ? "" : left;
        this.right = right == null ? "" : right;
        this.score = score;
        this.hidden = hidden;
    }

    public static RenderedLine skipped() {
        return new RenderedLine("", "", 0, true);
    }

    public String left() {
        return left;
    }

    public String right() {
        return right;
    }

    public int score() {
        return score;
    }

    public boolean hidden() {
        return hidden;
    }
}
