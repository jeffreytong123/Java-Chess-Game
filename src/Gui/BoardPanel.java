package Gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

import Board.Board;
import Board.Move;
import Board.Tile;
import Pieces.Alliance;
import Pieces.Piece;
import Pieces.PieceType;

/** Draws the board and turns mouse clicks into moves. */
public class BoardPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	private static final Color LIGHT = new Color(0xEE, 0xD8, 0xB6);
	private static final Color DARK = new Color(0xB2, 0x88, 0x63);
	private static final Color SELECTED = new Color(0x6A, 0x9F, 0xD8, 170);
	private static final Color LAST_MOVE = new Color(0xF6, 0xE2, 0x5C, 120);
	private static final Color CHECK = new Color(0xE0, 0x3C, 0x31, 170);
	private static final Color HINT = new Color(0x20, 0x30, 0x20, 90);

	/** Called after each move so the window can update its status and move list. */
	public interface MoveListener {
		void moveMade();
	}

	private transient Board board;
	private transient MoveListener listener;
	private final Font pieceFont;
	private int selected = -1;
	private transient List<Move> selectedMoves = new ArrayList<Move>();
	private boolean flipped;

	public BoardPanel(Board board) {
		this.board = board;
		this.pieceFont = findPieceFont();
	}

	/** Starts listening for clicks; the listener hears about every move made on the board. */
	public void setMoveListener(MoveListener listener) {
		this.listener = listener;
		setPreferredSize(new Dimension(640, 640));
		addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				handleClick(e.getX(), e.getY());
			}
		});
	}

	public void setBoard(Board board) {
		this.board = board;
		clearSelection();
	}

	public void flip() {
		flipped = !flipped;
		repaint();
	}

	public void clearSelection() {
		selected = -1;
		selectedMoves = new ArrayList<Move>();
		repaint();
	}

	// ----------------------------------------------------------------- input

	private int squareSize() {
		return Math.min(getWidth(), getHeight()) / Board.SIZE;
	}

	/** Converts a screen row/column to a board square, allowing for a flipped board. */
	private int squareAt(int screenRow, int screenCol) {
		return flipped ? Board.index(7 - screenRow, 7 - screenCol) : Board.index(screenRow, screenCol);
	}

	private void handleClick(int x, int y) {
		if (board.getStatus().isGameOver()) {
			return;
		}
		int size = squareSize();
		int screenCol = x / size, screenRow = y / size;
		if (screenRow >= Board.SIZE || screenCol >= Board.SIZE) {
			return;
		}
		int square = squareAt(screenRow, screenCol);

		List<Move> matching = new ArrayList<Move>();
		for (Move m : selectedMoves) {
			if (m.getTo() == square) {
				matching.add(m);
			}
		}
		if (!matching.isEmpty()) {
			Move move = matching.size() == 1 ? matching.get(0) : askPromotion(matching);
			if (move != null) {
				board.makeMove(move);
				clearSelection();
				listener.moveMade();
			}
			return;
		}

		Piece piece = board.pieceAt(square);
		if (piece != null && piece.getAlliance() == board.getSideToMove() && square != selected) {
			selected = square;
			selectedMoves = board.getLegalMovesFrom(square);
		} else {
			selected = -1;
			selectedMoves = new ArrayList<Move>();
		}
		repaint();
	}

	/** A pawn reaching the last row has four possible moves: ask which piece it becomes. */
	private Move askPromotion(List<Move> options) {
		String[] names = new String[options.size()];
		for (int i = 0; i < names.length; i++) {
			names[i] = options.get(i).getPromotion().toString();
		}
		int choice = JOptionPane.showOptionDialog(this, "Promote the pawn to:", "Promotion",
				JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, names, names[0]);
		return choice < 0 ? null : options.get(choice);
	}

	// ----------------------------------------------------------------- drawing

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		int size = squareSize();

		Move last = board.getLastMove();
		int checkedKing = board.isInCheck(board.getSideToMove()) ? board.findKing(board.getSideToMove()) : -1;

		for (int screenRow = 0; screenRow < Board.SIZE; screenRow++) {
			for (int screenCol = 0; screenCol < Board.SIZE; screenCol++) {
				int square = squareAt(screenRow, screenCol);
				int x = screenCol * size, y = screenRow * size;
				boolean light = (Board.row(square) + Board.col(square)) % 2 == 0;
				g2.setColor(light ? LIGHT : DARK);
				g2.fillRect(x, y, size, size);

				if (last != null && (square == last.getFrom() || square == last.getTo())) {
					fill(g2, LAST_MOVE, x, y, size);
				}
				if (square == selected) {
					fill(g2, SELECTED, x, y, size);
				}
				if (square == checkedKing) {
					fill(g2, CHECK, x, y, size);
				}
				drawCoordinates(g2, square, screenRow, screenCol, x, y, size, light);

				Tile tile = board.getTile(square);
				if (tile.isTileOccupied()) {
					drawPiece(g2, tile.getPiece(), x, y, size);
				}
			}
		}
		drawMoveHints(g2, size);
	}

	private static void fill(Graphics2D g2, Color c, int x, int y, int size) {
		g2.setColor(c);
		g2.fillRect(x, y, size, size);
	}

	private void drawCoordinates(Graphics2D g2, int square, int screenRow, int screenCol, int x, int y, int size,
			boolean light) {
		g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(10, size / 7)));
		g2.setColor(light ? DARK : LIGHT);
		if (screenCol == 0) {
			g2.drawString(String.valueOf(Board.SIZE - Board.row(square)), x + 3, y + size / 6 + 2);
		}
		if (screenRow == Board.SIZE - 1) {
			g2.drawString(String.valueOf((char) ('a' + Board.col(square))), x + size - size / 7 - 2, y + size - 4);
		}
	}

	private void drawMoveHints(Graphics2D g2, int size) {
		g2.setColor(HINT);
		for (Move m : selectedMoves) {
			int r = Board.row(m.getTo()), c = Board.col(m.getTo());
			int screenRow = flipped ? 7 - r : r, screenCol = flipped ? 7 - c : c;
			int x = screenCol * size, y = screenRow * size;
			if (board.pieceAt(m.getTo()) != null) {
				g2.setStroke(new BasicStroke(size / 12f));
				g2.drawOval(x + size / 16, y + size / 16, size - size / 8, size - size / 8);
			} else {
				int d = size / 3;
				g2.fillOval(x + (size - d) / 2, y + (size - d) / 2, d, d);
			}
		}
	}

	/** Draws the piece symbol filled in its side's colour with a contrasting outline. */
	private void drawPiece(Graphics2D g2, Piece piece, int x, int y, int size) {
		boolean white = piece.getAlliance() == Alliance.WHITE;
		if (pieceFont == null) {
			drawLetter(g2, piece, x, y, size, white);
			return;
		}
		Font font = pieceFont.deriveFont((float) (size * 0.78));
		GlyphVector gv = font.createGlyphVector(g2.getFontRenderContext(), String.valueOf(piece.getType().getSymbol()));
		Shape shape = gv.getOutline();
		Rectangle2D b = shape.getBounds2D();
		AffineTransform at = AffineTransform.getTranslateInstance(
				x + (size - b.getWidth()) / 2 - b.getX(), y + (size - b.getHeight()) / 2 - b.getY());
		Shape placed = at.createTransformedShape(shape);
		g2.setColor(white ? Color.WHITE : new Color(0x22, 0x22, 0x22));
		g2.fill(placed);
		g2.setStroke(new BasicStroke(Math.max(1f, size / 50f)));
		g2.setColor(white ? new Color(0x22, 0x22, 0x22) : new Color(0x55, 0x55, 0x55));
		g2.draw(placed);
	}

	/** Fallback when no installed font has chess symbols: a letter in a circle. */
	private static void drawLetter(Graphics2D g2, Piece piece, int x, int y, int size, boolean white) {
		int d = size * 3 / 4;
		g2.setColor(white ? Color.WHITE : new Color(0x22, 0x22, 0x22));
		g2.fillOval(x + (size - d) / 2, y + (size - d) / 2, d, d);
		g2.setColor(white ? Color.BLACK : Color.WHITE);
		g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size / 2));
		String s = piece.getType() == PieceType.KNIGHT ? "N" : String.valueOf(Character.toUpperCase(piece.getType().getLetter()));
		int w = g2.getFontMetrics().stringWidth(s);
		g2.drawString(s, x + (size - w) / 2, y + size / 2 + size / 6);
	}

	/** Finds an installed font that can draw the chess symbols, or null if none can. */
	private static Font findPieceFont() {
		String[] preferred = { "Segoe UI Symbol", "DejaVu Sans", "Noto Sans Symbols 2", "Arial Unicode MS",
				"Apple Symbols", "FreeSerif", Font.SERIF, Font.SANS_SERIF };
		for (String name : preferred) {
			Font f = new Font(name, Font.PLAIN, 48);
			if (fontExists(name) && f.canDisplay('♚')) {
				return f;
			}
		}
		Font f = new Font(Font.DIALOG, Font.PLAIN, 48);
		return f.canDisplay('♚') ? f : null;
	}

	private static boolean fontExists(String name) {
		if (name.equals(Font.SERIF) || name.equals(Font.SANS_SERIF)) {
			return true;
		}
		for (String family : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
			if (family.equalsIgnoreCase(name)) {
				return true;
			}
		}
		return false;
	}
}
