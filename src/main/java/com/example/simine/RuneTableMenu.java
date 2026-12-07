package com.example.simine;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Интерфейс ледяной наковальни: [предмет] + [руна] -> анимация -> [результат].
 */
public class RuneTableMenu extends AbstractContainerMenu {

    /** Длительность анимации улучшения в тиках. */
    public static final int DURATION = 50;

    public static final int STATUS_EMPTY = 0;
    public static final int STATUS_READY = 1;
    public static final int STATUS_INCOMPATIBLE = 2;
    public static final int STATUS_ALREADY = 3;
    public static final int STATUS_TAKE = 4;

    private final Container container = new SimpleContainer(3) {
        @Override
        public void setChanged() {
            super.setChanged();
            RuneTableMenu.this.slotsChanged(this);
        }
    };

    private final ContainerLevelAccess access;
    private final Player player;
    private final boolean viaHammer;

    private final DataSlot progress = DataSlot.standalone();
    private final DataSlot status = DataSlot.standalone();
    private long startTime;

    /** Клиентский конструктор. */
    public RuneTableMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL, false);
    }

    public RuneTableMenu(int id, Inventory inventory, ContainerLevelAccess access, boolean viaHammer) {
        super(ModMenus.RUNE_TABLE, id);
        this.access = access;
        this.player = inventory.player;
        this.viaHammer = viaHammer;

        // 0 - предмет, 1 - руна, 2 - результат
        this.addSlot(new Slot(container, 0, 37, 27) {
            @Override public boolean mayPlace(ItemStack stack) { return progress.get() == 0; }
            @Override public boolean mayPickup(Player p) { return progress.get() == 0; }
        });
        this.addSlot(new Slot(container, 1, 77, 27) {
            @Override public boolean mayPlace(ItemStack stack) {
                return progress.get() == 0 && stack.getItem() instanceof RuneItem;
            }
            @Override public boolean mayPickup(Player p) { return progress.get() == 0; }
        });
        this.addSlot(new Slot(container, 2, 131, 27) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });

        // инвентарь игрока (слоты 3..29) и хотбар (30..38)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }

        this.addDataSlot(progress);
        this.addDataSlot(status);
    }

    public int getProgress() { return progress.get(); }
    public int getStatus() { return status.get(); }

    private int computeStatus() {
        ItemStack item = container.getItem(0);
        ItemStack rune = container.getItem(1);
        if (!container.getItem(2).isEmpty()) return STATUS_TAKE;
        if (item.isEmpty() || rune.isEmpty()) return STATUS_EMPTY;
        if (!(rune.getItem() instanceof RuneItem runeItem)) return STATUS_INCOMPATIBLE;
        return switch (runeItem.check(item)) {
            case OK -> STATUS_READY;
            case INCOMPATIBLE -> STATUS_INCOMPATIBLE;
            case ALREADY -> STATUS_ALREADY;
        };
    }

    @Override
    public void slotsChanged(Container changed) {
        if (changed == container && !player.level().isClientSide) {
            status.set(computeStatus());
        }
        super.slotsChanged(changed);
    }

    /** Кнопка "Улучшить" (id 0). Выполняется на сервере. */
    @Override
    public boolean clickMenuButton(Player p, int id) {
        if (id == 0 && progress.get() == 0 && computeStatus() == STATUS_READY) {
            startTime = p.level().getGameTime();
            progress.set(1);
            p.level().playSound(null, p.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE,
                    SoundSource.PLAYERS, 1.0F, 1.0F);
            return true;
        }
        return false;
    }

    /** Вызывается каждый тик сервера для открытого меню. */
    public void serverTick() {
        if (player.level().isClientSide || progress.get() == 0) return;
        long elapsed = player.level().getGameTime() - startTime;
        if (elapsed >= DURATION) {
            finishUpgrade();
        } else {
            progress.set((int) elapsed + 1);
        }
    }

    private void finishUpgrade() {
        ItemStack item = container.getItem(0);
        ItemStack rune = container.getItem(1);

        if (computeStatus() != STATUS_READY || !(rune.getItem() instanceof RuneItem runeItem)) {
            progress.set(0);
            return;
        }

        ItemStack result = item.copyWithCount(1);
        runeItem.apply(result, player.level());

        item.shrink(1);
        rune.shrink(1);
        if (item.isEmpty()) container.setItem(0, ItemStack.EMPTY);
        if (rune.isEmpty()) container.setItem(1, ItemStack.EMPTY);
        container.setItem(2, result);
        progress.set(0);

        player.level().playSound(null, player.blockPosition(), SoundEvents.ANVIL_USE,
                SoundSource.PLAYERS, 1.0F, 1.2F);
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    player.getX(), player.getY() + 1.0, player.getZ(), 18, 0.5, 0.6, 0.5, 0.05);
        }
        container.setChanged();
    }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        if (progress.get() > 0) return ItemStack.EMPTY;
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            if (index < 3) {
                if (!this.moveItemStackTo(stack, 3, 39, true)) return ItemStack.EMPTY;
            } else if (stack.getItem() instanceof RuneItem) {
                if (!this.moveItemStackTo(stack, 1, 2, false)) return ItemStack.EMPTY;
            } else {
                if (!this.moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
            if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
            slot.onTake(p, stack);
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player p) {
        if (viaHammer) {
            return p.getMainHandItem().is(ModItems.HAMMER) || p.getOffhandItem().is(ModItems.HAMMER);
        }
        return access.evaluate((level, pos) -> level.getBlockState(pos).is(ModItems.RUNE_TABLE)
                && p.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0, true);
    }

    @Override
    public void removed(Player p) {
        super.removed(p);
        this.clearContainer(p, container); // вещи возвращаются игроку
    }
}
