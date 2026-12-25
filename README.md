# jfx2web components

JavaFX's components for the browser, as real HTML. They stand on the core in [jfx2web](https://github.com/jfx2web/jfx2web). To see them: [Ensemble](https://jfx2web.github.io/ensemble/), [controls](https://jfx2web.github.io/demos/gallery.html), [charts](https://jfx2web.github.io/demos/charts.html), [lists, tables, trees](https://jfx2web.github.io/demos/data.html).

- `controls`: buttons, texts, lists, trees, menus, dialogs, pickers
- `tables`: TableView and TreeTableView
- `graphics`: shapes, text, canvas, gradients, effects
- `charts`, and `media`: WebView, audio and video
- `modena`: JavaFX's theme, one class per control
- `all`: the artifact `jfx2web`, which brings in everything
- `checks`: the pages and the browser checks. Not published.

A page carries only the parts it uses. A component uses only the public API of the core: [how to write one](https://github.com/jfx2web/jfx2web/blob/main/docs/write-a-component.md).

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

Your page is compiled by TeaVM 0.17's Maven plugin. A complete, small project to copy: [own-component/pom.xml](https://github.com/jfx2web/demos/blob/main/own-component/pom.xml).

## Build and check

Install [jfx2web](https://github.com/jfx2web/jfx2web) first (`mvn install`), then `bash check.sh` here: it builds everything and runs the checks in Chrome. With those in [demos](https://github.com/jfx2web/demos) there are 623.

`modena/look.sh` compares the web look with real JavaFX picture by picture. `modena/look.sh --fx` draws real JavaFX with the generated stylesheet: 104 of 104 pictures are identical in every pixel.

**Themes:** modena, from any base colour. [AtlantaFX](https://github.com/mkpaz/atlantafx) is an experiment: 85 % of its 3.0.0 themes are translated. This is a first try.

It is young: version 0.1, tested only in Chrome, with snapshots and no release yet.

## Licence

The code is under the Apache License 2.0. Three parts keep JavaFX's own licence, the GPL 2 with the Classpath exception: the CSS engine, the modena theme, and one file with a colour grid. They can be linked into a program under any licence.

Not affiliated with Oracle, OpenJFX or AtlantaFX. Java and JavaFX are trademarks of Oracle.
