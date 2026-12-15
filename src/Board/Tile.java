package Board;

import Pieces.Piece;

/**
 * One of the 64 squares on the board, numbered 0 (a8, top left) to 63 (h1, bottom right).
 * A tile is either empty or holds a piece.
 */
public abstract class Tile {

	private static final EmptyTile[] EMPTY_TILES = new EmptyTile[Board.NUM_TILES];

	static {
		for (int i = 0; i < Board.NUM_TILES; i++) {
			EMPTY_TILES[i] = new EmptyTile(i);
		}
	}

	protected final int tileCoordinate;

	Tile(int tileCoordinate) {
		this.tileCoordinate = tileCoordinate;
	}

	/** Returns a tile for the given square: empty if {@code piece} is null. */
	public static Tile create(int tileCoordinate, Piece piece) {
		return piece == null ? EMPTY_TILES[tileCoordinate] : new OccupiedTile(tileCoordinate, piece);
	}

	public int getTileCoordinate() {
		return tileCoordinate;
	}

	public abstract boolean isTileOccupied();

	public abstract Piece getPiece();

	public static final class EmptyTile extends Tile {

		EmptyTile(int coordinate) {
			super(coordinate);
		}

		@Override
		public boolean isTileOccupied() {
			return false;
		}

		@Override
		public Piece getPiece() {
			return null;
		}

		@Override
		public String toString() {
			return "-";
		}
	}

	public static final class OccupiedTile extends Tile {

		private final Piece pieceOnTile;

		OccupiedTile(int tileCoordinate, Piece pieceOnTile) {
			super(tileCoordinate);
			this.pieceOnTile = pieceOnTile;
		}

		@Override
		public boolean isTileOccupied() {
			return true;
		}

		@Override
		public Piece getPiece() {
			return pieceOnTile;
		}

		@Override
		public String toString() {
			return String.valueOf(pieceOnTile.getFenChar());
		}
	}
}
