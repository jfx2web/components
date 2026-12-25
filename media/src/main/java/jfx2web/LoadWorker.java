package jfx2web;

import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;

/** The part of JavaFX's Worker that a frame can tell: the state of the last load. javafx.concurrent is not in the browser. */
public final class LoadWorker {
    public final ReadOnlyObjectWrapper<WorkerState> state = new ReadOnlyObjectWrapper<>(this, "state", WorkerState.READY);

    public LoadWorker() { }

    public ReadOnlyObjectProperty<WorkerState> stateProperty() { return state.getReadOnlyProperty(); }
    public WorkerState getState() { return state.get(); }
}
