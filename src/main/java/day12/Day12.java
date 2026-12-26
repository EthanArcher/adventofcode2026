package day12;

import utils.FileReader;

import java.util.*;

public class Day12 {

    final List<String> lines;
    final HashMap<Character, Room> rooms = new HashMap<>();

    public Day12(String filename) {
        lines = FileReader.readFileToString(filename);
        char roomName = 0;
        List<String> grid = new ArrayList<>();

        for (String line : lines) {
            if (line.contains("Room")) {
                if (grid.size() > 0) {
                    rooms.put(roomName, new Room(roomName, grid));
                }
                roomName = line.split("\"")[1].toCharArray()[0];
                grid = new ArrayList<>();
            } else {
                grid.add(line);
            }
        }
        rooms.put(roomName, new Room(roomName, grid));

        System.out.println(rooms);

        for (int i = 0; i <= 9; i++) {
            // this gives me the recursive cost for every room
            for (Room room : rooms.values()) {
                room.findRecursiveTravelCosts(rooms, i);
            }
        }

    }


}

class Room {

    char name;
    char[][] mundaneGrid;
    char[][] recursiveGrid;
    Set<Position> spaces = new HashSet<>();
    Position top, left, right, bottom;
    int height;
    int width;
    HashMap<Integer, HashMap<String, Long>> recursiveTravelTimes = new HashMap<>();

    public Room(char name, List<String> grid) {
        this.name = name;

        List<String> recursiveGridList = new ArrayList<>();
        List<String> mundaneGridList = new ArrayList<>();

        for (String line : grid) {
            if (line.isEmpty()) {
                continue;
            }
            if (line.contains("#") || line.contains(".")) {
                mundaneGridList.add(line);
                continue;
            }
            recursiveGridList.add(line);
        }

        mundaneGrid = mundaneGridList.stream()
                .map(String::toCharArray)
                .toArray(char[][]::new);

        recursiveGrid = recursiveGridList.stream()
                .map(String::toCharArray)
                .toArray(char[][]::new);

        height = mundaneGrid.length;
        width = mundaneGrid[0].length;

        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                if (mundaneGrid[r][c] == '.') {
                    spaces.add(new Position(r, c));
                    if (r == 0) top = new Position(r, c);
                    if (r == height - 1) bottom = new Position(r, c);
                    if (c == 0) left = new Position(r, c);
                    if (c == width - 1) right = new Position(r, c);
                }
            }
        }
    }

    public void findRecursiveTravelCosts(HashMap<Character, Room> rooms, int depth) {
        /*
        there is only one route so dont check everywhere it has to start and end in the middle

        List<Integer> costs = new ArrayList<>();
        for (int r = 0; r < height; r++) {
            costs.add(findRecursiveTravelCostForPosition(rooms, new Position(r, 0), right));
        }
        System.out.println(costs);
        recursiveCost = costs.stream().mapToInt(Integer::intValue).min().getAsInt();
         */

        HashMap<String, Long> costsForDepth = new HashMap<>();

        // for the room, find the recursive travel cost for each direction
        long d = findRecursiveTravelCostForPosition(rooms, top, bottom, Direction.U, Direction.D, depth);
        costsForDepth.put("UD", d);
        costsForDepth.put("DU", d);
        d = findRecursiveTravelCostForPosition(rooms, left, top, Direction.L, Direction.U, depth);
        costsForDepth.put("LU", d);
        costsForDepth.put("UL", d);
        d = findRecursiveTravelCostForPosition(rooms, left, bottom, Direction.L, Direction.D, depth);
        costsForDepth.put("LD", d);
        costsForDepth.put("DL", d);
        d = findRecursiveTravelCostForPosition(rooms, left, right, Direction.L, Direction.R, depth);
        costsForDepth.put("LR", d);
        costsForDepth.put("RL", d);
        d = findRecursiveTravelCostForPosition(rooms, top, right, Direction.U, Direction.R, depth);
        costsForDepth.put("UR", d);
        costsForDepth.put("RU", d);
        d = findRecursiveTravelCostForPosition(rooms, bottom, right, Direction.D, Direction.R, depth);
        costsForDepth.put("DR", d);
        costsForDepth.put("RD", d);

        recursiveTravelTimes.put(depth, costsForDepth);

    }

    public long findRecursiveTravelCostForPosition(HashMap<Character, Room> rooms, Position from, Position to, Direction startingDirection, Direction exitDirection, int depth) {

        char[][] grid = depth == 0 ? mundaneGrid : recursiveGrid;
        int rows = grid.length;
        int cols = grid[0].length;

        Map<State, Long> distances = new HashMap<>();
        distances.put(new State(from, startingDirection.name()), 0L);

        // each element = {cost, row, column}
        PriorityQueue<Node> queue = new PriorityQueue<>(Comparator.comparingLong(Node::distance));
        queue.offer(new Node(0, from, startingDirection.name()));

        while (!queue.isEmpty()) {

            Node curr = queue.poll();
            long cost = curr.distance();
            Position currentPosition = new Position(curr.position().row(), curr.position().column());
            String enteredFrom = curr.innerPosition();
            long distanceSoFar = distances.get(new State(currentPosition, enteredFrom));

            // already visited on a cheaper route
            if (cost > distanceSoFar) {
                continue;
            }

            if (curr.position().equals(to)) {
                // exit cell
                long toExit;
                if (depth != 0) {
                    toExit = rooms.get(recursiveGrid[currentPosition.row()][currentPosition.column()]).recursiveTravelTimes.get(depth - 1).get(enteredFrom + exitDirection.name());
                } else {
                    toExit = mundaneGrid[currentPosition.row()][currentPosition.column()] == '.' ? 0 : -1;
                }

                if (toExit != -1) {
                    return cost + toExit;
                }
            }

            for (Direction direction : Direction.values()) {
                Position newPosition = new Position(currentPosition.row() + direction.dRow(), currentPosition.column() + direction.dCol());

                if (newPosition.row() >= 0 && newPosition.row() < rows
                        && newPosition.column() >= 0 && newPosition.column() < cols) {

                    String d = enteredFrom + direction.name();

                    if (direction.name().equals(enteredFrom)) {
                        // leaving the way you came in is never useful
                        continue;
                    }

                    long costByDirection;

                    if (depth != 0) {
                        costByDirection = rooms.get(recursiveGrid[currentPosition.row()][currentPosition.column()]).recursiveTravelTimes.get(depth - 1).get(d);
                    } else {
                        costByDirection = mundaneGrid[currentPosition.row()][currentPosition.column()] == '.' ? 0 : -1;
                    }

                    if (costByDirection == -1 || costByDirection == Long.MAX_VALUE) {
                        continue;
                    }

                    long newCost = cost + costByDirection + 1;
                    String nextDirection = Direction.opposite(direction).name();
                    State next = new State(newPosition, nextDirection);

                    if (newCost < distances.getOrDefault(next, Long.MAX_VALUE)) {
//                        System.out.println("From: " + currentPosition + ", to: " + newPosition + ", cost: " + cost + ", newCost: " + newCost);
                        distances.put(next, newCost);
                        queue.offer(new Node(newCost, newPosition, nextDirection));
                    }

                }
            }
        }
        return Long.MAX_VALUE;
    }

}

record Position(int row, int column) {
}

enum Direction {
    L(0, -1),
    R(0, 1),
    U(-1, 0),
    D(1, 0);

    private final int dRow;
    private final int dCol;

    Direction(int dRow, int dCol) {
        this.dRow = dRow;
        this.dCol = dCol;
    }

    public int dRow() {
        return dRow;
    }

    public int dCol() {
        return dCol;
    }

    public static Direction opposite(Direction d) {
        if (d == L) return R;
        if (d == R) return L;
        if (d == U) return D;
        if (d == D) return U;
        return D;
    }

}

record Node(long distance, Position position, String innerPosition) {
}

record State(Position position, String side) {
}

