package Pieces;

public final class Rook extends SlidingPiece {

	static final int[][] DIRECTIONS = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

	Rook(Alliance alliance) {
		super(alliance, PieceType.ROOK);
	}

	@Override
	protected int[][] directions() {
		return DIRECTIONS;
	}
}
