package day08;

import utils.FileReader;

import java.util.List;

public class Day08 {

    final List<String> lines;
    final String seed;
    final int start;
    final int length;

    public Day08(String filename) {
        lines = FileReader.readFileToString(filename);
        seed = lines.getFirst().split(": ")[1];
        start = Integer.parseInt(lines.get(1).split(": ")[1]);
        length = Integer.parseInt(lines.get(2).split(": ")[1]);
    }

    public String findPassPassword() {
        StringBuilder sb = new StringBuilder();
        sb.append(seed);
        int i = 0;
        int l = 1;
        while (sb.length() < (start + length)) {
            sb.append(new StringBuilder(sb.subSequence(i, i + l)).reverse());
            i++;
            l++;
        }
        return sb.substring(start - 1, start + length - 1);
    }

    public String findPassPassword(long offset) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            long index = offset + start - seed.length() + i;
            sb.append(findLetterAt(index));
        }
        return sb.toString();
    }

    public char findLetterAt(long index) {
        long i = findIndexOf(index);
        return seed.charAt((int) i - 1);
    }

    /*
    row 1: 1
    row 2: 3 2
    row 3: 5 4 3
    row 4: 7 6 5 4
    row 5: 9 8 7 6 5
     */
    public long findIndexOf(long goUntil) {
        long totalLettersAdded = 0;
        int row = 0;
        long prevStart = 0;

        while (totalLettersAdded < goUntil) {
            prevStart = totalLettersAdded + 1;
            totalLettersAdded += row;
            row++;
        }

        long prevRow = row - 1;
        long howManyIn = goUntil - prevStart;
        long prevIndex = ((2 * prevRow) - 1) - howManyIn;

        if (prevIndex > seed.length()) {
            long letterNumber = prevIndex - seed.length();
            prevIndex = findIndexOf(letterNumber);
        }

        return prevIndex;
    }
}
