package day10;

import utils.FileReader;

import java.util.*;

public class Day10 {

    final List<String> lines;
    final List<List<String>> regionsList = new ArrayList<>();
    final List<Region> regions = new ArrayList<>();

    public Day10(String filename) {
        lines = FileReader.readFileToString(filename);

        List<String> region = new ArrayList<>();
        for (String line : lines) {
            if (line.isEmpty()) {
                regionsList.add(region);
                regions.add(new Region(region));
                region = new ArrayList<>();
            } else {
                region.add(line);
            }
        }
        regionsList.add(region);
        regions.add(new Region(region));

        long total = 1;
        for (Region r : regions) {
            int length = r.moveRobotsToShelters();
            total *= length;
        }
        System.out.println(total);

    }

    public void broadcastModeToShelters() {
        long total = 1;
        for (Region r : regions) {
            int length = r.broadcastToRegion().length();
            System.out.println("Total length for " + r + " is: " + length);
            total *= length;
        }
        System.out.println(total);
    }

}

class Region {

    HashSet<Robot> robots;
    HashSet<Position> spaces;
    HashSet<Position> shelters;
    int height, width;
    HashMap<Position, Integer> distanceToShelter;

    public Region(List<String> lines) {

        robots = new HashSet<>();
        spaces = new HashSet<>();
        shelters = new HashSet<>();
        height = lines.size();
        width = lines.getFirst().length();
        distanceToShelter = new HashMap<>();

        for (int row = 0; row < lines.size(); row++) {
            for (int col = 0; col < lines.getFirst().length(); col++) {
                if (lines.get(row).charAt(col) == '@') {
                    robots.add(new Robot(row, col, this));
                    spaces.add(new Position(row, col));
                }
                if (lines.get(row).charAt(col) == '.') {
                    spaces.add(new Position(row, col));
                }

                if (lines.get(row).charAt(col) == 'S') {
                    shelters.add(new Position(row, col));
                    spaces.add(new Position(row, col));
                }
            }
        }
        distanceFromPositionToShelter();
    }


    /**
     * Fills {@link #distanceToShelter} with the number of moves from every reachable
     * space in this region to its nearest shelter.
     * <p>
     * Runs a multi-source breadth-first search outward from all shelters at once,
     * so each position is reached first from whichever shelter is closest. Moves are
     * reversible, so the distance from a shelter to a position equals the distance
     * from that position back to the shelter.
     * <p>
     * Must be called after {@link #spaces} and {@link #shelters} have been populated.
     * Positions that cannot reach any shelter are left out of the map.
     */
    private void distanceFromPositionToShelter() {
        HashMap<Position, Integer> currentPositions = new HashMap<>();

        // add all the shelters
        for (Position shelter : shelters) {
            distanceToShelter.put(shelter, 0);
            currentPositions.put(shelter, 0);
        }

        while (!currentPositions.isEmpty()) {

            HashMap<Position, Integer> positions = new HashMap<>(currentPositions);

            for (Map.Entry<Position, Integer> entry : positions.entrySet()) {
                Position currentPosition = entry.getKey();
                int distanceSoFar = entry.getValue();

                for (Direction direction : Direction.values()) {
                    Position newPosition = new Position(currentPosition.row() + direction.dRow(), currentPosition.col() + direction.dCol());

                    if (newPosition.row() < 0 || newPosition.row() >= height
                            || newPosition.col() < 0 || newPosition.col() >= width
                            || distanceToShelter.containsKey(newPosition) || !spaces.contains(newPosition)) {
                        // out of bounds or already seen, skip
                    } else {
                        distanceToShelter.put(newPosition, distanceSoFar + 1);
                        currentPositions.put(newPosition, distanceSoFar + 1);
                    }
                }
                currentPositions.remove(currentPosition);
            }
        }

    }

    public boolean everyRobotIsSafe(Set<Robot> robots) {
        return robots.stream().allMatch(r -> shelters.contains(r.position));
    }

    public int moveRobotsToShelters() {
        int total = 0;
        for (Robot robot : robots) {
            total += distanceToShelter.get(robot.position);
        }
        return total;
    }

    public Set<Robot> getRobots() {
        return robots;
    }

    private int currentCost(Set<Robot> robots) {
        return robots.stream()
                .mapToInt(robot -> distanceToShelter.get(robot.position))
                .max()
                .orElse(0);
    }

    /**
     * Finds the shortest sequence of broadcast commands that leaves every robot in
     * this region in a shelter at the same time.
     * <p>
     * Each command moves every robot one step in the same direction; a robot whose
     * move is blocked by a wall or the grid edge stays where it is. Robots on a
     * shelter are not parked and will leave it if the next command lets them move.
     * <p>
     * Uses A* search over sets of robot positions. A state's priority is the number
     * of commands so far plus {@link #currentCost(Set)}, the furthest any robot is
     * from its nearest shelter. That estimate never overestimates the commands
     * remaining, and changes by at most one per command, so the first time a state
     * is taken off the queue it has been reached by its shortest route. States are
     * therefore marked as seen when polled, not when queued, and the first all-safe
     * state polled is a shortest answer.
     * <p>
     * Requires {@link #distanceToShelter} to have been filled by
     * {@link #distanceFromPositionToShelter()}.
     *
     * @return the commands as a string of direction names, e.g. {@code "LLDR"};
     * empty if every robot already starts on a shelter
     * @throws RuntimeException if no sequence of commands gets every robot to safety
     */
    public String broadcastToRegion() {
        PriorityQueue<State> positionQueue = new PriorityQueue<>(
                Comparator.comparingInt(State::priority)
                        .thenComparing(s -> s.route().length())
        );

        HashMap<Set<Robot>, String> seen = new HashMap<>();

        // add the current robots and their scores to the position queue
        positionQueue.add(new State(getRobots(), "", currentCost(robots)));

        // while there are still options to try
        while (!positionQueue.isEmpty()) {
            // grad the next position
            State current = positionQueue.poll();
            String routeSoFar = current.route();
            Set<Robot> robots = current.robots();

            if (seen.containsKey(robots)) {
                // already processed by a route at least as short
                continue;
            }
            seen.put(robots, routeSoFar);

            // if everyone is safe return it
            if (everyRobotIsSafe(robots)) {
                return routeSoFar;
            }

            for (Direction direction : Direction.values()) {
                Set<Robot> newPositions = new HashSet<>();
                // for every robot
                for (Robot robot : robots) {
                    Robot newRobot = robot.move(direction);
                    newPositions.add(newRobot);
                }

                // add the new positions to the queue
                String route = routeSoFar + direction.name();
                positionQueue.add(new State(newPositions, route, route.length() + currentCost(newPositions)));
            }
        }
        throw new RuntimeException("NO ONE IS SAFE");
    }

}

record Position(int row, int col) {
}

record State(Set<Robot> robots, String route, int priority) {
}

class Robot {

    private static int nextId = 1;

    Position position;
    Region region;
    final int id;

    public Robot(int row, int col, Region region) {
        this.region = region;
        this.position = new Position(row, col);
        this.id = nextId++;
    }

    public Robot move(Direction direction) {
        Position newPosition = new Position(position.row() + direction.dRow(), position.col() + direction.dCol());

        if (newPosition.row() < 0 || newPosition.row() >= region.height
                || newPosition.col() < 0 || newPosition.col() >= region.width
                || !region.spaces.contains(newPosition)) {
            return this;
        } else {
            return new Robot(newPosition, region, id);
        }
    }

    private Robot(Position position, Region region, int id) {
        this.position = position;
        this.region = region;
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Robot r && id == r.id &&
                position.equals(r.position);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, position);
    }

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

}
