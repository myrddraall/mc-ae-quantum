package io.github.myrddraall.ae_quantum.common.definitions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import io.github.myrddraall.ae_quantum.ExampleMod;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ItemDefinition<TItem extends Item> implements ItemLike, Supplier<TItem> {
    protected static final Logger logger = LogUtils.getLogger();

    private static final List<ItemDefinition<?>> _items = new ArrayList<>();

    public static List<ItemDefinition<?>> getItems() {
        return Collections.unmodifiableList(_items);
    }

    private static final DeferredRegister<Item> _itemRegistry = DeferredRegister.create(ForgeRegistries.ITEMS,
            ExampleMod.MODID);

    public static void initialize(IEventBus modEventBus) {
        _itemRegistry.register(modEventBus);
    }

    public static <TItem extends Item> ItemDefinition<TItem> createItemDefinition(String id, String name,
            Function<Item.Properties, TItem> factory) {
        return new ItemDefinition<TItem>(id, name, factory);
    }

    private final ResourceLocation _id;
    private final String _englishName;
    private final TItem _item;
    private final RegistryObject<TItem> _registeredItem;
    private final List<ResourceKey<CreativeModeTab>> _createiveTabs = new ArrayList<>();

    protected ItemDefinition(String id, String englishName, Function<Item.Properties, TItem> factory) {
        _id = new ResourceLocation(ExampleMod.MODID, id);
        _englishName = englishName;
        _item = factory.apply(new Item.Properties());
        _registeredItem = _itemRegistry.register(id, this);
        _items.add(this);
        logger.info("Regisered new item {}", englishName);
    }

    public ResourceLocation getId() {
        return _id;
    }

    public String getEnglishName() {
        return _englishName;
    }

    public List<ResourceKey<CreativeModeTab>> getCreativeTabs() {
        return Collections.unmodifiableList(_createiveTabs);
    }

    public RegistryObject<TItem> getRegistryObject() {
        return _registeredItem;
    }

    @Override
    public TItem get() {
        return _item;
    }

    @Override
    public Item asItem() {
        return _item;
    }

    public ItemStack stack() {
        return this.stack(1);
    }

    public ItemStack stack(int count) {
        return new ItemStack(_item, count);
    }

}
