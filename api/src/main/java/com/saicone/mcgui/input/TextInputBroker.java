/*
 * MIT License.
 *
 * Copyright (c) 2026 Rubenicos
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.saicone.mcgui.input;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public interface TextInputBroker {

    default void listenPlain(@NotNull TextInput type, @NotNull Consumer<String> consumer) {
        listenPlain(type.predicate(), consumer);
    }

    default void listenPlain(@NotNull Predicate<TextInput> predicate, @NotNull Consumer<String> consumer) {
        listenPlain(predicate, input -> PlainTextComponentSerializer.plainText().serialize(input), consumer);
    }

    default void listenPlain(@NotNull TextInput type, @NotNull Function<Component, String> mapper, @NotNull Consumer<String> consumer) {
        listenPlain(type.predicate(), mapper, consumer);
    }

    default void listenPlain(@NotNull Predicate<TextInput> predicate, @NotNull Function<Component, String> mapper, @NotNull Consumer<String> consumer) {
        listen(predicate, object -> {
            if (object instanceof String) {
                consumer.accept((String) object);
            } else if (object instanceof Component) {
                consumer.accept(mapper.apply((Component) object));
            } else {
                throw new IllegalArgumentException("No text input: " + object);
            }
        });
    }

    default void listenDecorated(@NotNull TextInput type, @NotNull Consumer<Component> consumer) {
        listenDecorated(type.predicate(), consumer);
    }

    default void listenDecorated(@NotNull Predicate<TextInput> predicate, @NotNull Consumer<Component> consumer) {
        listenDecorated(predicate, input -> LegacyComponentSerializer.legacySection().deserialize(input), consumer);
    }

    default void listenDecorated(@NotNull TextInput type, @NotNull Function<String, Component> mapper, @NotNull Consumer<Component> consumer) {
        listenDecorated(type.predicate(), mapper, consumer);
    }

    default void listenDecorated(@NotNull Predicate<TextInput> predicate, @NotNull Function<String, Component> mapper, @NotNull Consumer<Component> consumer) {
        listen(predicate, object -> {
            if (object instanceof Component) {
                consumer.accept((Component) object);
            } else if (object instanceof String) {
                consumer.accept(mapper.apply((String) object));
            } else {
                throw new IllegalArgumentException("No text input: " + object);
            }
        });
    }

    default void listen(@NotNull TextInput type, @NotNull Consumer<Object> consumer) {
        listen(type.predicate(), consumer);
    }

    void listen(@NotNull Predicate<TextInput> predicate, @NotNull Consumer<Object> consumer);

    boolean accept(@NotNull TextInput type, @NotNull Object input);
}
