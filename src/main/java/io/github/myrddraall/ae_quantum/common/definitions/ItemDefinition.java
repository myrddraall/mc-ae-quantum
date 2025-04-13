package io.github.myrddraall.ae_quantum.common.definitions;

import java.util.function.Function;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class ItemDefinition<TItem extends Item> extends ResourceDefinition<TItem, ItemDefinition<TItem>>
        implements ItemLike {
    private static final Logger logger = LoggerFactory.getLogger(ItemDefinition.class);

    public static final <TItem extends Item> ItemDefinition<TItem> createItemDefinition(
            ResourceLocation location,
            String englishName,
            Function<Item.Properties, TItem> factory) {
        return new ItemDefinition<>(location, englishName, factory);
    }

    public static final <TItem extends Item> ItemDefinition<TItem> createItemDefinition(
            String modId,
            String id,
            String englishName,
            Function<Item.Properties, TItem> factory) {
        return createItemDefinition(new ResourceLocation(modId, id), englishName, factory);
    }

    private final String _englishName;

    protected ItemDefinition(
            ResourceLocation location,
            String englishName,
            Function<Item.Properties, TItem> factory) {
        super(location);
        this._englishName = englishName;
        this.create(() -> {
            return factory.apply(new Item.Properties());
        });
    }

    @Override
    public Item asItem() {
        return get();
    }

    public String getEnglishName() {
        return _englishName;
    }

    public ItemStack stack() {
        return this.stack(1);
    }

    public ItemStack stack(int count) {
        return new ItemStack(get(), count);
    }

    public GenericStack genericStack(long stackSize) {
        return new GenericStack(AEItemKey.of(get()), stackSize);
    }
}
