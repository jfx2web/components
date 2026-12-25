package jfx2web.demo;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.web.WebView;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import jfx2web.ChosenFile;
import javafx.stage.FileChooser.ExtensionFilter;
import jfx2web.Live;
import jfx2web.Theme;

import static jfx2web.demo.DataViews.*;

import java.util.Base64;
import javafx.beans.binding.Bindings;
import javafx.util.Duration;
import jfx2web.*;

/** Tree table, table editing and columns, web view, media and file choosers. */
public final class MoreMain {
    public static void main(String[] args) {
        Theme.modena();
        var holder = named("specimens-holder", new VBox(8));
        var specimens = button("specimens", () -> MoreSpecimens.show(holder));
        Live.mount("app", new VBox(8, new HBox(12, MoreViews.treeTable(), MoreViews.table(), MoreViews.list()),
            new HBox(12, web(), media(), files()), specimens, holder));
    }

    private static Node web() {
        var view = named("web", new WebView());
        view.setPrefSize(300, 100);
        var engine = view.getEngine();
        var errors = named("web-error", new Label());
        engine.setOnError(e -> errors.setText(e.getMessage()));
        var state = named("web-state", new Label());
        state.textProperty().bind(Bindings.createStringBinding(() -> engine.getLoadWorker().getState() + " title=" + engine.getTitle() + " location=" + engine.getLocation()
            + " cross=" + engine.web_isCrossOrigin(), engine.getLoadWorker().stateProperty(), engine.titleProperty(), engine.locationProperty(), engine.web_crossOriginProperty()));
        var result = named("web-result", new Label());
        Runnable script = () -> {
            try {
                result.setText(String.valueOf(engine.executeScript("document.title + ' ' + (6 * 7)")) + " " + engine.executeScript("6 * 7"));
            } catch (SecurityException e) {
                result.setText("refused: " + e.getMessage());
            }
        };
        // tries to change this page, to read its storage and to send the window elsewhere; says what it reached
        var hostile = "<title>Hostile</title><script>var got = []; try { parent.document.title = 'taken'; got.push('page'); } catch (e) { }"
            + "try { localStorage.length; got.push('storage'); } catch (e) { } try { if (parent.takeAway) top.location.hash = 'taken'; got.push('window'); } catch (e) { }"
            + "parent.postMessage('reached: ' + got.join(' '), '*');</script>";
        Runnable address = () -> {
            try {
                engine.load(" java\tscript:parent.document.title='taken'");
            } catch (IllegalArgumentException e) {
                result.setText("refused: " + e.getMessage());
            }
        };
        var buttons = new HBox(4, button("html", () -> engine.web_loadTrustedContent("<title>Inside</title><p>hello</p>")),
            button("hostile", () -> engine.loadContent(hostile)), button("trusted", () -> engine.web_loadTrustedContent(hostile)), button("address", address),
            button("foreign", () -> engine.load("data:text/html,<title>Far</title>away")), button("script", script));
        return new VBox(4, view, buttons, state, result, errors);
    }

    /** A quiet tone, 8000 samples a second, as a WAV data URL. */
    static String wav(double seconds) {
        var n = (int) (8000 * seconds);
        var b = new byte[44 + n];
        var head = "RIFF....WAVEfmt ";
        for (var i = 0; i < head.length(); i++) b[i] = (byte) head.charAt(i);
        le(b, 4, 36 + n, 4);
        le(b, 16, 16, 4);
        le(b, 20, 1, 2);
        le(b, 22, 1, 2);
        le(b, 24, 8000, 4);
        le(b, 28, 8000, 4);
        le(b, 32, 1, 2);
        le(b, 34, 8, 2);
        for (var i = 0; i < 4; i++) b[36 + i] = (byte) "data".charAt(i);
        le(b, 40, n, 4);
        for (var i = 0; i < n; i++) b[44 + i] = (byte) (128 + 20 * Math.sin(i * 0.3));
        return "data:audio/wav;base64," + Base64.getEncoder().encodeToString(b);
    }

    private static void le(byte[] b, int at, int value, int bytes) {
        for (var i = 0; i < bytes; i++) b[at + i] = (byte) (value >> 8 * i);
    }

    private static Node media() {
        var player = new MediaPlayer(new Media(wav(2)));
        var view = named("media", new MediaView(player));
        view.setFitWidth(200);
        var events = named("media-events", new Label());
        player.setOnReady(() -> events.setText(events.getText() + " ready"));
        player.setOnPlaying(() -> events.setText(events.getText() + " playing"));
        player.setOnPaused(() -> events.setText(events.getText() + " paused"));
        player.setOnStopped(() -> events.setText(events.getText() + " stopped"));
        player.setOnEndOfMedia(() -> events.setText(events.getText() + " end"));
        var state = named("media-state", new Label());
        state.textProperty().bind(Bindings.createStringBinding(() -> player.getStatus() + " " + Math.round(player.getTotalDuration().toMillis()) + " vol=" + player.getVolume()
            + " mute=" + player.isMute() + " rate=" + player.getRate(), player.statusProperty(), player.totalDurationProperty(), player.volumeProperty(),
            player.muteProperty(), player.rateProperty()));
        var time = named("media-time", new Label());
        time.textProperty().bind(player.currentTimeProperty().map(t -> String.valueOf(Math.round(t.toMillis()))));
        var bad = button("media-bad", () -> {
            var broken = new MediaPlayer(new Media("data:audio/wav;base64,AAAA"));
            broken.setOnError(() -> events.setText("error " + broken.getStatus() + " " + broken.getError().getMessage()));
        });
        var buttons = new HBox(4, button("play", player::play), button("pause", player::pause), button("stop", player::stop),
            button("seek", () -> player.seek(Duration.seconds(1.5))), button("mute", () -> player.setMute(!player.isMute())),
            button("quieter", () -> player.setVolume(0.25)), button("faster", () -> player.setRate(2)));
        return new VBox(4, view, buttons, bad, state, time, events);
    }

    private static Node files() {
        var out = named("file-out", new Label());
        var chooser = new FileChooser();
        chooser.getExtensionFilters().add(new ExtensionFilter("Text", "*.txt", "*.md"));
        chooser.setInitialFileName("saved.txt");
        var open = button("open-file", () -> {
            try {
                chooser.showOpenDialog(file -> {
                    if (file == null) out.setText("cancelled");
                    else file.readText(text -> out.setText(file.getName() + " " + file.length() + " " + text), out::setText);
                });
            } catch (IllegalStateException e) {
                out.setText("refused: " + e.getMessage());
            }
        });
        var bytes = button("open-many", () -> chooser.showOpenMultipleDialog(files -> {
            out.setText(files == null ? "cancelled" : String.join(",", files.stream().map(ChosenFile::getName).toList()));
            if (files != null) files.get(0).readBytes(b -> out.setText(out.getText() + " " + b.length + " " + b[0]), out::setText);
        }));
        var folder = button("open-folder", () -> new DirectoryChooser().showDialog(dir -> out.setText(dir == null ? "cancelled"
            : dir.getName() + ": " + String.join(",", dir.listFiles().stream().map(ChosenFile::getPath).sorted().toList()))));
        return new VBox(4, new HBox(4, open, bytes, folder, button("save", () -> chooser.web_save("saved text"))), out);
    }
}
