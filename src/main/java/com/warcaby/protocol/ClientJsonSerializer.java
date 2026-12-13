package com.warcaby.protocol;

public class ClientJsonSerializer extends AbstractJsonSerializer {
    
    public ClientJsonSerializer() {
        super(ClientMessage.class);
    }

    @Override
    public ServerMessage deserialize(byte[] payload) {
        return (ServerMessage) super.deserialize(payload);
    }
}
