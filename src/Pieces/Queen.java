package Pieces;

public final class Queen extends SlidingPiece {

	private static final int[][] DIRECTIONS = {
			{ -1, -1 }, { -1, 1 }, { 1, -1 }, { 1, 1 },
			{ -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

	Queen(Alliance alliance) {
		super(alliance, PieceType.QUEEN);
	}

	@Override
	protected int[][] directions() {
		return DIRECTIONS;
	}
}
