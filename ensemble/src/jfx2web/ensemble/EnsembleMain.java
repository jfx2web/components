package jfx2web.ensemble;

import jfx2web.*;
import org.teavm.jso.JSBody;

/** The one page: {@code ensemble.html} is the menu, {@code ensemble.html?sample=charts/bar/chart} one sample as Ensemble shows it. */
public final class EnsembleMain extends Application {
    private Sample shown;

    public static void main(String[] args) {
        Waiting.allow();
        launch(EnsembleMain::new, args);
    }

    @Override
    public void start(Stage stage) {
        Theme.modena();
        var path = query("sample");
        Parent root;
        try {
            root = path == null ? Menu.build() : sample(path, stage);
        } catch (Throwable failure) {
            failed(failure);
            return;
        }
        stage.setScene(new Scene(root));
        stage.show();
        if (shown != null) Platform.runLater(() -> {
            try {
                shown.play().run();
                done();
            } catch (Throwable failure) {
                failed(failure);
            }
        });
    }

    /** Centred, a resizable sample as large as the window, as in Ensemble's sample container. */
    private Parent sample(String path, Stage stage) throws Exception {
        shown = Samples.make(path);
        if (shown == null) throw new IllegalArgumentException("no such sample in this build: " + path);
        stage.setTitle(path);
        var holder = new StackPane(shown.content().make());
        holder.setId("sample");
        holder.setStyle("width: 100vw; height: 100vh; overflow: hidden");
        return holder;
    }

    @Override
    public void stop() throws Exception {
        if (shown != null) shown.stop().run();
    }

    private static void failed(Throwable failure) {
        var text = failure.getClass().getName() + ": " + failure.getMessage();
        report(text);
        failure.printStackTrace();
    }

    @JSBody(params = {"name"}, script = "return new URLSearchParams(location.search).get(name);")
    private static native String query(String name);

    @JSBody(params = {"text"}, script = "document.body.setAttribute('data-error', text);")
    private static native void report(String text);

    @JSBody(script = "document.body.setAttribute('data-playing', 'true');")
    private static native void done();
}
