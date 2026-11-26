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
import com.saicone.mcgui.input.TextInput;
import com.saicone.mcgui.input.TextInputBroker;
import com.saicone.mcgui.util.Lazy;
import com.saicone.mcgui.util.PluginSource;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class AbstractGuiSession implements GuiSession, TextInputBroker {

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

    private final List<Map.Entry<Predicate<TextInput>, Consumer<Object>>> textListeners = new ArrayList<>();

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
    public void listen(@NotNull Predicate<TextInput> predicate, @NotNull Consumer<Object> consumer) {
        textListeners.add(Map.entry(predicate, consumer));
    }

    @Override
    public boolean accept(@NotNull TextInput type, @NotNull Object input) {
        return textListeners.removeIf(entry -> {
            if (entry.getKey().test(type)) {
                entry.getValue().accept(input);
                return true;
            } else {
                return false;
            }
        });
    }
}
