package io.github.myrddraall.ae_quantum.common.definitions;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

public class BlockDefinition<TBlock extends Block> extends ResourceDefinition<TBlock, BlockDefinition<TBlock>> {

    public static final <TBlock extends Block> BlockDefinition<TBlock> createBlockDefinition(
            ResourceLocation location) {
        return new BlockDefinition<TBlock>(location);
    }

    public static final <TBlock extends Block> BlockDefinition<TBlock> createBlockDefinition(
            String modId,
            String id) {
        return createBlockDefinition(new ResourceLocation(modId, id));
    }

    private BlockDefinition(ResourceLocation location) {
        super(location, () -> null);
    }
}
