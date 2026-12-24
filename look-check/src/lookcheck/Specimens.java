package lookcheck;

import java.util.*;
import java.util.function.BiConsumer;
import javafx.collections.FXCollections;
import javafx.css.PseudoClass;
import javafx.geometry.Orientation;
import javafx.scene.layout.*;
import javafx.scene.Node;
import javafx.scene.control.*;

/** Every control state that is drawn, a new node for each. */
interface Specimens {

    static <N extends Node> N forced(N node, String state) {
        node.pseudoClassStateChanged(PseudoClass.getPseudoClass(state), true);
        return node;
    }

    static <N extends Region> N sized(N node, double width, double height) {
        node.setPrefSize(width, height);
        return node;
    }

    static TitledPane titled(String title) {
        var pane = new TitledPane(title, new Label("Content"));
        pane.setAnimated(false);
        return pane;
    }

    static TabPane tabs(TabPane.TabClosingPolicy closing) {
        var tabs = new TabPane(new Tab("First", new Label("Content")), new Tab("Second", new Label("Content")));
        tabs.setTabClosingPolicy(closing);
        return tabs;
    }

    /** Three toggle buttons as one segmented row, the middle one selected. */
    static Node pills(int focused) {
        var row = new javafx.scene.layout.HBox();
        var classes = List.of("left-pill", "center-pill", "right-pill");
        for (var i = 0; i < 3; i++) {
            var b = new ToggleButton("A");
            b.getStyleClass().add(classes.get(i));
            b.setSelected(i == 1);
            row.getChildren().add(i == focused ? forced(b, "focused") : b);
        }
        row.setFillHeight(false);
        row.setMaxSize(javafx.scene.layout.Region.USE_PREF_SIZE, javafx.scene.layout.Region.USE_PREF_SIZE);
        return row;
    }

    static ContextMenu menu() {
        var wrap = new CheckMenuItem("Wrap text");
        wrap.setSelected(true);
        var small = new RadioMenuItem("Small");
        small.setSelected(true);
        var off = new MenuItem("Unavailable");
        off.setDisable(true);
        return new ContextMenu(new MenuItem("New"), new Menu("Open recent", null, new MenuItem("a")), new SeparatorMenuItem(), wrap, small,
            new RadioMenuItem("Large"), off);
    }

    /** The control with the state forced on the first part of it that the selector finds. */
    static <N extends javafx.scene.Parent> N inside(N node, String selector, String state) {
        var holder = new Pane(node);
        new javafx.scene.Scene(holder);
        holder.applyCss();
        holder.layout();
        forced(node.lookup(selector), state);
        holder.getChildren().clear();
        return node;
    }

    static ComboBox<String> combo(boolean editable) {
        var combo = new ComboBox<>(FXCollections.observableArrayList("Combo"));
        combo.setEditable(editable);
        combo.setValue("Combo");
        return combo;
    }

    static DialogPane dialog(String header) {
        var pane = new DialogPane();
        pane.setHeaderText(header);
        pane.setContentText("Content");
        forced(pane, header == null ? "no-header" : "header");
        pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        return pane;
    }

    static com.sun.javafx.scene.control.ContextMenuContent content() {
        var content = new com.sun.javafx.scene.control.ContextMenuContent(menu());
        content.getStyleClass().add("context-menu");
        content.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        return content;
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
        var focusedRows = new ListView<>(FXCollections.observableArrayList("One", "Two", "Three", "Four", "Five"));
        focusedRows.setPrefSize(160, 130);
        focusedRows.getSelectionModel().select(2);
        focusedRows.getFocusModel().focus(1);
        add.accept("list-view-focused", forced(focusedRows, "focused"));

        var scroll = new ScrollPane(sized(new Label("Content"), 300, 200));
        scroll.setPrefSize(160, 100);
        add.accept("scroll-pane", scroll);

        var split = sized(new SplitPane(new StackPane(new Label("Left")), new StackPane(new Label("Right"))), 160, 60);
        add.accept("split-pane", split);
        var stacked = sized(new SplitPane(new StackPane(new Label("Top")), new StackPane(new Label("Bottom"))), 100, 80);
        stacked.setOrientation(Orientation.VERTICAL);
        add.accept("split-pane-vertical", stacked);

        var shut = titled("Title");
        shut.setExpanded(false);
        add.accept("titled-pane-collapsed", shut);
        add.accept("titled-pane-focused", forced(titled("Title"), "focused"));

        var first = titled("First");
        var accordion = new Accordion(first, titled("Second"));
        accordion.setExpandedPane(first);
        add.accept("accordion", accordion);

        add.accept("tab-pane-closable", tabs(TabPane.TabClosingPolicy.ALL_TABS));
        add.accept("tab-pane-focused", forced(tabs(TabPane.TabClosingPolicy.UNAVAILABLE), "focused"));

        var uprightBar = new ToolBar(new Button("One"), new Button("Two"));
        uprightBar.setOrientation(Orientation.VERTICAL);
        add.accept("tool-bar-vertical", uprightBar);

        var keyedChoice = new ChoiceBox<>(FXCollections.observableArrayList("Choice"));
        keyedChoice.setValue("Choice");
        add.accept("choice-box-focused", forced(keyedChoice, "focused"));

        add.accept("menu-bar", new MenuBar(new Menu("File"), new Menu("Edit")));
        var checkedOff = new CheckBox("Check");
        checkedOff.setSelected(true);
        checkedOff.setDisable(true);
        add.accept("check-box-selected-disabled", checkedOff);
        add.accept("check-box-focused", forced(new CheckBox("Check"), "focused"));
        add.accept("check-box-hover", forced(new CheckBox("Check"), "hover"));
        add.accept("radio-button-focused", forced(new RadioButton("Radio"), "focused"));
        var radioFocused = new RadioButton("Radio");
        radioFocused.setSelected(true);
        add.accept("radio-button-selected-focused", forced(radioFocused, "focused"));
        var toggledFocused = new ToggleButton("Toggle");
        toggledFocused.setSelected(true);
        add.accept("toggle-button-selected-focused", forced(toggledFocused, "focused"));
        add.accept("toggle-button-pills", pills(-1));
        add.accept("toggle-button-pills-focused", pills(1));
        add.accept("hyperlink-hover", forced(new Hyperlink("Link"), "hover"));
        var visited = new Hyperlink("Link");
        visited.setVisited(true);
        add.accept("hyperlink-visited", visited);
        add.accept("hyperlink-focused", forced(new Hyperlink("Link"), "focused"));
        var upright = new Separator(javafx.geometry.Orientation.VERTICAL);
        upright.setPrefHeight(40);
        add.accept("separator-vertical", upright);
        add.accept("progress-bar-indeterminate", new ProgressBar(-1));
        add.accept("progress-indicator-50", new ProgressIndicator(0.5));
        add.accept("progress-indicator-done", new ProgressIndicator(1));
        add.accept("progress-indicator", new ProgressIndicator(-1));
        add.accept("slider-focused", forced(new Slider(0, 100, 50), "focused"));
        var tall = new Slider(0, 100, 25);
        tall.setOrientation(javafx.geometry.Orientation.VERTICAL);
        add.accept("slider-vertical", tall);
        add.accept("password-field", new PasswordField() {{ setText("Text"); }});
        var areaFocused = new TextArea("Text");
        areaFocused.setPrefSize(160, 80);
        add.accept("text-area-focused", forced(areaFocused, "focused"));
        add.accept("context-menu", content());
        add.accept("context-menu-focused", inside(content(), ".menu-item", "focused"));
        add.accept("menu-bar-hover", inside(new MenuBar(new Menu("File"), new Menu("Edit")), ".menu-button", "hover"));
        add.accept("menu-button", new MenuButton("Actions"));
        add.accept("menu-button-hover", forced(new MenuButton("Actions"), "hover"));
        add.accept("menu-button-focused", forced(new MenuButton("Actions"), "focused"));
        add.accept("menu-button-showing", forced(forced(new MenuButton("Actions"), "armed"), "showing"));
        var splitButton = new SplitMenuButton();
        splitButton.setText("Save");
        add.accept("split-menu-button", splitButton);
        var splitFocused = new SplitMenuButton();
        splitFocused.setText("Save");
        add.accept("split-menu-button-focused", forced(splitFocused, "focused"));
        add.accept("combo-box-editable", combo(true));
        add.accept("combo-box-focused", forced(combo(false), "focused"));
        var tip = new Label("Saves the file");
        tip.getStyleClass().setAll("tooltip");
        add.accept("tooltip", tip);
        add.accept("dialog-pane", dialog("Header"));
        add.accept("dialog-pane-plain", dialog(null));
        DataSpecimens.add(add);
        ChartSpecimens.add(add);
        FieldSpecimens.add(add);
        return list;
    }
}
