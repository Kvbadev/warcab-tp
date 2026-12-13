package pl.warcaby.protocol;

import java.io.IOException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.InvalidTypeIdException;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.databind.jsontype.PolymorphicTypeValidator;

public abstract class AbstractJsonEventSerializer implements EventSerializer {

    private final ObjectMapper objectMapper;
    private final Class<? extends NetworkEvent> incomingType;

    protected AbstractJsonEventSerializer(Class<? extends NetworkEvent> incomingType) {
        this.incomingType = incomingType;

        PolymorphicTypeValidator validator = BasicPolymorphicTypeValidator.builder()
            .allowIfSubType("com.warcaby.protocol.")
            .build();

        this.objectMapper = new ObjectMapper().setPolymorphicTypeValidator(validator);
    }

    @Override
    public byte[] serialize(NetworkEvent message) {
        try {
            return objectMapper.writeValueAsBytes(message);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to serialize message: " + message.getClass().getSimpleName(), e);
        }
    }

    @Override
    public NetworkEvent deserialize(byte[] payload) {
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
