package pl.warcaby.common.protocol.json;

import pl.warcaby.common.protocol.clientevents.ClientEvent;

public class ServerJsonEventSerializer extends AbstractJsonEventSerializer {
    
    public ServerJsonEventSerializer() {
        super(ClientEvent.class);
    }

    @Override
    public ClientEvent deserialize(byte[] payload) {
        return (ClientEvent) super.deserialize(payload);
    }
}
