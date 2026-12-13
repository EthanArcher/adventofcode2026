package day09;

import utils.FileReader;

import java.util.*;

public class Day09 {

    char[][] grid;
    int height;
    int width;
    int fullGrid;
    HashMap<Position, Set<Character>> pipes = new HashMap<>();

    static final Map<Character, String> EXITS = Map.of(
            '|', "UD",
            '-', "LR",
            'L', "UR",
            'J', "UL",
            '7', "DL",
            'F', "DR",
            '#', "");

    static final Map<Character, Position> directions = Map.of(
            'U', new Position(1, 0),
            'D', new Position(-1, 0),
            'R', new Position(0, 1),
            'L', new Position(0, -1)
    );

    public Day09(String filename) {
        grid = FileReader.readFileToCharGrid(filename);
        height = grid.length;
        width = grid[0].length;
        Set<Character> allPossiblePipes = Set.of('-', '|', '7', 'F', 'L', 'J');

        fullGrid = 0;
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                if (grid[row][col] != '#') {
                    fullGrid++;
                }
                if (grid[row][col] != '.') {
                    pipes.put(new Position(row, col), Set.of(grid[row][col]));
                } else {
                    pipes.put(new Position(row, col), new HashSet<>(allPossiblePipes));
                }
            }
        }
    }

    public long calculateTotalPrintTime() {
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                determineKnownTraces(grid, row, col);
            }
        }
        return tryToFillGrid(grid);
    }

    public long calculatePrintTime() {
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                determineKnownTraces(grid, row, col);
            }
        }
        return getTotalPrintTime(grid);
    }

    private long getTotalPrintTime(char[][] gridToPrint) {
        long totalPrintTime = 0;
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                char c = gridToPrint[row][col];
                if (c != '.' && c != '#') {
                    int basePrintTime = getBasePrintTime(c);
                    totalPrintTime += basePrintTime * (1 + row + (col * 1000L));
                }
            }
        }
        return totalPrintTime;
    }

    /*
    | takes 2 microseconds to print.
    - takes 3 microseconds to print.
    F takes 5 microseconds to print.
    7 takes 7 microseconds to print.
    L takes 11 microseconds to print.
    J takes 13 microseconds to print.
     */
    private int getBasePrintTime(char c) {
        return switch (c) {
            case '|' -> 2;
            case '-' -> 3;
            case 'F' -> 5;
            case '7' -> 7;
            case 'L' -> 11;
            case 'J' -> 13;
            default -> throw new IllegalStateException("Unexpected value: " + c);
        };
    }

    // is (r, c) on the grid and still unknown
    private boolean isUnknown(char[][] grid, int r, int c) {
        return r >= 0 && r < height && c >= 0 && c < width && grid[r][c] == '.';
    }

    private boolean addToGridAndCheckForSmallLoops(char[][] gridToAddTo, int row, int col, char valueToAdd) {
        gridToAddTo[row][col] = valueToAdd;
        return !isTooSmallALoop(gridToAddTo, row, col);
    }

    public boolean determineKnownTraces(char[][] grid, int row, int col) {

        boolean safe = true;

        // check the 4 directions neighbours for any changes
        for (Position direction : directions.values()) {
            Position np = new Position(row + direction.row(), col + direction.col());
            if (isUnknown(grid, np.row(), np.col())) {
                Set<Character> possibleWithNeighboursAbove = checkNeighbours(np.row(), np.col());
                if (!pipes.get(np).equals(possibleWithNeighboursAbove)) {
                    pipes.put(np, possibleWithNeighboursAbove);
                    if (possibleWithNeighboursAbove.size() == 1) {
                        char c = possibleWithNeighboursAbove.iterator().next();

                        // try this value in the grid
                        if (addToGridAndCheckForSmallLoops(grid, np.row(), np.col(), c)) {
                            grid[np.row()][np.col()] = c;
                        } else {
                            return false;
                        }
                    }
                    safe = safe && determineKnownTraces(grid, np.row(), np.col());
                }
            }
        }
        return safe;
    }

    // for one of the unknown values, pick one of the possible values
    // then check to see if the grid fills
    public long tryToFillGrid(char[][] gridToFill) {

        Position nextPossibleConnection = findNextUnknown(gridToFill);

        if (nextPossibleConnection == null) {
            if (!isTooSmallALoop(gridToFill, 0, 0)) {
                return getTotalPrintTime(gridToFill);
            }
        }

        HashMap<Position, Set<Character>> saved = pipes;
        Set<Character> possibilities = saved.get(nextPossibleConnection);

        if (possibilities.isEmpty()) {
            return 0L;
        }

        for (char c : possibilities) {
            pipes = new HashMap<>(saved);
            pipes.put(nextPossibleConnection, Set.of(c));
            char[][] possibleGrid = Arrays.stream(gridToFill).map(char[]::clone).toArray(char[][]::new);
            possibleGrid[nextPossibleConnection.row()][nextPossibleConnection.col()] = c;
            boolean isPossibleGrid = determineKnownTraces(possibleGrid, nextPossibleConnection.row(), nextPossibleConnection.col());

            if (!isPossibleGrid) {
                continue;
            }

            if (isTooSmallALoop(possibleGrid, nextPossibleConnection.row(), nextPossibleConnection.col())) {
                continue;
            }

            if (pipes.values().stream().anyMatch(Set::isEmpty)) {
                continue;
            }

            long result = tryToFillGrid(possibleGrid);
            if (result != 0) {
                return result; // result found so stop searching
            }
        }
        pipes = saved;
        return 0L;

    }

    private Set<Character> checkNeighbours(int row, int col) {
        Set<Character> possible = pipes.get(new Position(row, col));

        HashSet<Character> remaining = new HashSet<>();

        if (possible.contains('|')
                && hasExit(row - 1, col, 'D')
                && hasExit(row + 1, col, 'U')
                && !mustExit(row, col - 1, 'R')
                && !mustExit(row, col + 1, 'L')) {
            remaining.add('|');
        }

        if (possible.contains('-')
                && hasExit(row, col - 1, 'R')
                && hasExit(row, col + 1, 'L')
                && !mustExit(row - 1, col, 'D')
                && !mustExit(row + 1, col, 'U')) {
            remaining.add('-');
        }

        if (possible.contains('7') && hasExit(row, col - 1, 'R')
                && hasExit(row + 1, col, 'U')
                && !mustExit(row - 1, col, 'D')
                && !mustExit(row, col + 1, 'L')) {
            remaining.add('7');
        }

        if (possible.contains('F')
                && hasExit(row + 1, col, 'U')
                && hasExit(row, col + 1, 'L')
                && !mustExit(row - 1, col, 'D')
                && !mustExit(row, col - 1, 'R')) {
            remaining.add('F');
        }

        if (possible.contains('L')
                && hasExit(row - 1, col, 'D')
                && hasExit(row, col + 1, 'L')
                && !mustExit(row + 1, col, 'U')
                && !mustExit(row, col - 1, 'R')) {
            remaining.add('L');
        }

        if (possible.contains('J')
                && hasExit(row - 1, col, 'D')
                && hasExit(row, col - 1, 'R')
                && !mustExit(row + 1, col, 'U')
                && !mustExit(row, col + 1, 'L')) {
            remaining.add('J');
        }

        return remaining;

    }

    private boolean mustExit(int row, int col, char dir) {
        if (row < 0 || row >= height || col < 0 || col >= width) {
            return false;
        }
        Set<Character> options = pipes.get(new Position(row, col));
        if (options.isEmpty()) return false;
        return options.stream()
                .map(c -> EXITS.get(c))
                .allMatch(ds -> ds.indexOf(dir) >= 0);
    }

    private boolean hasExit(int row, int col, char dir) {

        if (row < 0 || row >= height || col < 0 || col >= width) {
            return false;
        }
        for (char pd : pipes.get(new Position(row, col))) {
            if (EXITS.get(pd).indexOf(dir) >= 0) return true;
        }
        return false;
    }

    public void printGrid(char[][] grid) {
        for (char[] row : grid) {
            System.out.println(new String(row));
        }
        System.out.println();
    }

    private boolean isTooSmallALoop(char[][] gridToCheck, int row, int col) {
        int steps = 0;
        Position start = new Position(row, col);
        Position prev = new Position(row, col);
        Position current = new Position(row, col);
        Position next = null;
        while (!start.equals(next)) {
            next = getNextPosition(prev, current, gridToCheck[current.row()][current.col()]);
            if (next == null || next.row() < 0 || next.row() >= height || next.col() < 0 || next.col() >= width
                    || gridToCheck[next.row()][next.col()] == '.' || gridToCheck[next.row()][next.col()] == '#') {
                return false;
            }
            prev = current;
            current = next;
            steps++;
            if (gridToCheck[next.row()][next.col()] == '.') {
                return false;
            }
        }
        return steps < fullGrid;
    }

    private Position getNextPosition(Position prev, Position current, char c) {
        boolean fromLeft = prev.col() < current.col();
        boolean fromRight = prev.col() > current.col();
        boolean fromAbove = prev.row() < current.row();
        boolean fromBelow = prev.row() > current.row();

        if (c == '-') {
            if (fromLeft) {
                return new Position(current.row(), current.col() + 1);
            } else {
                return new Position(current.row(), current.col() - 1);
            }
        }
        if (c == '|') {
            if (fromAbove) {
                return new Position(current.row() + 1, current.col());
            } else {
                return new Position(current.row() - 1, current.col());
            }
        }
        if (c == '7') {
            if (fromLeft) {
                return new Position(current.row() + 1, current.col());
            } else {
                return new Position(current.row(), current.col() - 1);
            }
        }
        if (c == 'F') {
            if (fromRight) {
                return new Position(current.row() + 1, current.col());
            } else {
                return new Position(current.row(), current.col() + 1);
            }
        }
        if (c == 'J') {
            if (fromAbove) {
                return new Position(current.row(), current.col() - 1);
            } else {
                return new Position(current.row() - 1, current.col());
            }
        }
        if (c == 'L') {
            if (fromAbove) {
                return new Position(current.row(), current.col() + 1);
            } else {
                return new Position(current.row() - 1, current.col());
            }
        }
        return null;
    }

    public Position findNextUnknown(char[][] gridToRead) {
        return pipes.entrySet().stream()
                .filter(e -> gridToRead[e.getKey().row()][e.getKey().col()] == '.')   // only undecided cells
                .min(Comparator.comparingInt(e -> e.getValue().size()))
                .map(Map.Entry::getKey)
                .orElse(null);
    }
}

record Position(int row, int col) {
}