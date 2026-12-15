package Pieces;

import java.util.List;

import Board.Board;
import Board.Move;

/**
 * A chess piece. Pieces do not store their position: the board does. That keeps
 * pieces immutable, so one shared instance of each type and colour is enough.
 */
public abstract class Piece {

	private static final Piece[][] CACHE = new Piece[Alliance.values().length][PieceType.values().length];

	static {
		for (Alliance a : Alliance.values()) {
			CACHE[a.ordinal()][PieceType.PAWN.ordinal()] = new Pawn(a);
			CACHE[a.ordinal()][PieceType.KNIGHT.ordinal()] = new Knight(a);
			CACHE[a.ordinal()][PieceType.BISHOP.ordinal()] = new Bishop(a);
			CACHE[a.ordinal()][PieceType.ROOK.ordinal()] = new Rook(a);
			CACHE[a.ordinal()][PieceType.QUEEN.ordinal()] = new Queen(a);
			CACHE[a.ordinal()][PieceType.KING.ordinal()] = new King(a);
		}
	}

	/** Returns the shared piece of the given type and colour. */
	public static Piece of(PieceType type, Alliance alliance) {
		return CACHE[alliance.ordinal()][type.ordinal()];
	}

	protected final Alliance alliance;
	protected final PieceType type;

	protected Piece(Alliance alliance, PieceType type) {
		this.alliance = alliance;
		this.type = type;
	}

	public Alliance getAlliance() {
		return alliance;
	}

	public PieceType getType() {
		return type;
	}

	/**
	 * Adds every move this piece could make from {@code from} by its own movement
	 * rules. The board later removes moves that would leave the king in check.
	 */
	public abstract void addPseudoLegalMoves(Board board, int from, List<Move> moves);

	/** FEN letter: upper case for White, lower case for Black. */
	public char getFenChar() {
		return alliance == Alliance.WHITE ? Character.toUpperCase(type.getLetter()) : type.getLetter();
	}

	/** Adds a move to {@code to} if it is empty or holds an enemy piece. Returns true if the square was empty. */
	protected boolean addStepIfAllowed(Board board, int from, int to, List<Move> moves) {
		Piece target = board.pieceAt(to);
		if (target == null) {
			moves.add(new Move(from, to, this, null));
			return true;
		}
		if (target.alliance != alliance) {
			moves.add(new Move(from, to, this, target));
		}
		return false;
	}

	@Override
	public String toString() {
		return alliance + " " + type;
	}
}
