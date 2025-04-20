package io.github.myrddraall.ae_quantum.common.capabilities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

public class TeleporterLocation {
    public long teleporterId;
    public long frequency;
    public String dimension;
    public Direction side;
    public BlockPos position;

    public TeleporterLocation() {
        this(0, 0, "", BlockPos.ZERO, Direction.NORTH);
    }
    public TeleporterLocation(CompoundTag locationTag) {
        this.deserializeNBT(locationTag);
    }

    public TeleporterLocation(long teleporterId, long frequency, Level level, BlockPos position, Direction side) {
        this(teleporterId, frequency, level.dimension().location().toString(), position, side);
    }

    public TeleporterLocation(long teleporterId, long frequency, String dimension, BlockPos position, Direction side) {
        this.teleporterId = teleporterId;
        this.frequency = frequency;
        this.dimension = dimension;
        this.position = position;
        this.side = side;
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("teleporterId", teleporterId);
        tag.putLong("frequency", frequency);
        tag.putString("dimension", dimension);
        tag.putIntArray("position", new int[] { position.getX(), position.getY(), position.getZ() });
        return tag;
    }

    public void deserializeNBT(CompoundTag nbt) {
        this.teleporterId = nbt.getLong("teleporterId");
        this.frequency = nbt.getLong("frequency");
        this.dimension = nbt.getString("dimension");
        int[] posArray = nbt.getIntArray("position");
        if (posArray.length == 3) {
            this.position = new BlockPos(posArray[0], posArray[1], posArray[2]);
        } else {
            throw new IllegalArgumentException("Invalid position array length: " + posArray.length);
        }
    }

}
