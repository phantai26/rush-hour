package hu.nye.progtech.rushhour.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Tests of the small model classes that contain some logic (Vehicle, Board, Direction, Move, Position).
 */
class ModelTest {

    private static final Vehicle CAR_A = new Vehicle('A', new Position(1, 0), 2, Orientation.HORIZONTAL);
    private static final Vehicle TRUCK_C = new Vehicle('C', new Position(0, 2), 3, Orientation.VERTICAL);

    @Test
    void testCellsShouldFollowTheAxisWhenVehicleIsHorizontalOrVertical() {
        // given: CAR_A (horizontal) and TRUCK_C (vertical)

        // when
        List<Position> carCells = CAR_A.cells();
        List<Position> truckCells = TRUCK_C.cells();

        // then
        assertEquals(List.of(new Position(1, 0), new Position(1, 1)), carCells);
        assertEquals(List.of(new Position(0, 2), new Position(1, 2), new Position(2, 2)), truckCells);
    }

    @Test
    void testFrontShouldReturnLeadingCellWhenVehicleMovesInDirection() {
        // given: CAR_A and TRUCK_C

        // when / then
        assertEquals(new Position(1, 1), CAR_A.front(Direction.RIGHT));
        assertEquals(new Position(1, 0), CAR_A.front(Direction.LEFT));
        assertEquals(new Position(2, 2), TRUCK_C.front(Direction.DOWN));
    }

    @Test
    void testCanMoveShouldReturnFalseWhenDirectionIsNotOnTheAxis() {
        // given: CAR_A is horizontal

        // when / then
        assertTrue(CAR_A.canMove(Direction.LEFT));
        assertFalse(CAR_A.canMove(Direction.UP));
    }

    @Test
    void testMovedShouldKeepOriginalUnchangedWhenVehicleIsMoved() {
        // given: CAR_A at b2-a2

        // when
        Vehicle moved = CAR_A.moved(Direction.RIGHT, 2);

        // then: a new object, the original is immutable
        assertEquals(new Position(1, 2), moved.position());
        assertEquals(new Position(1, 0), CAR_A.position());
    }

    @Test
    void testVehicleShouldThrowExceptionWhenTooShort() {
        // given
        Position start = new Position(0, 0);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('X', start, 1, Orientation.VERTICAL));
    }

    @Test
    void testBoardShouldThrowExceptionWhenVehiclesOverlap() {
        // given
        Vehicle crossing = new Vehicle('D', new Position(1, 1), 2, Orientation.VERTICAL);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> Board.of(4, 4, List.of(CAR_A, crossing)));
    }

    @Test
    void testBoardShouldThrowExceptionWhenVehicleIsOutsideOrSizeIsInvalid() {
        // given: TRUCK_C is 3 cells long, a 2-row board is too small for it

        // when / then
        assertThrows(IllegalArgumentException.class, () -> Board.of(2, 4, List.of(TRUCK_C)));
        assertThrows(IllegalArgumentException.class, () -> Board.of(0, 4, List.of()));
    }

    @Test
    void testIsFreeShouldReturnTrueOnlyWhenCellIsOnTheBoardAndEmpty() {
        // given
        Board underTest = Board.of(4, 4, List.of(CAR_A, TRUCK_C));

        // when / then
        assertEquals('A', underTest.symbolAt(new Position(1, 1)));
        assertEquals(Board.EMPTY, underTest.symbolAt(new Position(3, 3)));
        assertTrue(underTest.isFree(new Position(3, 3)));
        assertFalse(underTest.isFree(new Position(0, 2)));
        assertFalse(underTest.isFree(new Position(-1, 0)));
    }

    @Test
    void testWithAndWithoutShouldKeepOriginalUnchangedWhenBoardIsModified() {
        // given
        Board underTest = Board.of(4, 4, List.of(CAR_A));

        // when
        Board moved = underTest.with(CAR_A.moved(Direction.RIGHT, 1));
        Board removed = underTest.without('A');

        // then
        assertEquals(new Position(1, 1), moved.vehicle('A').orElseThrow().position());
        assertTrue(removed.vehicle('A').isEmpty());
        assertEquals(CAR_A, underTest.vehicle('A').orElseThrow());
    }

    @Test
    void testFromTextShouldReturnDirectionWhenTextIsLetterOrWord() {
        // given: user texts in different forms

        // when / then
        assertEquals(Direction.RIGHT, Direction.fromText("r"));
        assertEquals(Direction.UP, Direction.fromText("Up"));
    }

    @Test
    void testFromTextShouldThrowExceptionWhenTextIsNotADirection() {
        // given: an unknown and an empty text

        // when / then
        assertThrows(IllegalArgumentException.class, () -> Direction.fromText("x"));
        assertThrows(IllegalArgumentException.class, () -> Direction.fromText(""));
    }

    @Test
    void testToStringShouldLookLikeUserInputWhenMoveIsPrinted() {
        // given
        Move underTest = new Move('A', Direction.RIGHT, 2);

        // when
        String text = underTest.toString();

        // then
        assertEquals("A R 2", text);
    }

    @Test
    void testMoveShouldThrowExceptionWhenDistanceIsZero() {
        // given: distance 0

        // when / then
        assertThrows(IllegalArgumentException.class, () -> new Move('A', Direction.RIGHT, 0));
    }

    @Test
    void testLabelShouldReturnLetterAndNumberWhenPositionIsGiven() {
        // given
        Position underTest = new Position(0, 2);

        // when
        String label = underTest.label();

        // then
        assertEquals("c1", label);
    }
}
