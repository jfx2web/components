package luvsfx;

import java.util.*;
import luvs.*;

/** Collects one rule while it is printed: its properties, and rules for parts of the same element (::placeholder). */
public final class Out {
    final CharSequence selector;
    final List<CssPropertyFrag> properties = new ArrayList<>();
    final List<CssRule> parts = new ArrayList<>();

    Out(CharSequence selector) { this.selector = selector; }

    final Map<String, String> latest = new HashMap<>();

    public void set(String property, String value) { latest.put(property, value); properties.add(new CssProperty(property, value)); }

    /** One more layer on top of a comma separated property such as background-image. */
    void over(String property, String value) {
        var below = latest.get(property);
        set(property, below == null ? value : value + ", " + below);
    }

    /** A property of a pseudo-element of this rule's elements: part("::placeholder", "color", "red"). */
    public void part(String pseudoElement, String property, String value) {
        var each = new StringBuilder();
        for (var s : Selectors.split(selector.toString())) each.append(each.isEmpty() ? "" : ", ").append(s).append(pseudoElement);
        parts.add(new CssRule(each.toString(), new CssProperty(property, value)));
    }

    void addTo(List<CssRule> rules) {
        if (!properties.isEmpty()) rules.add(new CssRule(selector, properties.toArray(CssPropertyFrag[]::new)));
        rules.addAll(parts);
    }
}
