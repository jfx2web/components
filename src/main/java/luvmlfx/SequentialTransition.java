package luvmlfx;

/** Its animations one after the other; each takes its start values when its turn comes. */
public final class SequentialTransition extends ParallelTransition {
    public SequentialTransition(Animation... animations) { super(animations); }
    public SequentialTransition(Node node, Animation... animations) { super(node, animations); }

    @Override
    double cycle() {
        var sum = 0.0;
        for (var child : children) sum += child.length();
        return sum;
    }

    @Override
    void frame(double from, double to) {
        var offsets = new double[children.size()];
        for (var i = 1; i < offsets.length; i++) offsets[i] = offsets[i - 1] + children.get(i - 1).length();
        var forward = to >= from;
        for (var i = 0; i < offsets.length; i++) {
            var at = forward ? i : offsets.length - 1 - i;
            part(children.get(at), offsets[at], from, to);
        }
    }
}
