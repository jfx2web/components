package jfx2web;

/** JavaFX's Service: makes a new {@link Task} each time it is started and shows that task's state as its own. */
public abstract class Service<V> extends WorkerBase<V> {
    private Task<V> task;

    protected Service() { }

    protected abstract Task<V> createTask();

    public void start() {
        if (getState() != State.READY) throw new IllegalStateException("start() is for a service that is READY, not " + getState());
        task = createTask();
        state.bind(task.stateProperty());
        value.bind(task.valueProperty());
        exception.bind(task.exceptionProperty());
        workDone.bind(task.workDoneProperty());
        totalWork.bind(task.totalWorkProperty());
        progress.bind(task.progressProperty());
        running.bind(task.runningProperty());
        message.bind(task.messageProperty());
        title.bind(task.titleProperty());
        task.stateProperty().addListener((o, was, now) -> entered(now));
        new Thread(task).start();
    }

    public void restart() {
        cancel();
        reset();
        start();
    }

    /** Back to READY, once no task is running. */
    public void reset() {
        if (isRunning()) throw new IllegalStateException("cancel a running service before reset()");
        if (task == null) return;
        task = null;
        for (var bound : new javafx.beans.property.Property<?>[] {state, value, exception, workDone, totalWork, progress, running, message, title}) bound.unbind();
        state.set(State.READY);
        value.set(null);
        exception.set(null);
        workDone.set(-1);
        totalWork.set(-1);
        progress.set(-1);
        running.set(false);
        message.set("");
        title.set("");
    }

    @Override public boolean cancel() { return task != null && task.cancel(); }
}
