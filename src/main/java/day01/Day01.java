package day01;

import utils.FileReader;

import java.util.*;

public class Day01 {

    final List<String> lines;
    final HashMap<Integer,Integer> ids = new HashMap<>();
    List<Integer> smallestToLargest;

    public Day01(String filename) {
        lines = FileReader.readFileToString(filename);

        for (String line : lines) {
            int v = Integer.parseInt(line);
            ids.merge(v, 1, Integer::sum);
        }

        smallestToLargest = ids.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .toList();
    }

    public long multipleMostCommon() {
        List<Integer> largestToSmallest = smallestToLargest.reversed();
        return (long) largestToSmallest.get(0) * largestToSmallest.get(1) * largestToSmallest.get(2);

    }

    public long multipleLeastCommon() {
        return (long) smallestToLargest.get(0) * smallestToLargest.get(1) * smallestToLargest.get(2);
    }


}
