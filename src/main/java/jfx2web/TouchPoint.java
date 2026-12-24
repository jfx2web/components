package jfx2web;

/** One finger on the screen. */
public final class TouchPoint {
    /** What this finger did in the event. */
    public enum State { PRESSED, MOVED, STATIONARY, RELEASED }

    private final int id;
    private final State state;
    private final double x, y, sceneX, sceneY;

    TouchPoint(int id, State state, double x, double y, double sceneX, double sceneY) {
        this.id = id;
        this.state = state;
        this.x = x;
        this.y = y;
        this.sceneX = sceneX;
        this.sceneY = sceneY;
    }

    public int getId() { return id; }
    public State getState() { return state; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getSceneX() { return sceneX; }
    public double getSceneY() { return sceneY; }

    @Override public String toString() { return "TouchPoint [id=" + id + ", state=" + state + ", x=" + x + ", y=" + y + "]"; }
}
