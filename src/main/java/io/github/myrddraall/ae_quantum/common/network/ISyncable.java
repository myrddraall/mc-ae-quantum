package io.github.myrddraall.ae_quantum.common.network;

import net.minecraftforge.network.PacketDistributor.PacketTarget;

public interface ISyncable<TPacket extends ISyncPacket> {
    long getId();
    SyncDirection getSyncDirection();
    PacketTarget getPacketTarget();
    void readFromPacket(TPacket packet);
    TPacket getPacket();
    void markPristine();
    void markDirty();
}
