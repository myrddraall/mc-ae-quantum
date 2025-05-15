package io.github.myrddraall.ae_quantum.common;

import java.util.List;

import io.github.myrddraall.ae_quantum.AEQMod;
import io.github.myrddraall.ae_quantum.common.definitions.CreateTabDefinition;
import io.github.myrddraall.ae_quantum.common.definitions.ResourceDefinition;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.registries.DeferredRegister;

public class AEQCreativeTabs {
    public static void initialize() {
    }

    public static final CreateTabDefinition AEQ_TAB = CreateTabDefinition.createCreativeTabDefinition(
            AEQMod.MODID,
            "aeq_tab",
            builder -> {
                return builder
                        .withTabsBefore(CreativeModeTabs.COMBAT)
                        .icon(() -> AEQAEParts.TELEPORTER_PAD_PART.asItem().getDefaultInstance());
            },
            List.of(AEQAEParts.TELEPORTER_PAD_PART));

    public static void register(DeferredRegister<CreativeModeTab> tabRegistry) {
        ResourceDefinition.getDefinitions(CreateTabDefinition.class).forEach(def -> def.register(tabRegistry));
    }
}
