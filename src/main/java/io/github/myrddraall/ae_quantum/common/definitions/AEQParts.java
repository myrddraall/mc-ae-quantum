package io.github.myrddraall.ae_quantum.common.definitions;

import io.github.myrddraall.ae_quantum.parts.TestPart;

import net.minecraftforge.eventbus.api.IEventBus;

public class AEQParts {
    public static void initialize(IEventBus modEventBus) {}

    public static final PartItemDefinition<TestPart> TEST_PART = PartItemDefinition.createPartDefinition(
            "test_part",
            "Test Part",
            TestPart.class,
            TestPart::new);

}
