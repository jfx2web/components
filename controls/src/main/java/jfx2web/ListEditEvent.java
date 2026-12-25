package jfx2web;

import javafx.scene.control.ListView;

import javafx.event.Event;
import javafx.event.EventType;

/** JavaFX's ListView.EditEvent. */
public class ListEditEvent<T> extends Event {
    static final EventType<Event> EDIT = new EventType<>(Event.ANY, "LUVMLFX_LIST_EDIT");
    final transient ListView<T> list;
    final int index;
    final transient T newValue;

    public ListEditEvent(ListView<T> list, int index, T newValue) {
        super(EDIT);
        this.list = list;
        this.index = index;
        this.newValue = newValue;
    }

    public ListView<T> getListView() { return list; }
    public int getIndex() { return index; }
    public T getNewValue() { return newValue; }
}
