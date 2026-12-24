package luvmlfx;

import java.util.IdentityHashMap;
import java.util.List;
import javafx.collections.ListChangeListener;

/** Which of the items in the page a change put in again: their rows are filled again, ones that stayed or moved are not. */
final class PutAgain {
    private PutAgain() {}

    static <E> IdentityHashMap<E, Boolean> in(List<E> shown, ListChangeListener.Change<? extends E> change) {
        var here = new IdentityHashMap<E, Boolean>();
        for (var item : shown) here.put(item, false);
        var again = new IdentityHashMap<E, Boolean>();
        while (change.next()) {
            if (change.wasPermutated() || !change.wasAdded()) continue;
            for (var i = change.getFrom(); i < change.getTo(); i++) {
                var item = change.getList().get(i);
                if (here.containsKey(item)) again.put(item, true);
            }
        }
        return again;
    }
}
