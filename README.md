# luvsfx

**JavaFX CSS written once in Java, and printed as JavaFX CSS and as web CSS.** With JavaFX's own theme modena, one class per control.

```java
rule(".button:hover", color(HOVER_BASE))
```

- For JavaFX this is `.button:hover { -fx-color: -fx-hover-base; }`.
- For the web it is a rule with the border, body and text colours that JavaFX works out from the hover colour. They come from the same arithmetic (`derive` and `ladder`), so another base colour gives JavaFX's own result.
- `FxCss` translates JavaFX CSS that an app brings along; what has no web form is named.

[jfx2web](https://github.com/jfx2web/jfx2web) draws JavaFX's controls in the browser with it.

`look.sh` compares the web look with real JavaFX, picture by picture. `look.sh --fx` draws real JavaFX with the generated stylesheet: every control converted so far is the same to the pixel.

It is young: version 0.1, not released.

## Licence

GNU General Public License version 2 with the Classpath exception, the licence of OpenJFX, because the classes in `luvsfx.modena` are converted from OpenJFX's `modena.css`. The exception lets you link it into a program under any licence. Not affiliated with Oracle or OpenJFX.
