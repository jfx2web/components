package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/**
 * Lets {@link Dialog#showAndWait} really wait. A browser cannot block, but TeaVM can suspend a Java thread while the page
 * lives on; an event handler is not in a thread. A page that wants showAndWait calls {@code Waiting.allow()} once in main:
 * from then on button and menu actions run in a thread of their own, started at once. Other pages carry none of this.
 */
public final class Waiting {
    private static java.util.function.Consumer<Runnable> starter;
    private static boolean inThread;

    private Waiting() {}

    public static void allow() {
        starter = action -> {
            var thread = new Thread(() -> {
                var was = inThread;
                inThread = true;
                try { action.run(); } finally { inThread = was; }
            });
            atOnce(thread::start);
        };
    }

    /** Whether the code that asks may wait: it runs in an action, and the page has allowed it. */
    public static boolean possible() { return inThread; }

    /** Around a wait: other events that come meanwhile are not in this thread. */
    public static void begin() { inThread = false; }
    public static void end() { inThread = true; }

    /** Runs the action of a button-like component, in a thread of its own if the page allows waiting. */
    public static void run(Runnable action) {
        if (starter == null || inThread) action.run();
        else starter.accept(action);
    }

    @JSFunctor private interface Start extends JSObject { void start(); }

    /** TeaVM starts a thread on a timer; this takes the timer's job and does it now, so preventDefault still counts. */
    @JSBody(params = "start", script = "var real = window.setTimeout; var later = null; window.setTimeout = function (job) { later = job; return 0; };"
        + "try { start(); } finally { window.setTimeout = real; } if (later) later();")
    private static native void atOnce(Start start);
}
