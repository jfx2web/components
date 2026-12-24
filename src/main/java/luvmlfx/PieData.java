package luvmlfx;

import javafx.beans.property.*;

/** One slice: JavaFX's PieChart.Data. */
public class PieData {
    final StringProperty name = new SimpleStringProperty(this, "name", "");
    final DoubleProperty pieValue = new SimpleDoubleProperty(this, "PieValue");
    PieChart chart;
    int color = -1;

    public PieData(String name, double value) {
        this.name.set(name);
        pieValue.set(value);
        this.name.addListener(o -> changed());
        pieValue.addListener(o -> changed());
    }

    private void changed() { if (chart != null) chart.changed(); }

    public final StringProperty nameProperty() { return name; }
    public final String getName() { return name.get(); }
    public final void setName(String value) { name.set(value); }
    public final DoubleProperty pieValueProperty() { return pieValue; }
    public final double getPieValue() { return pieValue.get(); }
    public final void setPieValue(double value) { pieValue.set(value); }
    public PieChart getChart() { return chart; }
}
