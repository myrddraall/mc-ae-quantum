package io.github.myrddraall.ae_quantum.common.data.teleporter;

import appeng.api.config.RedstoneMode;
import appeng.core.definitions.AEItems;
import appeng.menu.guisync.PacketWritable;
import io.github.myrddraall.ae_quantum.AEQMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

public record TeleporterStatePacket(
        long id,
        long frequency,
        String dimensionId,
        BlockPos position,
        Direction side,
        TeleporterMode mode,
        boolean isOnline,
        int range,
        boolean canRecieveEntity,
        boolean canSendEntity,
        boolean canRecieveSpace,
        boolean canSendSpace,
        RedstoneMode sendMode,
        RedstoneMode recieveMode,
        LinkStatus linkStatus,
        double internalCapacitorCharge,
        double internalCapacitorMax,
        double internalCapacitorRate,
        double externalCapacitorCharge,
        double externalCapacitorMax,
        double externalCapacitorRate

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
                buff.readDouble());
    }

    public TeleporterStatePacket() {
        this(
                0, 0, "", BlockPos.ZERO, Direction.UP,
                TeleporterMode.RECIEVE_ENTITY, false, 1, false, false, false, false,
                RedstoneMode.IGNORE, RedstoneMode.LOW_SIGNAL,
                LinkStatus.EMPTY, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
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
        buff.writeBoolean(this.canRecieveEntity);
        buff.writeBoolean(this.canSendEntity);
        buff.writeBoolean(this.canRecieveSpace);
        buff.writeBoolean(this.canSendSpace);
        buff.writeEnum(this.sendMode);
        buff.writeEnum(this.recieveMode);
        buff.writeEnum(this.linkStatus);
        buff.writeDouble(this.internalCapacitorCharge);
        buff.writeDouble(this.internalCapacitorMax);
        buff.writeDouble(this.internalCapacitorRate);
        buff.writeDouble(this.externalCapacitorCharge);
        buff.writeDouble(this.externalCapacitorMax);
        buff.writeDouble(this.externalCapacitorRate);
        AEQMod.logger.info("Writing packet!!!!!!!!!!!!!!!!!! {}, {}", this.frequency, this.linkStatus);
    }

    public boolean isCharging() {
        return this.internalCapacitorCharge < this.internalCapacitorMax;
    }

    public static final String SIGNULARITY_FREQUENCY = "freq";

    public static long frequencyFromSingularity(ItemStack singularity) {
        if (singularity == null || singularity.isEmpty()
                || !AEItems.QUANTUM_ENTANGLED_SINGULARITY.isSameAs(singularity)) {
            return 0;
        }
        var tag = singularity.getTag();
        if (tag == null || !tag.contains(SIGNULARITY_FREQUENCY, Tag.TAG_LONG)) {
            return 0;
        }
        return tag.getLong(SIGNULARITY_FREQUENCY);
    }
}
