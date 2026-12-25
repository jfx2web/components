package javafx.scene.control;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.layout.Region;
import jfx2web.Bind;
import jfx2web.Dom;
import jfx2web.EmptyRows;
import jfx2web.Live;
import jfx2web.RowInput;
import jfx2web.Slot;
import jfx2web.Theme;
import jfx2web.VirtualFlow;

import static luvml.A.*;
import static luvml.E.*;

import java.util.List;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.event.EventType;
import javafx.util.Callback;
import luvml.DomEvent;
import org.teavm.jso.JSObject;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.ListViewCss;

/**
 * A list of items, shown by {@link ListCell}s made by the cell factory. The rows follow the items list: an added, removed
 * or moved item adds, removes or moves only its row. A FilteredList or SortedList works as the items. Only the rows in
 * sight are in the page. A click selects a row; with the list focused, arrows, Home, End, PageUp and PageDown move the selection.
 */
public class ListView<T> extends Control {
    /** What the handlers of an edit are given. */
    public static class EditEvent<T> extends Event {
        private static final EventType<Event> EDIT = new EventType<>(Event.ANY, "LIST_VIEW_EDIT");
        private final transient ListView<T> list;
        private final int index;
        private final transient T newValue;

        EditEvent(ListView<T> list, int index, T newValue) {
            super(EDIT);
            this.list = list;
            this.index = index;
            this.newValue = newValue;
        }

        @Override public ListView<T> getSource() { return list; }
        public int getIndex() { return index; }
        public T getNewValue() { return newValue; }
    }

    final ObjectProperty<ObservableList<T>> items = new SimpleObjectProperty<>(this, "items", FXCollections.observableArrayList());
    final ObjectProperty<Callback<ListView<T>, ListCell<T>>> cellFactory = new SimpleObjectProperty<>(this, "cellFactory");
    final DoubleProperty fixedCellSize = new SimpleDoubleProperty(this, "fixedCellSize", Region.USE_COMPUTED_SIZE);
    final ObjectProperty<Node> placeholder = new SimpleObjectProperty<>(this, "placeholder");
    final BooleanProperty editable = new SimpleBooleanProperty(this, "editable");
    final ObjectProperty<EventHandler<EditEvent<T>>> onEditStart = new SimpleObjectProperty<>(this, "onEditStart");
    final ObjectProperty<EventHandler<EditEvent<T>>> onEditCommit = new SimpleObjectProperty<>(this, "onEditCommit",
        e -> e.getSource().getItems().set(e.getIndex(), e.getNewValue()));
    final ObjectProperty<EventHandler<EditEvent<T>>> onEditCancel = new SimpleObjectProperty<>(this, "onEditCancel");
    private ObservableList<T> followed;
    private ListCell<T> edited;
    private Slot empty;
    private JSObject box;
    final MultipleSelectionModel<T> selection = new MultipleSelectionModel<>(this::rows);
    final VirtualFlow<T, ListCell<T>> flow = new VirtualFlow<>(this::rows, this::newCell, (cell, item) -> cell.updateItem(item, false), this::mark, "li");
    final ListChangeListener<T> follower = this::itemsChanged;

    private ObjectProperty<Orientation> orientation;

    public ListView() { this(FXCollections.observableArrayList()); }

    public ListView(ObservableList<T> items) {
        this.items.set(items);
        getStyleClass().add("list-view");
        Theme.needs("list-view", ListViewCss::rules);
        items.addListener(follower);
        // not a change listener: that one is silent when an empty list replaces an empty list, as they are equal
        this.items.addListener(o -> {
            if (followed == getItems()) return;
            if (followed != null) followed.removeListener(follower);
            followed = getItems();
            if (followed != null) followed.addListener(follower);
            selection.clearSelection();
            flow.rebuild();
            emptied();
        });
        placeholder.addListener((o, was, now) -> showPlaceholder());
        selection.web_changed = flow::mark;
        selection.web_reveal = flow::reveal;
        flow.emptyRows = new EmptyRows(true, false);
        cellFactory.addListener((o, was, now) -> flow.rebuild());
        fixedCellSize.addListener((o, was, now) -> flow.fixedCellSize(now.doubleValue()));
    }

    /** The items; none while they are null, as when bound to a value still to come. */
    private ObservableList<T> rows() { return items.get() == null ? FXCollections.emptyObservableList() : items.get(); }

    @Override public boolean web_fillsWidth() { return true; }
    @Override public boolean web_fillsHeight() { return true; }

    @Override
    protected MutableElement_I<?> web_render() {
        return ul(attr("tabindex", "0"), styleAttr("overflow:auto"), onkeydown(this::pressed), onscroll(() -> flow.scrolled()), Bind.element("items", this::viewShown));
    }

    /** HORIZONTAL lays the rows side by side. */
    public final ObjectProperty<Orientation> orientationProperty() {
        if (orientation == null) {
            orientation = new SimpleObjectProperty<>(this, "orientation", Orientation.VERTICAL);
            orientation.addListener((o, was, now) -> turn());
        }
        return orientation;
    }
    public final Orientation getOrientation() { return orientation == null ? Orientation.VERTICAL : orientation.get(); }
    public final void setOrientation(Orientation value) { orientationProperty().set(value); }

    private void turn() {
        flow.across = getOrientation() == Orientation.HORIZONTAL;
        if (box != null) lay(box);
        flow.rebuild();
    }

    private void lay(JSObject el) {
        Dom.style(el, "display", !isManaged() ? "none" : flow.across ? "flex" : null);
        Dom.word(el, "data-fx", "horizontal", flow.across);
        Dom.word(el, "data-fx", "vertical", !flow.across);
    }

    @Override protected String web_naturalDisplay() { return flow.across ? "flex" : null; }

    private void viewShown(JSObject el) {
        box = el;
        if (orientation != null) lay(el);
        showPlaceholder();
        flow.attach(el);
    }

    /** The placeholder is the list's last child; the rows are placed before it. */
    private void showPlaceholder() {
        if (box == null) return;
        if (empty != null) {
            empty.getChildren().clear();
            Dom.remove(empty.web_element());
        }
        empty = null;
        if (getPlaceholder() == null) return;
        empty = new Slot("placeholder", styleAttr("height:100%;place-items:center")).display("grid");
        empty.show(getPlaceholder());
        Dom.append(box, Live.create(empty));
        emptied();
    }

    private void emptied() { if (empty != null) empty.setManaged(rows().isEmpty()); }

    private void pressed(DomEvent e) {
        if (isEditable() && (e.key().equals("Enter") || e.key().equals("F2"))) {
            for (var cell : flow.cells) if (cell.getIndex() == selection.web_focus && cell.web_keyboardEditable()) {
                cell.startEdit();
                if (cell.isEditing()) e.preventDefault();
                return;
            }
        }
        RowInput.key(selection, rows().size(), flow.page(), flow.across, e);
    }

    /** Only one cell is edited at a time. */
    void web_editing(ListCell<T> cell) {
        if (edited != null && edited != cell) edited.cancelEdit();
        edited = cell;
        tell(getOnEditStart(), cell.getIndex(), null);
    }

    void web_cancelled(int index) { tell(getOnEditCancel(), index, null); }

    /** A row whose item the handler replaces stays selected. */
    void web_committed(int index, T value) {
        var selected = selection.isSelected(index);
        tell(getOnEditCommit(), index, value);
        if (selected && !selection.isSelected(index) && index < getItems().size()) selection.select(index);
    }

    private void tell(EventHandler<EditEvent<T>> handler, int index, T value) { if (handler != null) handler.handle(new EditEvent<>(this, index, value)); }

    /** Edits a row, scrolling to it. */
    public void edit(int index) {
        flow.reveal(index);
        for (var cell : flow.cells) if (cell.getIndex() == index) cell.startEdit();
    }

    private ListCell<T> newCell() {
        var factory = cellFactory.get();
        var cell = factory == null ? new ListCell<T>() : factory.call(this);
        cell.listView = this;
        web_hold(cell);
        return cell;
    }

    @Override public List<? extends Node> web_inside() { return flow.cells; }

    private void mark(ListCell<T> cell) {
        cell.web_selected.set(selection.isSelected(cell.getIndex()));
        cell.web_rowFocused.set(selection.web_focus == cell.getIndex() && (cell.isSelected() || selection.getSelectionMode() == SelectionMode.MULTIPLE));
    }

    private void itemsChanged(ListChangeListener.Change<? extends T> c) {
        selection.web_follow(c);
        c.reset();
        flow.changed(c);
        selection.web_publish();
        emptied();
    }

    /** Scrolls the list so that this row is in sight. */
    public void scrollTo(int index) { flow.scrollTo(index); }

    /** Fills the rows again, for changes the list does not report. */
    public void refresh() { flow.refresh(); }

    public final MultipleSelectionModel<T> getSelectionModel() { return selection; }
    public final ObjectProperty<ObservableList<T>> itemsProperty() { return items; }
    public final ObservableList<T> getItems() { return items.get(); }
    public final void setItems(ObservableList<T> value) { items.set(value); }
    public final ObjectProperty<Callback<ListView<T>, ListCell<T>>> cellFactoryProperty() { return cellFactory; }
    public final Callback<ListView<T>, ListCell<T>> getCellFactory() { return cellFactory.get(); }
    public final void setCellFactory(Callback<ListView<T>, ListCell<T>> value) { cellFactory.set(value); }
    public final ObjectProperty<Node> placeholderProperty() { return placeholder; }
    public final Node getPlaceholder() { return placeholder.get(); }
    public final void setPlaceholder(Node value) { placeholder.set(value); }
    public final BooleanProperty editableProperty() { return editable; }
    public final boolean isEditable() { return editable.get(); }
    public final void setEditable(boolean value) { editable.set(value); }
    public final ObjectProperty<EventHandler<EditEvent<T>>> onEditStartProperty() { return onEditStart; }
    public final EventHandler<EditEvent<T>> getOnEditStart() { return onEditStart.get(); }
    public final void setOnEditStart(EventHandler<EditEvent<T>> value) { onEditStart.set(value); }
    public final ObjectProperty<EventHandler<EditEvent<T>>> onEditCommitProperty() { return onEditCommit; }
    public final EventHandler<EditEvent<T>> getOnEditCommit() { return onEditCommit.get(); }
    public final void setOnEditCommit(EventHandler<EditEvent<T>> value) { onEditCommit.set(value); }
    public final ObjectProperty<EventHandler<EditEvent<T>>> onEditCancelProperty() { return onEditCancel; }
    public final EventHandler<EditEvent<T>> getOnEditCancel() { return onEditCancel.get(); }
    public final void setOnEditCancel(EventHandler<EditEvent<T>> value) { onEditCancel.set(value); }
    public final DoubleProperty fixedCellSizeProperty() { return fixedCellSize; }
    public final double getFixedCellSize() { return fixedCellSize.get(); }
    public final void setFixedCellSize(double value) { fixedCellSize.set(value); }
}
