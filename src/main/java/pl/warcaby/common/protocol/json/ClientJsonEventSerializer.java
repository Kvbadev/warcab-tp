package pl.warcaby.common.protocol.json;

import pl.warcaby.common.protocol.serverevents.ServerEvent;

public class ClientJsonEventSerializer extends AbstractJsonEventSerializer {
    
    public ClientJsonEventSerializer() {
        super(ServerEvent.class);
    }

    @Override
    public ServerEvent deserialize(byte[] payload) {
        return (ServerEvent) super.deserialize(payload);
    }
}
