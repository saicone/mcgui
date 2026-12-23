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
package com.saicone.mcgui.gui;

import com.saicone.mcgui.input.InventoryInputBroker;
import com.saicone.mcgui.session.GuiHolder;
import com.saicone.mcgui.session.GuiSession;
import com.saicone.mcgui.item.GuiItem;
import com.saicone.mcgui.util.InventoryCreator;
import com.saicone.mcgui.util.Items;
import net.kyori.adventure.text.Component;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public abstract class AbstractGui implements Gui, InventoryInputBroker {

    protected final InventoryType type;
    protected final Map<Integer, GuiItem> items;
    protected final Set<Gui.Flag> flags;

    public AbstractGui() {
        this(InventoryType.CHEST);
    }

    public AbstractGui(@NotNull InventoryType type) {
        this(type, new HashMap<>(), new HashSet<>());
    }

    public AbstractGui(@NotNull InventoryType type, @NotNull Map<Integer, GuiItem> items, @NotNull Set<Gui.Flag> flags) {
        this.type = type;
        this.items = items;
        this.flags = flags;
    }

    protected void onLoad() {
        // empty default method
    }

    protected void onPreOpen(@NotNull GuiSession session) {
        // empty default method
    }

    protected void onOpen(@NotNull GuiSession session) {
        // empty default method
    }

    protected void onClose(@NotNull GuiSession session, @NotNull InventoryCloseEvent event) {
        // empty default method
    }

    protected void onPreClick(@NotNull GuiSession session, @NotNull InventoryClickEvent event) {
        // empty default method
    }

    protected void onClick(@NotNull GuiSession session, @NotNull InventoryClickEvent event) {
        // empty default method
    }

    protected void onDrag(@NotNull GuiSession session, @NotNull InventoryDragEvent event) {
        // empty default method
    }

    @Override
    public boolean has(@NotNull Flag flag) {
        return flags.contains(flag);
    }

    @Nullable
    public GuiItem getItem(@NotNull GuiSession session, int slot) {
        return getItem(session.holder(), slot);
    }

    @Nullable
    public GuiItem getItem(@NotNull GuiHolder holder, int slot) {
        return items.get(slot);
    }

    protected void item(char id, @NotNull GuiItem item) {
        item((int) id, item);
    }

    protected void item(int slot, @NotNull GuiItem item) {
        this.items.put(slot, item);
    }

    protected void flags(@NotNull Gui.Flag... flags) {
        Collections.addAll(this.flags, flags);
    }

    @Override
    public void reload() {
        this.items.clear();
        onLoad();
    }

    @Override
    public @NotNull Inventory createInventory(@NotNull GuiSession session, @Nullable Component title) {
        return InventoryCreator.create(session.holder(), type, title);
    }

    @Override
    public void open(@NotNull GuiSession session, @NotNull Consumer<GuiSession> initialization) {
        session.sync(() -> {
            session.close(false);

            session.push(this);
            initialization.accept(session);
            update(session);

            onPreOpen(session);
            session.openCurrentInventory();
            onOpen(session);
        });
    }

    @Override
    public void update(@NotNull GuiSession session) {
        session.sync(() -> {
            final Metadata meta = meta(session);

            final boolean update;
            final Inventory inventory;
            if (meta.updateInventory()) {
                update = true;
                inventory = createInventory(session, meta.getTitle());
            } else {
                update = false;
                inventory = session.getInventory();
            }

            update(session, inventory);

            if (update) {
                session.holder().setInventory(inventory);
            }
        });
    }

    protected void update(@NotNull GuiSession session, @NotNull Inventory inventory) {
        for (Map.Entry<Integer, GuiItem> entry : this.items.entrySet()) {
            if (entry.getKey() >= inventory.getSize()) {
                continue;
            }
            inventory.setItem(entry.getKey(), entry.getValue().display(session, entry.getKey()));
        }
    }

    @Override
    public void updateSlots(@NotNull GuiSession session, @NotNull Iterator<Integer> slots) {
        session.sync(() -> {
            while (slots.hasNext()) {
                final int slot = slots.next();
                if (slot >= session.getInventory().getSize()) {
                    continue;
                }
                final GuiItem item = getItem(session, slot);
                if (item == null) {
                    continue;
                }
                session.getInventory().setItem(slot, item.display(session, slot));
            }
        });
    }

    @Override
    public void onInputClose(@NotNull GuiHolder holder, @NotNull InventoryCloseEvent event) {
        final GuiSession session = holder.session();
        session.sync(() -> {
            if (holder.meta() != null && holder.meta().isSilentClose()) {
                holder.meta().setSilentClose(false);
                return;
            }
            if (session.viewer().getUniqueId().equals(event.getPlayer().getUniqueId())) {
                onClose(session, event);
                holder.setMeta(null);
            }
        });
    }

    @Override
    public void onInputClick(@NotNull GuiHolder holder, @NotNull InventoryClickEvent event) {
        final GuiSession session = holder.session();
        session.sync(() -> {
            onPreClick(session, event);

            if (event.getRawSlot() < holder.inventory().getSize()) {
                onInputClickDirect(session, holder, event);
            } else if (event.isShiftClick()) {
                onInputClickShift(session, holder, event);
            } else if (event.getAction() == InventoryAction.COLLECT_TO_CURSOR) {
                onInputClickCollect(session, holder, event);
            }

            onClick(session, event);
        });
    }

    protected void onInputClickDirect(@NotNull GuiSession session, @NotNull GuiHolder holder, @NotNull InventoryClickEvent event) {
        final GuiItem item = getItem(holder, event.getRawSlot());
        if (item != null) {
            final Boolean interactable = item.isInteractable();
            if (Boolean.TRUE.equals(interactable)) {
                event.setCancelled(false);
            } else if (Boolean.FALSE.equals(interactable) || has(Flag.READ_ONLY)) {
                event.setCancelled(true);
            }

            item.onClick(session, event);
        } else if (has(Flag.READ_ONLY)) {
            event.setCancelled(true);
        }
    }

    protected void onInputClickShift(@NotNull GuiSession session, @NotNull GuiHolder holder, @NotNull InventoryClickEvent event) {
        final ItemStack currentItem = event.getCurrentItem();
        if (Items.isEmpty(currentItem)) {
            return;
        }

        int remaining = currentItem.getAmount();

        final Map<Integer, Integer> slots = new LinkedHashMap<>();
        InteractState cancelled = InteractState.NONE;

        for (int slot = 0; slot < holder.inventory().getSize() && remaining > 0; slot++) {
            final ItemStack base = holder.inventory().getItem(slot);
            final int amount = Items.shiftAmount(base, currentItem, remaining);
            if (amount != 0) {
                remaining -= amount;

                final GuiItem item = getItem(holder, slot);
                if (item != null) {
                    slots.put(slot, amount);
                    cancelled = cancelled.merge(InteractState.ifNotTristate(item.isInteractable()));
                }
            }
        }

        if (cancelled != InteractState.NONE) {
            if (cancelled == InteractState.TRUE || (cancelled == InteractState.FOUND && has(Flag.READ_ONLY))) {
                event.setCancelled(true);
            } else {
                for (Map.Entry<Integer, Integer> entry : slots.entrySet()) {
                    final int slot = entry.getKey();
                    final int amount = entry.getValue();

                    final GuiItem item = getItem(holder, slot);
                    item.onMove(session, event, slot, amount);
                }
            }
        }
    }

    protected void onInputClickCollect(@NotNull GuiSession session, @NotNull GuiHolder holder, @NotNull InventoryClickEvent event) {
        final ItemStack cursor = event.getCursor();
        if (Items.isEmpty(cursor)) {
            return;
        }

        int space = cursor.getMaxStackSize() - cursor.getAmount();
        if (space <= 0) {
            return;
        }

        final Map<Integer, Integer> slots = new LinkedHashMap<>();
        InteractState cancelled = InteractState.NONE;

        for (int slot = 0; slot < holder.inventory().getSize() && space > 0; slot++) {
            final ItemStack base = holder.inventory().getItem(slot);
            final int amount = Items.collectAmount(base, cursor, space);
            if (amount != 0) {
                space -= amount;

                final GuiItem item = getItem(holder, slot);
                if (item != null) {
                    slots.put(slot, -amount);
                    cancelled = cancelled.merge(InteractState.ifNotTristate(item.isInteractable()));
                }
            }
        }

        if (cancelled != InteractState.NONE) {
            if (cancelled == InteractState.TRUE || (cancelled == InteractState.FOUND && has(Flag.READ_ONLY))) {
                event.setCancelled(true);
            } else {
                for (Map.Entry<Integer, Integer> entry : slots.entrySet()) {
                    final int slot = entry.getKey();
                    final int amount = entry.getValue();

                    final GuiItem item = getItem(holder, slot);
                    item.onMove(session, event, slot, amount);
                }
            }
        }
    }

    @Override
    public void onInputDrag(@NotNull GuiHolder holder, @NotNull InventoryDragEvent event) {
        final GuiSession session = holder.session();
        session.sync(() -> {
            InteractState cancelled = InteractState.NONE;
            for (int slot : event.getRawSlots()) {
                if (slot < holder.inventory().getSize()) {
                    final GuiItem item = getItem(holder, slot);
                    if (item != null) {
                        cancelled = cancelled.merge(InteractState.ifNotTristate(item.isInteractable()));
                    }
                }
            }

            if (cancelled != InteractState.NONE) {
                if (cancelled == InteractState.TRUE || (cancelled == InteractState.FOUND && has(Flag.READ_ONLY))) {
                    event.setCancelled(true);
                } else {
                    for (int slot : event.getRawSlots()) {
                        if (slot < holder.inventory().getSize()) {
                            final GuiItem item = getItem(holder, slot);
                            if (item != null) {
                                item.onDrag(session, event, slot);
                            }
                        }
                    }
                }
            }

            onDrag(session, event);
        });
    }

    public enum InteractState {
        NONE,
        FALSE,
        FOUND,
        TRUE;

        @NotNull
        public AbstractGui.InteractState merge(@NotNull AbstractGui.InteractState state) {
            if (this.ordinal() > state.ordinal()) {
                return this;
            } else {
                return state;
            }
        }

        @NotNull
        public static InteractState ifTristate(@Nullable Boolean interactable) {
            if (interactable == null) {
                return InteractState.FOUND;
            } else if (interactable) {
                return InteractState.TRUE;
            } else {
                return InteractState.FALSE;
            }
        }

        @NotNull
        public static InteractState ifNotTristate(@Nullable Boolean interactable) {
            if (interactable == null) {
                return InteractState.FOUND;
            } else if (interactable) {
                return InteractState.FALSE;
            } else {
                return InteractState.TRUE;
            }
        }
    }
}
