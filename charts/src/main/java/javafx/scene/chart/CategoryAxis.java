package javafx.scene.chart;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

/** An axis of names, evenly spaced; too long for their places, they stand upright. */
public class CategoryAxis extends Axis<String> {
    final DoubleProperty startMargin = web_observed(new SimpleDoubleProperty(this, "startMargin", 5));
    final DoubleProperty endMargin = web_observed(new SimpleDoubleProperty(this, "endMargin", 5));
    final BooleanProperty gapStartAndEnd = web_observed(new SimpleBooleanProperty(this, "gapStartAndEnd", true));
    final ObservableList<String> categories = FXCollections.observableList(new ArrayList<String>());
    private boolean filling;
    double spacing, first;

    public CategoryAxis() {
        categories.addListener((ListChangeListener<String>) c -> { if (!filling && chart != null) chart.web_changed(); });
    }

    public CategoryAxis(ObservableList<String> categories) {
        this();
        setCategories(categories);
    }

    /** Auto ranging keeps the order the names first had, and puts new ones where the data has them. */
    @Override
    public void invalidateRange(List<String> data) {
        var names = new ArrayList<>(categories);
        names.removeIf(name -> !data.contains(name));
        for (var i = 0; i < data.size(); i++)
            if (!names.contains(data.get(i))) names.add(Math.min(i, names.size()), data.get(i));
        if (names.equals(categories)) return;
        filling = true;
        categories.setAll(names);
        filling = false;
    }

    @Override
    void web_range(double length) {
        var n = categories.size();
        var gaps = gapStartAndEnd.get() ? n : n - 1;
        spacing = gaps == 0 ? 1 : (length - startMargin.get() - endMargin.get()) / gaps;
        var half = gapStartAndEnd.get() ? spacing / 2 : 0;
        first = vertical ? length - startMargin.get() - half : startMargin.get() + half;
        web_ticks.clear();
        web_ticks.addAll(categories);
        double gap = 0, last = 0;
        for (var i = 0; i < n; i++) {
            var size = vertical ? web_lineHeight() : web_textWidth(categories.get(i));
            if (i == 0) last = size / 2;
            else gap = Math.max(gap, last + 6 + size / 2);
        }
        if (!vertical && startMargin.get() + gap * n + endMargin.get() > length) web_rotation = 90;
    }

    @Override
    public double getDisplayPosition(String value) {
        var at = categories.indexOf(value);
        return at < 0 ? Double.NaN : first + at * spacing * (vertical ? -1 : 1);
    }

    @Override public double toNumericValue(String value) { return categories.indexOf(value); }
    @Override public String toRealValue(double value) { var i = (int) Math.round(value); return i < 0 || i >= categories.size() ? null : categories.get(i); }
    @Override public boolean isValueOnAxis(String value) { return categories.contains(value); }

    /** The category whose stretch of the axis holds this place, or null. */
    @Override
    public String getValueForDisplay(double position) {
        for (var name : categories) if (Math.abs(position - getDisplayPosition(name)) <= spacing / 2) return name;
        return null;
    }
    public double getCategorySpacing() { return spacing; }
    public final ObservableList<String> getCategories() { return categories; }
    public final void setCategories(ObservableList<String> value) {
        autoRanging.set(false);
        categories.setAll(value);
    }
    public final DoubleProperty startMarginProperty() { return startMargin; }
    public final double getStartMargin() { return startMargin.get(); }
    public final void setStartMargin(double value) { startMargin.set(value); }
    public final DoubleProperty endMarginProperty() { return endMargin; }
    public final double getEndMargin() { return endMargin.get(); }
    public final void setEndMargin(double value) { endMargin.set(value); }
    public final BooleanProperty gapStartAndEndProperty() { return gapStartAndEnd; }
    public final boolean isGapStartAndEnd() { return gapStartAndEnd.get(); }
    public final void setGapStartAndEnd(boolean value) { gapStartAndEnd.set(value); }
}
