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

package com.saicone.mcgui.session;

import com.saicone.mcgui.gui.Gui;
import com.saicone.mcgui.listener.ChatInputBroker;
import com.saicone.mcgui.util.Lazy;
import com.saicone.mcgui.util.PluginSource;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

public class AbstractGuiSession implements GuiSession, ChatInputBroker {

    private static final Lazy<Boolean> MULTITHREADING = Lazy.init(() -> {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (Throwable t) {
            return false;
        }
    });

    private final Player viewer;
    private Player agent;

    private GuiHolder holder;
    private final GuiDeque deque = new GuiDeque();

    private final AtomicReference<Consumer<String>> plainTextConsumer = new AtomicReference<>();
    private final AtomicReference<Consumer<Component>> decoratedTextConsumer = new AtomicReference<>();

    public AbstractGuiSession(@NotNull Player viewer) {
        this.viewer = viewer;
    }

    public void setAgent(@Nullable Player agent) {
        this.agent = agent;
    }

    @Override
    public @NotNull Player viewer() {
        return viewer;
    }

    @Override
    public @Nullable Player agent() {
        return agent;
    }

    @Override
    @Contract("-> new")
    public @NotNull GuiView view() {
        return new GuiView(viewer.getOpenInventory());
    }

    @Override
    public @NotNull GuiHolder holder() {
        return holder;
    }

    @NotNull
    public GuiDeque deque() {
        return deque;
    }

    @Override
    public void sync(@NotNull Runnable action) {
        if (MULTITHREADING.get()) {
            if (Bukkit.isOwnedByCurrentRegion(this.viewer)) {
                action.run();
            } else {
                viewer.getScheduler().run(PluginSource.unchecked(), task -> action.run(), null);
            }
        } else {
            GuiSession.super.sync(action);
        }
    }

    @Override
    public void push(@NotNull Gui gui) {
        sync(() -> {
            if (this.holder != null && this.holder.gui().equals(gui)) {
                // NOTE: I know, meta() is marked as @NotNull, so consider this check as internal code
                if (this.holder.meta() == null) {
                    this.holder.setMeta(gui.createMetadata(this));
                }
                return;
            }

            final GuiHolder latest = this.holder;
            this.holder = new GuiHolder(this, gui, gui.createMetadata(this));
            if (latest != null) {
                this.deque.push(latest);
            }
        });
    }

    @Override
    public void listenPlainChat(@NotNull Consumer<String> consumer) {
        this.plainTextConsumer.set(consumer);
        silentClose();
    }

    @Override
    public void listenDecoratedChat(@NotNull Consumer<Component> consumer) {
        this.decoratedTextConsumer.set(consumer);
        silentClose();
    }

    @Override
    public boolean consumePlainText(@NotNull String input) {
        final Consumer<String> consumer = plainTextConsumer.getAndSet(null);
        if (consumer != null) {
            consumer.accept(input);
            return true;
        }
        return false;
    }

    @Override
    public boolean consumePlainText(@NotNull Component input) {
        final Consumer<String> consumer = plainTextConsumer.getAndSet(null);
        if (consumer != null) {
            consumer.accept(PlainTextComponentSerializer.plainText().serialize(input));
            return true;
        }
        return false;
    }

    @Override
    public boolean consumeDecoratedText(@NotNull String input) {
        final Consumer<Component> consumer = decoratedTextConsumer.getAndSet(null);
        if (consumer != null) {
            consumer.accept(LegacyComponentSerializer.legacySection().deserialize(input));
            return true;
        }
        return false;
    }

    @Override
    public boolean consumeDecoratedText(@NotNull Component input) {
        final Consumer<Component> consumer = decoratedTextConsumer.getAndSet(null);
        if (consumer != null) {
            consumer.accept(input);
            return true;
        }
        return false;
    }
}
