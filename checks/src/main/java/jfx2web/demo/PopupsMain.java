package jfx2web.demo;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.SplitMenuButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import jfx2web.Live;
import jfx2web.Theme;

import javafx.collections.FXCollections;
import javafx.util.Duration;
import jfx2web.*;

/** Every popup control once, each writing what happened into a label. */
public final class PopupsMain {
    static final Label last = ControlsMain.id("last", new Label("nothing"));

    public static void main(String[] args) {
        Theme.modena();
        var item = item("New");
        var wrap = new CheckMenuItem("Wrap text");
        wrap.setOnAction(e -> last.setText("wrap " + wrap.isSelected()));
        var group = new ToggleGroup();
        var small = radio("Small", group);
        var large = radio("Large", group);
        small.setSelected(true);
        var off = item("Unavailable");
        off.setDisable(true);
        var recent = new Menu("Open recent");
        var deeper = new Menu("Older");
        deeper.getItems().add(item("old.txt"));
        recent.getItems().addAll(item("a.txt"), item("b.txt"), deeper);
        var file = new Menu("File");
        file.getItems().addAll(item, recent, new SeparatorMenuItem(), wrap, small, large, off, new SeparatorMenuItem(), item("Exit"));
        var edit = new Menu("Edit");
        edit.getItems().addAll(item("Cut"), item("Copy"));
        var help = new Menu("Help");
        help.getItems().add(item("About"));
        var bar = new MenuBar(file, edit, help);

        var area = new Label("Right click here");
        area.setId("area");
        area.setContextMenu(new ContextMenu(item("Copy here"), item("Paste here")));

        var button = new MenuButton("Actions", null, item("Run"), item("Stop"));
        button.setId("actions");
        var split = new SplitMenuButton(item("Save as"), item("Export"));
        split.setText("Save");
        split.setId("split");
        split.setOnAction(e -> last.setText("Save"));

        var fruit = new ComboBox<>(FXCollections.observableArrayList("Apple", "Banana", "Cherry", "Date", "Elderberry", "Fig"));
        fruit.setId("fruit");
        fruit.setPromptText("Pick a fruit");
        fruit.setVisibleRowCount(4);
        var picked = ControlsMain.id("picked", new Label("none"));
        var changes = new int[1];
        var actions = ControlsMain.id("combo-actions", new Label("0"));
        fruit.setOnAction(e -> {
            picked.setText(String.valueOf(fruit.getValue()));
            actions.setText(String.valueOf(++changes[0]));
        });
        var typed = new ComboBox<String>();
        typed.getItems().addAll("Red", "Green");
        typed.setEditable(true);
        typed.setId("typed");
        typed.setPromptText("Colour");
        var colour = ControlsMain.id("colour", new Label("none"));
        typed.valueProperty().addListener((o, was, now) -> colour.setText(now));

        var tipped = new Button("Rest the pointer here");
        tipped.setId("tipped");
        var tip = new Tooltip("Saves the file");
        tip.setShowDelay(Duration.millis(100));
        tipped.setTooltip(tip);

        var ask = opener("ask", "Ask", () -> new Alert(Alert.AlertType.CONFIRMATION, "Delete the file?").web_show(r -> last.setText("answer " + r.getText())));
        var tell = opener("tell", "Tell", () -> {
            var alert = new Alert(Alert.AlertType.INFORMATION, "Saved.");
            alert.resultProperty().addListener((o, was, now) -> { if (now != null) last.setText("told " + now.getText()); });
            alert.show();
        });
        var name = opener("name", "Name it", () -> {
            var field = new TextField("untitled");
            field.setId("name-field");
            var dialog = new Dialog<String>();
            dialog.setTitle("Name");
            dialog.getDialogPane().setContent(field);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            dialog.setResultConverter(type -> type == ButtonType.OK ? field.getText() : "(none)");
            dialog.web_show(r -> last.setText("named " + r));
        });

        Live.mount("app", new VBox(10, bar, new HBox(12, area, button, split), new HBox(12, fruit, picked, actions),
            new HBox(12, typed, colour), new HBox(12, tipped, ask, tell, name), last));
    }

    static MenuItem item(String text) {
        var item = new MenuItem(text);
        item.setOnAction(e -> last.setText(text));
        return item;
    }

    static RadioMenuItem radio(String text, ToggleGroup group) {
        var item = new RadioMenuItem(text);
        item.setToggleGroup(group);
        item.setOnAction(e -> last.setText("size " + text));
        return item;
    }

    static Button opener(String id, String text, Runnable open) {
        var button = new Button(text);
        button.setId(id);
        button.setOnAction(e -> open.run());
        return button;
    }
}
