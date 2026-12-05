package day05;

import utils.FileReader;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.LongUnaryOperator;

public class Day05 {

    final List<String> lines;
    final Set<List<Button>> possibleCombos = new HashSet<>();
    final Set<Button> options;

    public Day05(String filename) {
        lines = FileReader.readFileToString(filename);
        String line = lines.getFirst();
        String[] b = line.split(" ");
        List<Button> buttons = Arrays.stream(b).map(Button::new).toList();
        options = new HashSet<>(buttons);

        int size = buttons.size();

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                for (int k = 0; k < size; k++) {
                    possibleCombos.add(List.of(buttons.get(i), buttons.get(j), buttons.get(k)));
                }
            }
        }
    }

    public long sumPossibleCombos() {
        Set<Long> possible = new HashSet<>();
        for (List<Button> buttons : possibleCombos) {
            possible.add(pressButtons(buttons));
        }
        return possible.stream().mapToLong(Long::longValue).sum();

    }

    public long pressButtons(List<Button> buttons) {
        long n = 0;
        for (Button button : buttons) {
            n = button.press(n);
        }
        return n;
    }

    public long sumAllPossibleCombos() {

        // keep a list of the current possible screen values
        // if a value is more than 4 digits long, or its already been seen, then we can forget about it
        // otherwise we want to press every button for that value

        Set<Long> possibleValues = new HashSet<>();
        possibleValues.add(0L);
        Set<Long> seen = new HashSet<>();
        seen.add(0L);

        // while there are still possibleValues
        while (possibleValues.size() > 0) {
            Set<Long> next = new HashSet<>();

            for (Long v : possibleValues) {
                for (Button button : options) {
                    long r = button.press(v);
                    if (!seen.contains(r) && String.valueOf(r).length() <= 4) {
                        next.add(r);
                        seen.add(r);
                    }
                }
            }
            possibleValues = next;
        }

        return seen.stream().mapToLong(Long::longValue).sum();

    }


}

class Button {

    LongUnaryOperator operation;

    public Button(String value) {
        value = value.substring(1, value.length() - 1);

        if (value.equals("oct")) {
            operation = n -> Long.parseLong(Long.toOctalString(n));
        } else if (value.equals("bksp")) {
            operation = n -> n / 10;
        } else if (value.contains("*")) {
            int v = Integer.parseInt(value.split("\\*")[1]);
            operation = n -> n * v;
        } else if (value.contains("/")) {
            int v = Integer.parseInt(value.split("/")[1]);
            operation = n -> n / v;
        } else if (value.contains("->")) {
            String[] split = value.split("->");
            operation = n -> {
                String s = String.valueOf(n);
                s = s.replace(split[0], split[1]);
                return Long.parseLong(s);
            };
        } else {
            int v = Integer.parseInt(value);
            operation = n -> Long.parseLong(n + String.valueOf(v));
        }
    }

    public long press(long currentDisplay) {
        return operation.applyAsLong(currentDisplay);
    }

}