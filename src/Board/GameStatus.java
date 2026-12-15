package Board;

public enum GameStatus {
	IN_PROGRESS(false),
	CHECK(false),
	CHECKMATE(true),
	STALEMATE(true),
	DRAW_FIFTY_MOVES(true),
	DRAW_INSUFFICIENT_MATERIAL(true);

	private final boolean gameOver;

	GameStatus(boolean gameOver) {
		this.gameOver = gameOver;
	}

	public boolean isGameOver() {
		return gameOver;
	}
}
