package io.github.myrddraall.ae_quantum.common;

import io.github.myrddraall.ae_quantum.common.definitions.AE2PartDefinition;
import io.github.myrddraall.ae_quantum.common.parts.TestPart;
import net.minecraftforge.eventbus.api.IEventBus;

public class AEQParts {
    public static void initialize(IEventBus modEventBus) {}

    public static final AE2PartDefinition<TestPart> TEST_PART = AE2PartDefinition.createPartDefinition(
            "test_part",
            "Test Part",
            TestPart.class,
            TestPart::new);

}
