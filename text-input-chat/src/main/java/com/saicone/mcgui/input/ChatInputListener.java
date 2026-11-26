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

import com.saicone.mcgui.session.GuiSession;
import com.saicone.mcgui.session.GuiSessionRegistry;
import com.saicone.mcgui.util.Lazy;
import io.papermc.paper.event.player.AsyncChatDecorateEvent;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public abstract class ChatInputListener implements InputListener, Listener {

    public static final Lazy<ChatInputListener> INSTANCE = Lazy.init(() -> {
        try {
            Class.forName("io.papermc.paper.event.player.AsyncChatDecorateEvent");
            return new PaperInput();
        } catch (ClassNotFoundException e) {
            return new BukkitInput();
        }
    });

    ChatInputListener() {
    }

    private static final class PaperInput extends ChatInputListener {

        @EventHandler(priority = EventPriority.LOWEST)
        private void onPlainChat(AsyncChatDecorateEvent event) {
            final GuiSession session = GuiSessionRegistry.instance().getOrNull(event.player());
            if (session instanceof TextInputBroker broker && broker.accept(TextInput.RAW_CHAT, event.result())) {
                event.setCancelled(true);
            }
        }

        @EventHandler(priority = EventPriority.HIGHEST)
        private void onDecoratedChat(AsyncChatEvent event) {
            final GuiSession session = GuiSessionRegistry.instance().getOrNull(event.getPlayer());
            if (session instanceof TextInputBroker broker && broker.accept(TextInput.CHAT, event.message())) {
                event.setCancelled(true);
            }
        }
    }

    @SuppressWarnings("deprecation")
    private static final class BukkitInput extends ChatInputListener {

        @EventHandler(priority = EventPriority.LOWEST)
        private void onPlainChat(AsyncPlayerChatEvent event) {
            final GuiSession session = GuiSessionRegistry.instance().getOrNull(event.getPlayer());
            if (session instanceof TextInputBroker broker && broker.accept(TextInput.RAW_CHAT, event.getMessage())) {
                event.setCancelled(true);
            }
        }

        @EventHandler(priority = EventPriority.HIGHEST)
        private void onDecoratedChat(AsyncPlayerChatEvent event) {
            final GuiSession session = GuiSessionRegistry.instance().getOrNull(event.getPlayer());
            if (session instanceof TextInputBroker broker && broker.accept(TextInput.CHAT, event.getMessage())) {
                event.setCancelled(true);
            }
        }
    }
}
