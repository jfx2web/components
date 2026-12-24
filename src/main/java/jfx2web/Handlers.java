package jfx2web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.event.EventTarget;
import javafx.event.EventType;
import org.teavm.jso.JSObject;

/** The handlers and filters of one node or scene, and the DOM listeners that feed them. */
public final class Handlers {
    final EventTarget owner;
    /** Null for a scene. */
    final Node node;
    private final Consumer<Consumer<JSObject>> shown;
    private final List<Registered> added = new ArrayList<>();
    private final Map<EventType<?>, ObjectProperty<?>> properties = new HashMap<>();
    private final List<String> wired = new ArrayList<>();

    Handlers(EventTarget owner, Node node, Consumer<Consumer<JSObject>> shown) {
        this.owner = owner;
        this.node = node;
        this.shown = shown;
        NodeBase.bubble = (from, event) -> Event.fireEvent(from, event);
    }

    <T extends Event> void add(EventType<T> type, EventHandler<? super T> handler, boolean filter) {
        added.add(new Registered(type, handler, filter));
        wire(type, filter);
    }

    void remove(EventType<?> type, EventHandler<?> handler, boolean filter) {
        added.remove(new Registered(type, handler, filter));
    }

    @SuppressWarnings("unchecked")
    <T extends Event> ObjectProperty<EventHandler<? super T>> property(EventType<T> type) {
        var p = (ObjectProperty<EventHandler<? super T>>) properties.get(type);
        if (p == null) {
            p = new SimpleObjectProperty<>(owner, "on" + type.getName());
            properties.put(type, p);
            wire(type, false);
        }
        return p;
    }

    private void wire(EventType<?> type, boolean capture) {
        var source = Source.ALL.get(type);
        if (source != null) source.wire(this, capture);
    }

    /** One DOM listener per name and phase; {@code make} gives the JavaFX event, or null when this one is not ours. */
    void listen(String name, boolean capture, BiFunction<JSObject, JsEvent, Event> make) {
        var key = capture ? name + " capture" : name;
        if (wired.contains(key)) return;
        wired.add(key);
        shown.accept(el -> Js.listen(el, name, capture, e -> {
            if (disabled()) return;
            var event = make.apply(el, e);
            if (event == null) return;
            deliver(event, capture);
            if (event instanceof InputEvent input) input.after(e);
        }));
    }

    void element(Consumer<JSObject> action) { shown.accept(action); }

    private boolean disabled() {
        for (var n = node; n != null; n = n.getParent()) if (n.isDisable()) return true;
        return false;
    }

    /** As JavaFX: the handlers of the event's type, then of its super types; added ones before the on-property. */
    @SuppressWarnings("unchecked")
    void deliver(Event event, boolean filter) {
        for (EventType<?> type = event.getEventType(); type != null; type = type.getSuperType()) {
            for (var r : added.toArray(Registered[]::new))
                if (r.type() == type && r.filter() == filter) ((EventHandler<Event>) r.handler()).handle(event);
            if (filter) continue;
            var p = properties.get(type);
            if (p != null && p.get() != null) ((EventHandler<Event>) p.get()).handle(event);
        }
    }

    /** The innermost node the DOM event happened on. */
    EventTarget target(JSObject dom) {
        if (node != null) return node.deepest(dom);
        var root = ((Scene) owner).getRoot();
        return root.element != null && Js.contains(root.element, dom) ? root.deepest(dom) : owner;
    }
}
