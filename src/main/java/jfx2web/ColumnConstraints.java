package jfx2web;

/** How a column of a {@link GridPane} is sized. Set before the grid is shown, or call the grid's requestLayout after a change. */
public class ColumnConstraints {
    private double minWidth = Region.USE_COMPUTED_SIZE, prefWidth = Region.USE_COMPUTED_SIZE, maxWidth = Region.USE_COMPUTED_SIZE;
    private double percentWidth = Region.USE_COMPUTED_SIZE;
    private Priority hgrow;
    private HPos halignment;
    private boolean fillWidth = true;
    Runnable changed = () -> {};

    public ColumnConstraints() {}

    public ColumnConstraints(double width) { minWidth = maxWidth = Region.USE_PREF_SIZE; prefWidth = width; }

    public ColumnConstraints(double minWidth, double prefWidth, double maxWidth) {
        this.minWidth = minWidth;
        this.prefWidth = prefWidth;
        this.maxWidth = maxWidth;
    }

    public ColumnConstraints(double minWidth, double prefWidth, double maxWidth, Priority hgrow, HPos halignment, boolean fillWidth) {
        this(minWidth, prefWidth, maxWidth);
        this.hgrow = hgrow;
        this.halignment = halignment;
        this.fillWidth = fillWidth;
    }

    /** As a track of a CSS grid. */
    String track(boolean whole) { return Track.of(minWidth, prefWidth, maxWidth, percentWidth, whole, hgrow); }

    public final double getMinWidth() { return minWidth; }
    public final void setMinWidth(double v) { minWidth = v; changed.run(); }
    public final double getPrefWidth() { return prefWidth; }
    public final void setPrefWidth(double v) { prefWidth = v; changed.run(); }
    public final double getMaxWidth() { return maxWidth; }
    public final void setMaxWidth(double v) { maxWidth = v; changed.run(); }
    public final double getPercentWidth() { return percentWidth; }
    public final void setPercentWidth(double v) { percentWidth = v; changed.run(); }
    public final Priority getHgrow() { return hgrow; }
    public final void setHgrow(Priority v) { hgrow = v; changed.run(); }
    public final HPos getHalignment() { return halignment; }
    public final void setHalignment(HPos v) { halignment = v; changed.run(); }
    public final boolean isFillWidth() { return fillWidth; }
    public final void setFillWidth(boolean v) { fillWidth = v; changed.run(); }
}
