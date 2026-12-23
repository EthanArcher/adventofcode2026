package day11;

import org.junit.jupiter.api.Test;

import java.util.List;

import static day11.Range.combineAllRanges;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class Day11Test {

    @Test
    void testFindPossibleRanges() {
        Equation equation = Equation.toEquation("acc = acc + 4 if acc < 10");

        // forwards
        assertEquals(11, equation.apply(7));
        assertEquals(11, equation.apply(11));

        // reverse
        // 15 can only have been 15 already (11 is not < 10, so it isn't changed)
        assertEquals(List.of(new Range(15, 15)),
                combineAllRanges(equation.findPossibleRanges(new Range(15, 15))));
        // 5..7 are all < 10, so they must have come from 1..3
        assertEquals(List.of(new Range(1, 3)),
                combineAllRanges(equation.findPossibleRanges(new Range(5, 7))));
        // 7..9 come from 3..5, 10 from 6 or 10, 11 from 7 or 11
        assertEquals(List.of(new Range(3, 7), new Range(10, 11)),
                combineAllRanges(equation.findPossibleRanges(new Range(7, 11))));
    }

    @Test
    void testFindPossibleRangesCrossing() {
        Equation equation = Equation.toEquation("acc = acc + 4 if acc < 10");

        // 11 can be made from 7 or 11, and so both should be returned
        assertEquals(List.of(new Range(7, 7), new Range(11, 11)),
                combineAllRanges(equation.findPossibleRanges(new Range(11, 11))));
    }

    @Test
    void testFindPossibleRangesCrossingAndOutside() {
        Equation equation = Equation.toEquation("acc = acc + 4 if acc < 10");

        // 6 can be made from 2
        // 7 can be made from 3
        // 8 can be made from 4
        // 9 can be made from 5
        // 10 can be made from 6 or 10
        // 11 can be made from 7 or 11
        // 12 can be made from 7 or 11
        // 13 can be made from 7 or 11
        // 14 can be made from 14
        assertEquals(List.of(new Range(2, 16)),
                combineAllRanges(equation.findPossibleRanges(new Range(6, 16))));
    }

    @Test
    void testAccMinus() {
        Equation equation = Equation.toEquation("acc = acc - 4 if acc > 10");

        // 5 <- 5
        // 6 <- 6
        // 7 <- 11, 7
        // 8 <- 12, 8
        // 9 <- 13, 9
        // 10 <- 14, 10
        // 11 <- 15
        assertEquals(List.of(new Range(6, 14)),
                combineAllRanges(equation.findPossibleRanges(new Range(6, 10))));
    }

    @Test
    void testMinMaxOrder() {
        Equation equation = Equation.toEquation("acc = 10 - acc");
        // forwards: 7 -> 3, 8 -> 2, 9 -> 1
        // so the outputs 1..3 must have come from the inputs 7..9
        assertEquals(List.of(new Range(7, 9)), equation.findPossibleRanges(new Range(1, 3)));
    }


    @Test
    void testHitsBoundary() {
        Equation equation = Equation.toEquation("acc = 4769 - acc if acc < 2385");
        // 2385 can come from 2384 (4769 - 2384) or from 2385 itself (not < 2385, so unchanged)
        assertEquals(List.of(new Range(2384, 2385)),
                combineAllRanges(equation.findPossibleRanges(new Range(2385, 2385))));

    }

    @Test
    void testForImpossibleValues() {
        Equation equation = Equation.toEquation("acc = acc + 1 if acc > 2380");

        // 2379 -> 2379
        // 2380 -> 2380
        // 2381 -> 2382
        // 2382 -> 2383
        // 2383 -> 2384
        // 2384 -> 2385

        assertEquals(List.of(new Range(2379, 2384)),
                combineAllRanges(equation.findPossibleRanges(new Range(2379, 2385))));
    }

    @Test
    void testForImpossibleValue() {
        Equation equation = Equation.toEquation("acc = acc + 1 if acc > 2380");

        // 2380 -> 2380
        // []   -> 2381
        // 2381 -> 2382

        assertEquals(List.of(),
                combineAllRanges(equation.findPossibleRanges(new Range(2381, 2381))));
    }

    @Test
    void testForImpossibleEdgeCases() {
        Equation equation = Equation.toEquation("acc = 10 - acc if acc > 5");

        /*
        2 -> 2
        3 -> 3
        4 -> 4
        5 -> 5
        6 -> 4
        7 -> 3
        8 -> 2
         */

        assertEquals(List.of(new Range(2, 8)),
                combineAllRanges(equation.findPossibleRanges(new Range(2, 5))));

    }

    @Test
    void testExample() {
        Day11 day11 = new Day11("day11/example.txt");
        assertEquals(3545, day11.applyAllEquations(2026));
        assertEquals(40, day11.reverseEquations(2026));
    }

    @Test
    void testActual() {
        Day11 day11 = new Day11("day11/actual.txt");
        System.out.println(day11.applyAllEquations(2026));
        Long possible = day11.reverseEquations(2026);
        System.out.println(possible);

    }

}
