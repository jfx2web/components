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
    static boolean inThread;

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

    static void run(Runnable action) {
        if (starter == null || inThread) action.run();
        else starter.accept(action);
    }

    @JSFunctor private interface Start extends JSObject { void start(); }

    /** TeaVM starts a thread on a timer; this takes the timer's job and does it now, so preventDefault still counts. */
    @JSBody(params = "start", script = "var real = window.setTimeout; var later = null; window.setTimeout = function (job) { later = job; return 0; };"
        + "try { start(); } finally { window.setTimeout = real; } if (later) later();")
    private static native void atOnce(Start start);
}
