package jfx2web;

import javafx.beans.property.*;
import javafx.event.EventHandler;
import javafx.event.EventType;

/** The observable state shared by Task and Service. */
public abstract class WorkerBase<V> implements Worker<V> {
    final ReadOnlyObjectWrapper<State> state = new ReadOnlyObjectWrapper<>(this, "state", State.READY);
    final ReadOnlyObjectWrapper<V> value = new ReadOnlyObjectWrapper<>(this, "value");
    final ReadOnlyObjectWrapper<Throwable> exception = new ReadOnlyObjectWrapper<>(this, "exception");
    final ReadOnlyDoubleWrapper workDone = new ReadOnlyDoubleWrapper(this, "workDone", -1);
    final ReadOnlyDoubleWrapper totalWork = new ReadOnlyDoubleWrapper(this, "totalWork", -1);
    final ReadOnlyDoubleWrapper progress = new ReadOnlyDoubleWrapper(this, "progress", -1);
    final ReadOnlyBooleanWrapper running = new ReadOnlyBooleanWrapper(this, "running");
    final ReadOnlyStringWrapper message = new ReadOnlyStringWrapper(this, "message", "");
    final ReadOnlyStringWrapper title = new ReadOnlyStringWrapper(this, "title", "");
    private EventHandler<WorkerStateEvent> onScheduled, onRunning, onSucceeded, onCancelled, onFailed;

    WorkerBase() { }

    /** Calls the handler and the hook of a state just entered. */
    void entered(State now) {
        var handler = switch (now) {
            case SCHEDULED -> onScheduled;
            case RUNNING -> onRunning;
            case SUCCEEDED -> onSucceeded;
            case CANCELLED -> onCancelled;
            case FAILED -> onFailed;
            case READY -> null;
        };
        if (handler != null) handler.handle(new WorkerStateEvent(this, type(now)));
        switch (now) {
            case SCHEDULED -> scheduled();
            case RUNNING -> running();
            case SUCCEEDED -> succeeded();
            case CANCELLED -> cancelled();
            case FAILED -> failed();
            case READY -> { }
        }
    }

    private static EventType<WorkerStateEvent> type(State now) {
        return switch (now) {
            case SCHEDULED -> WorkerStateEvent.WORKER_STATE_SCHEDULED;
            case RUNNING -> WorkerStateEvent.WORKER_STATE_RUNNING;
            case SUCCEEDED -> WorkerStateEvent.WORKER_STATE_SUCCEEDED;
            case CANCELLED -> WorkerStateEvent.WORKER_STATE_CANCELLED;
            default -> WorkerStateEvent.WORKER_STATE_FAILED;
        };
    }

    protected void scheduled() { }
    protected void running() { }
    protected void succeeded() { }
    protected void cancelled() { }
    protected void failed() { }

    public final void setOnScheduled(EventHandler<WorkerStateEvent> h) { onScheduled = h; }
    public final void setOnRunning(EventHandler<WorkerStateEvent> h) { onRunning = h; }
    public final void setOnSucceeded(EventHandler<WorkerStateEvent> h) { onSucceeded = h; }
    public final void setOnCancelled(EventHandler<WorkerStateEvent> h) { onCancelled = h; }
    public final void setOnFailed(EventHandler<WorkerStateEvent> h) { onFailed = h; }

    @Override public final State getState() { return state.get(); }
    @Override public final ReadOnlyObjectProperty<State> stateProperty() { return state.getReadOnlyProperty(); }
    @Override public final V getValue() { return value.get(); }
    @Override public final ReadOnlyObjectProperty<V> valueProperty() { return value.getReadOnlyProperty(); }
    @Override public final Throwable getException() { return exception.get(); }
    @Override public final ReadOnlyObjectProperty<Throwable> exceptionProperty() { return exception.getReadOnlyProperty(); }
    @Override public final double getWorkDone() { return workDone.get(); }
    @Override public final ReadOnlyDoubleProperty workDoneProperty() { return workDone.getReadOnlyProperty(); }
    @Override public final double getTotalWork() { return totalWork.get(); }
    @Override public final ReadOnlyDoubleProperty totalWorkProperty() { return totalWork.getReadOnlyProperty(); }
    @Override public final double getProgress() { return progress.get(); }
    @Override public final ReadOnlyDoubleProperty progressProperty() { return progress.getReadOnlyProperty(); }
    @Override public final boolean isRunning() { return running.get(); }
    @Override public final ReadOnlyBooleanProperty runningProperty() { return running.getReadOnlyProperty(); }
    @Override public final String getMessage() { return message.get(); }
    @Override public final ReadOnlyStringProperty messageProperty() { return message.getReadOnlyProperty(); }
    @Override public final String getTitle() { return title.get(); }
    @Override public final ReadOnlyStringProperty titleProperty() { return title.getReadOnlyProperty(); }
}
