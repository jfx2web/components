package jfx2web.demo;

import javafx.application.Platform;
import javafx.concurrent.Service;
import javafx.concurrent.Task;
import javafx.scene.Node;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import static jfx2web.demo.BaseMain.*;

import jfx2web.*;
import javafx.concurrent.Task;

/** A Task and a Service that sleep between their steps. */
final class CoreTasks {
    static Node build() {
        var log = label("log", "");
        var bar = new ProgressBar(0);
        bar.setId("progress");
        var service = new Service<String>() {
            @Override
            protected Task<String> createTask() {
                return new Task<String>() {
                    @Override
                    protected String call() throws Exception {
                        for (var i = 1; i <= 10; i++) {
                            Thread.sleep(40);
                            updateProgress(i, 10);
                            updateMessage("step " + i);
                        }
                        return "done " + Platform.isFxApplicationThread();
                    }
                };
            }
        };
        bar.progressProperty().bind(service.progressProperty());
        service.stateProperty().addListener((o, was, now) -> log.setText(log.getText() + now + " "));
        service.setOnSucceeded(e -> log.setText(log.getText() + service.getValue() + " " + service.getMessage()));
        var run = button("run", "run", () -> {
            log.setText("");
            service.restart();
        });
        var stop = button("stop", "cancel", service::cancel);
        return new VBox(6, new HBox(8, run, stop, bar), log);
    }
}
