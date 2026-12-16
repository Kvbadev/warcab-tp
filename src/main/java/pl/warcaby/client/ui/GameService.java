// package pl.warcaby.client.ui;

// import java.net.Socket;
// import java.util.ArrayList;
// import java.util.List;

// import pl.warcaby.client.exception.InvalidPieceColorException;
// import pl.warcaby.common.model.GameMove;
// import pl.warcaby.model.Board;
// import pl.warcaby.model.Color;
// import pl.warcaby.model.GameEvent;

// public abstract class GameService {
//     protected final Board board;
//     protected Color playerColor;
//     protected final List<GameMove> moves = new ArrayList<>();
//     protected final Socket controllerSocket;

//     protected GameService(Board board, Socket controllerSocket) {
//         this.board = board;
//         this.controllerSocket = controllerSocket;
//     }

//     void sendEvent(GameEvent event) {

//     }
//     void sendMove(GameMove move) {
//         try {
//             updateLocalBoard(move);
// //            propagateMove(move);
//         } catch (InvalidPieceColorException e) {
//             printError(e);
//         }
//     }

//     protected abstract void printError(Exception e);

//     private void updateLocalBoard(GameMove move) throws InvalidPieceColorException {
//         moves.add(move);
//         board.getPiece(move.oldPos()).ifPresent(piece -> {
//            if(!piece.color().equals(playerColor))
//                throw new InvalidPieceColorException("Player color: "+playerColor);

//         });
//     }

//     abstract void showBoard();
// }
