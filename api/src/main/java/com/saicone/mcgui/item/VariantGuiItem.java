/*
 * MIT License.
 *
 * Copyright (c) 2025-2026 Rubenicos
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
package com.saicone.mcgui.item;

import com.saicone.mcgui.session.GuiSession;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiPredicate;
import java.util.function.Predicate;

public abstract class VariantGuiItem implements GuiItem {

    @NotNull
    public static VariantGuiItem valueOf(@NotNull Predicate<GuiSession> predicate, @Nullable GuiItem itemA, @Nullable GuiItem itemB) {
        return valueOf((session, slot) -> predicate.test(session), itemA, itemB);
    }

    @NotNull
    public static VariantGuiItem valueOf(@NotNull BiPredicate<GuiSession, Integer> predicate, @Nullable GuiItem itemA, @Nullable GuiItem itemB) {
        return new VariantGuiItem() {
            @Override
            public GuiItem get(@NotNull GuiSession session, int slot) {
                if (predicate.test(session, slot)) {
                    return itemA;
                } else {
                    return itemB;
                }
            }
        };
    }

    public abstract GuiItem get(@NotNull GuiSession session, int slot);

    @Override
    public @NotNull ItemStack display(@NotNull GuiSession session, int slot) {
        final GuiItem item = get(session, slot);
        if (item == null) {
            return GuiItem.empty().display(session, slot);
        }
        return item.display(session, slot);
    }

    @Override
    public void onClick(@NotNull GuiSession session, @NotNull InventoryClickEvent event) {
        final GuiItem item = get(session, event.getRawSlot());
        if (item == null) {
            return;
        }
        item.onClick(session, event);
    }
}
