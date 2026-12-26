package day07;

import utils.FileReader;

import java.util.*;

public class Day07 {

    HashMap<String, List<String>> map = new HashMap<>();
    Set<String> positionSet = new HashSet<>();
    Map<String, Integer> column = new HashMap<>();
    final int totalRules;

    // values smaller than this are treated as zero, to ignore floating-point rounding noise
    private static final double EPS = 1e-9;

    public Day07(String filename) {
        List<String> file = FileReader.readFileToString(filename);
        file.forEach(l -> {
            String[] s = l.split(" is ");
            map.computeIfAbsent(s[0], _ -> new ArrayList<>()).add(s[1]);
            positionSet.add(s[0]);
        });
        totalRules = file.size();

        // let's find how many different positions there are
        // for each key in the map we have
        for (String key : map.keySet()) {
            // for each of the rules for that key
            for (String rule : map.get(key)) {
                if (rule.contains("from")) {
                    // B is +17,-161 from A
                    String[] s = rule.split(" from ");
                    positionSet.add(s[1]);
                } else if (rule.contains("between")) {
                    // D is between E and B
                    String[] s = rule.split("between ");
                    String[] positions = s[1].split(" and ");
                    positionSet.add(positions[0]);
                    positionSet.add(positions[1]);
                }
            }
        }

        int i = 0;
        for (String name : positionSet) {
            column.put(name, i++);
        }
    }

    // part 2: solve every rule together as one system of linear equations, then read off `target`
    Position findPosition(String target) {
        Integer targetColumn = column.get(target);
        if (targetColumn == null) {
            throw new IllegalArgumentException("No position called " + target);
        }


        int[][] matrix = new int[totalRules][positionSet.size()];
        Position[] results = new Position[totalRules];
        int row = 0;

        for (String key : map.keySet()) {
            // for each of the rules for that key
            for (String rule : map.get(key)) {
                int[] r = new int[positionSet.size()];

                if (rule.contains("at")) {
                    // at 10606,13707
                    String[] s = rule.split("at ");

                    r[column.get(key)] = 1;
                    results[row] = Position.parse(s[1]);

                } else if (rule.contains("from")) {
                    // B is +17,-161 from A
                    // B = POSITION + A
                    // B - A = POSITION
                    String[] s = rule.split(" from ");

                    r[column.get(key)] = 1;
                    r[column.get(s[1])] = -1;
                    results[row] = Position.parse(s[0]);

                } else if (rule.contains("between")) {
                    // D is between E and B
                    // D = E + B / 2
                    // 2D = E + B
                    // 2D - E - B = 0
                    String[] s = rule.split("between ");
                    String[] positions = s[1].split(" and ");

                    r[column.get(key)] = 2;
                    r[column.get(positions[0])] = -1;
                    r[column.get(positions[1])] = -1;

                    results[row] = new Position(0, 0);
                }

                // set the row in the matrix
                matrix[row] = r;
                row++;
            }

        }

        // solve using Gaussian elimination
        return solve(matrix, results, targetColumn);
    }


    // Gauss-Jordan elimination on [matrix | x | y]. Returns the position for column `target`,
    // or null if the rules don't pin it down.
    // this is a standard gauss-jordan elimination code snippet modified for what I need
    private Position solve(int[][] matrix, Position[] results, int target) {
        int rows = matrix.length;
        int cols = matrix[0].length;
        int width = cols + 2;

        double[][] a = new double[rows][cols + 2]; // cols +2 for x and y of position

        // copy all values into the one matrix
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                a[r][c] = matrix[r][c];
            }
            a[r][cols] = results[r].x();
            a[r][cols + 1] = results[r].y();
        }

        int[] pivotRowOf = new int[cols];
        Arrays.fill(pivotRowOf, -1);
        int pivotRow = 0;
        for (int c = 0; c < cols && pivotRow < rows; c++) {
            // use the row with the largest value in this column, to keep rounding error small
            int best = pivotRow;
            for (int r = pivotRow + 1; r < rows; r++) {
                if (Math.abs(a[r][c]) > Math.abs(a[best][c])) {
                    best = r;
                }
            }
            if (Math.abs(a[best][c]) < EPS) {
                continue;   // skip column if it's all 0's
            }

            double[] tmp = a[best];
            a[best] = a[pivotRow];
            a[pivotRow] = tmp;
            double p = a[pivotRow][c];
            for (int k = c; k < width; k++) {
                a[pivotRow][k] /= p;
            }

            // clear this column from every other row
            for (int r = 0; r < rows; r++) {
                double f = a[r][c];
                if (r == pivotRow || Math.abs(f) < EPS) {
                    continue;
                }
                for (int k = c; k < width; k++) {
                    a[r][k] -= f * a[pivotRow][k];
                }
            }
            pivotRowOf[c] = pivotRow++;
        }

        // the target is known only if its row has no other names left in it
        int r = pivotRowOf[target];
        if (r == -1) {
            // target couldn't be found
            return null;
        }
        for (int c = 0; c < cols; c++) {
            if (c != target && Math.abs(a[r][c]) > EPS) {
                return null;
            }
        }
        return new Position((int) Math.round(a[r][cols]), (int) Math.round(a[r][cols + 1]));
    }


    /*
        lines contain either
        - at
        - from
        - between
     */
    // this method is the linear equations for part 1
    Position positionOf(String location) {
        List<String> rules = map.get(location);
        if (rules == null) {
            // p not known so how do we find it
            return null;
        }
        String p = rules.getFirst();

        if (p.contains("at")) {
            // at 10606,13707
            String[] s = p.split("at ");
            return Position.parse(s[1]);
        } else if (p.contains("from")) {
            // B is +17,-161 from A
            String[] s = p.split(" from ");
            Position move = Position.parse(s[0]);
            Position from = positionOf(s[1]);
            return new Position((from.x() + move.x()), from.y() + move.y());
        } else if (p.contains("between")) {
            // D is between E and B
            String[] s = p.split("between ");
            String[] positions = s[1].split(" and ");
            Position p1 = positionOf(positions[0]);
            Position p2 = positionOf(positions[1]);
            return new Position((p1.x() + (p2.x() - p1.x()) / 2), (p1.y() + (p2.y() - p1.y()) / 2));
        }
        throw new RuntimeException("Position not found");
    }
}

record Position(int x, int y) {

    static Position parse(String pos) {
        String[] s = pos.split(",");
        return new Position(Integer.parseInt(s[0].trim()), Integer.parseInt(s[1].trim()));
    }

}
