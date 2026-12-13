package pl.warcaby.protocol;

public class ClientJsonEventSerializer extends AbstractJsonEventSerializer {
    
    public ClientJsonEventSerializer() {
        super(ServerEvent.class);
    }

    @Override
    public ServerEvent deserialize(byte[] payload) {
        return (ServerEvent) super.deserialize(payload);
    }
}
