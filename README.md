# jfx2web

**JavaFX's components and look for the browser, in Java.** You port your screens; you do not run the desktop app unchanged.

```java
var name = new TextField();
var hello = new Button("Say hello");
hello.disableProperty().bind(name.textProperty().isEmpty());
hello.setOnAction(e -> greeting.setText("Hello, " + name.getText()));
Theme.modena();
Live.mount("app", new VBox(12, name, hello, greeting));
```

- The names, properties and bindings are JavaFX's. Properties, bindings and observable lists are JavaFX's own classes (`javafx.base`), so the state of an app is shared with the desktop, not ported.
- Each control is HTML inside, made with [luvml](https://github.com/luvml/luvml). The browser does the layout.
- `Theme.modena()` gives JavaFX's look, from any base colour. Only the styles of the controls you use are in the page.
- [TeaVM](https://teavm.org) compiles it to JavaScript and leaves out what a page does not use.

**What is different from JavaFX:** a browser cannot block, so there is no `showAndWait()`; use `show(result -> ...)`. `Task` and `Service` take turns with the page (a task that sleeps needs `asyncEnabled` in TeaVM). A further `Stage` is a window inside the page. An application starts with `launch(Main::new, args)`.

To write a component of your own: [docs/write-a-component.md](docs/write-a-component.md), with the example in `own-component`.

JavaFX's Ensemble samples: `node ensemble/build.mjs [text]` builds `target/ensemble/web/ensemble.html` from those that compile, `bash ensemble/reference.sh` draws them with real JavaFX, `node ensemble/run.mjs` opens each in Chrome and writes `target/ensemble/report.html`.

It is young: version 0.1, not released.

Build it with `mvn install`, then `mvn package` in `demo`, and open `demo/target/web/gallery.html`. `demo/browser-checks/all.sh` runs the checks in Chrome.

## Licence

Apache License 2.0. Two parts are under OpenJFX's licence, the GPL 2 with the Classpath exception, which lets you link them into a program under any licence: the file `ColorPalette.java`, whose colour grid comes from OpenJFX, and the separate library `luvsfx`, JavaFX's modena theme converted to Java. The `javafx.base` library that every page contains has the same licence.

jfx2web is not affiliated with Oracle or OpenJFX. Java is a trademark of Oracle.
