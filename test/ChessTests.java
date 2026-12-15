import java.util.List;

import Board.Board;
import Board.GameStatus;
import Board.Move;

/**
 * Checks the rules engine. Run with: java -cp bin:test-bin ChessTests
 *
 * The main check is "perft": counting every possible sequence of moves to a
 * given depth from a position. The correct totals for these positions are
 * published (https://www.chessprogramming.org/Perft_Results), so any mistake in
 * castling, en passant, promotion or check detection changes the count.
 */
public class ChessTests {

	private static int passed = 0;
	private static int failed = 0;

	public static void main(String[] args) {
		perft("Starting position", Board.START_FEN, new long[] { 20, 400, 8902, 197281 });
		perft("Kiwipete (castling, pins, en passant)",
				"r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1", new long[] { 48, 2039, 97862 });
		perft("Endgame (en passant discovered checks)",
				"8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1", new long[] { 14, 191, 2812, 43238 });
		perft("Promotions and checks",
				"r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq - 0 1", new long[] { 6, 264, 9467 });
		perft("Promotion with capture",
				"rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ - 1 8", new long[] { 44, 1486, 62379 });

		Board fools = Board.startingPosition();
		play(fools, "f2f3", "e7e5", "g2g4", "d8h4");
		check("Fool's mate is checkmate", fools.getStatus() == GameStatus.CHECKMATE);

		check("Stalemate is detected",
				Board.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1").getStatus() == GameStatus.STALEMATE);
		check("Check is detected",
				Board.fromFen("4k3/8/8/8/8/8/8/4R1K1 b - - 0 1").getStatus() == GameStatus.CHECK);
		check("King and bishop vs king is a draw",
				Board.fromFen("4k3/8/8/8/8/8/8/2B1K3 w - - 0 1").getStatus() == GameStatus.DRAW_INSUFFICIENT_MATERIAL);
		check("Cannot castle through an attacked square",
				!hasMove(Board.fromFen("4k3/8/8/8/8/8/5r2/4K2R w K - 0 1"), "e1g1"));
		check("Can castle when the path is safe",
				hasMove(Board.fromFen("4k3/8/8/8/8/8/8/4K2R w K - 0 1"), "e1g1"));

		Board ep = Board.startingPosition();
		play(ep, "e2e4", "a7a6", "e4e5", "d7d5");
		check("En passant is offered right after a two-square pawn move", hasMove(ep, "e5d6"));
		play(ep, "e5d6");
		check("En passant removes the passed pawn", ep.pieceAt(Board.squareIndex("d5")) == null);

		Board undo = Board.startingPosition();
		String before = undo.toString();
		play(undo, "e2e4", "e7e5", "g1f3");
		undo.undoMove();
		undo.undoMove();
		undo.undoMove();
		check("Undo restores the starting position", undo.toString().equals(before) && !undo.canUndo());

		System.out.println();
		System.out.println(passed + " passed, " + failed + " failed");
		System.exit(failed == 0 ? 0 : 1);
	}

	private static long countPositions(Board board, int depth) {
		List<Move> moves = board.getLegalMoves();
		if (depth == 1) {
			return moves.size();
		}
		long total = 0;
		for (Move m : moves) {
			board.makeMove(m);
			total += countPositions(board, depth - 1);
			board.undoMove();
		}
		return total;
	}

	private static void perft(String name, String fen, long[] expected) {
		Board board = Board.fromFen(fen);
		for (int depth = 1; depth <= expected.length; depth++) {
			long got = countPositions(board, depth);
			check(String.format("%s, depth %d: %,d positions", name, depth, expected[depth - 1]),
					got == expected[depth - 1], "got " + got);
		}
	}

	private static void play(Board board, String... moves) {
		for (String text : moves) {
			Move found = null;
			for (Move m : board.getLegalMoves()) {
				if (m.toString().equals(text)) {
					found = m;
				}
			}
			if (found == null) {
				throw new IllegalStateException("Illegal move in test: " + text + "\n" + board);
			}
			board.makeMove(found);
		}
	}

	private static boolean hasMove(Board board, String text) {
		for (Move m : board.getLegalMoves()) {
			if (m.toString().equals(text)) {
				return true;
			}
		}
		return false;
	}

	private static void check(String name, boolean ok) {
		check(name, ok, "");
	}

	private static void check(String name, boolean ok, String detail) {
		if (ok) {
			passed++;
			System.out.println("PASS  " + name);
		} else {
			failed++;
			System.out.println("FAIL  " + name + (detail.isEmpty() ? "" : "  (" + detail + ")"));
		}
	}
}
