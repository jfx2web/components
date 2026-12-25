package javafx.scene.control;

import jfx2web.Bind;
import jfx2web.Dom;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;
import static luvml.Frags.*;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.ChoiceBoxCss;

/** A choice of one item from a short list: a select. The options are the items when it is shown. */
public class ChoiceBox<T> extends Control {
    final ObservableList<T> items;
    final ObjectProperty<T> value = new SimpleObjectProperty<>(this, "value");
    private SingleSelectionModel<T> selection;

    public ChoiceBox() { this(FXCollections.observableArrayList()); }

    public ChoiceBox(ObservableList<T> items) {
        this.items = items;
        getStyleClass().add("choice-box");
        Theme.needs("choice-box", ChoiceBoxCss::rules);
    }

    @Override
    protected MutableElement_I<?> web_render() {
        var options = frags();
        for (var i = 0; i < items.size(); i++) options.____(option(value(String.valueOf(i)), String.valueOf(items.get(i))));
        return select(options,
            Bind.to("selected", value, (el, v) -> Dom.value(el, String.valueOf(items.indexOf(v)))),
            onchange(e -> value.set(items.get(Integer.parseInt(e.value())))));
    }

    public final SingleSelectionModel<T> getSelectionModel() {
        if (selection == null) selection = SingleSelectionModel.web_of(() -> items, value);
        return selection;
    }
    public final ObservableList<T> getItems() { return items; }
    public final ObjectProperty<T> valueProperty() { return value; }
    public final T getValue() { return value.get(); }
    public final void setValue(T v) { value.set(v); }
}
