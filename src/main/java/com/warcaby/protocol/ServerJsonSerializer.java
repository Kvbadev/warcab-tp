package com.warcaby.protocol;

public class ServerJsonSerializer extends AbstractJsonSerializer {
    
    public ServerJsonSerializer() {
        super(ClientMessage.class);
    }

    @Override
    public ClientMessage deserialize(byte[] payload) {
        return (ClientMessage) super.deserialize(payload);
    }
}
