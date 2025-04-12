package com.example.examplemod.common.definitions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

import com.example.examplemod.ExampleMod;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ItemDefinition<TItem extends Item> implements ItemLike {

    protected static class ItemSupplier<TItem extends Item> implements Supplier<TItem> {
        private TItem item;

        @Override
        public TItem get() {
            return item;
        }

        public ItemSupplier(TItem item) {
            this.item = item;
        }
    }

    private static final Map<String, ArrayList<ItemDefinition<?>>> _itemsByMod = new HashMap<>();
    private static final List<ItemDefinition<?>> _items = new ArrayList<>();

    public static List<ItemDefinition<?>> getAllItems() {
        return Collections.unmodifiableList(_items);
    }

    public static List<ItemDefinition<?>> getItemByModId(String modId) {
        return Collections.unmodifiableList(_itemsByMod.get(modId));
    }

    private static final DeferredRegister<Item> _itemRegistry = DeferredRegister.create(ForgeRegistries.ITEMS,
            ExampleMod.MODID);

    public static <TItem extends Item> ItemDefinition<TItem> createItemDefinition(String modId, String id, String name,
            Function<Item.Properties, TItem> factory) {

        return createItemDefinition(modId, id, name, factory, List.of());
    }

    public static <TItem extends Item> ItemDefinition<TItem> createItemDefinition(String modId, String id, String name,
            Function<Item.Properties, TItem> factory, List<ResourceKey<CreativeModeTab>> tabs) {
        return new ItemDefinition<TItem>(modId, id, name, factory, tabs);
    }

    private final ResourceLocation _id;
    private final String _englishName;
    private final TItem _item;
    private final List<ResourceKey<CreativeModeTab>> _createiveTabs = new ArrayList<>();

    protected ItemDefinition(String modId, String id, String englishName, Function<Item.Properties, TItem> factory,
            List<ResourceKey<CreativeModeTab>> creativeTabs) {
        _id = new ResourceLocation(modId, id);
        _englishName = englishName;
        _item = factory.apply(new Item.Properties());
        _itemRegistry.register(englishName, new ItemSupplier<TItem>(_item));
        _createiveTabs.addAll(creativeTabs);
        _items.add(this);
        if (!_itemsByMod.containsKey(modId)) {
            _itemsByMod.put(modId, new ArrayList<>());
        }
        _itemsByMod.get(modId).add(this);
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
