package day10;

import org.junit.jupiter.api.Test;

public class Day10Test {

    @Test
    void testExample() {
        Day10 day10 = new Day10("day10/example.txt");
        day10.broadcastModeToShelters();

    }

    @Test
    void testActual() {
        Day10 day10 = new Day10("day10/actual.txt");
        day10.broadcastModeToShelters();

    }

}
