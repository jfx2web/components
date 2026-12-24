package jfx2web;

import org.teavm.jso.browser.Window;

/** A page has one thread, which is its application thread. */
public final class Platform {
    private Platform() {}

    /** Whether the page runs on an Apple device, whose shortcut key is Meta. */
    public static boolean isMac() { return InputEvent.mac(); }

    /** After the current event, in the order asked. */
    public static void runLater(Runnable action) { Window.setTimeout(action::run, 0); }

    /** False inside a thread of its own (a Task's call), true in events and the first run. */
    public static boolean isFxApplicationThread() { return "main".equals(Thread.currentThread().getName()); }

    /** @deprecated a page cannot quit; {@link Stage#close()} takes the scene away. */
    @Deprecated public static void exit() { throw new UnsupportedOperationException("a page cannot quit: use Stage.close() to take the scene away"); }
}
