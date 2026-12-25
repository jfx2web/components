package javafx.scene.control;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;

/** Something selected or not, at most one of its group at a time. */
public interface Toggle {
    ToggleGroup getToggleGroup();
    void setToggleGroup(ToggleGroup group);
    ObjectProperty<ToggleGroup> toggleGroupProperty();
    boolean isSelected();
    void setSelected(boolean selected);
    BooleanProperty selectedProperty();
    Object getUserData();
    void setUserData(Object value);
}
