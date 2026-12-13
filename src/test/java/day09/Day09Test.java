package day09;

import org.junit.jupiter.api.Test;

public class Day09Test {

    @Test
    void testExample() {
        Day09 day09 = new Day09("day09/example.txt");
        System.out.println(day09.calculatePrintTime());
    }

    @Test
    void testExample3() {
        Day09 day09 = new Day09("day09/example3.txt");
        System.out.println(day09.calculatePrintTime());
        System.out.println(day09.calculateTotalPrintTime());
    }

    @Test
    void testExample4() {
        Day09 day09 = new Day09("day09/example4.txt");
    }

    @Test
    void testActual() {
        Day09 day09 = new Day09("day09/actual.txt");
        System.out.println(day09.calculatePrintTime());
        System.out.println(day09.calculateTotalPrintTime());
    }

}
