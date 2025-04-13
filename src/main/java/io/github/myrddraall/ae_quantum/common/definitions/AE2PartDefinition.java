package io.github.myrddraall.ae_quantum.common.definitions;

import java.util.function.Function;

import appeng.api.parts.IPart;
import appeng.api.parts.IPartItem;
import appeng.api.parts.PartModels;
import appeng.items.parts.PartItem;
import appeng.items.parts.PartModelsHelper;
import net.minecraft.world.item.Item.Properties;

public class AE2PartDefinition<TPart extends IPart> extends ItemDefinition<PartItem<TPart>> {

    public static final <TPart extends IPart> AE2PartDefinition<TPart> createPartDefinition(
            String id,
            String name,
            Class<TPart> partClass,
            Function<IPartItem<TPart>, TPart> factory) {
        return new AE2PartDefinition<TPart>(id, name, partClass,
                props -> new PartItem<>(props, partClass, factory));
    }

    protected AE2PartDefinition(String id, String englishName, Class<TPart> partClass,
            Function<Properties, PartItem<TPart>> factory) {
        super(id, englishName, factory);
        // PartModels.registerModels(PartModelsHelper.createModels(partClass));
        
    }

}
