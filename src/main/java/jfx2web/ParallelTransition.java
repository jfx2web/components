package jfx2web;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/** Its animations at the same time. */
public class ParallelTransition extends Transition {
    final ObservableList<Animation> children = FXCollections.observableArrayList();

    public ParallelTransition(Animation... animations) { children.addAll(animations); }

    public ParallelTransition(Node node, Animation... animations) {
        this(animations);
        setNode(node);
    }

    public final ObservableList<Animation> getChildren() { return children; }

    @Override
    double cycle() {
        var longest = 0.0;
        for (var child : children) longest = Math.max(longest, child.length());
        return longest;
    }

    @Override protected void interpolate(double fraction) { }

    @Override
    void reset() {
        super.reset();
        children.forEach(Animation::reset);
    }

    @Override
    void frame(double from, double to) {
        for (var child : children) part(child, 0, from, to);
    }

    /** Gives a child its share of a step, if the step touches the child's time, which begins at {@code offset}. */
    final void part(Animation child, double offset, double from, double to) {
        var length = child.length();
        var a = from - offset;
        var b = to - offset;
        var touches = b >= a ? b > 0 && a < length || length == 0 && a <= 0 && b >= 0 : a > 0 && b < length;
        if (!touches) return;
        child.enter(target);
        child.step(Math.max(0, Math.min(length, a)), Math.max(0, Math.min(length, b)));
    }
}
