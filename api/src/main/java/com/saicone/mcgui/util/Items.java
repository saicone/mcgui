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

package com.saicone.mcgui.util;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class Items {

    public static final Lazy<ItemStack> EMPTY = Lazy.init(() -> {
        try {
            return ItemStack.empty();
        } catch (Throwable t) {
            return new ItemStack(Material.AIR);
        }
    });

    Items() {
    }

    public static boolean isEmpty(@Nullable ItemStack item) {
        return item == null || item.getType() == Material.AIR;
    }

    @NotNull
    public static ItemStack empty() {
        return EMPTY.get();
    }

    public static int shiftAmount(@Nullable ItemStack base, @NotNull ItemStack item, int remaining) {
        if (isEmpty(base)) {
            return Math.min(remaining, item.getMaxStackSize());
        } else if (base.getAmount() < base.getMaxStackSize() && base.isSimilar(item)) {
            final int max = base.getMaxStackSize() - base.getAmount();
            return Math.min(remaining, max);
        } else {
            return 0;
        }
    }

    public static int collectAmount(@Nullable ItemStack base, @NotNull ItemStack item, int space) {
        if (!isEmpty(base) && base.getAmount() > 0 && base.isSimilar(item)) {
            return Math.min(space, base.getAmount());
        } else {
            return 0;
        }
    }
}
