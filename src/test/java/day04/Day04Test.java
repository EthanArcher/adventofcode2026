package day04;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Day04Test {

    @Test
    void testExample() {
        Day04 day04 = new Day04("day04/example.txt");
        assertEquals(1, day04.countInstructionsForLine("?????"));
        assertEquals(1, day04.countInstructionsForLine("?r??r"));
        assertEquals(2, day04.countInstructionsForLine("?rv"));
        assertEquals(3, day04.countInstructionsForLine("rgbrgbrgbr"));
        assertEquals(5, day04.countInstructionsForLine("o??v???y"));
        assertEquals(4, day04.countInstructionsForLine("??bg?v??"));
        assertEquals(1, day04.countInstructionsForLine("??b?????"));
        //assertEquals(16, day04.findTotalInstructions());
        assertEquals(16, day04.oneLongBarcode());
    }

    @Test
    void testActual() {
        Day04 day04 = new Day04("day04/actual.txt");
        System.out.println(day04.findTotalInstructions());
        System.out.println(day04.oneLongBarcode());

    }

}
