package day05;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Day05Test {

    @Test
    void testExample() {
        Day05 day05 = new Day05("day05/example.txt");
        Button b1 = new Button("[3]");
        assertEquals(33, b1.press(3L));
        Button b2 = new Button("[*11]");
        assertEquals(0, b2.press(0L));
        assertEquals(1353, b2.press(123L));
        Button b3 = new Button("[/7]");
        assertEquals(16, b3.press(118));
        assertEquals(2, b3.press(16));
        Button b4 = new Button("[1->8]");
        assertEquals(808, b4.press(101));
        Button b5 = new Button("[oct]");
        assertEquals(173, b5.press(123));
        assertEquals(255, b5.press(173));
        Button b6 = new Button("[bksp]");
        assertEquals(2, b6.press(26));
        assertEquals(0, b6.press(2));

        assertEquals(4268, day05.sumPossibleCombos());
        assertEquals(35332647, day05.sumAllPossibleCombos());
    }

    @Test
    void testActual() {
        Day05 day05 = new Day05("day05/actual.txt");
        System.out.println(day05.sumPossibleCombos());
        System.out.println(day05.sumAllPossibleCombos());


    }

}
