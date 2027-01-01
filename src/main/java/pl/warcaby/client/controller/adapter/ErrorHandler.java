package pl.warcaby.client.controller.adapter;

import java.util.function.Consumer;

import pl.warcaby.client.controller.AbstractEventHandler;
import pl.warcaby.common.protocol.serverevent.ErrorEvent;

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
