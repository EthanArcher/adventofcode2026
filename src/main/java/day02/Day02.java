package day02;

import utils.FileReader;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class Day02 {

    final List<String> route = List.of("r", "o", "y", "g", "b", "v");
    final List<String> worst = List.of("r", "v", "b", "g", "y", "o");
    final String[] program;

    public Day02(String filename) {
        List<String> lines = FileReader.readFileToString(filename);
        program = lines.getFirst().split("");
    }

    public int travel() {
        return travelProgram(program);
    }

    public int travelWorst() {
        String[] worstProgram = Arrays.stream(program)
                .sorted(Comparator.comparingInt(worst::indexOf))
                .toArray(String[]::new);

        return travelProgram(worstProgram);
    }

    private int travelProgram(String[] program) {
        int distance = route.indexOf(program[0]);
        int fullLap = route.size();

        // check if initial was a full lap
        if (distance == 0) {
            distance = fullLap;
        }

        for (int i=0; i< program.length - 1; i++) {
            int d = (route.indexOf(program[i + 1]) - route.indexOf(program[i]));

            // full lap check
            if (d == 0) {
                d = fullLap;
            } else if (d < 0) {
                // loop over check
                d += fullLap;
            }

            distance += d;
        }

        return distance;
    }


}
