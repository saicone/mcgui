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

import com.saicone.mcgui.input.InputListener;
import com.saicone.mcgui.input.InventoryInputListener;
import com.saicone.mcgui.util.Lazy;
import com.saicone.mcgui.util.PluginSource;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class GuiSessionRegistry {

    public static final Lazy<GuiSessionRegistry> INSTANCE = Lazy.mutable(() -> {
        // Register default listeners
        registerListeners();

        // Create new session registry
        return new GuiSessionRegistry();
    });

    @SuppressWarnings("unchecked")
    private static void registerListeners() {
        final Plugin plugin = PluginSource.unchecked();

        InventoryInputListener.INSTANCE.get().register(plugin);

        final Consumer<String> register = name -> {
            final Lazy<? extends InputListener> instance;
            try {
                final Class<?> clazz = Class.forName(name);
                instance = (Lazy<? extends InputListener>) clazz.getDeclaredField("INSTANCE").get(null);
            } catch (Throwable t) {
                return;
            }

            final InputListener listener = instance.get();
            listener.register(plugin);
        };

        register.accept("com.saicone.mcgui.input.ChatInputListener");
    }

    @NotNull
    public static GuiSessionRegistry instance() {
        return INSTANCE.get();
    }

    private final Map<UUID, GuiSession> sessions;

    public GuiSessionRegistry() {
        this(new ConcurrentHashMap<>());
    }

    public GuiSessionRegistry(@NotNull Map<UUID, GuiSession> sessions) {
        this.sessions = sessions;
    }

    @NotNull
    public GuiSession get(@NotNull Player player) {
        return sessions.computeIfAbsent(player.getUniqueId(), uuid -> new AbstractGuiSession(player) { });
    }

    @Nullable
    public GuiSession getOrNull(@NotNull Player player) {
        return sessions.get(player.getUniqueId());
    }

    public void remove(@NotNull Player player) {
        sessions.remove(player.getUniqueId());
    }
}
