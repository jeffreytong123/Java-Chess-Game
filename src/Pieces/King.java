package Pieces;

import java.util.List;

import Board.Board;
import Board.Move;

public final class King extends Piece {

	public static final int[][] STEPS = {
			{ -1, -1 }, { -1, 0 }, { -1, 1 }, { 0, -1 },
			{ 0, 1 }, { 1, -1 }, { 1, 0 }, { 1, 1 } };

	King(Alliance alliance) {
		super(alliance, PieceType.KING);
	}

	@Override
	public void addPseudoLegalMoves(Board board, int from, List<Move> moves) {
		for (int[] s : STEPS) {
			int row = Board.row(from) + s[0];
			int col = Board.col(from) + s[1];
			if (Board.isOnBoard(row, col)) {
				addStepIfAllowed(board, from, Board.index(row, col), moves);
			}
		}
		addCastlingMoves(board, from, moves);
	}

	/**
	 * Castling needs: the right to castle on that side (king and rook have not moved),
	 * empty squares between them, a king not currently in check, and no attack on
	 * the squares the king passes through or lands on.
	 */
	private void addCastlingMoves(Board board, int from, List<Move> moves) {
		int rank = alliance.backRank();
		if (from != Board.index(rank, 4) || board.isInCheck(alliance)) {
			return;
		}
		Alliance enemy = alliance.opponent();
		Piece ownRook = Piece.of(PieceType.ROOK, alliance);

		if (board.canCastleKingside(alliance)
				&& board.pieceAt(Board.index(rank, 7)) == ownRook
				&& board.pieceAt(Board.index(rank, 5)) == null
				&& board.pieceAt(Board.index(rank, 6)) == null
				&& !board.isSquareAttacked(Board.index(rank, 5), enemy)
				&& !board.isSquareAttacked(Board.index(rank, 6), enemy)) {
			moves.add(new Move(from, Board.index(rank, 6), this, null, Move.Type.CASTLE_KINGSIDE, null));
		}
		if (board.canCastleQueenside(alliance)
				&& board.pieceAt(Board.index(rank, 0)) == ownRook
				&& board.pieceAt(Board.index(rank, 1)) == null
				&& board.pieceAt(Board.index(rank, 2)) == null
				&& board.pieceAt(Board.index(rank, 3)) == null
				&& !board.isSquareAttacked(Board.index(rank, 3), enemy)
				&& !board.isSquareAttacked(Board.index(rank, 2), enemy)) {
			moves.add(new Move(from, Board.index(rank, 2), this, null, Move.Type.CASTLE_QUEENSIDE, null));
		}
	}
}
