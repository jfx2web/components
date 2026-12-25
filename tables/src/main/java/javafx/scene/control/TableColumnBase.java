package javafx.scene.control;

import jfx2web.CellEdit;
import jfx2web.ColumnView;

import java.util.Comparator;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ObservableValue;
import javafx.beans.value.WritableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;

/** What {@link TableColumn} and {@link TreeTableColumn} share: header text, widths, visibility, sorting and editing. No nested columns. */
public abstract class TableColumnBase<R, T> {
    public static final double web_DEFAULT_WIDTH = 80;
    private static int made;
    /** Names the CSS variable that carries this column's width. */
    public final int web_number = made++;
    public final StringProperty web_text = new SimpleStringProperty(this, "text", "");
    final DoubleProperty prefWidth = new SimpleDoubleProperty(this, "prefWidth", web_DEFAULT_WIDTH);
    final DoubleProperty minWidth = new SimpleDoubleProperty(this, "minWidth", 10);
    final DoubleProperty maxWidth = new SimpleDoubleProperty(this, "maxWidth", 5000);
    final ReadOnlyDoubleWrapper width = new ReadOnlyDoubleWrapper(this, "width", web_DEFAULT_WIDTH);
    public final BooleanProperty web_resizable = new SimpleBooleanProperty(this, "resizable", true);
    final BooleanProperty sortable = new SimpleBooleanProperty(this, "sortable", true);
    final BooleanProperty visible = new SimpleBooleanProperty(this, "visible", true);
    final BooleanProperty reorderable = new SimpleBooleanProperty(this, "reorderable", true);
    final BooleanProperty editable = new SimpleBooleanProperty(this, "editable", true);
    final ObjectProperty<Comparator<T>> comparator = new SimpleObjectProperty<>(this, "comparator", TableColumnBase::natural);
    public final ObjectProperty<EventHandler<CellEdit<R, T>>> web_onEditStart = new SimpleObjectProperty<>(this, "onEditStart");
    public final ObjectProperty<EventHandler<CellEdit<R, T>>> web_onEditCommit = new SimpleObjectProperty<>(this, "onEditCommit", TableColumnBase::writeBack);
    public final ObjectProperty<EventHandler<CellEdit<R, T>>> web_onEditCancel = new SimpleObjectProperty<>(this, "onEditCancel");
    final ObservableList<String> styleClass = FXCollections.observableArrayList("table-column");
    public ColumnView<R, ?> web_view;

    TableColumnBase(String header) {
        web_text.set(header);
        prefWidth.addListener((o, was, now) -> web_resize(now.doubleValue()));
        minWidth.addListener((o, was, now) -> web_resize(getWidth()));
        maxWidth.addListener((o, was, now) -> web_resize(getWidth()));
        width.addListener((o, was, now) -> { if (web_view != null) web_view.web_widths(); });
        visible.addListener((o, was, now) -> { if (web_view != null) web_view.web_columnsChanged(); });
        comparator.addListener((o, was, now) -> { if (web_view != null) web_view.web_sorting.sort(); });
    }

    final void web_sort() { if (web_view != null) web_view.web_sorting.sort(); }

    /** The direction, which each kind of column says with an enum of its own. */
    public abstract boolean web_descending();
    public abstract void web_descending(boolean value);

    /** An edit as this kind of column tells it. */
    public abstract CellEdit<R, T> web_edit(R rowValue, int row, T oldValue, T newValue);

    /** A property under the type that a subclass gives its handlers. */
    @SuppressWarnings("unchecked")
    static <X> ObjectProperty<X> web_as(ObjectProperty<?> property) { return (ObjectProperty<X>) property; }

    public void web_resize(double to) { width.set(Math.max(getMinWidth(), Math.min(getMaxWidth(), to))); }

    /** Comparable values by their own order, others by their text, nulls first: as TableColumn.DEFAULT_COMPARATOR. */
    @SuppressWarnings("unchecked")
    private static <T> int natural(T a, T b) {
        if (a == b) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return a instanceof Comparable<?> c && a.getClass() == b.getClass() ? ((Comparable<Object>) c).compareTo(b) : a.toString().compareTo(b.toString());
    }

    /** JavaFX's default commit: into the cell's value, when it can be written. */
    @SuppressWarnings("unchecked")
    private static <R, T> void writeBack(CellEdit<R, T> e) {
        if (e.web_column.getCellObservableValue(e.getRowValue()) instanceof WritableValue<?> value) ((WritableValue<T>) value).setValue(e.getNewValue());
    }

    /** The column's value of a row's item, null without a cellValueFactory. */
    public abstract ObservableValue<T> getCellObservableValue(R item);

    public final T getCellData(R item) {
        var value = getCellObservableValue(item);
        return value == null ? null : value.getValue();
    }

    public final T getCellData(int index) { return getCellData(web_view.web_rowItems().get(index)); }

    public final StringProperty textProperty() { return web_text; }
    public final String getText() { return web_text.get(); }
    public final void setText(String value) { web_text.set(value); }
    public final DoubleProperty prefWidthProperty() { return prefWidth; }
    public final double getPrefWidth() { return prefWidth.get(); }
    public final void setPrefWidth(double value) { prefWidth.set(value); }
    public final DoubleProperty minWidthProperty() { return minWidth; }
    public final double getMinWidth() { return minWidth.get(); }
    public final void setMinWidth(double value) { minWidth.set(value); }
    public final DoubleProperty maxWidthProperty() { return maxWidth; }
    public final double getMaxWidth() { return maxWidth.get(); }
    public final void setMaxWidth(double value) { maxWidth.set(value); }
    public final ReadOnlyDoubleProperty widthProperty() { return width.getReadOnlyProperty(); }
    public final double getWidth() { return width.get(); }
    public final BooleanProperty resizableProperty() { return web_resizable; }
    public final boolean isResizable() { return web_resizable.get(); }
    public final void setResizable(boolean value) { web_resizable.set(value); }
    public final BooleanProperty sortableProperty() { return sortable; }
    public final boolean isSortable() { return sortable.get(); }
    public final void setSortable(boolean value) { sortable.set(value); }
    public final BooleanProperty visibleProperty() { return visible; }
    public final boolean isVisible() { return visible.get(); }
    public final void setVisible(boolean value) { visible.set(value); }
    public final BooleanProperty reorderableProperty() { return reorderable; }
    public final boolean isReorderable() { return reorderable.get(); }
    public final void setReorderable(boolean value) { reorderable.set(value); }
    public final BooleanProperty editableProperty() { return editable; }
    public final boolean isEditable() { return editable.get(); }
    public final void setEditable(boolean value) { editable.set(value); }
    public final ObjectProperty<Comparator<T>> comparatorProperty() { return comparator; }
    public final Comparator<T> getComparator() { return comparator.get(); }
    public final void setComparator(Comparator<T> value) { comparator.set(value); }
    public final ObservableList<String> getStyleClass() { return styleClass; }
}
