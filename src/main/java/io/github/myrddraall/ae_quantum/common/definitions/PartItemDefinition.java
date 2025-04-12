package io.github.myrddraall.ae_quantum.common.definitions;

import java.util.List;
import java.util.function.Function;

import appeng.api.parts.IPart;
import appeng.api.parts.IPartItem;
import appeng.api.parts.PartModels;
import appeng.items.parts.PartItem;
import appeng.items.parts.PartModelsHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item.Properties;

public class PartItemDefinition<TPart extends IPart> extends ItemDefinition<PartItem<TPart>> {

    public static final <TPart extends IPart> PartItemDefinition<TPart> createPartDefinition(
            String id,
            String name,
            Class<TPart> partClass,
            Function<IPartItem<TPart>, TPart> factory) {
        return createPartDefinition(id, name, partClass, factory, List.of());
    }

    public static final <TPart extends IPart> PartItemDefinition<TPart> createPartDefinition(
            String id,
            String name,
            Class<TPart> partClass,
            Function<IPartItem<TPart>, TPart> factory,
            List<ResourceKey<CreativeModeTab>> tabs) {
        return new PartItemDefinition<TPart>(id, name, partClass,
                props -> new PartItem<>(props, partClass, factory),
                tabs);
    }

    protected PartItemDefinition(String id, String englishName, Class<TPart> partClass,
            Function<Properties, PartItem<TPart>> factory,
            List<ResourceKey<CreativeModeTab>> creativeTabs) {
        super(id, englishName, factory, creativeTabs);
        PartModels.registerModels(PartModelsHelper.createModels(partClass));
        
    }

}
//myrddraall.github.io