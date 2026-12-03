package day03;

import utils.FileReader;

import java.util.*;

public class Day03 {

    final char[][] grid;
    final List<List<Integer>> trees = new ArrayList<>();
    final List<Position> positions = new ArrayList<>();
    final Set<Position> treeSet = new HashSet<>();

    public Day03(String filename) {
        grid = FileReader.readFileToCharGrid(filename);

        for (int i=0; i< grid.length; i++) {
            trees.add(new ArrayList<>());
        }

        for (int row = 0; row < grid.length; row++) {
            for (int col=0; col < grid[0].length; col++) {
                if (grid[row][col] == '#') {
                    trees.get(row).add(col);
                    positions.add(new Position(row, col));
                    treeSet.add(new Position(row, col));
                }
            }
        }

        System.out.println(trees);
    }

    public int countSquares() {

        // for each tree in a row,
        // check if there is also a tree at the bottom left and bottom right positions

        int count = 0;

        for (int row = 0; row<trees.size(); row++) {

            List<Integer> treesInRow = trees.get(row);

            if (treesInRow.size() < 2) {
                continue;
            }

            for (int t = 0; t < treesInRow.size(); t++) {
                for (int c = t + 1; c < treesInRow.size(); c++) {

                    int t1 = treesInRow.get(t);
                    int t2 = treesInRow.get(c);

                    int squareSize = t2 - t1;

                    if (squareSize + row >= trees.size()) {
                        continue;
                    }

                    if (trees.get(squareSize + row).contains(t1) && trees.get(squareSize + row).contains(t2)) {
                        count++;
                    }

                }

            }
        }

        return count;

    }

    public int findSquares() {
        int totalSquareSides = 0;

        // for each pair of trees, check if there is a tree in the other positions to complete the square
        // compare every tree against each other
        for (Position tree1 : treeSet) {
            for (Position tree2 : treeSet) {
                if (tree1.equals(tree2)) {
                    // skip comparing the same tree against itself
                    continue;
                }

                int dRow = tree2.row() - tree1.row();
                int dCol = tree2.column() - tree1.column();

                /*
                For each pair of trees, check for the other corners by checking 90 degrees from each tree
                Turning 90 gives (dCol, -dRow)
                corners are t1 => (0,1) and t2 => (1,4) and t3 => (3,0) and t4 => (4,3)
                t1 => (0,1)
                t2 => (1,4)
                dRow = 1, dCol = 3
                t3 = (t1.row + dCol, t1.col - dRow) => (0+3, 1-1) = (3,0)
                t4 = (t2.row + dCol, t2.col - dRow) => (1+3, 4-1) = (4,3)
                 */

                Position t3 = new Position(tree1.row() + dCol, tree1.column() - dRow);
                Position t4 = new Position(tree2.row() + dCol, tree2.column() - dRow);

                if (treeSet.contains(t3) && treeSet.contains(t4)) {
                    totalSquareSides++;
                }

                /* A nice idea but not working in practice
                    // Euclidean distance between trees
                    int dRow = tree2.row() - tree1.row();
                    int dCol = tree2.column() - tree1.column();
                    int distSq = dRow * dRow + dCol * dCol;

                    counters.merge(distSq, 1, Integer::sum);
                 */

            }

        }

        // divide by 4 as you will find every side 4 times
        return totalSquareSides / 4;

    }


}

record Position(int row, int column) {}
