# Write a component of your own

A component is a Java class with JavaFX properties outside and HTML inside. It lives in your own package and project, and needs nothing internal of jfx2web: jfx2web's own controls are written with the same few parts. The whole example of this page is in [`own-component`](../own-component): a star rating.

**First ask whether you need one.** Controls put together in a `VBox` or `HBox` are a component already: extend the pane and fill it in the constructor, as in JavaFX. Read on when you need HTML of your own.

## The pattern

```java
public class Rating extends Control {
    final IntegerProperty rating = new SimpleIntegerProperty(this, "rating");

    public Rating() {
        getStyleClass().add("rating");
        Theme.needs("rating", RatingCss::rules);
    }

    @Override
    protected MutableElement_I<?> render() {
        var stars = frags();
        for (var i = 1; i <= 5; i++) {
            var star = i;
            stars.____(span(class_("star"), Bind.pseudoClass("full", rating.greaterThanOrEqualTo(star)), onclick(() -> setRating(star))));
        }
        return div(attr("role", "slider"), Bind.attr("aria-valuenow", rating), stars);
    }

    public final IntegerProperty ratingProperty() { return rating; }
    public final int getRating() { return rating.get(); }
    public final void setRating(int value) { rating.set(value); }
}
```

- **`render()` runs once**, when the node is first shown. It writes the HTML with [luvml](https://github.com/luvml/luvml). It is never called again: whatever changes later is a binding. A handler changes a property and never the page.
- **Extend `Control`** for something the user works with, `Region` for something that only has a size, `Graphic` for something drawn (below), `Labeled` for a text with a graphic: its `content()` is both.
- id, style classes, sizes, padding, `disable`, `visible`, `managed`, effects, events, tooltip and context menu come with the base class. Do not bind them again.

## The page follows a property: `Bind`

- `Bind.text(value)`: the element's text
- `Bind.attr("aria-valuenow", value)`: an attribute; null takes it off
- `Bind.style("width", value)`: one CSS property
- `Bind.flag("checked", value)`: a true-or-false property of the element itself
- `Bind.value(value)`, `Bind.disabled(value)`, `Bind.visible(value)`
- `Bind.pseudoClass("full", value)`: a state for the styles, `.star:full`
- `Bind.to("name", value, (el, v) -> ...)`: anything else

## Nodes inside your component: `Slot`

A graphic, a caption, a content: nodes the user of your component hands over go into a `Slot`, a div that holds nodes.

```java
private final Slot after = new Slot("caption");

// in the constructor
caption.addListener((o, was, now) -> after.show(now));
hold(after);

@Override protected List<? extends Node> inside() { return List.of(after); }

// in render()
div(stars, after.fragment())
```

`hold` and `inside` make the slot's nodes part of the scene: `getParent`, `getScene`, `lookup` and events then work for them. If your component is nothing but nodes, use `getChildren()` and `childrenFragment()` instead, without `hold` and `inside`. Give `childrenFragment()` an element of its own, with nothing beside it.

`Slot.filled("content")` gives its one node all the room. `slot.placing((s, child) -> s.lay(child, "align-self", "center"))` places each child with CSS.

## The look

Two ways, and both leave the last word to the page's own CSS.

- **`Theme.needs("rating", RatingCss::rules)`**: the look that belongs to the theme. Written with luvsfx it uses JavaFX's names for the colours, so it follows `Theme.modena("#3a3f44")` like every other control. A page without a theme does not carry it.
- **`Theme.always("rating-pop", css)`**: what the component cannot do without, such as an animation or the position of its parts. As CSS text; [luvs](https://github.com/luvml/luvs) writes it for you.

```java
rule(".rating > .star:full", background_color(ACCENT)),
rule(".rating:disabled", opacity(0.4))
```

In a luvsfx rule, `:hover`, `:focused` and `:armed` are the browser's; every other pseudo-class is one of yours, bound with `Bind.pseudoClass`. In plain CSS it is `[data-fx~="full"]`. Make the names of your style classes and theme parts your own: they are shared by the whole page.

**Size and stretching:** `naturalDisplay()` is the CSS display of your element. `fillsWidth()` and `fillsHeight()` say whether a `VBox` or `HBox` stretches it, as JavaFX does with a list but not with a button.

## The live element

Most components never need it. When yours does, for a JavaScript library or a measurement:

- `whenShown(el -> ...)`: now, or as soon as the node is on the page
- `element()`: the element, null before that
- `Bind.element("box", el -> box = el)` among the attributes of an inner element hands over that one
- `whenResized(() -> ...)`: after each change of size
- `Dom` changes an element, `Gfx` makes elements and measures. `Dom.first(el, "name")` is true once per element.

These take TeaVM's `JSObject`, so your project needs `teavm-jso` (scope `provided`).

## Something drawn: `Graphic`

```java
public class Bar extends Graphic {
    final DoubleProperty length = number("length", 100);

    @Override protected double[] box() { return new double[] { 0, 0, length.get(), 8 }; }

    @Override
    protected void draw() {
        Dom.clear(host);
        spanX = length.get();
        spanY = 8;
        var svg = Gfx.svg(host, "svg");
        // Gfx.set(svg, "width", spanX), and so on: Bar.java
    }
}
```

`number`, `value`, `flag` and `list` make properties that redraw it. `box` is x, y, width and height, shown or not. `draw` fills `host` and records the drawn bounds in `originX`, `originY`, `spanX` and `spanY`.

An effect of your own extends `Effect`: `follow(...)` in the constructor names its properties, and `own()` returns `filter("blur(2px)")`.

## Check it

- With the mouse **and** with the keyboard: a component the user works with has `tabindex`, a `role` and arrow keys or Enter.
- Disabled: it neither answers nor takes the focus. The base class only draws and marks it.
- With a dark base, `Theme.modena("#3a3f44")`, and without a theme.
- In the built page, not only in Java. `demo/browser-checks/rating.mjs` clicks and types in the example.
- Bindings that must live as long as the node: keep them in a field. JavaFX's bindings listen weakly, and the browser collects what nothing holds.
