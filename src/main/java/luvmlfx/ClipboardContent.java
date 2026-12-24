package luvmlfx;

/** What to put on a clipboard or a drag: text and HTML. */
public class ClipboardContent {
    String string, html;

    public boolean putString(String value) { string = value; return true; }
    public boolean putHtml(String value) { html = value; return true; }
    public String getString() { return string; }
    public String getHtml() { return html; }
    public boolean hasString() { return string != null; }
    public boolean hasHtml() { return html != null; }
    public void clear() { string = null; html = null; }
}
