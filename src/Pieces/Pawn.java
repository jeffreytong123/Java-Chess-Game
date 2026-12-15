package Pieces;

import java.util.List;

import Board.Board;
import Board.Move;

public final class Pawn extends Piece {

	private static final PieceType[] PROMOTIONS = { PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT };

	Pawn(Alliance alliance) {
		super(alliance, PieceType.PAWN);
	}

	@Override
	public void addPseudoLegalMoves(Board board, int from, List<Move> moves) {
		int dir = alliance.pawnDirection();
		int row = Board.row(from);
		int col = Board.col(from);
		int startRow = alliance == Alliance.WHITE ? 6 : 1;

		// One step forward, and two from the starting row, onto empty squares only.
		int oneRow = row + dir;
		if (Board.isOnBoard(oneRow, col) && board.pieceAt(Board.index(oneRow, col)) == null) {
			addPawnMove(from, Board.index(oneRow, col), null, moves);
			int twoRow = row + 2 * dir;
			if (row == startRow && board.pieceAt(Board.index(twoRow, col)) == null) {
				moves.add(new Move(from, Board.index(twoRow, col), this, null, Move.Type.DOUBLE_PAWN_PUSH, null));
			}
		}

		// Diagonal captures, including en passant.
		for (int dc = -1; dc <= 1; dc += 2) {
			int c = col + dc;
			if (!Board.isOnBoard(oneRow, c)) {
				continue;
			}
			int to = Board.index(oneRow, c);
			Piece target = board.pieceAt(to);
			if (target != null && target.alliance != alliance) {
				addPawnMove(from, to, target, moves);
			} else if (to == board.getEnPassantSquare()) {
				Piece passed = board.pieceAt(Board.index(row, c));
				moves.add(new Move(from, to, this, passed, Move.Type.EN_PASSANT, null));
			}
		}
	}

	/** Adds a normal pawn move, or all four promotions if it reaches the last row. */
	private void addPawnMove(int from, int to, Piece captured, List<Move> moves) {
		int lastRow = alliance == Alliance.WHITE ? 0 : 7;
		if (Board.row(to) == lastRow) {
			for (PieceType p : PROMOTIONS) {
				moves.add(new Move(from, to, this, captured, Move.Type.PROMOTION, p));
			}
		} else {
			moves.add(new Move(from, to, this, captured));
		}
	}
}
