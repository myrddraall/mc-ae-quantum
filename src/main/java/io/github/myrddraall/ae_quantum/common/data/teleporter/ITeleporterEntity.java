package io.github.myrddraall.ae_quantum.common.data.teleporter;

import java.util.List;

import io.github.myrddraall.ae_quantum.common.data.teleporter.TeleporterLink.LinkMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.LazyOptional;

public interface ITeleporterEntity {
    TeleporterState getTeleporterState();
    LazyOptional<Teleporters> getTeleporterCapability();

    ItemStack getTeleporterModeUpgrade();
    ItemStack getTeleporterEnergyStorageUpgrade();

    List<Entity> scan();
    void onTeleported(double energyCost, LinkMode mode);
}
