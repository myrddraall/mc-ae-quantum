package io.github.myrddraall.ae_quantum.common;

import java.util.List;

import io.github.myrddraall.ae_quantum.common.definitions.CreateTabDefinition;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.eventbus.api.IEventBus;

public class AEQCreativeTabs {
    public static void initialize(IEventBus modEventBus) {}
    
    public static final CreateTabDefinition AEQ_TAB = CreateTabDefinition.createCreativeTabDefinition(
            "aeq_tab",
            builder -> {
                return builder
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(()-> AEQParts.TEST_PART.asItem().getDefaultInstance())
                    
                    ;
            },
            List.of(AEQParts.TEST_PART));
}
