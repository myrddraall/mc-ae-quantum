package io.github.myrddraall.ae_quantum.common.data.teleporter;

import appeng.api.config.RedstoneMode;
import appeng.menu.guisync.PacketWritable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;

public class TeleporterSideData implements PacketWritable {

    public long id = 0;
    public long frequency = 0;
    public String dimensionId = "";
    public BlockPos position = BlockPos.ZERO;
    public Direction side = Direction.UP;

    public TeleporterMode mode = TeleporterMode.RECIEVE_ENTITY;
    public int range = 1;
    public boolean canRecieveEntity = false;
    public boolean canSendEntity = false;
    public boolean canRecieveSpace = false;
    public boolean canSendSpace = false;
    public RedstoneMode sendMode = RedstoneMode.IGNORE;
    public RedstoneMode recieveMode = RedstoneMode.IGNORE;
    public LinkStatus linkStatus = LinkStatus.EMPTY;
    public boolean isCharging = false;
    public double internalCapacitorCharge = 0.0;
    public double internalCapacitorMax = 0.0;
    public double internalCapacitorRate = 0.0;

    public TeleporterSideData() {

    }
    public TeleporterSideData(FriendlyByteBuf arg0) {

    }

    public void updateFrom(ITeleporterPad pad) {
        // this.id = pad.getTeleporterId();
        // this.frequency = pad.getFrequency();
        // this.dimensionId = pad.getDimensionId();
        // this.position = pad.getPosition();
        // this.side = pad.getSide();
        // this.mode = pad.getMode();
        // this.range = pad.getRange();
        // this.canRecieveEntity = pad.canRecieveEntity();
        // this.canSendEntity = pad.canSendEntity();
        // this.canRecieveSpace = pad.canRecieveSpace();
        // this.canSendSpace = pad.canSendSpace();
        // this.sendMode = pad.getSendMode();
        // this.recieveMode = pad.getRecieveMode();
    }

    @Override
    public void writeToPacket(FriendlyByteBuf arg0) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'writeToPacket'");
    }

    private void fromTeleporterSide(TeleporterSide side) {

    }

    public static TeleporterSideData from(TeleporterSide side) {
        var data = new TeleporterSideData();
        data.fromTeleporterSide(side);
        return data;
    }

}
