package pl.warcaby.server;

import pl.warcaby.common.model.Board;
import pl.warcaby.common.model.Color;
import pl.warcaby.common.model.Player;
import pl.warcaby.common.protocol.clientevents.ClientEvent;
import pl.warcaby.common.protocol.clientevents.MakeMoveEvent;
import pl.warcaby.common.protocol.clientevents.SetPlayerReadyEvent;
import pl.warcaby.common.protocol.serverevents.GameStartedEvent;
import pl.warcaby.common.protocol.serverevents.PlayerReadySetEvent;
import pl.warcaby.server.controller.EventHandler;
import pl.warcaby.server.controller.Service;
import pl.warcaby.server.controller.session.ClientSession;

import java.util.List;
import java.util.Map;

public class GameEngineService implements Service {
    private final Board board;
    private final Map<String, Player> idPlayerMap;
    private Color currentTurn;

    public GameEngineService(Board board, Map<String, Player> idPlayerMap) {
        this.board = board;
        this.idPlayerMap = idPlayerMap;
    }


    public void onError(String errorMessage) {
        System.out.println(errorMessage);
    }

    @Override
    public List<EventHandler> getHandlers() {
        return List.of(
                new EventHandler() {
                    @Override
                    public Class<? extends ClientEvent> supportedEventType() {
                        return MakeMoveEvent.class;
                    }

                    @Override
                    public void handle(ClientSession session, ClientEvent event) {
                        Player p = idPlayerMap.get(session.getId());

                    }
                },
                new EventHandler() {
                    @Override
                    public Class<? extends ClientEvent> supportedEventType() {
                        return SetPlayerReadyEvent.class;
                    }

                    @Override
                    public void handle(ClientSession session, ClientEvent event) {

                    }
                }
        );
    }
}
