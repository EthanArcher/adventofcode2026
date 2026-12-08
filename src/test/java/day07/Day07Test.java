package day07;

import org.junit.jupiter.api.Test;

public class Day07Test {

    @Test
    void testExample() {
        Day07 day07 = new Day07("day07/example.txt");
//        System.out.println(day07.positionOf("F"));
//        System.out.println(day07.positionOf("A"));
//        System.out.println(day07.positionOf("B"));
//        System.out.println(day07.positionOf("D"));
//        System.out.println(day07.positionOf("SHOVEL"));

        day07.findAllPositions();
    }

    @Test
    void testActual() {
        Day07 day07 = new Day07("day07/actual.txt");
        System.out.println(day07.positionOf("SHOVEL"));
    }

    @Test
    void testActualPart2() {
        Day07 day07 = new Day07("day07/actual.txt");
        day07.findAllPositions();

    }

}
