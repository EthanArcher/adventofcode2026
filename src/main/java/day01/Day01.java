package day01;

import utils.FileReader;

import java.util.List;

public class Day01 {

    final List<String> lines;

    public Day01(String filename) {
        lines = FileReader.readFileToString(filename);
    }


}
