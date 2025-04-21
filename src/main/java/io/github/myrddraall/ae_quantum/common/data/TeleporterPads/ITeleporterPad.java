package io.github.myrddraall.ae_quantum.common.data.TeleporterPads;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface ITeleporterPad {
    BlockEntity getBlockEntity();
    Direction getSide();
    long getTeleporterFrequency();
    ItemStack getTeleporterSingularity();
}
