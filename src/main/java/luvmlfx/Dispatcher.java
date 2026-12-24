package luvmlfx;

import javafx.event.Event;
import javafx.event.EventDispatchChain;
import javafx.event.EventDispatcher;

record Dispatcher(Handlers handlers) implements EventDispatcher {
    @Override
    public Event dispatchEvent(Event event, EventDispatchChain tail) {
        var mine = event.copyFor(handlers.owner, event.getTarget());
        handlers.deliver(mine, true);
        if (!mine.isConsumed() && tail.dispatchEvent(mine) != null) handlers.deliver(mine, false);
        if (!mine.isConsumed()) return event;
        event.consume();
        return null;
    }
}
