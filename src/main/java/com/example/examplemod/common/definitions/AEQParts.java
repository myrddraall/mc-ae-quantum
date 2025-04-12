package com.example.examplemod.common.definitions;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.parts.TestPart;

public class AEQParts {
    public static final PartItemDefinition<TestPart> TEST_PART = PartItemDefinition.createPartDefinition(
            ExampleMod.MODID,
            "test_part",
            "Test Part",
            TestPart.class,
            TestPart::new);

}
