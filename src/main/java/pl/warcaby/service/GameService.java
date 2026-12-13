package pl.warcaby.service;

import java.net.Socket;

import pl.warcaby.model.Board;
import pl.warcaby.model.GameEvent;
import pl.warcaby.model.GameMove;

public abstract class GameService {
    protected final Board board;
    protected final Socket controllerSocket;

    protected GameService(Board board, Socket controllerSocket) {
        this.board = board;
        this.controllerSocket = controllerSocket;
    }

    void sendEvent(GameEvent event) {

    }
    abstract void sendMove(GameMove move);
    abstract void showBoard();
}
