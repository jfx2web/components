package jfx2web;

import javafx.event.Event;
import javafx.event.EventTarget;
import javafx.event.EventType;

/** A change of a Task's or Service's state. */
public class WorkerStateEvent extends Event {
    public static final EventType<WorkerStateEvent> ANY = new EventType<>(Event.ANY, "WORKER_STATE");
    public static final EventType<WorkerStateEvent> WORKER_STATE_SCHEDULED = new EventType<>(ANY, "WORKER_STATE_SCHEDULED");
    public static final EventType<WorkerStateEvent> WORKER_STATE_RUNNING = new EventType<>(ANY, "WORKER_STATE_RUNNING");
    public static final EventType<WorkerStateEvent> WORKER_STATE_SUCCEEDED = new EventType<>(ANY, "WORKER_STATE_SUCCEEDED");
    public static final EventType<WorkerStateEvent> WORKER_STATE_CANCELLED = new EventType<>(ANY, "WORKER_STATE_CANCELLED");
    public static final EventType<WorkerStateEvent> WORKER_STATE_FAILED = new EventType<>(ANY, "WORKER_STATE_FAILED");

    private final transient Worker<?> source;

    public WorkerStateEvent(Worker<?> worker, EventType<? extends WorkerStateEvent> type) {
        super(worker, null, type);
        source = worker;
    }

    @Override public Worker<?> getSource() { return source; }
}
