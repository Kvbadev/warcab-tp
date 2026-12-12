package com.warcaby.protocol;

import java.io.IOException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.InvalidTypeIdException;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.databind.jsontype.PolymorphicTypeValidator;

public final class JsonMessageSerializer<IN extends NetworkMessage, OUT extends NetworkMessage> implements MessageSerializer<IN, OUT> {

    private final ObjectMapper objectMapper;
    private final Class<IN> incomingType;

    private JsonMessageSerializer(Class<IN> incomingType) {
        this.incomingType = incomingType;

        PolymorphicTypeValidator validator = BasicPolymorphicTypeValidator.builder()
            .allowIfSubType("com.warcaby.protocol.")
            .build();

        this.objectMapper = new ObjectMapper().setPolymorphicTypeValidator(validator);
    }

    public static JsonMessageSerializer<ClientMessage, ServerMessage> forServer() {
        return new JsonMessageSerializer<>(ClientMessage.class);
    }

    public static JsonMessageSerializer<ServerMessage, ClientMessage> forClient() {
        return new JsonMessageSerializer<>(ServerMessage.class);
    }

    @Override
    public byte[] serialize(OUT message) {
        try {
            return objectMapper.writeValueAsBytes(message);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to serialize message: " + message.getClass().getSimpleName(), e);
        }
    }

    @Override
    public IN deserialize(byte[] payload) {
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
