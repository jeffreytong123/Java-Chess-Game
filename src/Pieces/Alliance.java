package Pieces;

/** The two sides in a game of chess. */
public enum Alliance {
	WHITE, BLACK;

	public Alliance opponent() {
		return this == WHITE ? BLACK : WHITE;
	}

	/** Row direction a pawn of this colour moves in. Row 0 is Black's back rank. */
	public int pawnDirection() {
		return this == WHITE ? -1 : 1;
	}

	/** The row this side's king and rooks start on. */
	public int backRank() {
		return this == WHITE ? 7 : 0;
	}

	@Override
	public String toString() {
		return this == WHITE ? "White" : "Black";
	}
}
