package pl.warcaby.model;

import pl.warcaby.exception.BoardFieldEmptyException;
import pl.warcaby.exception.MoveFieldParityException;
import pl.warcaby.exception.MoveOutOfBoardException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class Board {
    private final Color leftBotColor;
    private final int width;
    private final Piece[][] board;
    private final int piecesCount;
    private static final List<String> letters = getAlphabetLetters(24);

    public Board(Color leftBotColor, int width, int piecesCount) {
        this.leftBotColor = leftBotColor;
        this.width = width;
        this.piecesCount = piecesCount;
        this.board = initiateBoard(width);
    }

    public Optional<Piece> getPiece(int x, int y) {
        return Optional.ofNullable(board[y][x]);
    }

    public Optional<Piece> getPiece(BoardPosition pos) {
        int y = letters.indexOf(pos.y());
        return Optional.ofNullable(board[y][pos.x()]);
    }

    public int move(BoardPosition oldBoardPos, BoardPosition newBoardPos) throws MoveOutOfBoardException, MoveFieldParityException {
        Pos oldPos = Pos.from(oldBoardPos);
        Pos newPos = Pos.from(newBoardPos);
        validateMove(newPos);
        return capturePieces(oldPos, newPos);
    }

    private void validateMove(Pos p) {
        if (p.y() >= width || p.x() >= width || p.y() < 0 || p.x() < 0) throw new MoveOutOfBoardException();
        if(board[p.y()][p.x()] == null) throw new BoardFieldEmptyException();
        if (p.y() + p.x() % 2 == (leftBotColor == Color.BLACK ? 0 : 1)) throw new MoveFieldParityException();
    }

    private int capturePieces(Pos oldPos, Pos newPos) {
        int counter = 0;
        List<Pos> bestPath = findBestPath(oldPos, newPos);
        Pos previous = bestPath.getFirst();
        for (int i = 1; i < bestPath.size(); i++) {
            Pos curr = bestPath.get(i);
            Pos between = new Pos((previous.x() + curr.x()) / 2, (previous.y() + curr.y()) / 2);
            board[between.y()][between.x()] = null;
            counter++;
        }
        return counter;
    }

    private List<Pos> findBestPath(Pos oldPos, Pos newPos) {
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

    public static List<String> getAlphabetLetters(int count) {
        int base = 97;
        List<String> letters = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            letters.add(String.valueOf((char) base++));
        }
        return letters;
    }

    @Override
    public String toString() {
        return "Board{" + Arrays.toString(board) + '}';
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

    record Pos(int x, int y) {
        static Pos from(BoardPosition p) {
            return new Pos(p.x(), letters.indexOf(p.y()));
        }
    }
}

