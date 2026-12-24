package luvsfx;

import java.util.*;

/** JavaFX selectors as web selectors: what differs is the pseudo-classes. */
final class Selectors {
    private Selectors() {}

    static List<String> split(String selectors) {
        var all = new ArrayList<String>();
        var depth = 0;
        var from = 0;
        for (var i = 0; i < selectors.length(); i++) {
            var c = selectors.charAt(i);
            if (c == '(') depth++;
            else if (c == ')') depth--;
            else if (c == ',' && depth == 0) { all.add(selectors.substring(from, i).trim()); from = i + 1; }
        }
        all.add(selectors.substring(from).trim());
        return all;
    }

    static String web(String s) {
        var b = new StringBuilder();
        for (var i = 0; i < s.length(); ) {
            var c = s.charAt(i);
            if (c != ':') { b.append(c); i++; continue; }
            var end = i + 1;
            while (end < s.length() && (Character.isLetter(s.charAt(end)) || s.charAt(end) == '-')) end++;
            b.append(pseudo(s.substring(i + 1, end)));
            i = end;
        }
        return b.toString();
    }

    /** The browser knows hover, focus and the pressed mouse; every other JavaFX state is a word in the element's data-fx. */
    private static String pseudo(String state) {
        return switch (state) {
            case "hover" -> ":hover";
            case "focused" -> ":focus-within";
            case "armed", "pressed" -> ":active";
            default -> "[data-fx~=\"" + state + "\"]";
        };
    }
}
