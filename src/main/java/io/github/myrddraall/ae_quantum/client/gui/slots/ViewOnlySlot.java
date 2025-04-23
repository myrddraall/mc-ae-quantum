package io.github.myrddraall.ae_quantum.client.gui.slots;

import appeng.api.inventories.InternalInventory;
import appeng.menu.slot.RestrictedInputSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ViewOnlySlot extends RestrictedInputSlot {
    public ViewOnlySlot(PlacableItemType valid, InternalInventory inv, int invSlot) {
        super(valid, inv, invSlot);
        this.setNotDraggable();
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isHighlightable() {
        return false;
    }

    @Override
    public boolean mayPickup(Player player) {
        return false;
    }
}