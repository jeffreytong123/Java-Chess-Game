package Board;

import Pieces.Piece;
import Pieces.PieceType;

/** A single move: which piece goes from where to where, and anything special about it. */
public final class Move {

	public enum Type {
		NORMAL, DOUBLE_PAWN_PUSH, EN_PASSANT, CASTLE_KINGSIDE, CASTLE_QUEENSIDE, PROMOTION
	}

	private final int from;
	private final int to;
	private final Piece piece;
	private final Piece captured;
	private final Type type;
	private final PieceType promotion;

	public Move(int from, int to, Piece piece, Piece captured) {
		this(from, to, piece, captured, Type.NORMAL, null);
	}

	public Move(int from, int to, Piece piece, Piece captured, Type type, PieceType promotion) {
		this.from = from;
		this.to = to;
		this.piece = piece;
		this.captured = captured;
		this.type = type;
		this.promotion = promotion;
	}

	public int getFrom() {
		return from;
	}

	public int getTo() {
		return to;
	}

	public Piece getPiece() {
		return piece;
	}

	/** The piece taken by this move, or null. For en passant, the pawn that was passed. */
	public Piece getCaptured() {
		return captured;
	}

	public Type getType() {
		return type;
	}

	/** The piece a pawn becomes, or null if this is not a promotion. */
	public PieceType getPromotion() {
		return promotion;
	}

	public boolean isCapture() {
		return captured != null;
	}

	/** Long algebraic notation, e.g. "e2e4" or "e7e8q". */
	@Override
	public String toString() {
		String s = Board.squareName(from) + Board.squareName(to);
		return promotion == null ? s : s + promotion.getLetter();
	}
}
