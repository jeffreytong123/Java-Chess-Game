package Gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import Board.Board;
import Board.GameStatus;
import Board.Move;
import Pieces.Alliance;

/** The game window: the board, whose turn it is, the move list and game buttons. Run this class to play. */
public final class ChessGame extends JFrame implements BoardPanel.MoveListener {

	private static final long serialVersionUID = 1L;

	private transient Board board = Board.startingPosition();
	private final BoardPanel boardPanel;
	private final JLabel status = new JLabel();
	private final JTextArea moveList = new JTextArea();
	private final JButton undoButton = new JButton("Undo");

	public ChessGame() {
		super("Chess");
		boardPanel = new BoardPanel(board);
		boardPanel.setMoveListener(this);

		status.setFont(status.getFont().deriveFont(Font.BOLD, 18f));
		moveList.setEditable(false);
		moveList.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
		JScrollPane scroll = new JScrollPane(moveList);
		scroll.setBorder(BorderFactory.createTitledBorder("Moves"));

		JButton newGame = new JButton("New game");
		JButton flip = new JButton("Flip board");
		newGame.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				board = Board.startingPosition();
				boardPanel.setBoard(board);
				moveMade();
			}
		});
		undoButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if (board.canUndo()) {
					board.undoMove();
					boardPanel.clearSelection();
					refresh();
				}
			}
		});
		flip.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				boardPanel.flip();
			}
		});
		JPanel buttons = new JPanel(new GridLayout(1, 3, 6, 0));
		buttons.add(newGame);
		buttons.add(undoButton);
		buttons.add(flip);

		JPanel side = new JPanel(new BorderLayout(0, 10));
		side.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
		side.setPreferredSize(new Dimension(340, 640));
		side.add(status, BorderLayout.NORTH);
		side.add(scroll, BorderLayout.CENTER);
		side.add(buttons, BorderLayout.SOUTH);

		add(boardPanel, BorderLayout.CENTER);
		add(side, BorderLayout.EAST);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		pack();
		setLocationRelativeTo(null);
		refresh();
	}

	@Override
	public void moveMade() {
		refresh();
		GameStatus s = board.getStatus();
		if (s.isGameOver()) {
			JOptionPane.showMessageDialog(this, describe(s), "Game over", JOptionPane.INFORMATION_MESSAGE);
		}
	}

	private void refresh() {
		status.setText(describe(board.getStatus()));
		undoButton.setEnabled(board.canUndo());

		List<Move> moves = board.getMoveHistory();
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < moves.size(); i += 2) {
			sb.append(String.format("%3d. %-7s", i / 2 + 1, moves.get(i)));
			if (i + 1 < moves.size()) {
				sb.append(moves.get(i + 1));
			}
			sb.append('\n');
		}
		moveList.setText(sb.toString());
		boardPanel.repaint();
	}

	private String describe(GameStatus s) {
		Alliance toMove = board.getSideToMove();
		switch (s) {
		case CHECKMATE:
			return "Checkmate! " + toMove.opponent() + " wins";
		case STALEMATE:
			return "Stalemate: draw";
		case DRAW_FIFTY_MOVES:
			return "Draw: fifty-move rule";
		case DRAW_INSUFFICIENT_MATERIAL:
			return "Draw: not enough pieces to mate";
		case CHECK:
			return toMove + " to move: check!";
		default:
			return toMove + " to move";
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				new ChessGame().setVisible(true);
			}
		});
	}
}
