package Pieces;

/** The six kinds of chess piece, with their FEN letter and Unicode symbol. */
public enum PieceType {
	PAWN('p', '♟'),
	KNIGHT('n', '♞'),
	BISHOP('b', '♝'),
	ROOK('r', '♜'),
	QUEEN('q', '♛'),
	KING('k', '♚');

	private final char letter;
	private final char symbol;

	PieceType(char letter, char symbol) {
		this.letter = letter;
		this.symbol = symbol;
	}

	/** Lower-case letter used in FEN and move notation, e.g. 'n' for knight. */
	public char getLetter() {
		return letter;
	}

	/** Solid Unicode chess symbol; the board colours it for each side. */
	public char getSymbol() {
		return symbol;
	}

	public static PieceType fromLetter(char c) {
		char lower = Character.toLowerCase(c);
		for (PieceType t : values()) {
			if (t.letter == lower) {
				return t;
			}
		}
		throw new IllegalArgumentException("Unknown piece letter: " + c);
	}

	@Override
	public String toString() {
		String n = name();
		return n.charAt(0) + n.substring(1).toLowerCase();
	}
}
