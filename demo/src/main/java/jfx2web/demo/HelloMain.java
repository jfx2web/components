package jfx2web.demo;

import javafx.beans.binding.Bindings;
import jfx2web.*;

/** Hello world, written as in JavaFX: controls, properties, bindings and handlers; luvml HTML inside each control. */
public final class HelloMain {
    public static void main(String[] args) {
        var name = new TextField();
        name.setPromptText("Your name");
        var hello = new Button("Say hello");
        hello.disableProperty().bind(name.textProperty().isEmpty());
        var letters = new Label();
        letters.textProperty().bind(name.textProperty().length().asString("%d letters"));
        var greeting = new Label("Hello, world!");
        var history = new VBox(4);
        var clear = new Button("Clear");
        clear.visibleProperty().bind(Bindings.isNotEmpty(history.getChildren()));

        hello.setOnAction(e -> {
            greeting.setText("Hello, " + name.getText() + "!");
            history.getChildren().add(new Label("said hello to " + name.getText()));
            name.setText("");
        });
        clear.setOnAction(e -> {
            history.getChildren().clear();
            greeting.setText("Hello, world!");
        });

        var bar = new HBox(8, name, hello, letters);
        bar.setAlignment(Pos.CENTER_LEFT);
        Live.mount("app", new VBox(12, bar, greeting, history, clear));
    }
}
