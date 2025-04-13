package io.github.myrddraall.ae_quantum.common;

import java.util.List;

import appeng.api.parts.IPart;
import io.github.myrddraall.ae_quantum.AEQMod;
import io.github.myrddraall.ae_quantum.common.definitions.AE2PartDefinition;
import io.github.myrddraall.ae_quantum.common.definitions.ItemDefinition;
import io.github.myrddraall.ae_quantum.common.definitions.ResourceDefinition;
import io.github.myrddraall.ae_quantum.common.parts.TestPart;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;

public class AEQAEParts {
    public static void initialize() {
    }

    public static final AE2PartDefinition<TestPart> TEST_PART = AE2PartDefinition.createAE2PartDefinition(
            AEQMod.MODID,
            "test_part",
            "Test Part",
            TestPart.class,
            TestPart::new);

    @SuppressWarnings("unchecked")
    public static void register(DeferredRegister<Item> registry) {
        ((List<AE2PartDefinition<IPart>>) ResourceDefinition.getDefinitions(AE2PartDefinition.class))
                .forEach(def -> ((ItemDefinition<Item>) (ItemDefinition<?>) def).register(registry));
    }

}
