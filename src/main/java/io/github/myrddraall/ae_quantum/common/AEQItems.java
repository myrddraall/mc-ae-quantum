package io.github.myrddraall.ae_quantum.common;

import io.github.myrddraall.ae_quantum.common.definitions.ItemDefinition;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;

public class AEQItems {
    public static void initialize() {
       
    }

    public static void register(DeferredRegister<Item> itemRegistry) {
        ItemDefinition.getItems().forEach(itemDef -> {
            itemRegistry.register(itemDef.getId().getPath(), itemDef);
        });
    }
}
