package io.github.myrddraall.ae_quantum;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.myrddraall.ae_quantum.common.AEQAEParts;
import io.github.myrddraall.ae_quantum.common.AEQBlocks;
import io.github.myrddraall.ae_quantum.common.AEQCreativeTabs;
import io.github.myrddraall.ae_quantum.common.AEQItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class AEQCommon {
    private static final Logger logger = LoggerFactory.getLogger(AEQCommon.class);
    private static AEQCommon _instance;

    private static final DeferredRegister<Block> _blockRegistry = DeferredRegister.create(ForgeRegistries.BLOCKS,
            AEQMod.MODID);
    private static final DeferredRegister<Item> _itemRegistry = DeferredRegister.create(ForgeRegistries.ITEMS,
            AEQMod.MODID);
    private static final DeferredRegister<CreativeModeTab> _tabRegistry = DeferredRegister
            .create(Registries.CREATIVE_MODE_TAB, AEQMod.MODID);

    public static AEQCommon getInstance() {
        return _instance;
    }

    public AEQCommon() {
        if (_instance != null) {
            throw new IllegalStateException();
        }
        _instance = this;
        AEQBlocks.register(_blockRegistry);
        AEQAEParts.register(_itemRegistry);
        AEQItems.register(_itemRegistry);
        AEQCreativeTabs.register(_tabRegistry);
        
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        _blockRegistry.register(modEventBus);
        _itemRegistry.register(modEventBus);
        _tabRegistry.register(modEventBus);

        // CapabilityManager.INSTANCE.register(TeleporterPadCapability.class, new Capability.IStorage<TeleporterPadCapability>() {
        //     @Override
        //     public CompoundTag writeNBT(Capability<TeleporterPadCapability> capability, TeleporterPadCapability instance, Direction side) {
        //         return instance.serializeNBT();
        //     }

        //     @Override
        //     public void readNBT(Capability<TeleporterPadCapability> capability, TeleporterPadCapability instance, Direction side, CompoundTag nbt) {
        //         instance.deserializeNBT(nbt);
        //     }
        // });

    }

    public void setup() {
        // CapabilityManager.INSTANCE.register(TeleporterPadCapability.class);
        // CapabilityManager.INSTANCE.register(TeleporterPadCapability.class, new Capability.IStorage<TeleporterPadCapability>() {
        //     @Override
        //     public CompoundTag writeNBT(Capability<TeleporterPadCapability> capability, TeleporterPadCapability instance, Direction side) {
        //         return instance.serializeNBT();
        //     }

        //     @Override
        //     public void readNBT(Capability<TeleporterPadCapability> capability, TeleporterPadCapability instance, Direction side, CompoundTag nbt) {
        //         instance.deserializeNBT(nbt);
        //     }
        // });
    }
}
