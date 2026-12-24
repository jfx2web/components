package jfx2web;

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
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.Callback;

/**
 * A column of a {@link TableView}: its header text, the value it shows of a row's item, how it shows it, its width
 * (dragged by the header's edge) and how it sorts (a click on the header). No nested columns and no editing.
 */
public class TableColumn<S, T> {
    private static int made;
    /** Names the CSS variable that carries this column's width. */
    final int number = made++;
    final StringProperty text = new SimpleStringProperty(this, "text", "");
    final ObjectProperty<Callback<CellDataFeatures<S, T>, ObservableValue<T>>> cellValueFactory = new SimpleObjectProperty<>(this, "cellValueFactory");
    final ObjectProperty<Callback<TableColumn<S, T>, TableCell<S, T>>> cellFactory = new SimpleObjectProperty<>(this, "cellFactory");
    final DoubleProperty prefWidth = new SimpleDoubleProperty(this, "prefWidth", 80);
    final DoubleProperty minWidth = new SimpleDoubleProperty(this, "minWidth", 10);
    final DoubleProperty maxWidth = new SimpleDoubleProperty(this, "maxWidth", 5000);
    final ReadOnlyDoubleWrapper width = new ReadOnlyDoubleWrapper(this, "width", 80);
    final BooleanProperty resizable = new SimpleBooleanProperty(this, "resizable", true);
    final BooleanProperty sortable = new SimpleBooleanProperty(this, "sortable", true);
    final ObjectProperty<Comparator<T>> comparator = new SimpleObjectProperty<>(this, "comparator", TableColumn::natural);
    final ObjectProperty<SortType> sortType = new SimpleObjectProperty<>(this, "sortType", SortType.ASCENDING);
    final ObservableList<String> styleClass = FXCollections.observableArrayList("table-column");
    TableView<S> tableView;

    public TableColumn() {
        prefWidth.addListener((o, was, now) -> resize(now.doubleValue()));
        minWidth.addListener((o, was, now) -> resize(getWidth()));
        maxWidth.addListener((o, was, now) -> resize(getWidth()));
        width.addListener((o, was, now) -> { if (tableView != null) tableView.widths(); });
        sortType.addListener((o, was, now) -> { if (tableView != null) tableView.sorting.sort(); });
        comparator.addListener((o, was, now) -> { if (tableView != null) tableView.sorting.sort(); });
    }

    public TableColumn(String text) {
        this();
        setText(text);
    }

    void resize(double to) { width.set(Math.max(getMinWidth(), Math.min(getMaxWidth(), to))); }

    /** Comparable values by their own order, others by their text, nulls first: as TableColumn.DEFAULT_COMPARATOR. */
    @SuppressWarnings("unchecked")
    private static <T> int natural(T a, T b) {
        if (a == b) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return a instanceof Comparable<?> c && a.getClass() == b.getClass() ? ((Comparable<Object>) c).compareTo(b) : a.toString().compareTo(b.toString());
    }

    /** The column's value of an item, null without a cellValueFactory. */
    public final ObservableValue<T> getCellObservableValue(S item) {
        var factory = cellValueFactory.get();
        return factory == null ? null : factory.call(new CellDataFeatures<>(tableView, this, item));
    }

    public final T getCellData(S item) {
        var value = getCellObservableValue(item);
        return value == null ? null : value.getValue();
    }

    public final T getCellData(int index) { return getCellData(tableView.getItems().get(index)); }

    public final TableView<S> getTableView() { return tableView; }
    public final StringProperty textProperty() { return text; }
    public final String getText() { return text.get(); }
    public final void setText(String value) { text.set(value); }
    public final ObjectProperty<Callback<CellDataFeatures<S, T>, ObservableValue<T>>> cellValueFactoryProperty() { return cellValueFactory; }
    public final Callback<CellDataFeatures<S, T>, ObservableValue<T>> getCellValueFactory() { return cellValueFactory.get(); }
    public final void setCellValueFactory(Callback<CellDataFeatures<S, T>, ObservableValue<T>> value) { cellValueFactory.set(value); }
    public final ObjectProperty<Callback<TableColumn<S, T>, TableCell<S, T>>> cellFactoryProperty() { return cellFactory; }
    public final Callback<TableColumn<S, T>, TableCell<S, T>> getCellFactory() { return cellFactory.get(); }
    public final void setCellFactory(Callback<TableColumn<S, T>, TableCell<S, T>> value) { cellFactory.set(value); }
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
    public final BooleanProperty resizableProperty() { return resizable; }
    public final boolean isResizable() { return resizable.get(); }
    public final void setResizable(boolean value) { resizable.set(value); }
    public final BooleanProperty sortableProperty() { return sortable; }
    public final boolean isSortable() { return sortable.get(); }
    public final void setSortable(boolean value) { sortable.set(value); }
    public final ObjectProperty<Comparator<T>> comparatorProperty() { return comparator; }
    public final Comparator<T> getComparator() { return comparator.get(); }
    public final void setComparator(Comparator<T> value) { comparator.set(value); }
    public final ObjectProperty<SortType> sortTypeProperty() { return sortType; }
    public final SortType getSortType() { return sortType.get(); }
    public final void setSortType(SortType value) { sortType.set(value); }
    public final ObservableList<String> getStyleClass() { return styleClass; }
}
