package io.github.myrddraall.ae_quantum.common.data.TeleporterPads;

import io.github.myrddraall.ae_quantum.AEQMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class InitTeleporterPadCapability {

    public static final Capability<TeleporterPadCapability> TELEPORTER_PAD_CAPABILITY = CapabilityManager
            .get(new CapabilityToken<>() {
            });

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(TeleporterPadCapability.class);
    }

    @SubscribeEvent
    public static void attachCapabilities(AttachCapabilitiesEvent<Level> event) {
        if (event.getObject() instanceof ServerLevel serverLevel) {
            event.addCapability(new ResourceLocation(AEQMod.MODID, "teleporter_pad_data"),
                    new TeleporterPadCapabilityProvider(serverLevel));
        }
    }
}