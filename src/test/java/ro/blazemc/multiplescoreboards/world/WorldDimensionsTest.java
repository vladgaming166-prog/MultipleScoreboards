package ro.blazemc.multiplescoreboards.world;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorldDimensionsTest {

    @Test
    void mapsVanillaNetherAndEndOntoOverworld() {
        assertEquals("world", WorldDimensions.overworldName("world_nether"));
        assertEquals("world", WorldDimensions.overworldName("world_the_end"));
        assertEquals("world", WorldDimensions.overworldName("world"));
    }

    @Test
    void mapsCustomWorldDimensionGroups() {
        assertEquals("survival", WorldDimensions.overworldName("survival_nether"));
        assertEquals("survival", WorldDimensions.overworldName("survival_the_end"));
        assertEquals("lobby", WorldDimensions.overworldName("lobby"));
    }

    @Test
    void detectsDimensionWorlds() {
        assertTrue(WorldDimensions.isDimensionWorld("world_nether"));
        assertTrue(WorldDimensions.isDimensionWorld("world_the_end"));
        assertFalse(WorldDimensions.isDimensionWorld("world"));
    }
}
