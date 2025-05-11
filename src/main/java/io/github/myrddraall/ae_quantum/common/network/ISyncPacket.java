package io.github.myrddraall.ae_quantum.common.network;

import appeng.menu.guisync.PacketWritable;

public interface ISyncPacket extends PacketWritable {
    Long getId();
    Class<? extends ISyncable<?>> getSyncableClass();
}