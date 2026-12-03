package day03;

import org.junit.jupiter.api.Test;

public class Day03Test {

    @Test
    void testExample() {
        Day03 day03 = new Day03("day03/example.txt");
        System.out.println(day03.findSquares(true));
        System.out.println(day03.findSquares(false));

    }

    @Test
    void testActual() {
        Day03 day03 = new Day03("day03/actual.txt");
        System.out.println(day03.findSquares(true));
        System.out.println(day03.findSquares(false));

    }

}
