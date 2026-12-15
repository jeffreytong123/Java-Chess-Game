# Java Chess Game

A complete two-player chess game written in plain Java with a Swing interface. No libraries needed.

![The game after a few opening moves, with the black queen selected and its legal moves shown](docs/screenshot.png)

## Features

- **Every rule of chess:** castling (blocked through or out of check), en passant, promotion to any piece, check, checkmate and stalemate.
- **Draws** by the fifty-move rule and when neither side has enough pieces left to checkmate.
- **Only legal moves are allowed.** Click a piece to see where it can go; moves that would leave your own king in check are never offered.
- **Undo**, **new game** and **flip board**, plus a move list and highlights for the last move and a king in check.

## How to play

Needs a Java JDK, version 8 or newer.

```bash
./run.sh          # macOS / Linux
run.bat           # Windows
```

Or open the folder in Eclipse (it is an Eclipse project) and run `Gui.ChessGame`.

Click one of your pieces, then click a highlighted square. A dot marks an empty square you can move to, and a ring marks a piece you can capture.

## How it works

```
src/
  Pieces/   Piece and its six subclasses. Each piece knows how it moves.
            Bishop, Rook and Queen share SlidingPiece; Knight and King step.
  Board/    Board holds the position and the rules: legal moves, check,
            castling rights, en passant, undo and game status.
            Tile is one square, Move is one move.
  Gui/      ChessGame (the window) and BoardPanel (drawing and clicks).
test/
  ChessTests.java
```

- **Legal moves in two steps.** Each piece lists the moves its movement pattern allows. The board then plays each one, checks whether the mover's own king is attacked, and takes it back. This covers pins, discovered checks and moving into check with one rule.
- **Check detection works backwards from the king.** To see whether a square is attacked, the board looks outward from it for an enemy knight, pawn, king, or a rook, bishop or queen with a clear line. That is much faster than generating every enemy move.
- **Make and undo instead of copying.** Moves change the board in place and keep just enough history to reverse exactly. This makes testing millions of positions fast, and gives the game its Undo button.
- **Pieces don't store a position.** The board knows where everything is, so each piece is immutable and one shared instance per type and colour is enough.

## Tests

```bash
./test.sh
```

The tests use **perft**: counting every possible sequence of moves to a given depth and comparing the total with published results for [standard test positions](https://www.chessprogramming.org/Perft_Results). One wrong rule anywhere changes the count. All 26 checks pass, including over 425,000 positions reached from five test positions, plus targeted tests for checkmate, stalemate, castling through check, en passant and undo.
