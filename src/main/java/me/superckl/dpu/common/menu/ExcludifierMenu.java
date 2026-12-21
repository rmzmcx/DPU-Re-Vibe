package me.superckl.dpu.common.menu;

import me.superckl.dpu.DPURegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ExcludifierMenu extends AbstractContainerMenu {

    public ExcludifierMenu(final int containerId, final Inventory playerInventory) {
        super(DPURegistries.EXCLUDIFIER_MENU.get(), containerId);
        this.addPlayerInventory(playerInventory);
    }

    private void addPlayerInventory(final Inventory inventory) {
        for (int row = 0; row < 3; row++)
            for (int column = 0; column < 9; column++)
                this.addSlot(new Slot(inventory, column + (row + 1) * 9, 9 + column * 18, 86 + row * 18));

        for (int column = 0; column < 9; column++)
            this.addSlot(new Slot(inventory, column, 9 + column * 18, 144));
    }

    @Override
    public boolean stillValid(final Player player) {
        return player.getMainHandItem().is(DPURegistries.EXCLUDIFIER.get());
    }

    @Override
    public ItemStack quickMoveStack(final Player player, final int index) {
        return ItemStack.EMPTY;
    }
}
