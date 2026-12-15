package Pieces;

import java.util.List;

import Board.Board;
import Board.Move;

/** A piece that slides any distance in fixed directions until it is blocked: bishop, rook and queen. */
public abstract class SlidingPiece extends Piece {

	protected SlidingPiece(Alliance alliance, PieceType type) {
		super(alliance, type);
	}

	/** Directions as {row change, column change} pairs. */
	protected abstract int[][] directions();

	@Override
	public void addPseudoLegalMoves(Board board, int from, List<Move> moves) {
		for (int[] d : directions()) {
			int row = Board.row(from) + d[0];
			int col = Board.col(from) + d[1];
			while (Board.isOnBoard(row, col)) {
				if (!addStepIfAllowed(board, from, Board.index(row, col), moves)) {
					break; // blocked by a piece (captured or not)
				}
				row += d[0];
				col += d[1];
			}
		}
	}
}
