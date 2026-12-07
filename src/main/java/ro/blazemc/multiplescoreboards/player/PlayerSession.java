package ro.blazemc.multiplescoreboards.player;

import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import ro.blazemc.multiplescoreboards.config.ScoreboardDefinition;

import java.util.UUID;

public final class PlayerSession {

    public static final int MAX_LINES = 15;

    private final UUID playerId;
    private final Scoreboard scoreboard;
    private final Objective objective;
    private final Team[] teams;
    private final String[] entries;
    private final String[] lastLeft = new String[MAX_LINES];
    private final String[] lastRight = new String[MAX_LINES];
    private final int[] lastScores = new int[MAX_LINES];
    private final boolean[] visible = new boolean[MAX_LINES];

    private Player player;
    private ScoreboardDefinition definition;
    private String forcedId;
    private String lastTitle = "\0";
    private boolean sidebarVisible;
    private boolean externalConflict;
    private boolean conflictLogged;
    private int lastRenderedCount = -1;
    private long lastConditionCheckTick = -1L;
    private long lastPlaceholderTick = -1L;

    public PlayerSession(Player player, Scoreboard scoreboard, Objective objective, Team[] teams, String[] entries) {
        this.playerId = player.getUniqueId();
        this.player = player;
        this.scoreboard = scoreboard;
        this.objective = objective;
        this.teams = teams;
        this.entries = entries;
        for (int i = 0; i < MAX_LINES; i++) {
            lastScores[i] = Integer.MIN_VALUE;
        }
    }

    public UUID playerId() {
        return playerId;
    }

    public Player player() {
        return player;
    }

    public void player(Player player) {
        this.player = player;
    }

    public Scoreboard scoreboard() {
        return scoreboard;
    }

    public Objective objective() {
        return objective;
    }

    public Team team(int index) {
        return teams[index];
    }

    public String entry(int index) {
        return entries[index];
    }

    public ScoreboardDefinition definition() {
        return definition;
    }

    public void definition(ScoreboardDefinition definition) {
        this.definition = definition;
    }

    public String assignedId() {
        return definition == null ? "" : definition.id();
    }

    public String forcedId() {
        return forcedId;
    }

    public boolean forced() {
        return forcedId != null;
    }

    public void force(String scoreboardId) {
        this.forcedId = scoreboardId;
    }

    public void clearForce() {
        this.forcedId = null;
    }

    public String lastTitle() {
        return lastTitle;
    }

    public void lastTitle(String lastTitle) {
        this.lastTitle = lastTitle;
    }

    public String lastLeft(int index) {
        return lastLeft[index];
    }

    public void lastLeft(int index, String value) {
        lastLeft[index] = value;
    }

    public String lastRight(int index) {
        return lastRight[index];
    }

    public void lastRight(int index, String value) {
        lastRight[index] = value;
    }

    public int lastScore(int index) {
        return lastScores[index];
    }

    public void lastScore(int index, int value) {
        lastScores[index] = value;
    }

    public boolean visible(int index) {
        return visible[index];
    }

    public void visible(int index, boolean value) {
        visible[index] = value;
    }

    public boolean sidebarVisible() {
        return sidebarVisible;
    }

    public void sidebarVisible(boolean sidebarVisible) {
        this.sidebarVisible = sidebarVisible;
    }

    public boolean externalConflict() {
        return externalConflict;
    }

    public void externalConflict(boolean externalConflict) {
        this.externalConflict = externalConflict;
    }

    public boolean conflictLogged() {
        return conflictLogged;
    }

    public void conflictLogged(boolean conflictLogged) {
        this.conflictLogged = conflictLogged;
    }

    public int lastRenderedCount() {
        return lastRenderedCount;
    }

    public void lastRenderedCount(int lastRenderedCount) {
        this.lastRenderedCount = lastRenderedCount;
    }

    public boolean shouldCheckConditions(long tick, int interval) {
        if (lastConditionCheckTick < 0 || tick - lastConditionCheckTick >= interval) {
            lastConditionCheckTick = tick;
            return true;
        }
        return false;
    }

    public boolean shouldRefreshPlaceholders(long tick, int interval) {
        if (lastPlaceholderTick < 0 || tick - lastPlaceholderTick >= interval) {
            lastPlaceholderTick = tick;
            return true;
        }
        return false;
    }

    public void invalidateConditionCheck() {
        lastConditionCheckTick = -1L;
    }

    public void invalidateRenderCache() {
        lastTitle = "\0";
        lastRenderedCount = -1;
        for (int i = 0; i < MAX_LINES; i++) {
            lastLeft[i] = null;
            lastRight[i] = null;
            lastScores[i] = Integer.MIN_VALUE;
        }
    }
}
