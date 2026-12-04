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

        // find the size of the repeating substring
        // substring size goes from 1 up to half the length
        // if it's more than half its unique
        String uniqueLine = line.replace("?", "");
//        System.out.println("Line: " + line);
//        System.out.println("Unique: " + uniqueLine);

        for (int substringLength = 1; substringLength <= line.length(); substringLength++) {
            String subString = line.substring(0, substringLength);
            System.out.println(substringLength + " " + subString);

            // if the substring contains a ? - then try the different options for the ?
            List<String> possibleSubStrings = getPossibleSubstrings(subString, unique);

            for (String possibleSubString : possibleSubStrings) {
                // repeat the substring so it's the same length
//                System.out.println("trying: " + possibleSubString);

                if (subString.length() > 16) {
                    System.exit(5);
                }

                String barcode = possibleSubString.repeat( Math.ceilDiv(line.length(), substringLength));
//                System.out.println(barcode);

                //    rrovbrgogryybvro
                // 16 rgbrgbrgbr?rvo??

                // compare each character
                boolean allMatch = true;
                while (allMatch) {
                    for (int i=0; i<line.length(); i++) {
                        allMatch = allMatch && matchOrWild(line.charAt(i), barcode.charAt(i));
                    }
                    break;
                }
                if (allMatch) {
                    return subString.length();
                }

            }

        }

        // no substring can match it
        return line.length();

    }

    private List<String> getPossibleSubstrings(String subString, List<String> unique) {
        // start with one empty string and build up character by character
        List<String> possibleSubStrings = new ArrayList<>();
        possibleSubStrings.add("");

        for (char c : subString.toCharArray()) {
            List<String> next = new ArrayList<>();
            for (String partial : possibleSubStrings) {
                if (c == '?') {
                    // branch: one new string per possible letter
                    for (String letter : unique) {
                        next.add(partial + letter);
                    }
                } else {
                    next.add(partial + c);
                }
            }
            possibleSubStrings = next;
        }

        return possibleSubStrings;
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
