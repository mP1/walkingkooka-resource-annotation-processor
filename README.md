[![Build Status](https://github.com/mP1/walkingkooka-resource-annotation-processor/actions/workflows/build.yaml/badge.svg)](https://github.com/mP1/walkingkooka-resource-annotation-processor/actions/workflows/build.yaml/badge.svg)
[![Coverage Status](https://coveralls.io/repos/github/mP1/walkingkooka-resource-annotation-processor/badge.svg)](https://coveralls.io/github/mP1/walkingkooka-resource-annotation-processor)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)
[![Language grade: Java](https://img.shields.io/lgtm/grade/java/g/mP1/walkingkooka-resource-annotation-processor.svg?logo=lgtm&logoWidth=18)](https://lgtm.com/projects/g/mP1/walkingkooka-resource-annotation-processor/context:java)
[![Total alerts](https://img.shields.io/lgtm/alerts/g/mP1/walkingkooka-resource-annotation-processor.svg?logo=lgtm&logoWidth=18)](https://lgtm.com/projects/g/mP1/walkingkooka-resource-annotation-processor/alerts/)
![](https://tokei.rs/b1/github/mP1/walkingkooka-resource-annotation-processor)
[![J2CL compatible](https://img.shields.io/badge/J2CL-compatible-brightgreen.svg)](https://github.com/mP1/j2cl-central)



# walkingkooka-resource-annotation-processor

An annotation processor that generates a provider for any class marked with `walkingkooka.resource.TextResourceAware`. 
This is particularly useful for any runtime environment such as J2CL where `java.lang.Class#getResourceAsStream` is not 
supported but using files as text is still required.

## Resource encoding

By default, the processor reads the text embedded in the J2CL provider with
[`FileObject.getCharContent(false)`](https://docs.oracle.com/en/java/javase/11/docs/api/java.compiler/javax/tools/FileObject.html#getCharContent(boolean)).
The compiler's file manager chooses the encoding. With the standard `javac` file manager this follows
[`-encoding`](https://docs.oracle.com/en/java/javase/11/tools/javac.html), which defaults to the platform encoding on JDK 11.

If the resources use a different encoding from the Java sources, pass the charset as a processor option.
For example, use `-encoding UTF-8 -Awalkingkooka.resource.j2cl.charset=UTF-16LE` for UTF-8 sources and
UTF-16LE resources. The option applies to all text embedded during that compilation. Invalid charset names
and malformed input cause a compilation error.

The JRE provider still calls `TextResources.classPath` at runtime, using the JVM's default charset.

## Example

```java
package sample;

@walkingkooka.resource.TextResourceAware(normalizeSpace = true, fileExtension = ".txt2")
public class TextFile {
  // members not copied to generated class
}
```

generates...

```java
package sample;

public final class TextFileProvider implements walkingkooka.resource.TextResource {
    
    @Override
    public String text() {
       return "content   of   sample/TextFile.txt2";
    }
}
```

usage

```java
new TextFileProvider().text(); // returns "content   of   sample/TextFile.txt2"
```




