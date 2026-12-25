package javafx.scene.web;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Separator;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.ToolBar;
import javafx.scene.control.Tooltip;
import javafx.scene.paint.Color;
import jfx2web.EditorArea;
import jfx2web.EditorDom;
import jfx2web.PopupDom;
import jfx2web.Slot;
import jfx2web.Theme;

import static luvml.E.*;

import java.util.ArrayList;
import javafx.collections.FXCollections;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.HtmlEditorCss;

/** Formatted text typed by the user, with modena's two tool bars. The commands are the browser's document.execCommand. */
public class HTMLEditor extends Control {
    private static final String[]
        FORMATS = {"Paragraph", "Heading 1", "Heading 2", "Heading 3", "Heading 4", "Heading 5", "Heading 6"},
        TAGS = {"p", "h1", "h2", "h3", "h4", "h5", "h6"},
        FONTS = {"Segoe UI", "Arial", "Courier New", "Georgia", "Tahoma", "Times New Roman", "Trebuchet MS", "Verdana"},
        SIZES = {"1 (8pt)", "2 (10pt)", "3 (12pt)", "4 (14pt)", "5 (18pt)", "6 (24pt)", "7 (36pt)"};

    final EditorArea area = new EditorArea(this);
    /** The toggles that show the state of the selection, with their commands. */
    private final ArrayList<ToggleButton> toggles = new ArrayList<>();
    private final ArrayList<String> commands = new ArrayList<>();
    private final ComboBox<String> format = chooser("format", "Format", FORMATS);
    private final ComboBox<String> font = chooser("font-family", "Font", FONTS);
    private final ComboBox<String> size = chooser("font-size", "Size", SIZES);
    /** True while the controls are being set to show the selection, so that they do not act on it. */
    private boolean reflecting;

    public HTMLEditor() {
        getStyleClass().add("html-editor");
        Theme.needs("html-editor", HtmlEditorCss::rules);
        format.setOnAction(e -> chosen("formatBlock", format, TAGS[Math.max(0, format.getItems().indexOf(format.getValue()))]));
        font.setOnAction(e -> chosen("fontName", font, font.getValue()));
        size.setOnAction(e -> chosen("fontSize", size, size.getValue() == null ? "3" : size.getValue().substring(0, 1)));
        var alignment = new ToggleGroup();
        var top = bar("top-toolbar",
            button("cut", "Cut", () -> run("cut", null)), button("copy", "Copy", () -> run("copy", null)), button("paste", "Paste", this::paste),
            new Separator(Orientation.VERTICAL),
            aligned("align-left", "Align Left", "justifyLeft", alignment), aligned("align-center", "Align Center", "justifyCenter", alignment),
            aligned("align-right", "Align Right", "justifyRight", alignment), aligned("align-justify", "Justify", "justifyFull", alignment),
            new Separator(Orientation.VERTICAL),
            button("outdent", "Decrease Indent", () -> run("outdent", null)), button("indent", "Increase Indent", () -> run("indent", null)),
            new Separator(Orientation.VERTICAL),
            toggle("bullets", "Bulleted List", "insertUnorderedList"), toggle("numbers", "Numbered List", "insertOrderedList"),
            new Separator(Orientation.VERTICAL),
            colour("foreground", "foreColor", Color.rgb(0, 0, 0)), colour("background", "hiliteColor", Color.rgb(255, 255, 255)));
        var bottom = bar("bottom-toolbar", format, font, size,
            toggle("bold", "Bold", "bold"), toggle("italic", "Italic", "italic"), toggle("underline", "Underline", "underline"),
            toggle("strike", "Strikethrough", "strikeThrough"),
            new Separator(Orientation.VERTICAL), button("hr", "Insert Horizontal Line", () -> run("insertHorizontalRule", null)));
        getChildren().addAll(top, bottom, area);
    }

    private static ComboBox<String> chooser(String name, String prompt, String[] items) {
        var combo = new ComboBox<>(FXCollections.observableArrayList(items));
        combo.getStyleClass().add(name + "-menu-button");
        combo.setPromptText(prompt);
        return combo;
    }

    /** A press in a tool bar leaves the focus and the selection in the editor. */
    private static ToolBar bar(String styleClass, Node... items) {
        var bar = new ToolBar(items);
        bar.getStyleClass().add(styleClass);
        bar.web_whenShown(el -> PopupDom.listen(el, "mousedown", e -> PopupDom.prevent(e)));
        return bar;
    }

    private static <B extends ButtonBase> B iconed(B button, String name, String tip) {
        button.getStyleClass().add("html-editor-" + name);
        button.setGraphic(new Slot("html-editor-icon"));
        button.setTooltip(new Tooltip(tip));
        return button;
    }

    private Button button(String name, String tip, Runnable action) {
        var button = iconed(new Button(), name, tip);
        button.setOnAction(e -> action.run());
        return button;
    }

    private ToggleButton toggle(String name, String tip, String command) {
        var button = iconed(new ToggleButton(), name, tip);
        toggles.add(button);
        commands.add(command);
        button.setOnAction(e -> run(command, null));
        return button;
    }

    private ToggleButton aligned(String name, String tip, String command, ToggleGroup group) {
        var button = toggle(name, tip, command);
        button.setToggleGroup(group);
        return button;
    }

    private ColorPicker colour(String name, String command, Color start) {
        var picker = new ColorPicker(start);
        picker.getStyleClass().add("html-editor-" + name);
        picker.setOnAction(e -> run(command, ColorPicker.web_web(picker.getValue())));
        return picker;
    }

    private void chosen(String command, ComboBox<String> from, String value) {
        if (!reflecting && from.getValue() != null) run(command, value);
    }

    private void run(String command, String value) {
        if (area.web_element() == null || isDisable()) return;
        EditorDom.restore(area.web_element());
        EditorDom.exec(command, value);
        web_reflect();
    }

    private void paste() {
        if (area.web_element() == null || isDisable()) return;
        EditorDom.restore(area.web_element());
        EditorDom.paste(area.web_element());
    }

    /** The toggles and the format show what the selection has. */
    public void web_reflect() {
        reflecting = true;
        for (var i = 0; i < toggles.size(); i++) toggles.get(i).setSelected(EditorDom.state(commands.get(i)));
        var tag = EditorDom.value("formatBlock");
        var at = -1;
        for (var i = 0; i < TAGS.length; i++) if (TAGS[i].equals(tag)) at = i;
        format.setValue(at < 0 ? null : FORMATS[at]);
        reflecting = false;
    }

    /** The edited document, as JavaFX writes it. */
    public String getHtmlText() { return "<html dir=\"ltr\"><head></head><body contenteditable=\"true\">" + area.html() + "</body></html>"; }

    /** Shows the body of this HTML; its scripts and event handlers are dropped. */
    public void setHtmlText(String htmlText) { area.load(htmlText == null ? "" : htmlText); }

    @Override public void requestFocus() { if (area.web_element() != null) EditorDom.restore(area.web_element()); }

    @Override
    protected MutableElement_I<?> web_render() { return div(web_childrenFragment()); }
}
