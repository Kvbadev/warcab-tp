package pl.warcaby.client.controller.handlers;

import java.util.function.Consumer;

import pl.warcaby.client.controller.AbstractEventHandler;
import pl.warcaby.common.protocol.serverevents.ErrorEvent;

public class ErrorHandler extends AbstractEventHandler {
    private final Consumer<String> errorConsumer;

    public ErrorHandler(Consumer<String> errorConsumer) {
        super(ErrorEvent.class);
        this.errorConsumer = errorConsumer;
    }

    public void handle(ErrorEvent event) {
        errorConsumer.accept(event.errorMessage());
    }
}
