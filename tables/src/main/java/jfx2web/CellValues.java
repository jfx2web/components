package jfx2web;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.value.ObservableValue;

/** Finds a named property of an object by reflection. */
public final class CellValues {
    private CellValues() {}

    @SuppressWarnings("unchecked")
    public static <T> ObservableValue<T> read(Object item, String property) {
        if (item == null || property == null || property.isEmpty()) return null;
        var found = invoke(item, property + "Property");
        if (found != null) return (ObservableValue<T>) found;
        var capital = Character.toUpperCase(property.charAt(0)) + property.substring(1);
        var value = invoke(item, "get" + capital);
        if (value == null) value = invoke(item, "is" + capital);
        if (value != null) return new ReadOnlyObjectWrapper<>((T) value);
        System.err.println("PropertyValueFactory: " + item.getClass().getName() + " has no public property '" + property + "'");
        return null;
    }

    private static Object invoke(Object item, String name) {
        try {
            return item.getClass().getMethod(name).invoke(item);
        } catch (NoSuchMethodException none) {
            return null;
        } catch (ReflectiveOperationException broken) {
            throw new IllegalStateException(name + " of " + item.getClass().getName(), broken);
        }
    }
}
