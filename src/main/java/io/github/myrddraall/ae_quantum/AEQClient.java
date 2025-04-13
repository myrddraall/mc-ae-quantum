package io.github.myrddraall.ae_quantum;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.myrddraall.ae_quantum.common.AEQMenus;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = AEQMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class AEQClient extends AEQCommon {

     private static final Logger logger = LoggerFactory.getLogger(AEQClient.class);

     public AEQClient() {
          super();
     }
     
     @SubscribeEvent
     public static void onClientSetup(FMLClientSetupEvent event) {
          AEQMenus.register();
     }

}
