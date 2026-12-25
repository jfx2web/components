package javafx.scene.control;

import javafx.scene.Node;
import javafx.scene.layout.Pane;
import jfx2web.Bind;
import jfx2web.Disclosed;
import jfx2web.Slot;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Consumer;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.DialogCss;

/** The inside of a dialog: header, graphic, content and the buttons. With no dialog around it, it is a pane like any other. */
public class DialogPane extends Pane {
    final StringProperty headerText = new SimpleStringProperty(this, "headerText");
    final StringProperty contentText = new SimpleStringProperty(this, "contentText");
    final ObjectProperty<Node> content = new SimpleObjectProperty<>(this, "content");
    final ObjectProperty<Node> graphic = new SimpleObjectProperty<>(this, "graphic");
    final ObservableList<ButtonType> buttonTypes = FXCollections.observableArrayList();
    private final Map<ButtonType, Button> buttons = new IdentityHashMap<>();
    private final Slot header = new Slot("header-panel");
    private final Slot graphicBox = new Slot("graphic-container");
    private final Slot side = new Slot("graphic-holder");
    private final Slot buttonRow = new Slot("container").display("flex");
    private final Label headerLabel = new Label();
    private final Label contentLabel = new Label();
    private Disclosed details;
    /** What a press of one of the buttons does; the dialog sets it. */
    Consumer<ButtonType> pressed;

    public DialogPane() {
        getStyleClass().add("dialog-pane");
        Theme.needs("dialog-pane", DialogCss::rules);
        contentLabel.getStyleClass().add("content");
        var bar = new Slot("button-bar");
        bar.getChildren().add(buttonRow);
        getChildren().addAll(header, side, contentLabel, bar);
        headerText.addListener((o, was, now) -> arrange());
        contentText.addListener((o, was, now) -> arrange());
        content.addListener((o, was, now) -> arrange());
        graphic.addListener((o, was, now) -> arrange());
        buttonTypes.addListener((ListChangeListener<ButtonType>) c -> rebuild());
        arrange();
    }

    boolean web_hasHeader() { return headerText.get() != null && !headerText.get().isEmpty(); }

    private void arrange() {
        headerLabel.setText(headerText.get() == null ? "" : headerText.get());
        contentLabel.setText(contentText.get() == null ? "" : contentText.get());
        graphicBox.show(graphic.get());
        header.getChildren().clear();
        side.getChildren().clear();
        if (web_hasHeader()) header.getChildren().addAll(headerLabel, graphicBox);
        else side.getChildren().add(graphicBox);
        header.setManaged(web_hasHeader());
        side.setManaged(!web_hasHeader());
        var shown = content.get() != null ? wrapped(content.get()) : contentLabel;
        if (getChildren().get(2) != shown) getChildren().set(2, shown);
    }

    private static Node wrapped(Node node) {
        if (!node.getStyleClass().contains("content")) node.getStyleClass().add("content");
        return node;
    }

    private void rebuild() {
        buttons.keySet().removeIf(type -> !buttonTypes.contains(type));
        var hasDefault = false;
        var hasCancel = false;
        var all = new ArrayList<Node>();
        for (var type : buttonTypes) {
            var button = buttons.computeIfAbsent(type, this::button);
            button.setDefaultButton(!hasDefault && type.getButtonData().isDefaultButton());
            button.setCancelButton(!hasCancel && type.getButtonData().isCancelButton());
            hasDefault |= button.isDefaultButton();
            hasCancel |= button.isCancelButton();
            all.add(button);
        }
        if (details != null) all.add(details.link);
        web_sync(buttonRow.getChildren(), all);
    }

    private Button button(ButtonType type) {
        var button = new Button(type.getText());
        button.setOnAction(e -> { if (pressed != null) pressed.accept(type); });
        return button;
    }

    public Node lookupButton(ButtonType type) { return buttons.get(type); }

    @Override
    protected MutableElement_I<?> web_render() {
        var headed = headerText.map(t -> !t.isEmpty()).orElse(false);
        return div(Bind.pseudoClass("header", headed), Bind.pseudoClass("no-header", headed.map(h -> !h).orElse(true)), web_childrenFragment());
    }

    /** What "Show Details" opens under the content. */
    public final ObjectProperty<Node> expandableContentProperty() {
        if (details == null) {
            details = new Disclosed();
            getChildren().add(3, details.holder);
            rebuild();
        }
        return details.content;
    }
    public final Node getExpandableContent() { return details == null ? null : details.content.get(); }
    public final void setExpandableContent(Node value) { expandableContentProperty().set(value); }
    public final BooleanProperty expandedProperty() {
        expandableContentProperty();
        return details.expanded;
    }
    public final boolean isExpanded() { return details != null && details.expanded.get(); }
    public final void setExpanded(boolean value) { expandedProperty().set(value); }

    public final StringProperty headerTextProperty() { return headerText; }
    public final String getHeaderText() { return headerText.get(); }
    public final void setHeaderText(String value) { headerText.set(value); }
    public final StringProperty contentTextProperty() { return contentText; }
    public final String getContentText() { return contentText.get(); }
    public final void setContentText(String value) { contentText.set(value); }
    public final ObjectProperty<Node> contentProperty() { return content; }
    public final Node getContent() { return content.get(); }
    public final void setContent(Node value) { content.set(value); }
    public final ObjectProperty<Node> graphicProperty() { return graphic; }
    public final Node getGraphic() { return graphic.get(); }
    public final void setGraphic(Node value) { graphic.set(value); }
    public final ObservableList<ButtonType> getButtonTypes() { return buttonTypes; }
}
