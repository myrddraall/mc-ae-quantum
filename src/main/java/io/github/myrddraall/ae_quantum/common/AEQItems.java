package io.github.myrddraall.ae_quantum.common;

import java.util.List;

import io.github.myrddraall.ae_quantum.common.definitions.ItemDefinition;
import io.github.myrddraall.ae_quantum.common.definitions.ResourceDefinition;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;

public class AEQItems {
    public static void initialize() {
    }

    @SuppressWarnings("unchecked")
    public static void register(DeferredRegister<Item> registry) {
        ((List<ItemDefinition<Item>>) ResourceDefinition.getDefinitions(ItemDefinition.class))
                .forEach(def -> def.register(registry));
    }
}
