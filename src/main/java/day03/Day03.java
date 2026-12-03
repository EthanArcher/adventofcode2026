package day03;

import utils.FileReader;

import java.util.*;

public class Day03 {

    final Set<Position> treeSet = new HashSet<>();

    public Day03(String filename) {
        char[][] grid = FileReader.readFileToCharGrid(filename);

        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[0].length; col++) {
                if (grid[row][col] == '#') {
                    treeSet.add(new Position(row, col));
                }
            }
        }
    }

    public int findSquares(boolean gridAlignedSquaresOnly) {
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

                // if you only want squares that are in-line either dRow is 0 or dCol is 0
                if (gridAlignedSquaresOnly && dRow != 0 && dCol != 0) {
                    continue;
                }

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
            }
        }

        // divide by 4 as you will find every square 4 times (once per side)
        return totalSquareSides / 4;

    }
}

record Position(int row, int column) {}
