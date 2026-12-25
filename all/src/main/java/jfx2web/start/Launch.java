package jfx2web.start;

import javafx.application.Application;
import jfx2web.Theme;
import jfx2web.Waiting;

/**
 * In the page: starts the application that the build made at a launch call, as JavaFX starts it. It has the modena look, the browser's window is its
 * window, and its scene is always exactly as large: what can shrink does, and only what cannot is reached by scrolling.
 */
public final class Launch {
    private static final String WINDOW = "body { margin: 0; } .jfx2web-stage { height: 100vh; height: 100dvh; min-width: 0 !important; min-height: 0 !important; overflow: auto; grid-template: minmax(0, 1fr) / minmax(0, 1fr); }";

    private Launch() {}

    public static void run(Application app, String[] args) {
        JavaGaps.properties();
        Theme.modena();
        Theme.always("window", WINDOW);
        Waiting.start(() -> Application.launch(() -> app, args));
    }
}
