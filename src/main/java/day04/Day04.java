package day04;

import utils.FileReader;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class Day04 {

    final List<String> lines;

    public Day04(String filename) {
        lines = FileReader.readFileToString(filename);
    }

    public int findTotalInstructions() {
        return lines.stream()
                .map(this::countInstructionsForLine)
                .reduce(0, Integer::sum);
    }

    public int oneLongBarcode() {
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            sb.append(line);
        }
        return countInstructionsForLine(sb.toString());
    }

    public int countInstructionsForLine(String line) {
        // if the line is all the same letter, or 1 letter and ? then return 1
        List<String> unique = Arrays.stream(line.split("")).distinct().collect(Collectors.toList());
        unique.remove("?");
        if (unique.size() <= 1) {
            return 1;
        }

        // if the line starts or ends with a ? then that can be stripped off and ignored
        line = trim(line, '?');
        if (unique.size() == line.length()) {
            return unique.size();
        }

        for (int substringLength = 1; substringLength <= line.length(); substringLength++) {
            String subString = line.substring(0, substringLength);
            String barcode = subString.repeat( Math.ceilDiv(line.length(), substringLength));

            // compare each character
            boolean allMatch = true;
            while (allMatch) {
                for (int i=0; i<line.length(); i++) {
                    // if the subString ? matches a letter, then replace it with that letter
                    if (barcode.charAt(i) == '?' && line.charAt(i) != '?') {
                        // if the barcode currently has a ?
                        // and it hits an actual letter
                        // then replace it with the letter and recompute the barcode
                        int pos = i % substringLength;
                        subString = subString.substring(0, pos) + line.charAt(i) + subString.substring(pos + 1);
                        barcode = subString.repeat( Math.ceilDiv(line.length(), substringLength));
                    }

                    allMatch = allMatch && matchOrWild(line.charAt(i), barcode.charAt(i));
                }
                break;
            }
            if (allMatch) {
                return subString.length();
            }
        }

        // no substring can match it
        return line.length();

    }

    private boolean matchOrWild(char a, char b) {
        if (a == b) {
            return true;
        }
        return b == '?' || a == '?';
    }

    static String trim(String s, char c) {
        int start = 0, end = s.length();
        while (start < end && s.charAt(start) == c) start++;
        while (end > start && s.charAt(end - 1) == c) end--;
        return s.substring(start, end);
    }


}
