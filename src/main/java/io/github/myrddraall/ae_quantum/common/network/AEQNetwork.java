package io.github.myrddraall.ae_quantum.common.network;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Supplier;

import appeng.hooks.ticking.TickHandler;
import io.github.myrddraall.ae_quantum.AEQMod;
import io.github.myrddraall.ae_quantum.common.data.teleporter.TeleporterStatePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

@Mod.EventBusSubscriber
public class AEQNetwork {
    private static int messageTypes = 0;
    private static boolean _syncing = false;
    public static final SimpleChannel SyncChannel = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(AEQMod.MODID, "sync"),
            () -> "1.0",
            s -> true,
            s -> true);

    {
        AEQNetwork.SyncChannel.registerMessage(messageTypes++,
                TeleporterStatePacket.class,
                TeleporterStatePacket::writeToPacket, TeleporterStatePacket::new,
                AEQNetwork::handleSync);
    }

    private static boolean _isClient = false;
    private static Map<Class<ISyncable<?>>, Map<Long, ISyncable<?>>> _instances = new HashMap<>();

    private static ConcurrentLinkedQueue<ISyncable<?>> _syncQueue = new ConcurrentLinkedQueue<>();

    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        _isClient = event.getLevel().isClientSide();
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {

        var lvl = event.getLevel();
        if (lvl instanceof ServerLevel serverLevel) {
            var dim = serverLevel.dimension().location().toString();
            if (dim.equals("minecraft:overworld")) {
                _instances.clear();
                AEQMod.logger.info("Cleared teleporter states");
            }
        }
    }

    public static <T extends ISyncable<?>> void registerForSync(T instance) {
        @SuppressWarnings("unchecked")
        Class<ISyncable<?>> clazz = (Class<ISyncable<?>>) instance.getClass();
        if (!_instances.containsKey(clazz)) {
            _instances.put(clazz, new HashMap<>());
        }
        Map<Long, ISyncable<?>> instances = _instances.get(clazz);
        if (instances.containsKey(instance.getId())) {
            throw new IllegalStateException("Instance with id " + instance.getId() + " already registered for sync");
        }
        instances.put(instance.getId(), instance);
        AEQMod.logger.debug("Registered instance for sync: {} {}", instance.getId(), instance.getClass().getName());
    }

    public static <T extends ISyncable<?>> void unregisterFromSync(T instance) {
        @SuppressWarnings("unchecked")
        Class<ISyncable<?>> clazz = (Class<ISyncable<?>>) instance.getClass();
        if (!_instances.containsKey(clazz)) {
            return;
        }
        Map<Long, ISyncable<?>> instances = _instances.get(clazz);
        if (!instances.containsKey(instance.getId())) {
            return;
        }
        instances.remove(instance.getId());
        AEQMod.logger.debug("Unregistered instance for sync: {} {}", instance.getId(), instance.getClass().getName());
    }

    private static <TMsg extends ISyncPacket> void handleSync(TMsg message, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            AEQMod.logger.debug("Handling sync message: {} {}", message.getId(), message.getSyncableClass().getName());
            if (!_instances.containsKey(message.getSyncableClass())) {
                AEQMod.logger.warn("No instances registered for sync: {} {}", message.getId(),
                        message.getSyncableClass().getName());
                return;
            }
            Map<Long, ISyncable<?>> instances = _instances.get(message.getSyncableClass());
            if (!instances.containsKey(message.getId())) {
                AEQMod.logger.warn("No instance found for sync: {} {}", message.getId(),
                        message.getSyncableClass().getName());
                return;
            }
            @SuppressWarnings("unchecked")
            ISyncable<TMsg> instance = (ISyncable<TMsg>) instances.get(message.getId());
            var validDirection = instance.getSyncDirection() == SyncDirection.BOTH
                    || (instance.getSyncDirection() == SyncDirection.TO_CLIENT && _isClient)
                    || (instance.getSyncDirection() == SyncDirection.TO_SERVER && !_isClient);
            if (!validDirection) {
                AEQMod.logger.warn("Instance is not registered for sync: {} {}", message.getId(),
                        message.getSyncableClass().getName());
                return;
            }
            instance.readFromPacket(message);
            AEQMod.logger.debug("Synced instance: {} {}", message.getId(), message.getSyncableClass().getName());
        });
        ctx.get().setPacketHandled(true);
    }

    public static void sync(ISyncable<?> data) {
        _syncQueue.add(data);
        if (_syncing) {
            return;
        }
        _syncing = true;
        TickHandler.instance().addCallable((LevelAccessor) null, () -> {
            _sync();
            _syncing = false;
        });
    }

    private static void _sync() {
        while (!_syncQueue.isEmpty()) {
            var data = _syncQueue.poll();
            if (data != null) {
                _sync(data);
            }
        }
    }

    private static void _sync(ISyncable<?> data) {
        if (data.getSyncDirection() == SyncDirection.BOTH
                || (_isClient && data.getSyncDirection() == SyncDirection.TO_SERVER)) {
            AEQNetwork.SyncChannel.sendToServer(data.getPacket());
        } else if (data.getSyncDirection() == SyncDirection.BOTH
                || (!_isClient && data.getSyncDirection() == SyncDirection.TO_CLIENT)) {
            var target = data.getPacketTarget();
            if (target == null) {
                target = PacketDistributor.ALL.noArg();
            }
            AEQNetwork.SyncChannel.send(target, data.getPacket());
        } else {
            AEQMod.logger.warn("Instance is not registered for sync: {} {}", data.getId(), data.getClass().getName());
        }
    }
}
