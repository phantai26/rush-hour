package hu.nye.progtech.rushhour.model;

/**
 * The two players. Each one owns a hero car and must drive it out of the board
 * through its own exit (A: right edge, B: left edge).
 */
public enum Player {
    HUMAN('A', Direction.RIGHT),
    COMPUTER('B', Direction.LEFT);

    private final char heroId;
    private final Direction exitDirection;

    Player(char heroId, Direction exitDirection) {
        this.heroId = heroId;
        this.exitDirection = exitDirection;
    }

    public char heroId() {
        return heroId;
    }

    public Direction exitDirection() {
        return exitDirection;
    }
}
