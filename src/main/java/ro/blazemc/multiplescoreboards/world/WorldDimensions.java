package ro.blazemc.multiplescoreboards.world;

/**
 * Maps nether/end worlds onto their overworld so one scoreboard can cover a full dimension group.
 * {@code world_nether} and {@code world_the_end} both resolve to {@code world}.
 */
public final class WorldDimensions {

    private WorldDimensions() {
    }

    public static String overworldName(String worldName) {
        if (worldName == null || worldName.isEmpty()) {
            return "";
        }
        if (worldName.endsWith("_nether")) {
            return worldName.substring(0, worldName.length() - "_nether".length());
        }
        if (worldName.endsWith("_the_end")) {
            return worldName.substring(0, worldName.length() - "_the_end".length());
        }
        return worldName;
    }

    public static boolean isDimensionWorld(String worldName) {
        return worldName != null && (worldName.endsWith("_nether") || worldName.endsWith("_the_end"));
    }
}
