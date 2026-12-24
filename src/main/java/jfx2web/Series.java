package jfx2web;

import java.util.ArrayList;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

/** One named list of values: JavaFX's XYChart.Series. */
public class Series<X, Y> {
    final StringProperty name = new SimpleStringProperty(this, "name", "");
    final ObjectProperty<ObservableList<Data<X, Y>>> data = new SimpleObjectProperty<>(this, "data");
    private final ListChangeListener<Data<X, Y>> follow = c -> {
        while (c.next()) {
            for (var gone : c.getRemoved()) gone.series = null;
            for (var added : c.getAddedSubList()) added.series = this;
        }
        changed();
    };
    XYChart<X, Y> chart;
    /** Which of the eight default colours this series has, while it is on a chart. */
    int color = -1;

    public Series() {
        name.addListener(o -> changed());
        data.addListener((o, was, now) -> {
            if (was != null) {
                was.removeListener(follow);
                was.forEach(d -> d.series = null);
            }
            if (now != null) {
                now.addListener(follow);
                now.forEach(d -> d.series = this);
            }
            changed();
        });
        data.set(FXCollections.observableList(new ArrayList<Data<X, Y>>()));
    }

    public Series(ObservableList<Data<X, Y>> data) {
        this();
        this.data.set(data);
    }

    public Series(String name, ObservableList<Data<X, Y>> data) {
        this(data);
        this.name.set(name);
    }

    final void changed() { if (chart != null) chart.changed(); }

    public final StringProperty nameProperty() { return name; }
    public final String getName() { return name.get(); }
    public final void setName(String value) { name.set(value); }
    public final ObjectProperty<ObservableList<Data<X, Y>>> dataProperty() { return data; }
    public final ObservableList<Data<X, Y>> getData() { return data.get(); }
    public final void setData(ObservableList<Data<X, Y>> value) { data.set(value); }
    public XYChart<X, Y> getChart() { return chart; }
}
