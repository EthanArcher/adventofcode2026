package day08;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Day08Test {

    @Test
    void testExample() {
        Day08 day08 = new Day08("day08/example.txt");
        assertEquals("dceacbed", day08.findPassPassword());
        assertEquals("edebcaac", day08.findPassPassword(100000000000000L));
    }

    @Test
    void testActual() {
        Day08 day08 = new Day08("day08/actual.txt");
        System.out.println(day08.findPassPassword());
        System.out.println(day08.findPassPassword(100000000000000L));
    }

}
