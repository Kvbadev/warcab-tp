package com.warcaby.protocol;

import java.io.IOException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.InvalidTypeIdException;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.databind.jsontype.PolymorphicTypeValidator;

public abstract class AbstractJsonSerializer implements MessageSerializer {

    private final ObjectMapper objectMapper;
    private final Class<? extends NetworkMessage> incomingType;

    protected AbstractJsonSerializer(Class<? extends NetworkMessage> incomingType) {
        this.incomingType = incomingType;

        PolymorphicTypeValidator validator = BasicPolymorphicTypeValidator.builder()
            .allowIfSubType("com.warcaby.protocol.")
            .build();

        this.objectMapper = new ObjectMapper().setPolymorphicTypeValidator(validator);
    }

    @Override
    public byte[] serialize(NetworkMessage message) {
        try {
            return objectMapper.writeValueAsBytes(message);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to serialize message: " + message.getClass().getSimpleName(), e);
        }
    }

    @Override
    public NetworkMessage deserialize(byte[] payload) {
        try {
            return objectMapper.readValue(payload, incomingType);
        } catch (InvalidTypeIdException e) {
            throw new IllegalArgumentException("Invalid message type in parsed JSON: " + e.getTypeId(), e);
        } 
        catch (IOException e) {
            throw new IllegalArgumentException("Failed to parse JSON", e);
        }
    }
}
