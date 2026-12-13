package pl.warcaby.protocol.json;

import pl.warcaby.protocol.ClientEvent;

public class ServerJsonEventSerializer extends AbstractJsonEventSerializer {
    
    public ServerJsonEventSerializer() {
        super(ClientEvent.class);
    }

    @Override
    public ClientEvent deserialize(byte[] payload) {
        return (ClientEvent) super.deserialize(payload);
    }
}
