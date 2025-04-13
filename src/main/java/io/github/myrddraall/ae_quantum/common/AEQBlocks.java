package io.github.myrddraall.ae_quantum.common;

import io.github.myrddraall.ae_quantum.common.definitions.BlockDefinition;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;

public class AEQBlocks {
    public static void initialize() {}
    public static void register(DeferredRegister<Block> blockRegistry) {
        BlockDefinition.getItems().forEach(blockDef -> {
            // blockRegistry.register(blockDef.getId().getPath(), blockDef);
        });
    }
}
