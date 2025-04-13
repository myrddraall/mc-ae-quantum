package io.github.myrddraall.ae_quantum.common;

import java.util.List;

import io.github.myrddraall.ae_quantum.common.definitions.BlockDefinition;
import io.github.myrddraall.ae_quantum.common.definitions.ItemDefinition;
import io.github.myrddraall.ae_quantum.common.definitions.ResourceDefinition;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;

public class AEQBlocks {
    public static void initialize() {
    }

    @SuppressWarnings("unchecked")
    public static void register(DeferredRegister<Block> registry) {
        ((List<BlockDefinition<Block>>) ResourceDefinition.getDefinitions(ItemDefinition.class))
                .forEach(def -> def.register(registry));
    }
}
