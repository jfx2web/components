package jfx2web;

import javafx.beans.property.ObjectProperty;
import javafx.event.EventHandler;

/** JavaFX's drag and drop on a node. */
public interface NodeDragEvents extends NodeEvents {
    /** For the onDragDetected handler: what the returned dragboard is given is what is dragged. */
    default Dragboard startDragAndDrop(TransferMode... modes) { return Drag.start((Node) this, modes); }

    default ObjectProperty<EventHandler<? super MouseEvent>> onDragDetectedProperty() { return handlers().property(DragDetected.TYPE); }
    default EventHandler<? super MouseEvent> getOnDragDetected() { return onDragDetectedProperty().get(); }
    default void setOnDragDetected(EventHandler<? super MouseEvent> h) { onDragDetectedProperty().set(h); }
    default ObjectProperty<EventHandler<? super DragEvent>> onDragOverProperty() { return handlers().property(DragEvent.DRAG_OVER); }
    default EventHandler<? super DragEvent> getOnDragOver() { return onDragOverProperty().get(); }
    default void setOnDragOver(EventHandler<? super DragEvent> h) { onDragOverProperty().set(h); }
    default ObjectProperty<EventHandler<? super DragEvent>> onDragEnteredProperty() { return handlers().property(DragEvent.DRAG_ENTERED); }
    default EventHandler<? super DragEvent> getOnDragEntered() { return onDragEnteredProperty().get(); }
    default void setOnDragEntered(EventHandler<? super DragEvent> h) { onDragEnteredProperty().set(h); }
    default ObjectProperty<EventHandler<? super DragEvent>> onDragExitedProperty() { return handlers().property(DragEvent.DRAG_EXITED); }
    default EventHandler<? super DragEvent> getOnDragExited() { return onDragExitedProperty().get(); }
    default void setOnDragExited(EventHandler<? super DragEvent> h) { onDragExitedProperty().set(h); }
    default ObjectProperty<EventHandler<? super DragEvent>> onDragDroppedProperty() { return handlers().property(DragEvent.DRAG_DROPPED); }
    default EventHandler<? super DragEvent> getOnDragDropped() { return onDragDroppedProperty().get(); }
    default void setOnDragDropped(EventHandler<? super DragEvent> h) { onDragDroppedProperty().set(h); }
    default ObjectProperty<EventHandler<? super DragEvent>> onDragDoneProperty() { return handlers().property(DragEvent.DRAG_DONE); }
    default EventHandler<? super DragEvent> getOnDragDone() { return onDragDoneProperty().get(); }
    default void setOnDragDone(EventHandler<? super DragEvent> h) { onDragDoneProperty().set(h); }
}
