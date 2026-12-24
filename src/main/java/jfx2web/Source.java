package jfx2web;

import java.util.HashMap;
import java.util.Map;
import javafx.event.EventType;

/** Which DOM events feed an event type. An event class registers its types, so a page carries only the kinds it names. */
interface Source {
    Map<EventType<?>, Source> ALL = new HashMap<>();

    void wire(Handlers handlers, boolean capture);
}
