package com.example.examplemod.common.definitions;

import com.example.examplemod.parts.TestPart;

import net.minecraftforge.eventbus.api.IEventBus;

public class AEQParts {
    public static void initialize(IEventBus modEventBus) {}

    public static final PartItemDefinition<TestPart> TEST_PART = PartItemDefinition.createPartDefinition(
            "test_part",
            "Test Part",
            TestPart.class,
            TestPart::new);

}
