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

    public void move(GameMove move) throws MoveOutOfBoardException, MoveFieldParityException {
        validateMove(move);
        List<BoardPosition> fields = move.fields();
        if (Math.abs(fields.get(0).x() - fields.get(1).x()) == 1 && Math.abs(fields.get(0).y() - fields.get(1).y()) == 1) {
            makeOneMove(fields.get(0), fields.get(1));
        } else {
            capturePieces(fields);
        }
    }

    private void makeOneMove(BoardPosition oldPos, BoardPosition newPos) {
        Piece piece = board[oldPos.y()][oldPos.x()];
        board[oldPos.y()][oldPos.x()] = null;
        board[newPos.y()][newPos.x()] = piece;
    }

    private void capturePieces(List<BoardPosition> fields) {
        for (int i = 0; i < fields.size() - 1; i++) {
            capturePiece(fields.get(i), fields.get(i + 1));
        }
    }
    
    private void capturePiece(BoardPosition oldPos, BoardPosition newPos) {
        Piece piece = board[oldPos.y()][oldPos.x()];
        board[oldPos.y()][oldPos.x()] = null;
        BoardPosition between = new BoardPosition((oldPos.x() + newPos.x()) / 2, (oldPos.y() + newPos.y()) / 2);
        board[between.y()][between.x()] = null;
        board[newPos.y()][newPos.x()] = piece;
    }

    public void validateMove(GameMove move) {
        List<BoardPosition> poses = move.fields();
        for (BoardPosition pos : poses) {
            validatePos(pos);
        }
    }

    private void validatePos(BoardPosition p) {
        validateBounds(p);
        if ((p.y() + p.x()) % 2 == (leftBotColor == Color.BLACK ? 0 : 1)) throw new MoveFieldParityException();
    }

    public void validateBounds(BoardPosition position) {
        if (position.x() < 0 || position.x() >= width || position.y() < 0 || position.y() >= width) {
            throw new MoveOutOfBoardException();
        }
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

