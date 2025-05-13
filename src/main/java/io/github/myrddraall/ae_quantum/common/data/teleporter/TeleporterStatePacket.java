package io.github.myrddraall.ae_quantum.common.data.teleporter;

import appeng.api.config.RedstoneMode;
import appeng.menu.guisync.PacketWritable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;

public record TeleporterStatePacket(
        long id,
        long frequency,
        String dimensionId,
        BlockPos position,
        Direction side,
        TeleporterMode mode,
        boolean isOnline,
        int range,
        int cooldown,
        int cooldownMax,
        int scanCooldownMax,
        boolean canRecieveEntity,
        boolean canSendEntity,
        boolean canRecieveSpace,
        boolean canSendSpace,
        RedstoneMode sendMode,
        RedstoneMode recieveMode,
        LinkStatus linkStatus,
        double internalCapacitorCharge,
        double internalCapacitorMax,
        double capacitorChargeRate,
        double externalCapacitorCharge,
        double externalCapacitorMax,
        boolean showAreaOfEffect,
        boolean pendingRedstonePulse,
        boolean redstoneState

) implements PacketWritable {

    public TeleporterStatePacket(FriendlyByteBuf buff) {
        this(
                buff.readLong(),
                buff.readLong(),
                buff.readUtf(),
                buff.readBlockPos(),
                buff.readEnum(Direction.class),
                buff.readEnum(TeleporterMode.class),
                buff.readBoolean(),
                buff.readInt(),
                buff.readInt(),
                buff.readInt(),
                buff.readInt(),
                buff.readBoolean(),
                buff.readBoolean(),
                buff.readBoolean(),
                buff.readBoolean(),
                buff.readEnum(RedstoneMode.class),
                buff.readEnum(RedstoneMode.class),
                buff.readEnum(LinkStatus.class),
                buff.readDouble(),
                buff.readDouble(),
                buff.readDouble(),
                buff.readDouble(),
                buff.readDouble(),
                buff.readBoolean(),
                buff.readBoolean(),
                buff.readBoolean());
    }

    public TeleporterStatePacket() {
        this(
                0, 0, "", BlockPos.ZERO, Direction.UP,
                TeleporterMode.RECIEVE_ENTITY, false, 1, 0, 20, 10, false, false, false, false,
                RedstoneMode.IGNORE, RedstoneMode.LOW_SIGNAL,
                LinkStatus.EMPTY, 0.0, 0.0, 0.0, 0.0, 0.0, false, false, false);
    }

    @Override
    public void writeToPacket(FriendlyByteBuf buff) {
        buff.writeLong(this.id);
        buff.writeLong(this.frequency);
        buff.writeUtf(this.dimensionId);
        buff.writeBlockPos(this.position);
        buff.writeEnum(this.side);
        buff.writeEnum(this.mode);
        buff.writeBoolean(this.isOnline);
        buff.writeInt(this.range);
        buff.writeInt(this.cooldown);
        buff.writeInt(this.cooldownMax);
        buff.writeInt(this.scanCooldownMax);
        buff.writeBoolean(this.canRecieveEntity);
        buff.writeBoolean(this.canSendEntity);
        buff.writeBoolean(this.canRecieveSpace);
        buff.writeBoolean(this.canSendSpace);
        buff.writeEnum(this.sendMode);
        buff.writeEnum(this.recieveMode);
        buff.writeEnum(this.linkStatus);
        buff.writeDouble(this.internalCapacitorCharge);
        buff.writeDouble(this.internalCapacitorMax);
        buff.writeDouble(this.capacitorChargeRate);
        buff.writeDouble(this.externalCapacitorCharge);
        buff.writeDouble(this.externalCapacitorMax);
        buff.writeBoolean(this.showAreaOfEffect);
        buff.writeBoolean(this.pendingRedstonePulse);
        buff.writeBoolean(this.redstoneState);
    }

    public double getCapacitorCharge() {
        return this.internalCapacitorCharge() + this.externalCapacitorCharge();
    }

    public double getCapacitorChargeMax() {
        return this.internalCapacitorMax() + this.externalCapacitorMax();
    }

    public boolean isCharging() {
        return this.isChargingInternal() || this.isChargingExternal();
    }

    public boolean isChargingInternal() {
        return this.internalCapacitorCharge < this.internalCapacitorMax;
    }

    public boolean isChargingExternal() {
        return this.externalCapacitorCharge < this.externalCapacitorMax;
    }

    public boolean isOnCooldown() {
        return this.cooldown > 0;
    }

}
