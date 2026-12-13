package com.warcaby.controller;

import com.warcaby.protocol.ClientMessage;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public class AbstractMessageHandler implements MessageHandler {
    
    private final Class<? extends ClientMessage> supportedType;
    private final MethodHandle handlerMethod;

    public AbstractMessageHandler(Class<? extends ClientMessage> supportedType) {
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
    public final Class<? extends ClientMessage> supportedMessageType() {
        return supportedType;
    }

    @Override
    public final void handle(String sessionId, ClientMessage message) {
        try {
            handlerMethod.invoke(this, sessionId, message);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        } catch (Throwable e) {
            throw new IllegalStateException("Error while executing handler: " + getClass().getSimpleName(), e);
        }
    }
}
