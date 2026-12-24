package jfx2web.demo;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import jfx2web.*;

/** The controls in JavaFX's modena look, on tabs. ?base=3a3f44 at the end of the address draws them from another base colour. */
public final class GalleryMain {
    public static void main(String[] args) {
        if (args.length > 0 && !args[0].isEmpty()) Theme.modena(args[0]);
        else Theme.modena();
        var tabs = new TabPane(new Tab("Controls", controls()), new Tab("List", list()), new Tab("Panes", panes()));
        tabs.setPrefSize(560, 360);
        Live.mount("app", tabs);
    }

    static Node controls() {
        var group = new ToggleGroup();
        RadioButton small = new RadioButton("Small"), large = new RadioButton("Large");
        small.setToggleGroup(group);
        large.setToggleGroup(group);
        small.setSelected(true);
        var ok = new Button("OK");
        ok.setDefaultButton(true);
        var off = new Button("Disabled");
        off.setDisable(true);
        var toggle = new ToggleButton("Toggle");
        toggle.setSelected(true);
        var check = new CheckBox("Check me");
        check.setSelected(true);
        var some = new CheckBox("Some of them");
        some.setIndeterminate(true);
        var name = new TextField();
        name.setPromptText("Your name");
        var secret = new PasswordField();
        secret.setText("secret");
        var choice = new ChoiceBox<>(FXCollections.observableArrayList("Red", "Green", "Blue"));
        choice.setValue("Green");
        var slider = new Slider(0, 100, 40);
        var bar = new ProgressBar(0);
        bar.progressProperty().bind(slider.valueProperty().divide(100));
        var value = new Label();
        value.textProperty().bind(Bindings.createStringBinding(() -> Math.round(slider.getValue()) + " %", slider.valueProperty()));
        return padded(new VBox(12, row(ok, new Button("Cancel"), off, toggle, new Hyperlink("A link")), row(check, some, small, large),
            row(name, secret, choice), new Separator(), row(slider, bar, value), new TextArea("Several lines\nof text")));
    }

    static Node list() {
        var rows = new ListView<>(FXCollections.observableArrayList("One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen"));
        rows.setPrefSize(200, 240);
        rows.getSelectionModel().select(2);
        var chosen = new Label();
        chosen.textProperty().bind(Bindings.concat("Selected: ", rows.getSelectionModel().selectedItemProperty()));
        return padded(new HBox(12, rows, chosen));
    }

    static Node panes() {
        var first = new TitledPane("First", new Label("Content of the first"));
        var accordion = new Accordion(first, new TitledPane("Second", new Label("Content of the second")));
        accordion.setExpandedPane(first);
        var split = new SplitPane(accordion, new StackPane(new Label("Drag the divider")));
        split.setPrefSize(520, 180);
        return padded(new VBox(12, new ToolBar(new Button("New"), new Button("Open"), new Button("Save")), split));
    }

    static HBox row(Node... nodes) {
        var row = new HBox(10, nodes);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    static VBox padded(Node node) {
        var box = new VBox(0, node);
        box.setPadding(new Insets(12));
        return box;
    }
}
