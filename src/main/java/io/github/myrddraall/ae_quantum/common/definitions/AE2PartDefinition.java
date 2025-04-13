package io.github.myrddraall.ae_quantum.common.definitions;

import java.util.function.Function;

import appeng.api.parts.IPart;
import appeng.api.parts.IPartItem;
import appeng.api.parts.PartModels;
import appeng.items.parts.PartItem;
import appeng.items.parts.PartModelsHelper;
import net.minecraft.resources.ResourceLocation;

public class AE2PartDefinition<TPart extends IPart> extends ItemDefinition<PartItem<TPart>> {

    public static final <TPart extends IPart> AE2PartDefinition<TPart> createAE2PartDefinition(
            ResourceLocation location,
            String englishName,
            Class<TPart> partClass,
            Function<IPartItem<TPart>, TPart> factory) {
        return new AE2PartDefinition<>(location, englishName, partClass, factory);
    }

    public static final <TPart extends IPart> AE2PartDefinition<TPart> createAE2PartDefinition(
            String modId,
            String id,
            String englishName,
            Class<TPart> partClass,
            Function<IPartItem<TPart>, TPart> factory) {
        return createAE2PartDefinition(new ResourceLocation(modId, id), englishName, partClass, factory);
    }

    protected AE2PartDefinition(
            ResourceLocation location,
            String englishName,
            Class<TPart> partClass,
            Function<IPartItem<TPart>, TPart> factory) {
        super(location, englishName, (props) -> {
            var part = new PartItem<>(props, partClass, factory);
            PartModels.registerModels(PartModelsHelper.createModels(partClass));
            return part;
        });
    }
}