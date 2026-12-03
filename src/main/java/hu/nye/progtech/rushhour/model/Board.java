package hu.nye.progtech.rushhour.model;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Immutable N x M game board with its vehicles. Every "change" returns a new board,
 * so an invalid state (overlap, vehicle outside the board) can never exist.
 *
 * @param rows     number of rows (N)
 * @param cols     number of columns (M)
 * @param vehicles vehicles by id
 */
public record Board(int rows, int cols, Map<Character, Vehicle> vehicles) {

    /** Symbol of an empty cell. */
    public static final char EMPTY = '.';

    /** Validates the board and makes a defensive, unmodifiable copy of the map. */
    public Board {
        if (rows < 1 || cols < 1) {
            throw new IllegalArgumentException("Board size must be positive");
        }
        vehicles = Collections.unmodifiableMap(new TreeMap<>(vehicles));
        Set<Position> occupied = new HashSet<>();
        for (Vehicle vehicle : vehicles.values()) {
            for (Position cell : vehicle.cells()) {
                if (!isInside(cell, rows, cols)) {
                    throw new IllegalArgumentException("Vehicle " + vehicle.id() + " is outside the board");
                }
                if (!occupied.add(cell)) {
                    throw new IllegalArgumentException("Vehicle " + vehicle.id() + " overlaps at " + cell.label());
                }
            }
        }
    }

    /** Creates a board from a list of vehicles. */
    public static Board of(int rows, int cols, Collection<Vehicle> vehicles) {
        return new Board(rows, cols, vehicles.stream().collect(Collectors.toMap(Vehicle::id, Function.identity())));
    }

    private static boolean isInside(Position cell, int rows, int cols) {
        return cell.row() >= 0 && cell.row() < rows && cell.col() >= 0 && cell.col() < cols;
    }

    public boolean contains(Position cell) {
        return isInside(cell, rows, cols);
    }

    public Optional<Vehicle> vehicle(char id) {
        return Optional.ofNullable(vehicles.get(id));
    }

    /**
     * Finds the vehicle standing on a cell.
     *
     * @param cell the cell
     * @return the vehicle, or empty if the cell is free
     */
    public Optional<Vehicle> vehicleAt(Position cell) {
        return vehicles.values().stream()
                .filter(vehicle -> vehicle.cells().contains(cell))
                .findFirst();
    }

    /** A cell is free if it is on the board and no vehicle stands on it. */
    public boolean isFree(Position cell) {
        return contains(cell) && vehicleAt(cell).isEmpty();
    }

    /** The vehicle id on the cell, or {@link #EMPTY}. */
    public char symbolAt(Position cell) {
        return vehicleAt(cell).map(Vehicle::id).orElse(EMPTY);
    }

    /** New board where the vehicle with the same id is replaced (or added). */
    public Board with(Vehicle vehicle) {
        Map<Character, Vehicle> copy = new TreeMap<>(vehicles);
        copy.put(vehicle.id(), vehicle);
        return new Board(rows, cols, copy);
    }

    /** New board without the given vehicle (used when a hero car leaves the board). */
    public Board without(char id) {
        Map<Character, Vehicle> copy = new TreeMap<>(vehicles);
        copy.remove(id);
        return new Board(rows, cols, copy);
    }
}
