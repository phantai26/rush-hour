package hu.nye.progtech.rushhour.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.IntStream;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;

/**
 * Converts a board to / from a simple text grid: one line per row, '.' is an empty
 * cell, a letter is a vehicle. Example (A is horizontal, C is vertical):
 * <pre>
 * ..C.
 * AAC.
 * </pre>
 */
public final class BoardTextFormat {

    private BoardTextFormat() {
    }

    /** Board to text lines. */
    public static List<String> toLines(Board board) {
        return IntStream.range(0, board.rows())
                .mapToObj(row -> rowText(board, row))
                .toList();
    }

    private static String rowText(Board board, int row) {
        StringBuilder line = new StringBuilder();
        for (int col = 0; col < board.cols(); col++) {
            line.append(board.symbolAt(new Position(row, col)));
        }
        return line.toString();
    }

    /**
     * Text lines to board. Blank lines and comment lines (starting with #) are ignored.
     *
     * @param lines the rows of the board
     * @return the board
     * @throws IllegalArgumentException if the text is not a valid board
     */
    public static Board fromLines(List<String> lines) {
        List<String> rows = lines.stream()
                .map(String::strip)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .toList();
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("The board is empty");
        }
        int cols = rows.get(0).length();
        // cells of each vehicle, collected in reading order (so the first one is the top-left)
        Map<Character, List<Position>> cellsById = new TreeMap<>();
        for (int row = 0; row < rows.size(); row++) {
            String line = rows.get(row);
            if (line.length() != cols) {
                throw new IllegalArgumentException("Row " + (row + 1) + " must be " + cols + " characters long");
            }
            for (int col = 0; col < cols; col++) {
                char symbol = line.charAt(col);
                if (symbol == Board.EMPTY) {
                    continue;
                }
                if (!Character.isLetter(symbol)) {
                    throw new IllegalArgumentException("Invalid character '" + symbol + "' in row " + (row + 1));
                }
                cellsById.computeIfAbsent(Character.toUpperCase(symbol), id -> new ArrayList<>())
                        .add(new Position(row, col));
            }
        }
        List<Vehicle> vehicles = cellsById.entrySet().stream()
                .map(entry -> toVehicle(entry.getKey(), entry.getValue()))
                .toList();
        return Board.of(rows.size(), cols, vehicles);
    }

    private static Vehicle toVehicle(char id, List<Position> cells) {
        if (cells.size() < 2) {
            throw new IllegalArgumentException("Vehicle " + id + " must be at least 2 cells long");
        }
        Position first = cells.get(0);
        Orientation orientation = cells.get(1).row() == first.row() ? Orientation.HORIZONTAL : Orientation.VERTICAL;
        Vehicle vehicle = new Vehicle(id, first, cells.size(), orientation);
        // if the cells are not one straight, unbroken line, the rebuilt vehicle will not match them
        if (!vehicle.cells().equals(cells)) {
            throw new IllegalArgumentException("Vehicle " + id + " is not a straight line");
        }
        return vehicle;
    }
}
