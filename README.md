# jfx2web components

JavaFX's components for the browser, on the core in [jfx2web](https://github.com/jfx2web/jfx2web).

- `controls`: buttons, texts, lists, trees, menus, dialogs, pickers
- `tables`: TableView and TreeTableView
- `graphics`: shapes, text, canvas, gradients, effects
- `charts`, and `media`: WebView, audio and video
- `modena`: JavaFX's theme, one class per control
- `all`: the artifact `jfx2web`, which brings in everything
- `checks`: the pages and the browser checks. Not published.

A component uses only the public API of the core: [how to write one](https://github.com/jfx2web/jfx2web/blob/main/docs/write-a-component.md).

## Use it

Snapshots are on Maven Central's snapshot repository. They can change any day; there is no release yet. **The class names will change soon:** the components move from `jfx2web.*` to JavaFX's own names, so that an app keeps its `javafx.*` imports.

```xml
<repositories>
    <repository>
        <id>central-snapshots</id>
        <url>https://central.sonatype.com/repository/maven-snapshots/</url>
        <releases><enabled>false</enabled></releases>
        <snapshots><enabled>true</enabled></snapshots>
    </repository>
</repositories>

<dependency>
    <groupId>io.github.jfx2web</groupId>
    <artifactId>jfx2web</artifactId>
    <version>0.1-SNAPSHOT</version>
</dependency>
```

Your page is compiled by TeaVM 0.17's Maven plugin. A complete, small project to copy: [own-component/pom.xml](https://github.com/jfx2web/demos/blob/main/own-component/pom.xml), with the repository above added.

## Build and check

Install [jfx2web](https://github.com/jfx2web/jfx2web) first (`mvn install`), then `bash check.sh` here: it builds everything and runs the checks in Chrome. `modena/look.sh` compares the web look with real JavaFX picture by picture; `modena/look.sh --fx` draws real JavaFX with the generated stylesheet, where every control has to be the same to the pixel.

It is young: version 0.1, not released.

## Licence

Apache License 2.0, but for two parts under OpenJFX's licence, the GPL 2 with the Classpath exception, which lets you link them into a program under any licence: the module `modena`, converted from OpenJFX's `modena.css`, and the file `ColorPalette.java`, whose colour grid comes from OpenJFX.

Not affiliated with Oracle or OpenJFX. Java is a trademark of Oracle.
