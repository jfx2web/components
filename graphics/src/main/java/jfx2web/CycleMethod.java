package jfx2web;

/** What a gradient does past its ends. */
public enum CycleMethod {
    NO_CYCLE("pad"), REFLECT("reflect"), REPEAT("repeat");

    final String svg;

    CycleMethod(String svg) { this.svg = svg; }
}
