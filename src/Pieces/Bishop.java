package Pieces;

public final class Bishop extends SlidingPiece {

	static final int[][] DIRECTIONS = { { -1, -1 }, { -1, 1 }, { 1, -1 }, { 1, 1 } };

	Bishop(Alliance alliance) {
		super(alliance, PieceType.BISHOP);
	}

	@Override
	protected int[][] directions() {
		return DIRECTIONS;
	}
}
