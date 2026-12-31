/*
 * Copyright 2019 Miroslav Pokorny (github.com/mP1)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package walkingkooka.resource.annotationprocessor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import walkingkooka.reflect.ClassTesting;
import walkingkooka.reflect.JavaVisibility;

import javax.tools.ToolProvider;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class TextResourceAwareProviderAnnotationProcessorTest implements ClassTesting<TextResourceAwareProviderAnnotationProcessor> {

    @Test
    public void testJ2clResourceCharset(@TempDir final Path directory) throws IOException {
        final Path sample = Files.createDirectory(directory.resolve("sample"));
        final Path source = Files.writeString(
                sample.resolve("Message.java"),
                "package sample; @walkingkooka.resource.TextResourceAware public class Message {}"
        );
        Files.writeString(sample.resolve("Message.txt"), "Hello", StandardCharsets.UTF_16LE);

        assertEquals(0, ToolProvider.getSystemJavaCompiler().run(
                null, null, null,
                "-proc:only",
                "-processor", this.type().getName(),
                "-sourcepath", directory.toString(),
                "-s", directory.toString(),
                "-encoding", "UTF-8",
                "-Awalkingkooka.resource.j2cl.charset=UTF-16LE",
                source.toString()
        ));
        final String generated = Files.readString(sample.resolve("MessageProviderJ2cl.java"));
        assertTrue(generated.contains("return \"Hello\";"), generated);
    }

    @Override
    public Class<TextResourceAwareProviderAnnotationProcessor> type() {
        return TextResourceAwareProviderAnnotationProcessor.class;
    }

    @Override
    public JavaVisibility typeVisibility() {
        return JavaVisibility.PUBLIC;
    }
}
