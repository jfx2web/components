package lookcheck;

import java.util.*;
import java.util.function.BiConsumer;
import javafx.collections.FXCollections;
import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.control.*;

/** Every control state that is drawn, a new node for each. */
interface Specimens {

    static <N extends Node> N forced(N node, String state) {
        node.pseudoClassStateChanged(PseudoClass.getPseudoClass(state), true);
        return node;
    }

    static List<Specimen> all() {
        var list = new ArrayList<Specimen>();
        BiConsumer<String, Node> add = (n, c) -> list.add(new Specimen(n, c));

        add.accept("button", new Button("Button"));
        for (var s : List.of("hover", "armed", "focused")) add.accept("button-" + s, forced(new Button("Button"), s));
        var disabled = new Button("Button");
        disabled.setDisable(true);
        add.accept("button-disabled", disabled);
        var def = new Button("Button");
        def.setDefaultButton(true);
        add.accept("button-default", def);

        add.accept("toggle-button", new ToggleButton("Toggle"));
        var toggled = new ToggleButton("Toggle");
        toggled.setSelected(true);
        add.accept("toggle-button-selected", toggled);
        add.accept("label", new Label("Label"));

        add.accept("text-field", new TextField("Text"));
        add.accept("text-field-focused", forced(new TextField("Text"), "focused"));
        var prompt = new TextField();
        prompt.setPromptText("Prompt");
        add.accept("text-field-prompt", prompt);

        add.accept("check-box", new CheckBox("Check"));
        var checked = new CheckBox("Check");
        checked.setSelected(true);
        add.accept("check-box-selected", checked);
        var maybe = new CheckBox("Check");
        maybe.setIndeterminate(true);
        add.accept("check-box-indeterminate", maybe);

        add.accept("radio-button", new RadioButton("Radio"));
        var radio = new RadioButton("Radio");
        radio.setSelected(true);
        add.accept("radio-button-selected", radio);

        add.accept("hyperlink", new Hyperlink("Link"));
        var separator = new Separator();
        separator.setPrefWidth(100);
        add.accept("separator", separator);
        add.accept("progress-bar-50", new ProgressBar(0.5));
        add.accept("slider", new Slider(0, 100, 50));

        var choice = new ChoiceBox<>(FXCollections.observableArrayList("Choice"));
        choice.setValue("Choice");
        add.accept("choice-box", choice);
        var combo = new ComboBox<>(FXCollections.observableArrayList("Combo"));
        combo.setValue("Combo");
        add.accept("combo-box", combo);

        var rows = new ListView<>(FXCollections.observableArrayList("One", "Two", "Three", "Four", "Five"));
        rows.setPrefSize(160, 130);
        rows.getSelectionModel().select(2);
        add.accept("list-view", rows);

        var titled = new TitledPane("Title", new Label("Content"));
        titled.setAnimated(false);
        add.accept("titled-pane", titled);

        var tabs = new TabPane(new Tab("First", new Label("Content")), new Tab("Second", new Label("Content")));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        add.accept("tab-pane", tabs);

        var area = new TextArea("Text");
        area.setPrefSize(160, 80);
        add.accept("text-area", area);
        add.accept("tool-bar", new ToolBar(new Button("One"), new Button("Two")));
        add.accept("menu-bar", new MenuBar(new Menu("File"), new Menu("Edit")));
        return list;
    }
}
