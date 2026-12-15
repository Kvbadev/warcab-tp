package pl.warcaby.common.model;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Optional;

public class Board implements Iterable<Piece> {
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

    public static Board standardCheckerBoard() {
        return new Board(Color.BLACK, 8, 12);
    }

    public Optional<Piece> getPiece(int x, int y) {
        return Optional.ofNullable(board[y][x]);
    }

    private Piece[][] initiateBoard(int width) {
        int piecesH = piecesCount*2/width;
        Color opposite = leftBotColor.opposite();
        Piece[][] pcs = new Piece[width][width];

        for (int i = width - 1; i >= (width-piecesH); i--) {
            for (int j = (i+1)%2; j < width; j += 2)
                pcs[i][j] = new Piece(opposite, false);
        }
        for (int i = 0; i < piecesH; i++) {
            for (int j = (i+1)%2; j < width; j += 2)
                pcs[i][j] = new Piece(leftBotColor, false);
        }
        return pcs;
    }

    @Override
    public Iterator<Piece> iterator() {
        return new Iterator<>() {
            private int index = 0;

            @Override
            public boolean hasNext() {
                return index < width * width;
            }

            @Override
            public Piece next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                int y = index / width;
                int x = index % width;
                index++;
                return board[y][x];
            }
        };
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

