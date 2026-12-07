package day06;

import utils.FileReader;

import java.util.*;
import java.util.stream.Collectors;

public class Day06 {

    final List<String> lines;
    final HashMap<Integer, Set<Integer>> connections = new HashMap<>();

    public Day06(String filename) {
        lines = FileReader.readFileToString(filename);
        for (String line : lines) {
            String[] l = line.split("-");
            int id = Integer.parseInt(l[0]);
            Set<Integer> connectedTo = Arrays.stream(l[1].split(","))
                    .map(String::trim)
                    .map(Integer::parseInt)
                    .collect(Collectors.toSet());

            connections.computeIfAbsent(id, k -> new
                    HashSet<>()).addAll(connectedTo);
            for (int con : connectedTo) {
                connections.computeIfAbsent(con, k -> new
                        HashSet<>()).add(id);
            }
        }
        System.out.println(connections);
    }

    public int findMiddle() {
        HashMap<Integer, Set<Integer>> grid = copyConnections();

        while (grid.size() > 1) {
            // find the outer edges
            List<Integer> outer = new ArrayList<>();
            Set<Integer> keys = new HashSet<>(grid.keySet());
            for (int key : keys) {
                if (isEdge(grid, key)) {
                    outer.add(key);
                    grid.remove(key);
                }
            }
            for (int key : grid.keySet()) {
                for (int r : outer) {
                    grid.get(key).remove(r);
                }
            }
        }

        return grid.keySet().stream().mapToInt(Integer::intValue).toArray()[0];
    }

    public void buildTheGrid() {
        HashMap<Integer, Set<Integer>> grid = copyConnections();

        int gridSize = (int) Math.sqrt(connections.size());
        System.out.println("Gridsize: " + gridSize);
        int[][] positions = new int[gridSize][gridSize];

        // find the outer edges
        List<Integer> corners = new ArrayList<>();
        Set<Integer> keys = new HashSet<>(grid.keySet());
        for (int key : keys) {
            if (isEdge(grid, key)) {
                if (grid.get(key).size() == 2) {
                    corners.add(key);
                }
            }
        }
        List<Integer> row = new ArrayList<>();
        int start = corners.get(0);
        row.add(start);
        int prev = start;
        boolean next = true;
        while (next) {
            int nextV = grid.get(prev).stream()
                    .filter(v -> !row.contains(v) && isEdge(grid, v))
                    .toList()
                    .getFirst();
            row.add(nextV);
            if (corners.contains(nextV)) {
                next = false;
            }
            prev = nextV;
        }

        for (int rowIndex = 0; rowIndex < gridSize; rowIndex++) {
            positions[rowIndex] = row.stream().mapToInt(Integer::intValue).toArray();

            for (int v : row) {
                grid.remove(v);
                for (int key : grid.keySet()) {
                    grid.get(key).remove(v);
                }
            }

            List<Integer> nextRow = new ArrayList<>();
            for (int c = 0; c < gridSize; c++) {
                // find the value
                int above = row.get(c);
                grid.keySet()
                        .stream()
                        .filter(v -> grid.get(v).size() <= 3 && connections.get(v).contains(above))
                        .findFirst()
                        .ifPresent(nextRow::add);
            }
            row.clear();
            row.addAll(nextRow);
        }

        for (int r = 0; r < gridSize; r++) {
            for (int c = 0; c < gridSize; c++) {
                if (positions[r][c] == 1) {
                    System.out.println("1 - " + "Row: " + r + " Col: " + c);
                }
                if (positions[r][c] == 2) {
                    System.out.println("2 - " + "Row: " + r + " Col: " + c);
                }
                if (positions[r][c] == 3) {
                    System.out.println("3 - " + "Row: " + r + " Col: " + c);
                }
                if (positions[r][c] == 2026) {
                    System.out.println("2026 - " + "Row: " + r + " Col: " + c);
                }
            }
        }

        /*
        The light with ID 1 goes at coordinates 47,30.  Row: 27 Col: 36   +6     +11     25
        The light with ID 2 goes at coordinates 29,59.  Row: 9  Col: 7    -52    -18     25
        The light with ID 3 goes at coordinates 56,35.  Row: 36 Col: 31   -4     +6      25

        row is plus 20
        column is flipped then plus 25 => 66 - col value

        2026 - Row: 11 Col: 26
        11 + 20 = 31
        66 - 26 = 40

        41 - col + 25
        66 - col

         */


    }

    private HashMap<Integer, Set<Integer>> copyConnections() {
        HashMap<Integer, Set<Integer>> copy = new HashMap<>();
        connections.forEach((k, v) -> copy.put(k, new
                HashSet<>(v)));
        return copy;
    }

    private boolean isEdge(Map<Integer, Set<Integer>> grid, int id) {
        return grid.get(id).size() <= 3;
    }

}
