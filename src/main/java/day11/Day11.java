package day11;

import utils.FileReader;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.LongPredicate;
import java.util.function.LongUnaryOperator;

import static day11.Equation.toEquation;
import static day11.Range.combineAllRanges;

public class Day11 {

    final List<String> lines;
    final List<Equation> equations;

    public Day11(String filename) {
        lines = FileReader.readFileToString(filename);
        equations = new ArrayList<>();
        for (String line : lines) {
            equations.add(toEquation(line));
        }
    }

    public long applyAllEquations(long value) {
        for (Equation equation : equations) {
            value = equation.apply(value);
        }
        return value;
    }

    public Long reverseEquations(long result) {
        List<Range> ranges = new ArrayList<>();
        ranges.add(new Range(result, result));

        List<Equation> reversedEquations = equations.reversed();
        for (Equation equation : reversedEquations) {
            List<Range> rangesForEquation = new ArrayList<>();

            for (Range r : ranges) {
                List<Range> ra = equation.findPossibleRanges(r);
                rangesForEquation.addAll(ra);
            }
            rangesForEquation = combineAllRanges(rangesForEquation);
            //System.out.println(rangesForEquation);
            ranges = rangesForEquation;

        }
        long count = 0;
        for (Range r : ranges) {
            //System.out.println(r.getValues());
            count += r.countRange();
        }

        return count;
    }

}

class Equation {

    LongUnaryOperator operation;
    LongUnaryOperator inverseOperation;
    LongPredicate condition;
    long operationValue;
    long conditionValue;

    public Equation(LongUnaryOperator operation, LongUnaryOperator inverseOperation, LongPredicate condition, long operationValue, long conditionValue) {
        this.operation = operation;
        this.inverseOperation = inverseOperation;
        this.condition = condition;
        this.operationValue = operationValue;
        this.conditionValue = conditionValue;
    }

    public static Equation toEquation(String line) {
        String[] spl = line.split(" = ");
        String equ;
        String cond;
        LongUnaryOperator operation;
        LongUnaryOperator inverseOperation;
        LongPredicate condition = null;
        long operationValue;
        long conditionValue = 0;

        equ = spl[1];

        if (spl[1].contains("if")) {
            String[] con = spl[1].split(" if ");
            equ = con[0];
            cond = con[1];

            // acc >
            if (cond.contains(">")) {
                String v = cond.split(" > ")[1];
                Long l = Long.parseLong(v);
                condition = n -> n > l;
                conditionValue = l;
            } else {
                String v = cond.split(" < ")[1];
                Long l = Long.parseLong(v);
                condition = n -> n < l;
                conditionValue = l;
            }
        }

        int multiplier = equ.contains("-acc") ? -1 : 1;

        if (equ.contains(" + ")) {
            String[] e = equ.split(" \\+ ");
            // acc = acc + 5
            // r = x + y
            // -x = -r + y
            // x = r - y

            // x = 3 -> y = 2
            // acc = -acc + 5
            // y = -x + 5
            // --x = -y + 5
            // y = 2 -> x = 3
            // x = 5 - y
            if (e[0].equals("acc")) {
                operationValue = Long.parseLong(e[1]);
                operation = n -> (n * multiplier) + operationValue;
                inverseOperation = n -> multiplier * (n - operationValue);
            } else {
                // acc = 5 + acc
                // r = y + x
                // x = r - y
                operationValue = Long.parseLong(e[0]);
                operation = n -> (n * multiplier) + operationValue;
                inverseOperation = n -> multiplier * (n - operationValue);
            }
        } else {
            String[] e = equ.split(" - ");
            // acc = acc - 5
            // r = x - y
            // x = r + y
            if (e[0].equals("acc")) {
                operationValue = Long.parseLong(e[1]);
                operation = n -> (n * multiplier) - operationValue;
                inverseOperation = n -> multiplier * (n + operationValue);
            } else {
                // acc = 5 - acc
                // r = y - x
                // x = y - r
                operationValue = Long.parseLong(e[0]);
                operation = n -> operationValue - (n * multiplier);
                inverseOperation = n -> multiplier * (operationValue - n);
            }
        }

        return new Equation(operation, inverseOperation, condition, operationValue, conditionValue);
    }

    public long apply(long acc) {
        if (condition == null || condition.test(acc)) {
            return operation.applyAsLong(acc);
        }
        return acc;
    }

    public List<Range> findPossibleRanges(Range range) {

        Range rangeBefore = new Range(inverseOperation.applyAsLong(range.min()), inverseOperation.applyAsLong(range.max()));

        long conditionAfter = operation.applyAsLong(conditionValue);

        // if there is no condition
        if (condition == null) {
            return List.of(rangeBefore);
        }

        // check if the range contains the conditionValue, and is not only the condition
        if (range.min() <= conditionValue && range.max() >= conditionValue && range.min() != range.max()) {
            List<Range> r = new ArrayList<>();
            if (range.min() < conditionValue) {
                r.addAll(findPossibleRanges(new Range(range.min(), conditionValue - 1)));
            }
            r.addAll(findPossibleRanges(new Range(conditionValue, conditionValue)));
            if (conditionValue < range.max()) {
                r.addAll(findPossibleRanges(new Range(conditionValue + 1, range.max())));
            }
            return r;
        }

        // if the whole range is valid
        if (condition.test(rangeBefore.min()) && condition.test(rangeBefore.max())) {
            List<Range> ranges = new ArrayList<>();
            ranges.add(rangeBefore);

            // if all the original values would have been dropped
            if (!condition.test(range.min()) && !condition.test(range.max())) {
                ranges.add(new Range(range.min(), range.max()));
            }
            return ranges;

        } else {

            // if the whole range is outside the condition
            if (!condition.test(rangeBefore.min()) && !condition.test(rangeBefore.max())) {
                if (rangeBefore.min() == conditionValue && rangeBefore.max() == conditionValue) {

                    List<Range> ranges = new ArrayList<>();
                    // no transformation
                    if (range.min() == apply(rangeBefore.min())) {
                        ranges.add(new Range(rangeBefore.min(), rangeBefore.max()));
                    }
                    if (range.min() == apply(range.min())) {
                        ranges.add(new Range(range.min(), range.max()));
                    }
                    return ranges;

                }

                // if it's outside the condition, then it shouldn't have been modified
                // therefore the value should fail the condition check
                if (condition.test(range.min())) {
                    return List.of();
                }

                return List.of(new Range(range.min(), range.max()));
            }

            // split it from the valid up to the invalid
            // range.min -> conditionAfter - 1
            // conditionAfter
            // conditionAfter + 1 => range.max
            List<Range> r = new ArrayList<>();
            if (range.min() < conditionAfter) {
                r.addAll(findPossibleRanges(new Range(range.min(), conditionAfter - 1)));
            }
            r.addAll(findPossibleRanges(new Range(conditionAfter, conditionAfter)));
            if (conditionAfter < range.max()) {
                r.addAll(findPossibleRanges(new Range(conditionAfter + 1, range.max())));
            }
            return r;

        }
    }
}

record Range(long min, long max) {

    Range(long min, long max) {
        if (min < max) {
            this.min = min;
            this.max = max;
        } else {
            this.min = max;
            this.max = min;
        }
    }

    public static List<Range> combineAllRanges(List<Range> ranges) {

        List<Range> sorted = new ArrayList<>(ranges);
        sorted.sort(Comparator.comparingLong(Range::min));

        List<Range> combined = new ArrayList<>();
        for (Range r : sorted) {
            if (combined.isEmpty() || r.min() > combined.getLast().max() + 1) {
                combined.add(r);  // a gap, so start a new range
            } else {
                Range last = combined.removeLast(); //overlapping or touching, so extend it
                combined.add(new Range(last.min(), Math.max(last.max(), r.max())));
            }
        }

        return combined;

    }

    public long countRange() {
        return max - min + 1;
    }

    public String getValues() {
        StringBuilder sb = new StringBuilder();
        for (long i = min; i <= max; i++) {
            sb.append(i);
            sb.append(", ");
        }
        return sb.toString();
    }

}
