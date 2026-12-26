package day12;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Day12Test {

    @Test
    void testExampleRoomTNoExpansion() {
        // T's own 5x5 mundane grid, left door to right door
        Day12 day12 = new Day12("day12/example.txt");
        assertEquals(6, day12.rooms.get('T').recursiveTravelTimes.get(0).get("LR"));
    }

    @Test
    void testExampleRoomTOneExpansion() {
        // T's recursive grid, each room replaced by its mundane grid (25x25)
        Day12 day12 = new Day12("day12/example.txt");
        assertEquals(40, day12.rooms.get('T').recursiveTravelTimes.get(1).get("LR"));
    }

    @Test
    void testExampleRoomTTwoExpansions() {
        // each room replaced twice, ie after a single recursive expansion (125x125)
        Day12 day12 = new Day12("day12/example.txt");
        assertEquals(222, day12.rooms.get('T').recursiveTravelTimes.get(2).get("LR"));
    }

    @Test
    void testExampleRoomTEightExpansions() {
        // each room replaced twice, ie after a single recursive expansion (125x125)
        Day12 day12 = new Day12("day12/example.txt");
        assertEquals(19472200, day12.rooms.get('T').recursiveTravelTimes.get(9).get("LR"));
    }

    @Test
    void testActual() {
        Day12 day12 = new Day12("day12/actual.txt");
        long eight = day12.rooms.get('T').recursiveTravelTimes.get(9).get("LR");
        assertEquals(919011602693118L, eight);


    }

}
