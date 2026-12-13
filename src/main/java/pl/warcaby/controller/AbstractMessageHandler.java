package pl.warcaby.controller;

import pl.warcaby.protocol.ClientEvent;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public class AbstractMessageHandler implements EventHandler {
    
    private final Class<? extends ClientEvent> supportedType;
    private final MethodHandle handlerMethod;

    public AbstractMessageHandler(Class<? extends ClientEvent> supportedType) {
        this.supportedType = supportedType;

        try {
            this.handlerMethod = MethodHandles.publicLookup().findVirtual(
                getClass(),
                "handle",
                MethodType.methodType(void.class, String.class, supportedType)
            );
        } catch (NoSuchMethodException | IllegalAccessException e) {
            throw new IllegalStateException("No handle method: " + getClass().getName(), e);
        }
    }

    @Override
    public final Class<? extends ClientEvent> supportedMessageType() {
        return supportedType;
    }

    @Override
    public final void handle(String sessionId, ClientEvent message) {
        try {
            handlerMethod.invoke(this, sessionId, message);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        } catch (Throwable e) {
            throw new IllegalStateException("Error while executing handler: " + getClass().getSimpleName(), e);
        }
    }
}
