package pl.warcaby.common.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import pl.warcaby.client.exception.BoardFieldEmptyException;
import pl.warcaby.client.exception.MoveFieldParityException;
import pl.warcaby.client.exception.MoveOutOfBoardException;

public class Board {
    private final Color leftBotColor;
    private final int width;
    private final Piece[][] board;
    private final int piecesCount;

    public Board(Color leftBotColor, int width, int piecesCount) {
        this.leftBotColor = leftBotColor;
        this.width = width;
        this.piecesCount = piecesCount;
        this.board = initiateBoard(width);
    }

    private Board(Board source) {
        this.leftBotColor = source.leftBotColor;
        this.width = source.width;
        this.piecesCount = source.piecesCount;
        this.board = new Piece[width][];
        for (int row = 0; row < width; row++) {
            board[row] = source.board[row].clone();
        }
    }

    public static Board standardCheckerBoard() {
        return new Board(Color.BLACK, 8, 12);
    }

    public Optional<Piece> getPiece(int x, int y) {
        return Optional.ofNullable(board[y][x]);
    }

    public Optional<Piece> getPiece(BoardPosition pos) {
        return Optional.ofNullable(board[pos.y()][pos.x()]);
    }

    public Board copy() {
        return new Board(this);
    }

    public int move(BoardPosition oldBoardPos, BoardPosition newBoardPos) throws MoveOutOfBoardException, MoveFieldParityException {
        validateMove(newBoardPos);
        return capturePieces(oldBoardPos, newBoardPos);
    }

    public int move(List<BoardPosition> moves) throws MoveOutOfBoardException, MoveFieldParityException {
        int sum = 0;
        var firstMove = moves.getFirst();
        var first = board[firstMove.y()][firstMove.x()];
        BoardPosition prev = null;

        for (var m : moves) {
            validateMove(m);
            if (prev != null)
                sum += capturePieces(prev, m);
            else if (board[m.y()][m.x()] == null) throw new BoardFieldEmptyException();
            prev = m;
        }

        var last = moves.getLast();

        board[last.y()][last.x()] = first;
        board[firstMove.y()][firstMove.x()] = null;

        return sum;
    }


    private void validateMove(BoardPosition p) {
        validateBounds(p);
        if ((p.y() + p.x()) % 2 == (leftBotColor == Color.BLACK ? 0 : 1)) throw new MoveFieldParityException();
    }

    public void validateBounds(BoardPosition position) {
        if (position.x() < 0 || position.x() >= width || position.y() < 0 || position.y() >= width) {
            throw new MoveOutOfBoardException();
        }
    }

    private int capturePieces(BoardPosition oldPos, BoardPosition newPos) {
        int counter = 0;
        List<BoardPosition> bestPath = findBestPath(oldPos, newPos);
        BoardPosition previous = bestPath.getFirst();
        for (int i = 1; i < bestPath.size(); i++) {
            BoardPosition curr = bestPath.get(i);
            BoardPosition between = new BoardPosition((previous.x() + curr.x() + 1) / 2, (previous.y() + curr.y() + 1) / 2);
            if (board[between.y()][between.x()] == null) continue;

            board[between.y()][between.x()] = null;
            counter++;
        }
        return counter;
    }

    private List<BoardPosition> findBestPath(BoardPosition oldPos, BoardPosition newPos) {
        // more complex algorithm in future, right now only support single captures
        return List.of(oldPos, newPos);
    }

    private Piece[][] initiateBoard(int width) {
        int piecesH = piecesCount * 2 / width;
        Color opposite = leftBotColor.opposite();
        Piece[][] pcs = new Piece[width][width];

        for (int i = width - 1; i >= (width - piecesH); i--) {
            for (int j = (i + 1) % 2; j < width; j += 2)
                pcs[i][j] = new Piece(opposite, false);
        }
        for (int i = 0; i < piecesH; i++) {
            for (int j = (i + 1) % 2; j < width; j += 2)
                pcs[i][j] = new Piece(leftBotColor, false);
        }
        return pcs;
    }


    @Override
    public String toString() {
        return "Board{" + Arrays.deepToString(board) + '}';
    }

    public Piece[][] getBoard() {
        return board;
    }

    public Color getLeftBotColor() {
        return leftBotColor;
    }

    public int getWidth() {
        return width;
    }
}

