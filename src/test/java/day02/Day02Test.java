package day02;

import org.junit.jupiter.api.Test;

public class Day02Test {

    @Test
    void testExample() {
        Day02 day02 = new Day02("day02/example.txt");
        System.out.println(day02.travel());
        System.out.println(day02.travelWorst());
    }

    @Test
    void testActual() {
        Day02 day02 = new Day02("day02/actual.txt");
        System.out.println(day02.travel());
        System.out.println(day02.travelWorst());
    }

}
