package jfx2web;

import javafx.beans.property.ObjectProperty;
import javafx.event.EventHandler;
import javafx.event.EventTarget;

/** The gesture and touch handlers of a node or a scene. */
public interface GestureHandlers extends EventTarget {
    Handlers handlers();

    default ObjectProperty<EventHandler<? super ZoomEvent>> onZoomProperty() { return handlers().property(ZoomEvent.ZOOM); }
    default void setOnZoom(EventHandler<? super ZoomEvent> h) { onZoomProperty().set(h); }
    default void setOnZoomStarted(EventHandler<? super ZoomEvent> h) { handlers().property(ZoomEvent.ZOOM_STARTED).set(h); }
    default void setOnZoomFinished(EventHandler<? super ZoomEvent> h) { handlers().property(ZoomEvent.ZOOM_FINISHED).set(h); }
    default ObjectProperty<EventHandler<? super RotateEvent>> onRotateProperty() { return handlers().property(RotateEvent.ROTATE); }
    default void setOnRotate(EventHandler<? super RotateEvent> h) { onRotateProperty().set(h); }
    default void setOnRotationStarted(EventHandler<? super RotateEvent> h) { handlers().property(RotateEvent.ROTATION_STARTED).set(h); }
    default void setOnRotationFinished(EventHandler<? super RotateEvent> h) { handlers().property(RotateEvent.ROTATION_FINISHED).set(h); }
    default void setOnSwipeUp(EventHandler<? super SwipeEvent> h) { handlers().property(SwipeEvent.SWIPE_UP).set(h); }
    default void setOnSwipeDown(EventHandler<? super SwipeEvent> h) { handlers().property(SwipeEvent.SWIPE_DOWN).set(h); }
    default void setOnSwipeLeft(EventHandler<? super SwipeEvent> h) { handlers().property(SwipeEvent.SWIPE_LEFT).set(h); }
    default void setOnSwipeRight(EventHandler<? super SwipeEvent> h) { handlers().property(SwipeEvent.SWIPE_RIGHT).set(h); }
    default void setOnScrollStarted(EventHandler<? super ScrollEvent> h) { handlers().property(ScrollEvent.SCROLL_STARTED).set(h); }
    default void setOnScrollFinished(EventHandler<? super ScrollEvent> h) { handlers().property(ScrollEvent.SCROLL_FINISHED).set(h); }
    default void setOnTouchPressed(EventHandler<? super TouchEvent> h) { handlers().property(TouchEvent.TOUCH_PRESSED).set(h); }
    default void setOnTouchMoved(EventHandler<? super TouchEvent> h) { handlers().property(TouchEvent.TOUCH_MOVED).set(h); }
    default void setOnTouchReleased(EventHandler<? super TouchEvent> h) { handlers().property(TouchEvent.TOUCH_RELEASED).set(h); }
    default void setOnTouchStationary(EventHandler<? super TouchEvent> h) { handlers().property(TouchEvent.TOUCH_STATIONARY).set(h); }
}
