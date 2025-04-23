package io.github.myrddraall.ae_quantum.client.gui.slots;

import java.util.function.Function;

import appeng.api.inventories.InternalInventory;
import appeng.menu.slot.RestrictedInputSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class RestrictedSlot extends RestrictedInputSlot {
    private final Function<ItemStack, Boolean> _filter;

    public RestrictedSlot(PlacableItemType valid, InternalInventory inv, int invSlot,
            Function<ItemStack, Boolean> filter) {
        super(valid, inv, invSlot);
        _filter = filter;
    }

    public RestrictedSlot(PlacableItemType valid, InternalInventory inv, int invSlot) {
        super(valid, inv, invSlot);
        _filter = (stack) -> {
            return stack != null && !stack.isEmpty() && stack.getItem() != Items.AIR
                    && inv.isItemValid(invSlot, stack);
        };
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (stack == null || stack.isEmpty() || stack.getItem() == Items.AIR || !this.isSlotEnabled()) {
            return false;
        }
        return _filter.apply(stack);
    }

}
