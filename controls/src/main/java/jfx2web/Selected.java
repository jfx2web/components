package jfx2web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.TreeMap;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

/** The selected rows, index to item, and how they move when the list under them changes. */
public final class Selected<T> {
    private TreeMap<Integer, T> rows = new TreeMap<>();

    public void add(int index, T item) { rows.put(index, item); }
    public void put(int index, T item) { rows.clear(); rows.put(index, item); }
    public void remove(int index) { rows.remove(index); }
    public void clear() { rows.clear(); }
    public boolean contains(int index) { return rows.containsKey(index); }
    public boolean isEmpty() { return rows.isEmpty(); }
    public T get(int index) { return rows.get(index); }
    public int last() { return rows.isEmpty() ? -1 : rows.lastKey(); }

    public void copyTo(ObservableList<Integer> indices, ObservableList<T> items) {
        var keys = new ArrayList<>(rows.keySet());
        var values = new ArrayList<>(rows.values());
        if (!keys.equals(indices)) indices.setAll(keys);
        if (!values.equals(items)) items.setAll(values);
    }

    /**
     * Follows a change of the list (null: anything may have happened): each selected item keeps its row, found again where
     * the change shifted or replaced it. Returns the new indices of the model's current, focus and anchor.
     */
    public int[] follow(ListChangeListener.Change<? extends T> change, List<T> now, int... marks) {
        var from = new ArrayList<>(rows.entrySet());
        var at = new int[from.size() + marks.length];
        for (var i = 0; i < at.length; i++) at[i] = i < from.size() ? from.get(i).getKey() : marks[i - from.size()];
        if (change == null) java.util.Arrays.fill(at, -1);
        else while (change.next()) shift(change, at);
        var next = new TreeMap<Integer, T>();
        var lost = new ArrayList<Integer>();
        for (var i = 0; i < from.size(); i++) {
            var item = from.get(i).getValue();
            if (at[i] >= 0 && at[i] < now.size() && now.get(at[i]) == item) next.put(at[i], item);
            else lost.add(i);
        }
        HashMap<T, Integer> where = null;
        if (lost.size() > 8) {
            where = new HashMap<>();
            for (var i = now.size() - 1; i >= 0; i--) where.put(now.get(i), i);
        }
        for (var i : lost) {
            var item = from.get(i).getValue();
            var found = where == null ? now.indexOf(item) : where.getOrDefault(item, -1);
            at[i] = found;
            if (found >= 0) next.put((int) found, item);
        }
        var moved = new int[marks.length];
        for (var m = 0; m < marks.length; m++) {
            var old = from.size() + m;
            moved[m] = Math.min(at[old], now.size() - 1);
            for (var i = 0; i < from.size(); i++) if (from.get(i).getKey() == marks[m]) moved[m] = at[i];
        }
        rows = next;
        return moved;
    }

    private void shift(ListChangeListener.Change<? extends T> c, int[] at) {
        for (var i = 0; i < at.length; i++) {
            var x = at[i];
            if (x < c.getFrom()) continue;
            if (c.wasPermutated()) { if (x < c.getTo()) at[i] = c.getPermutation(x); }
            else if (!c.wasUpdated()) {
                var gone = c.getRemovedSize();
                if (x >= c.getFrom() + gone) at[i] = x + (c.wasAdded() ? c.getAddedSize() : 0) - gone;
                else at[i] = -1;
            }
        }
    }
}
