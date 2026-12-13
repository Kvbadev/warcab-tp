package pl.warcab.service;

import pl.warcab.model.Board;
import pl.warcab.model.GameEvent;
import pl.warcab.model.GameMove;

import java.net.Socket;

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
