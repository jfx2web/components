package jfx2web;

import javafx.beans.property.ObjectProperty;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.event.EventTarget;
import javafx.event.EventType;

/** JavaFX's event handling on a node or a scene. */
public interface NodeEvents extends GestureHandlers {
    /** Where the handlers are kept, made on first use. */
    Handlers handlers();

    default <T extends Event> void addEventHandler(EventType<T> type, EventHandler<? super T> handler) { handlers().add(type, handler, false); }
    default <T extends Event> void addEventFilter(EventType<T> type, EventHandler<? super T> filter) { handlers().add(type, filter, true); }
    default <T extends Event> void removeEventHandler(EventType<T> type, EventHandler<? super T> handler) { handlers().remove(type, handler, false); }
    default <T extends Event> void removeEventFilter(EventType<T> type, EventHandler<? super T> filter) { handlers().remove(type, filter, true); }

    default ObjectProperty<EventHandler<? super MouseEvent>> onMouseClickedProperty() { return handlers().property(MouseEvent.MOUSE_CLICKED); }
    default EventHandler<? super MouseEvent> getOnMouseClicked() { return onMouseClickedProperty().get(); }
    default void setOnMouseClicked(EventHandler<? super MouseEvent> h) { onMouseClickedProperty().set(h); }
    default ObjectProperty<EventHandler<? super MouseEvent>> onMousePressedProperty() { return handlers().property(MouseEvent.MOUSE_PRESSED); }
    default EventHandler<? super MouseEvent> getOnMousePressed() { return onMousePressedProperty().get(); }
    default void setOnMousePressed(EventHandler<? super MouseEvent> h) { onMousePressedProperty().set(h); }
    default ObjectProperty<EventHandler<? super MouseEvent>> onMouseReleasedProperty() { return handlers().property(MouseEvent.MOUSE_RELEASED); }
    default EventHandler<? super MouseEvent> getOnMouseReleased() { return onMouseReleasedProperty().get(); }
    default void setOnMouseReleased(EventHandler<? super MouseEvent> h) { onMouseReleasedProperty().set(h); }
    default ObjectProperty<EventHandler<? super MouseEvent>> onMouseEnteredProperty() { return handlers().property(MouseEvent.MOUSE_ENTERED); }
    default EventHandler<? super MouseEvent> getOnMouseEntered() { return onMouseEnteredProperty().get(); }
    default void setOnMouseEntered(EventHandler<? super MouseEvent> h) { onMouseEnteredProperty().set(h); }
    default ObjectProperty<EventHandler<? super MouseEvent>> onMouseExitedProperty() { return handlers().property(MouseEvent.MOUSE_EXITED); }
    default EventHandler<? super MouseEvent> getOnMouseExited() { return onMouseExitedProperty().get(); }
    default void setOnMouseExited(EventHandler<? super MouseEvent> h) { onMouseExitedProperty().set(h); }
    default ObjectProperty<EventHandler<? super MouseEvent>> onMouseMovedProperty() { return handlers().property(MouseEvent.MOUSE_MOVED); }
    default EventHandler<? super MouseEvent> getOnMouseMoved() { return onMouseMovedProperty().get(); }
    default void setOnMouseMoved(EventHandler<? super MouseEvent> h) { onMouseMovedProperty().set(h); }
    default ObjectProperty<EventHandler<? super MouseEvent>> onMouseDraggedProperty() { return handlers().property(MouseEvent.MOUSE_DRAGGED); }
    default EventHandler<? super MouseEvent> getOnMouseDragged() { return onMouseDraggedProperty().get(); }
    default void setOnMouseDragged(EventHandler<? super MouseEvent> h) { onMouseDraggedProperty().set(h); }

    default ObjectProperty<EventHandler<? super KeyEvent>> onKeyPressedProperty() { return handlers().property(KeyEvent.KEY_PRESSED); }
    default EventHandler<? super KeyEvent> getOnKeyPressed() { return onKeyPressedProperty().get(); }
    default void setOnKeyPressed(EventHandler<? super KeyEvent> h) { onKeyPressedProperty().set(h); }
    default ObjectProperty<EventHandler<? super KeyEvent>> onKeyReleasedProperty() { return handlers().property(KeyEvent.KEY_RELEASED); }
    default EventHandler<? super KeyEvent> getOnKeyReleased() { return onKeyReleasedProperty().get(); }
    default void setOnKeyReleased(EventHandler<? super KeyEvent> h) { onKeyReleasedProperty().set(h); }
    default ObjectProperty<EventHandler<? super KeyEvent>> onKeyTypedProperty() { return handlers().property(KeyEvent.KEY_TYPED); }
    default EventHandler<? super KeyEvent> getOnKeyTyped() { return onKeyTypedProperty().get(); }
    default void setOnKeyTyped(EventHandler<? super KeyEvent> h) { onKeyTypedProperty().set(h); }

    default ObjectProperty<EventHandler<? super ScrollEvent>> onScrollProperty() { return handlers().property(ScrollEvent.SCROLL); }
    default EventHandler<? super ScrollEvent> getOnScroll() { return onScrollProperty().get(); }
    default void setOnScroll(EventHandler<? super ScrollEvent> h) { onScrollProperty().set(h); }
    default ObjectProperty<EventHandler<? super ContextMenuEvent>> onContextMenuRequestedProperty() { return handlers().property(ContextMenuEvent.CONTEXT_MENU_REQUESTED); }
    default EventHandler<? super ContextMenuEvent> getOnContextMenuRequested() { return onContextMenuRequestedProperty().get(); }
    default void setOnContextMenuRequested(EventHandler<? super ContextMenuEvent> h) { onContextMenuRequestedProperty().set(h); }
}
