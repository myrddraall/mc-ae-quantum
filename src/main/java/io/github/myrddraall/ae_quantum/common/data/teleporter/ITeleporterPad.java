package io.github.myrddraall.ae_quantum.common.data.teleporter;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface ITeleporterPad {
    // BlockEntity getBlockEntity();
    BlockPos getPosition();
    Level getLevel();

    Direction getSide();

    long getTeleporterId();

    ItemStack getTeleporterSingularity();

    ItemStack getTeleporterEnergyCell();

    ItemStack getTeleporterStorageCell();

    void onTeleporterLinkUpdated(@Nullable TeleporterSide other);

    double getInternalCapacitor();

    double getInternalCapacitorMax();

    double getInternalCapacitorChargeRate();

}
