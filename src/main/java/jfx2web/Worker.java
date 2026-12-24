package jfx2web;

import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyStringProperty;

/** JavaFX's Worker: what a Task and a Service both offer. */
public interface Worker<V> {
    enum State { READY, SCHEDULED, RUNNING, SUCCEEDED, CANCELLED, FAILED }

    State getState();
    ReadOnlyObjectProperty<State> stateProperty();
    V getValue();
    ReadOnlyObjectProperty<V> valueProperty();
    Throwable getException();
    ReadOnlyObjectProperty<Throwable> exceptionProperty();
    double getWorkDone();
    ReadOnlyDoubleProperty workDoneProperty();
    double getTotalWork();
    ReadOnlyDoubleProperty totalWorkProperty();
    double getProgress();
    ReadOnlyDoubleProperty progressProperty();
    boolean isRunning();
    ReadOnlyBooleanProperty runningProperty();
    String getMessage();
    ReadOnlyStringProperty messageProperty();
    String getTitle();
    ReadOnlyStringProperty titleProperty();
    boolean cancel();
}
