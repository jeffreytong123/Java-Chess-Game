package Pieces;

import java.util.List;

import Board.Board;
import Board.Move;

public final class Knight extends Piece {

	public static final int[][] JUMPS = {
			{ -2, -1 }, { -2, 1 }, { -1, -2 }, { -1, 2 },
			{ 1, -2 }, { 1, 2 }, { 2, -1 }, { 2, 1 } };

	Knight(Alliance alliance) {
		super(alliance, PieceType.KNIGHT);
	}

	@Override
	public void addPseudoLegalMoves(Board board, int from, List<Move> moves) {
		for (int[] j : JUMPS) {
			int row = Board.row(from) + j[0];
			int col = Board.col(from) + j[1];
			if (Board.isOnBoard(row, col)) {
				addStepIfAllowed(board, from, Board.index(row, col), moves);
			}
		}
	}
}
