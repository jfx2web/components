package jfx2web;

import static luvml.E.*;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.SplitPaneCss;

/** Items side by side (or one above another) with a draggable divider between each two. */
public class SplitPane extends Control {
    final ObservableList<Node> items = FXCollections.observableArrayList();
    final ObservableList<SplitDivider> dividers = FXCollections.observableArrayList();
    final ObjectProperty<Orientation> orientation = new SimpleObjectProperty<>(this, "orientation", Orientation.HORIZONTAL);
    private final Map<Node, Slot> wrappers = new IdentityHashMap<>();
    private final Map<SplitDivider, SplitHandle> handles = new IdentityHashMap<>();

    public SplitPane(Node... items) {
        getStyleClass().add("split-pane");
        Theme.needs("split-pane", SplitPaneCss::rules);
        this.items.addListener((ListChangeListener<Node>) c -> rebuild());
        this.items.addAll(items);
    }

    private void rebuild() {
        while (dividers.size() > Math.max(0, items.size() - 1)) handles.remove(dividers.remove(dividers.size() - 1));
        while (dividers.size() < items.size() - 1) dividers.add(divider());
        for (var i = 0; i < dividers.size(); i++) if (!dividers.get(i).moved) dividers.get(i).evenly((i + 1.0) / items.size());
        wrappers.entrySet().removeIf(entry -> {
            if (items.contains(entry.getKey())) return false;
            entry.getValue().show(null);
            return true;
        });
        var want = new ArrayList<Node>();
        for (var i = 0; i < items.size(); i++) {
            if (i > 0) want.add(handles.computeIfAbsent(dividers.get(i - 1), d -> new SplitHandle(this, d)));
            want.add(wrappers.computeIfAbsent(items.get(i), item -> {
                var wrapper = Slot.filled(null);
                wrapper.show(item);
                return wrapper;
            }));
        }
        sync(getChildren(), want);
        relayoutAll();
    }

    private SplitDivider divider() {
        var divider = new SplitDivider();
        divider.position.addListener((o, was, now) -> resize());
        return divider;
    }

    boolean across() { return getOrientation() == Orientation.HORIZONTAL; }

    /** A divider moved by the user: it stays between its neighbours. */
    void move(SplitDivider divider, double to) {
        var i = dividers.indexOf(divider);
        var low = i > 0 ? dividers.get(i - 1).getPosition() : 0;
        var high = i < dividers.size() - 1 ? dividers.get(i + 1).getPosition() : 1;
        divider.setPosition(Math.max(low, Math.min(high, to)));
    }

    /** Each item grows by the share between its two dividers; the browser divides the room. */
    private void resize() {
        var before = 0.0;
        var n = 0;
        for (var child : getChildren()) {
            if (child instanceof SplitHandle) continue;
            var after = n < dividers.size() ? Math.max(before, Math.min(1, dividers.get(n).getPosition())) : 1;
            set(child, "flex", (after - before) + " 1 0px");
            before = after;
            n++;
        }
    }

    @Override
    protected void place(Node child) {
        if (child instanceof SplitHandle) return;
        set(child, "min-width", "0px");
        set(child, "min-height", "0px");
        set(child, "overflow", "hidden");
    }

    @Override protected void arranged(org.teavm.jso.JSObject box) { resize(); }

    @Override protected boolean fillsWidth() { return true; }
    @Override protected boolean fillsHeight() { return true; }
    @Override protected String naturalDisplay() { return "flex"; }

    @Override
    protected MutableElement_I<?> render() {
        var across = orientation.map(o -> o == Orientation.HORIZONTAL);
        return div(Bind.pseudoClass("horizontal", across), Bind.pseudoClass("vertical", across.map(a -> !a)),
            Bind.style("flex-direction", across.map(a -> a ? "row" : "column")), childrenFragment());
    }

    public void setDividerPosition(int index, double position) {
        while (dividers.size() <= index) dividers.add(divider());
        dividers.get(index).setPosition(position);
    }

    public void setDividerPositions(double... positions) {
        for (var i = 0; i < positions.length; i++) setDividerPosition(i, positions[i]);
    }

    public double[] getDividerPositions() { return dividers.stream().mapToDouble(SplitDivider::getPosition).toArray(); }
    public final ObservableList<SplitDivider> getDividers() { return dividers; }
    public final ObservableList<Node> getItems() { return items; }
    public final ObjectProperty<Orientation> orientationProperty() { return orientation; }
    public final Orientation getOrientation() { return orientation.get(); }
    public final void setOrientation(Orientation value) { orientation.set(value); }
}
