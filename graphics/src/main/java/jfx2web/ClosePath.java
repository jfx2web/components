package jfx2web;

/** Closes the current part of the path. */
public class ClosePath extends PathElement {
    @Override void into(Outline o) { o.close(); }

    @Override String data() { return "Z"; }
}
