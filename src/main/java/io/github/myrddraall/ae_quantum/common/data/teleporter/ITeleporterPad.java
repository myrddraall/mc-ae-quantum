package io.github.myrddraall.ae_quantum.common.data.teleporter;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;

public interface ITeleporterPad {
    long getTeleporterId();
    TeleporterState getTeleporterState();
    ItemStack getTeleporterStorageCell();
    ItemStack getTeleporterEnergyCell();
    void onTeleporterLinkUpdated(@Nullable TeleporterSide other);
}
