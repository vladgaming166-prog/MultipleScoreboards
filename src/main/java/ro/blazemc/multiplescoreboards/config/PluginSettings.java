package ro.blazemc.multiplescoreboards.config;

public final class PluginSettings {

    private final boolean enabled;
    private final String serverName;
    private final int updateIntervalTicks;
    private final int conditionCheckIntervalTicks;
    private final int maxLines;
    private final String fallbackScoreboard;
    private final boolean hideWhenNoMatch;
    private final boolean keepLastWhenNoMatch;
    private final int delayOnJoinMilliseconds;
    private final boolean hideScoreNumbers;
    private final boolean reclaimStolenScoreboards;
    private final boolean warnIfTabPresent;
    private final boolean dimensionSync;

    public PluginSettings(
            boolean enabled,
            String serverName,
            int updateIntervalTicks,
            int conditionCheckIntervalTicks,
            int maxLines,
            String fallbackScoreboard,
            boolean hideWhenNoMatch,
            boolean keepLastWhenNoMatch,
            int delayOnJoinMilliseconds,
            boolean hideScoreNumbers,
            boolean reclaimStolenScoreboards,
            boolean warnIfTabPresent,
            boolean dimensionSync
    ) {
        this.enabled = enabled;
        this.serverName = serverName;
        this.updateIntervalTicks = Math.max(1, updateIntervalTicks);
        this.conditionCheckIntervalTicks = Math.max(1, conditionCheckIntervalTicks);
        this.maxLines = Math.min(15, Math.max(1, maxLines));
        this.fallbackScoreboard = fallbackScoreboard == null ? "" : fallbackScoreboard;
        this.hideWhenNoMatch = hideWhenNoMatch;
        this.keepLastWhenNoMatch = keepLastWhenNoMatch;
        this.delayOnJoinMilliseconds = Math.max(0, delayOnJoinMilliseconds);
        this.hideScoreNumbers = hideScoreNumbers;
        this.reclaimStolenScoreboards = reclaimStolenScoreboards;
        this.warnIfTabPresent = warnIfTabPresent;
        this.dimensionSync = dimensionSync;
    }

    public boolean enabled() {
        return enabled;
    }

    public String serverName() {
        return serverName;
    }

    public int updateIntervalTicks() {
        return updateIntervalTicks;
    }

    public int conditionCheckIntervalTicks() {
        return conditionCheckIntervalTicks;
    }

    public int maxLines() {
        return maxLines;
    }

    public String fallbackScoreboard() {
        return fallbackScoreboard;
    }

    public boolean hideWhenNoMatch() {
        return hideWhenNoMatch;
    }

    public boolean keepLastWhenNoMatch() {
        return keepLastWhenNoMatch;
    }

    public int delayOnJoinMilliseconds() {
        return delayOnJoinMilliseconds;
    }

    public int delayOnJoinTicks() {
        return (int) Math.ceil(delayOnJoinMilliseconds / 50.0d);
    }

    public boolean hideScoreNumbers() {
        return hideScoreNumbers;
    }

    public boolean reclaimStolenScoreboards() {
        return reclaimStolenScoreboards;
    }

    public boolean warnIfTabPresent() {
        return warnIfTabPresent;
    }

    public boolean dimensionSync() {
        return dimensionSync;
    }
}
