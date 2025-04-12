package com.example.examplemod.common.definitions;

import java.util.List;

import net.minecraft.world.item.CreativeModeTabs;

public class AEQCreativeTabs {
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
