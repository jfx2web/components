package luvmlfx;

import org.teavm.jso.browser.Window;

/** A page has one thread, which is its application thread. */
public final class Platform {
    private Platform() {}

    /** After the current event, in the order asked. */
    public static void runLater(Runnable action) { Window.setTimeout(action::run, 0); }

    public static boolean isFxApplicationThread() { return true; }

    /** @deprecated a page cannot quit; {@link Stage#close()} takes the scene away. */
    @Deprecated public static void exit() { throw new UnsupportedOperationException("a page cannot quit: use Stage.close() to take the scene away"); }
}
