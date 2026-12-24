package jfx2web;

import java.util.function.Supplier;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/**
 * JavaFX's Application. A page's main class is written as a JavaFX one, except that launch is told how to make the
 * application, since a browser build cannot make a class it is only handed: {@code launch(Main::new, args)}.
 */
public abstract class Application {
    private static Application running;

    public void init() throws Exception { }
    public abstract void start(Stage primaryStage) throws Exception;
    /** When the page is left. */
    public void stop() throws Exception { }

    public static void launch(Supplier<? extends Application> app, String... args) {
        if (running != null) throw new IllegalStateException("launch may be called once");
        running = app.get();
        try {
            running.init();
            running.start(Stage.ofPage());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Js.listen(window(), "pagehide", false, e -> {
            try {
                running.stop();
            } catch (Exception failed) {
                throw new RuntimeException(failed);
            }
        });
    }

    /** @deprecated a browser build cannot find and construct the calling class: {@code launch(Main::new, args)}. */
    @Deprecated public static void launch(String... args) {
        throw new UnsupportedOperationException("in the browser, say which application: launch(Main::new, args)");
    }

    @JSBody(script = "return window;")
    private static native JSObject window();
}
