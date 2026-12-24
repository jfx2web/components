package jfx2web;

import javafx.util.Duration;

/** Nothing for a while: for its onFinished, or a gap in a sequence. */
public final class PauseTransition extends Transition {
    public PauseTransition() { }
    public PauseTransition(Duration duration) { setDuration(duration); }

    @Override protected void interpolate(double fraction) { }
}
