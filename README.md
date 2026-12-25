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

An app takes jfx2web instead of OpenJFX. Its source stays as it is, with its `javafx.*` imports. In a Maven profile for the web:

```xml
<profile>
    <id>web</id>
    <repositories>
        <repository>
            <id>central-snapshots</id>
            <url>https://central.sonatype.com/repository/maven-snapshots/</url>
            <releases><enabled>false</enabled></releases>
            <snapshots><enabled>true</enabled></snapshots>
        </repository>
    </repositories>
    <dependencies>
        <dependency>
            <groupId>io.github.jfx2web</groupId>
            <artifactId>jfx2web</artifactId>
            <version>0.1-SNAPSHOT</version>
        </dependency>
    </dependencies>
    <!-- and TeaVM's Maven plugin, which makes the page -->
</profile>
```

The desktop's profile keeps OpenJFX; both together do not work, and the build says so. A complete project to copy, one source for both: [one-source](https://github.com/jfx2web/demos/tree/main/one-source). These are snapshots: they can change any day, and there is no release yet.

## Build and check

Install [jfx2web](https://github.com/jfx2web/jfx2web) first (`mvn install`), then `bash check.sh` here: it builds everything and runs the checks in Chrome. With those in [demos](https://github.com/jfx2web/demos) there are 623.

`modena/look.sh` compares the web look with real JavaFX picture by picture. `modena/look.sh --fx` draws real JavaFX with the generated stylesheet: 104 of 104 pictures are identical in every pixel.

**Themes:** modena, from any base colour. [AtlantaFX](https://github.com/mkpaz/atlantafx) is an experiment: 85 % of its 3.0.0 themes are translated. [See it here.](https://jfx2web.github.io/atlantafx/)

It is young: version 0.1, tested only in Chrome, with snapshots and no release yet.

## Licence

The code is under the Apache License 2.0. Some parts keep JavaFX's own licence, the GPL 2 with the Classpath exception: the CSS engine, the modena theme, one file with a colour grid, and the generated declarations of what is missing. They can be linked into a program under any licence.

Not affiliated with Oracle, OpenJFX or AtlantaFX. Java and JavaFX are trademarks of Oracle.
