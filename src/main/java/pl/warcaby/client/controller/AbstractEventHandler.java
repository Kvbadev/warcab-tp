package pl.warcaby.client.controller;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import pl.warcaby.common.protocol.serverevents.ServerEvent;

public abstract class AbstractEventHandler implements EventHandler {

    private final Class<? extends ServerEvent> supportedType;
    private final MethodHandle handlerMethod;

    public AbstractEventHandler(Class<? extends ServerEvent> supportedType) {
        this.supportedType = supportedType;

        try {
            this.handlerMethod = MethodHandles.publicLookup().findVirtual(
                getClass(),
                "handle",
                MethodType.methodType(void.class, supportedType)
            );
        } catch (NoSuchMethodException | IllegalAccessException e) {
            throw new IllegalStateException("No handle method: " + getClass().getName(), e);
        }
    }

    @Override
    public final Class<? extends ServerEvent> supportedEventType() {
        return supportedType;
    }

    @Override
    public final void handle(ServerEvent event) {
        try {
            handlerMethod.invoke(this, event);
        } catch (RuntimeException e) {
            throw e;
        } catch (Throwable e) {
            throw new IllegalStateException("Error while executing handler: " + getClass().getSimpleName(), e);
        }
    }
}
