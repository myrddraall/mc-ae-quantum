package io.github.myrddraall.ae_quantum.common.data.TeleporterPads;

import javax.annotation.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface ITeleporterPad {
    BlockEntity getBlockEntity();
    Direction getSide();
    long getTeleporterId();
    ItemStack getTeleporterSingularity();
    ItemStack getTeleporterEnergyCell();
    ItemStack getTeleporterStorageCell();
    void onTeleporterLinkUpdated(@Nullable TeleporterPad other);
    double getInternalCapacitor();
    double getInternalCapacitorMax();
    double getInternalCapacitorChargeRate();
   
}
