package io.github.myrddraall.ae_quantum.client.gui.slots;

import java.util.function.Function;

import appeng.api.inventories.InternalInventory;
import appeng.client.gui.Icon;
import appeng.menu.slot.RestrictedInputSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class RestrictedSlot extends RestrictedInputSlot {
    private final Function<ItemStack, Boolean> _filter;

    public RestrictedSlot(Icon icon, InternalInventory inv, int invSlot,
            Function<ItemStack, Boolean> filter) {
        super(PlacableItemType.TRASH, inv, invSlot);
        _filter = filter;
        this.setIcon(icon);
    }

    public RestrictedSlot(Icon icon, InternalInventory inv, int invSlot) {
        this(icon, inv, invSlot, (stack) -> {
            return stack != null && !stack.isEmpty() && stack.getItem() != Items.AIR
                    && inv.isItemValid(invSlot, stack);
        });
    }

    public RestrictedSlot(PlacableItemType valid, InternalInventory inv, int invSlot) {
        this(valid.icon, inv, invSlot);
    }

    public RestrictedSlot(PlacableItemType valid, InternalInventory inv, int invSlot,
            Function<ItemStack, Boolean> filter) {
        this(valid.icon, inv, invSlot, filter);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (stack == null || stack.isEmpty() || stack.getItem() == Items.AIR || !this.isSlotEnabled()) {
            return false;
        }
        return _filter.apply(stack);
    }

}
