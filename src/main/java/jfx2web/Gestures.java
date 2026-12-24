package jfx2web;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import javafx.event.Event;
import javafx.event.EventType;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/**
 * Makes JavaFX's gestures of one element's touch pointers and Ctrl+wheel. There is one per node with a gesture handler.
 * A consumed gesture is marked on the DOM event, so that a parent still follows the fingers but keeps quiet.
 */
final class Gestures {
    private static final Map<Handlers, Gestures> ALL = new java.util.IdentityHashMap<>();

    static void register(EventType<?>... types) {
        for (var type : types) Source.ALL.put(type, Gestures::follow);
    }

    static void follow(Handlers handlers, boolean capture) { ALL.computeIfAbsent(handlers, Gestures::new).wire(capture); }

    private final Handlers handlers;
    private final Map<Integer, double[]> fingers = new LinkedHashMap<>();
    private JSObject element;
    private boolean wired, scrolling, pinching, turned, pinched, wheeling;
    private double startSpread, spread, startAngle, angle, totalX, totalY, pressedAt, pressedX, pressedY, wheelTotal;
    private int most, wheelStop;

    private Gestures(Handlers handlers) { this.handlers = handlers; }

    private void wire(boolean capture) {
        if (wired) return;
        wired = true;
        handlers.element(el -> {
            element = el;
            Dom.style(el, "touch-action", "none");
            Js.listen(el, "pointerdown", capture, this::down);
            Js.listen(el, "pointermove", capture, this::move);
            Js.listen(el, "pointerup", capture, e -> up(e, false));
            Js.listen(el, "pointercancel", capture, e -> up(e, true));
            Js.listen(el, "wheel", capture, this::wheel);
        });
    }

    private void deliver(Event event, JsEvent dom) {
        var name = event.getEventType().getName();
        if (marked(dom, name)) return;
        handlers.deliver(event, true);
        handlers.deliver(event, false);
        if (event.isConsumed()) {
            mark(dom, name);
            dom.preventDefault();
        }
    }

    private void down(JsEvent e) {
        if (!touch(e)) return;
        var id = pointer(e);
        fingers.put(id, new double[] {e.getClientX(), e.getClientY()});
        most = Math.max(most, fingers.size());
        if (fingers.size() == 1) {
            pressedAt = time(e);
            pressedX = e.getClientX();
            pressedY = e.getClientY();
            totalX = totalY = 0;
        }
        if (fingers.size() == 2) {
            startSpread = spread = spread();
            startAngle = angle = angle();
            pinching = true;
        }
        points(e, id, TouchPoint.State.PRESSED, TouchEvent.TOUCH_PRESSED);
    }

    private void move(JsEvent e) {
        var id = pointer(e);
        var at = fingers.get(id);
        if (at == null) return;
        double dx = e.getClientX() - at[0], dy = e.getClientY() - at[1];
        at[0] = e.getClientX();
        at[1] = e.getClientY();
        points(e, id, TouchPoint.State.MOVED, TouchEvent.TOUCH_MOVED);
        if (fingers.size() == 1 && !pinching) scroll(e, dx, dy);
        else if (fingers.size() == 2) pinch(e);
    }

    private void scroll(JsEvent e, double dx, double dy) {
        if (!scrolling) {
            scrolling = true;
            deliver(new ScrollEvent(handlers, element, e, ScrollEvent.SCROLL_STARTED, 0, 0, totalX, totalY), e);
        }
        totalX += dx;
        totalY += dy;
        deliver(new ScrollEvent(handlers, element, e, ScrollEvent.SCROLL, dx, dy, totalX, totalY), e);
    }

    private void pinch(JsEvent e) {
        double now = spread(), turn = angle();
        if (!pinched && Math.abs(now - startSpread) > 4) {
            pinched = true;
            deliver(new ZoomEvent(handlers, element, e, ZoomEvent.ZOOM_STARTED, 1, 1, true), e);
        }
        if (pinched && spread > 0) deliver(new ZoomEvent(handlers, element, e, ZoomEvent.ZOOM, now / spread, now / startSpread, true), e);
        if (!turned && Math.abs(around(turn - startAngle)) > 2) {
            turned = true;
            deliver(new RotateEvent(handlers, element, e, RotateEvent.ROTATION_STARTED, 0, 0), e);
        }
        if (turned) deliver(new RotateEvent(handlers, element, e, RotateEvent.ROTATE, around(turn - angle), around(turn - startAngle)), e);
        spread = now;
        angle = turn;
    }

    private void up(JsEvent e, boolean cancelled) {
        var id = pointer(e);
        if (!fingers.containsKey(id)) return;
        points(e, id, TouchPoint.State.RELEASED, TouchEvent.TOUCH_RELEASED);
        fingers.remove(id);
        if (pinched) deliver(new ZoomEvent(handlers, element, e, ZoomEvent.ZOOM_FINISHED, 1, spread / startSpread, true), e);
        if (turned) deliver(new RotateEvent(handlers, element, e, RotateEvent.ROTATION_FINISHED, 0, around(angle - startAngle)), e);
        pinched = turned = false;
        if (!fingers.isEmpty()) return;
        if (scrolling) deliver(new ScrollEvent(handlers, element, e, ScrollEvent.SCROLL_FINISHED, 0, 0, totalX, totalY), e);
        double dx = e.getClientX() - pressedX, dy = e.getClientY() - pressedY;
        if (!cancelled && most == 1 && time(e) - pressedAt < 500 && Math.max(Math.abs(dx), Math.abs(dy)) > 50) {
            var type = Math.abs(dx) > Math.abs(dy) ? dx < 0 ? SwipeEvent.SWIPE_LEFT : SwipeEvent.SWIPE_RIGHT
                : dy < 0 ? SwipeEvent.SWIPE_UP : SwipeEvent.SWIPE_DOWN;
            deliver(new SwipeEvent(handlers, element, e, type), e);
        }
        scrolling = pinching = false;
        most = 0;
    }

    /** A touchpad pinch reaches a browser as a wheel turned with Ctrl; it ends when none came for a moment. */
    private void wheel(JsEvent e) {
        if (!e.getCtrlKey()) return;
        e.preventDefault();
        var factor = Math.exp(-e.getDeltaY() / 100);
        if (!wheeling) {
            wheeling = true;
            wheelTotal = 1;
            deliver(new ZoomEvent(handlers, element, e, ZoomEvent.ZOOM_STARTED, 1, 1, false), e);
        }
        wheelTotal *= factor;
        deliver(new ZoomEvent(handlers, element, e, ZoomEvent.ZOOM, factor, wheelTotal, false), e);
        org.teavm.jso.browser.Window.clearTimeout(wheelStop);
        wheelStop = org.teavm.jso.browser.Window.setTimeout(() -> {
            wheeling = false;
            deliver(new ZoomEvent(handlers, element, e, ZoomEvent.ZOOM_FINISHED, 1, wheelTotal, false), e);
        }, 200);
    }

    private void points(JsEvent e, int moved, TouchPoint.State state, EventType<TouchEvent> type) {
        var box = Js.rect(element);
        var all = new ArrayList<TouchPoint>();
        TouchPoint own = null;
        for (var finger : fingers.entrySet()) {
            var at = finger.getValue();
            var point = new TouchPoint(finger.getKey(), finger.getKey() == moved ? state : TouchPoint.State.STATIONARY,
                at[0] - box.getX(), at[1] - box.getY(), at[0], at[1]);
            all.add(point);
            if (finger.getKey() == moved) own = point;
        }
        deliver(new TouchEvent(handlers, e, type, own, all), e);
        if (state != TouchPoint.State.MOVED) return;
        for (var still : all) if (still != own) deliver(new TouchEvent(handlers, e, TouchEvent.TOUCH_STATIONARY, still, all), e);
    }

    private double spread() {
        var two = fingers.values().toArray(double[][]::new);
        return Math.hypot(two[1][0] - two[0][0], two[1][1] - two[0][1]);
    }

    private double angle() {
        var two = fingers.values().toArray(double[][]::new);
        return Math.toDegrees(Math.atan2(two[1][1] - two[0][1], two[1][0] - two[0][0]));
    }

    private static double around(double degrees) { return degrees > 180 ? degrees - 360 : degrees < -180 ? degrees + 360 : degrees; }

    @JSBody(params = "e", script = "return e.pointerType === 'touch';")
    private static native boolean touch(JSObject e);
    @JSBody(params = "e", script = "return e.pointerId;")
    private static native int pointer(JSObject e);
    @JSBody(params = "e", script = "return e.timeStamp;")
    private static native double time(JSObject e);
    @JSBody(params = {"e", "name"}, script = "return !!(e.__luvUsed && e.__luvUsed[name]);")
    private static native boolean marked(JSObject e, String name);
    @JSBody(params = {"e", "name"}, script = "(e.__luvUsed || (e.__luvUsed = {}))[name] = true;")
    private static native void mark(JSObject e, String name);
}
