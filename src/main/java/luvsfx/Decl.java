package luvsfx;

/** One property of a rule, printed for JavaFX or for the web. */
public interface Decl {
    void fx(Out out);
    void web(Out out, Palette p);
}
