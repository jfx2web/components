package jfx2web;

import javafx.event.Event;

/** Sends an event through the scene's handlers. There is one only once a page has added a handler, so the others do not carry the event system. */
interface Bubble {
    void fire(Node from, Event event);
}
