package day07;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Day07Test {

    @Test
    void testExample() {
        Day07 day07 = new Day07("day07/example.txt");
        // part 1, following the rules one at a time
        assertEquals(new Position(10185, 13797), day07.positionOf("SHOVEL"));
        // part 2, solving every rule together, must agree with part 1
        assertEquals(new Position(10185, 13797), day07.findPosition("SHOVEL"));
    }

    @Test
    void testActual() {
        Day07 day07 = new Day07("day07/actual.txt");
        assertEquals(new Position(19350, 11895), day07.positionOf("SHOVEL"));
    }

    @Test
    void testActualPart2() {
        Day07 day07 = new Day07("day07/actual.txt");
        assertEquals(new Position(12949, 12233), day07.findPosition("X"));
    }

}
