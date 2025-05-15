package io.github.myrddraall.ae_quantum.init;

import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEItems;
import io.github.myrddraall.ae_quantum.common.AEQAEParts;

public class InitUpdrades {
    public static void initialize() {
        // String teleporterPadsGroup = GuiText.TeleporterPads.getTranslationKey();

        Upgrades.add(AEItems.REDSTONE_CARD, AEQAEParts.TELEPORTER_PAD_PART, 1);
        Upgrades.add(AEItems.SPEED_CARD, AEQAEParts.TELEPORTER_PAD_PART, 4);
        Upgrades.add(AEItems.ENERGY_CARD, AEQAEParts.TELEPORTER_PAD_PART, 3);
    }
}
