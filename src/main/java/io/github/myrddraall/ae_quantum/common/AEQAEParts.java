package io.github.myrddraall.ae_quantum.common;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import appeng.api.parts.IPart;
import io.github.myrddraall.ae_quantum.AEQMod;
import io.github.myrddraall.ae_quantum.common.definitions.AE2PartDefinition;
import io.github.myrddraall.ae_quantum.common.definitions.ItemDefinition;
import io.github.myrddraall.ae_quantum.common.definitions.ResourceDefinition;
import io.github.myrddraall.ae_quantum.common.parts.TeleporterPadPart;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;

public class AEQAEParts {
    private static final Logger logger = LoggerFactory.getLogger(AEQAEParts.class);

    public static void initialize() {
    }

    // public static final AE2PartDefinition<TestPart> TEST_PART = AE2PartDefinition.createAE2PartDefinition(
    //         AEQMod.MODID,
    //         "test_part",
    //         "Test Part",
    //         TestPart.class,
    //         TestPart::new);

    public static final AE2PartDefinition<TeleporterPadPart> TELEPORTER_PAD_PART = AE2PartDefinition.createAE2PartDefinition(
            AEQMod.MODID,
            "teleporter_pad_part",
            "Teleporter Pad",
            TeleporterPadPart.class,
            TeleporterPadPart::new);

    @SuppressWarnings("unchecked")
    public static void register(DeferredRegister<Item> registry) {
        ((List<AE2PartDefinition<IPart>>) ResourceDefinition.getDefinitions(AE2PartDefinition.class))
                .forEach(def -> ((ItemDefinition<Item>) (ItemDefinition<?>) def).register(registry));
    }

}
