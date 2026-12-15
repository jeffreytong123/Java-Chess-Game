package Board;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

import Pieces.Alliance;
import Pieces.Bishop;
import Pieces.King;
import Pieces.Knight;
import Pieces.Piece;
import Pieces.PieceType;

/**
 * The state of a chess game: where every piece is, whose turn it is, and the
 * history needed for castling, en passant, the fifty-move rule and undo.
 *
 * Squares are numbered 0 to 63, row by row from a8 (0) to h1 (63), so row 0 is
 * Black's back rank and row 7 is White's.
 */
public final class Board {

	public static final int SIZE = 8;
	public static final int NUM_TILES = 64;
	public static final String START_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

	private final Piece[] squares = new Piece[NUM_TILES];
	private Alliance sideToMove = Alliance.WHITE;
	private boolean whiteKingside, whiteQueenside, blackKingside, blackQueenside;
	private int enPassantSquare = -1;
	private int halfmoveClock;
	private int fullmoveNumber = 1;
	private final Deque<Undo> history = new ArrayDeque<Undo>();

	/** What makeMove changes that cannot be worked out again from the move itself. */
	private static final class Undo {
		final Move move;
		final boolean wk, wq, bk, bq;
		final int enPassantSquare, halfmoveClock, fullmoveNumber;

		Undo(Move move, Board b) {
			this.move = move;
			this.wk = b.whiteKingside;
			this.wq = b.whiteQueenside;
			this.bk = b.blackKingside;
			this.bq = b.blackQueenside;
			this.enPassantSquare = b.enPassantSquare;
			this.halfmoveClock = b.halfmoveClock;
			this.fullmoveNumber = b.fullmoveNumber;
		}
	}

	private Board() {
	}

	public static Board startingPosition() {
		return fromFen(START_FEN);
	}

	/** Builds a board from a FEN string, the standard text format for a chess position. */
	public static Board fromFen(String fen) {
		String[] parts = fen.trim().split("\\s+");
		Board b = new Board();
		int row = 0, col = 0;
		for (char c : parts[0].toCharArray()) {
			if (c == '/') {
				row++;
				col = 0;
			} else if (Character.isDigit(c)) {
				col += c - '0';
			} else {
				Alliance a = Character.isUpperCase(c) ? Alliance.WHITE : Alliance.BLACK;
				b.squares[index(row, col++)] = Piece.of(PieceType.fromLetter(c), a);
			}
		}
		b.sideToMove = parts.length > 1 && parts[1].equals("b") ? Alliance.BLACK : Alliance.WHITE;
		String castling = parts.length > 2 ? parts[2] : "-";
		b.whiteKingside = castling.indexOf('K') >= 0;
		b.whiteQueenside = castling.indexOf('Q') >= 0;
		b.blackKingside = castling.indexOf('k') >= 0;
		b.blackQueenside = castling.indexOf('q') >= 0;
		b.enPassantSquare = parts.length > 3 && !parts[3].equals("-") ? squareIndex(parts[3]) : -1;
		b.halfmoveClock = parts.length > 4 ? Integer.parseInt(parts[4]) : 0;
		b.fullmoveNumber = parts.length > 5 ? Integer.parseInt(parts[5]) : 1;
		return b;
	}

	// ----------------------------------------------------------------- coordinates

	public static int index(int row, int col) {
		return row * SIZE + col;
	}

	public static int row(int index) {
		return index / SIZE;
	}

	public static int col(int index) {
		return index % SIZE;
	}

	public static boolean isOnBoard(int row, int col) {
		return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
	}

	/** Square name such as "e4". */
	public static String squareName(int index) {
		return "" + (char) ('a' + col(index)) + (SIZE - row(index));
	}

	public static int squareIndex(String name) {
		return index(SIZE - (name.charAt(1) - '0'), name.charAt(0) - 'a');
	}

	// ----------------------------------------------------------------- queries

	public Piece pieceAt(int index) {
		return squares[index];
	}

	public Tile getTile(int index) {
		return Tile.create(index, squares[index]);
	}

	public Alliance getSideToMove() {
		return sideToMove;
	}

	public int getEnPassantSquare() {
		return enPassantSquare;
	}

	public boolean canCastleKingside(Alliance a) {
		return a == Alliance.WHITE ? whiteKingside : blackKingside;
	}

	public boolean canCastleQueenside(Alliance a) {
		return a == Alliance.WHITE ? whiteQueenside : blackQueenside;
	}

	public int getFullmoveNumber() {
		return fullmoveNumber;
	}

	/** Moves played so far, oldest first. */
	public List<Move> getMoveHistory() {
		List<Move> moves = new ArrayList<Move>();
		for (Undo u : history) {
			moves.add(u.move);
		}
		Collections.reverse(moves);
		return moves;
	}

	public Move getLastMove() {
		return history.isEmpty() ? null : history.peek().move;
	}

	public int findKing(Alliance a) {
		Piece king = Piece.of(PieceType.KING, a);
		for (int i = 0; i < NUM_TILES; i++) {
			if (squares[i] == king) {
				return i;
			}
		}
		throw new IllegalStateException(a + " has no king");
	}

	public boolean isInCheck(Alliance a) {
		return isSquareAttacked(findKing(a), a.opponent());
	}

	/** True if any piece of {@code attacker} attacks the given square. */
	public boolean isSquareAttacked(int square, Alliance attacker) {
		int r = row(square), c = col(square);

		// Pawns attack diagonally forward, so look one row behind the square from their point of view.
		int pawnRow = r - attacker.pawnDirection();
		Piece pawn = Piece.of(PieceType.PAWN, attacker);
		for (int dc = -1; dc <= 1; dc += 2) {
			if (isOnBoard(pawnRow, c + dc) && squares[index(pawnRow, c + dc)] == pawn) {
				return true;
			}
		}
		if (attackedByStep(r, c, Knight.JUMPS, Piece.of(PieceType.KNIGHT, attacker))
				|| attackedByStep(r, c, King.STEPS, Piece.of(PieceType.KING, attacker))) {
			return true;
		}
		Piece queen = Piece.of(PieceType.QUEEN, attacker);
		return attackedBySlide(r, c, ROOK_DIRECTIONS, Piece.of(PieceType.ROOK, attacker), queen)
				|| attackedBySlide(r, c, BISHOP_DIRECTIONS, Piece.of(PieceType.BISHOP, attacker), queen);
	}

	private static final int[][] ROOK_DIRECTIONS = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };
	private static final int[][] BISHOP_DIRECTIONS = { { -1, -1 }, { -1, 1 }, { 1, -1 }, { 1, 1 } };

	private boolean attackedByStep(int r, int c, int[][] steps, Piece piece) {
		for (int[] s : steps) {
			if (isOnBoard(r + s[0], c + s[1]) && squares[index(r + s[0], c + s[1])] == piece) {
				return true;
			}
		}
		return false;
	}

	private boolean attackedBySlide(int r, int c, int[][] dirs, Piece slider, Piece queen) {
		for (int[] d : dirs) {
			int rr = r + d[0], cc = c + d[1];
			while (isOnBoard(rr, cc)) {
				Piece p = squares[index(rr, cc)];
				if (p != null) {
					if (p == slider || p == queen) {
						return true;
					}
					break;
				}
				rr += d[0];
				cc += d[1];
			}
		}
		return false;
	}

	// ----------------------------------------------------------------- move generation

	/** Every move the side to move can legally make. */
	public List<Move> getLegalMoves() {
		List<Move> pseudo = new ArrayList<Move>();
		for (int i = 0; i < NUM_TILES; i++) {
			Piece p = squares[i];
			if (p != null && p.getAlliance() == sideToMove) {
				p.addPseudoLegalMoves(this, i, pseudo);
			}
		}
		Alliance mover = sideToMove;
		List<Move> legal = new ArrayList<Move>(pseudo.size());
		for (Move m : pseudo) {
			makeMove(m);
			if (!isInCheck(mover)) {
				legal.add(m);
			}
			undoMove();
		}
		return legal;
	}

	/** Legal moves of the piece on one square. */
	public List<Move> getLegalMovesFrom(int square) {
		List<Move> result = new ArrayList<Move>();
		for (Move m : getLegalMoves()) {
			if (m.getFrom() == square) {
				result.add(m);
			}
		}
		return result;
	}

	public GameStatus getStatus() {
		boolean inCheck = isInCheck(sideToMove);
		if (getLegalMoves().isEmpty()) {
			return inCheck ? GameStatus.CHECKMATE : GameStatus.STALEMATE;
		}
		if (halfmoveClock >= 100) {
			return GameStatus.DRAW_FIFTY_MOVES;
		}
		if (hasInsufficientMaterial()) {
			return GameStatus.DRAW_INSUFFICIENT_MATERIAL;
		}
		return inCheck ? GameStatus.CHECK : GameStatus.IN_PROGRESS;
	}

	/** Neither side can ever checkmate: kings alone, or kings plus a single knight or bishop. */
	private boolean hasInsufficientMaterial() {
		int minorPieces = 0;
		for (Piece p : squares) {
			if (p == null || p.getType() == PieceType.KING) {
				continue;
			}
			if (p instanceof Knight || p instanceof Bishop) {
				minorPieces++;
			} else {
				return false; // a pawn, rook or queen can still force mate
			}
		}
		return minorPieces <= 1;
	}

	// ----------------------------------------------------------------- making moves

	public void makeMove(Move move) {
		history.push(new Undo(move, this));
		int from = move.getFrom(), to = move.getTo();
		Piece piece = move.getPiece();
		Alliance mover = piece.getAlliance();

		squares[from] = null;
		switch (move.getType()) {
		case EN_PASSANT:
			squares[index(row(from), col(to))] = null;
			squares[to] = piece;
			break;
		case CASTLE_KINGSIDE:
			squares[to] = piece;
			moveRook(row(from), 7, 5);
			break;
		case CASTLE_QUEENSIDE:
			squares[to] = piece;
			moveRook(row(from), 0, 3);
			break;
		case PROMOTION:
			squares[to] = Piece.of(move.getPromotion(), mover);
			break;
		default:
			squares[to] = piece;
		}

		enPassantSquare = move.getType() == Move.Type.DOUBLE_PAWN_PUSH ? (from + to) / 2 : -1;
		loseCastlingRights(from);
		loseCastlingRights(to);
		halfmoveClock = (piece.getType() == PieceType.PAWN || move.isCapture()) ? 0 : halfmoveClock + 1;
		if (mover == Alliance.BLACK) {
			fullmoveNumber++;
		}
		sideToMove = mover.opponent();
	}

	/** Takes back the last move. */
	public void undoMove() {
		Undo u = history.pop();
		Move move = u.move;
		int from = move.getFrom(), to = move.getTo();

		squares[from] = move.getPiece();
		squares[to] = null;
		switch (move.getType()) {
		case EN_PASSANT:
			squares[index(row(from), col(to))] = move.getCaptured();
			break;
		case CASTLE_KINGSIDE:
			moveRook(row(from), 5, 7);
			break;
		case CASTLE_QUEENSIDE:
			moveRook(row(from), 3, 0);
			break;
		default:
			squares[to] = move.getCaptured();
		}

		whiteKingside = u.wk;
		whiteQueenside = u.wq;
		blackKingside = u.bk;
		blackQueenside = u.bq;
		enPassantSquare = u.enPassantSquare;
		halfmoveClock = u.halfmoveClock;
		fullmoveNumber = u.fullmoveNumber;
		sideToMove = move.getPiece().getAlliance();
	}

	public boolean canUndo() {
		return !history.isEmpty();
	}

	private void moveRook(int row, int fromCol, int toCol) {
		squares[index(row, toCol)] = squares[index(row, fromCol)];
		squares[index(row, fromCol)] = null;
	}

	/** Any move from or to a king or rook home square ends castling on that side. */
	private void loseCastlingRights(int square) {
		switch (square) {
		case 60: whiteKingside = false; whiteQueenside = false; break; // e1
		case 63: whiteKingside = false; break;                         // h1
		case 56: whiteQueenside = false; break;                        // a1
		case 4:  blackKingside = false; blackQueenside = false; break; // e8
		case 7:  blackKingside = false; break;                         // h8
		case 0:  blackQueenside = false; break;                        // a8
		default: break;
		}
	}

	/** Text picture of the board, White at the bottom. */
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		for (int r = 0; r < SIZE; r++) {
			sb.append(SIZE - r).append(' ');
			for (int c = 0; c < SIZE; c++) {
				sb.append(getTile(index(r, c))).append(' ');
			}
			sb.append('\n');
		}
		return sb.append("  a b c d e f g h\n").toString();
	}
}
