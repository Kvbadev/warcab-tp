package pl.warcaby.server.controller;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import pl.warcaby.common.model.PlayerId;
import pl.warcaby.common.protocol.clientevents.ClientEvent;
import pl.warcaby.server.controller.session.ClientSession;

public abstract class AbstractEventHandler implements EventHandler {
    
    private final Class<? extends ClientEvent> supportedType;
    private final MethodHandle handlerMethod;

    public AbstractEventHandler(Class<? extends ClientEvent> supportedType) {
        this.supportedType = supportedType;

        try {
            this.handlerMethod = MethodHandles.publicLookup().findVirtual(
                getClass(),
                "handle",
                MethodType.methodType(void.class, ClientSession.class, supportedType)
            );
        } catch (NoSuchMethodException | IllegalAccessException e) {
            throw new IllegalStateException("No handle method: " + getClass().getName(), e);
        }
    }

    @Override
    public final Class<? extends ClientEvent> supportedEventType() {
        return supportedType;
    }

    @Override
    public final void handle(ClientSession session, ClientEvent event) {
        try {
            handlerMethod.invoke(this, session, event);
        } catch (RuntimeException e) {
            throw e;
        } catch (Throwable e) {
            throw new IllegalStateException("Error while executing handler: " + getClass().getSimpleName(), e);
        }
    }

    protected final PlayerId toPlayerId(ClientSession session) {
        return new PlayerId(session.getId());
    }
}
