package io.github.myrddraall.ae_quantum.common.config;

import io.github.myrddraall.ae_quantum.AEQMod;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@Mod.EventBusSubscriber(modid = AEQMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.IntValue TELEPORT_SEND_COST_ENITITY_MODE = BUILDER
            .comment("The cost per range to teleport entities")
            .defineInRange("teleportSendCost", 100, 0, Integer.MAX_VALUE);

    private static final ForgeConfigSpec.IntValue TELEPORT_RECIEVE_COST_ENITITY_MODE = BUILDER
            .comment("The cost per range to recieve teleported entities. Only in recieve mode")
            .defineInRange("teleportRecieveCost", 50, 0, Integer.MAX_VALUE);

    private static final ForgeConfigSpec.IntValue TELEPORT_SWAP_COST_SPACTIAL_MODE = BUILDER
            .comment("The cost per range to teleport space itself")
            .defineInRange("teleportSpaitailSwapCost", 1000, 0, Integer.MAX_VALUE);

    private static final ForgeConfigSpec.IntValue TELEPORT_SEND_ENITITY_COOLDOWN = BUILDER
            .comment("The cooldown for sending in entity mode")
            .defineInRange("teleportSendEntityCooldown", 200, 0, Integer.MAX_VALUE);

    private static final ForgeConfigSpec.IntValue TELEPORT_RECIEVE_ENITITY_COOLDOWN = BUILDER
            .comment("The cooldown for recieving in entity mode")
            .defineInRange("teleportRecieveEntityCooldown", 100, 0, Integer.MAX_VALUE);

    private static final ForgeConfigSpec.IntValue TELEPORT_SPATIAL_COOLDOWN = BUILDER
            .comment("The cooldown for sapping in spatial mode")
            .defineInRange("teleportSpatialCooldown", 200, 0, Integer.MAX_VALUE);

    private static final ForgeConfigSpec.DoubleValue TELEPORT_COOLDOWN_REDUCTION_PER_CARD = BUILDER
            .comment("The cooldown reduction per accelerator card. 0.01 = 1%")
            .defineInRange("teleporterCooldownPerCard", 0.05, 0.01, 1.0);

    private static final ForgeConfigSpec.IntValue TELEPORT_CHARGE_RATE = BUILDER
            .comment("The charge rate of the teleporter")
            .defineInRange("teleporterChargeRate", 250, 0, Integer.MAX_VALUE);

    private static final ForgeConfigSpec.DoubleValue TELEPORT_CHARGE_RATE_PER_CARD = BUILDER
            .comment("The charge rate increate per energy card. 0.01 = 1%")
            .defineInRange("teleporterChargeRatePerCard", 1.0, 0.01, Double.MAX_VALUE);

    private static final ForgeConfigSpec.IntValue TELEPORT_INTERNAL_CAPAPACITOR = BUILDER
            .comment("The internal capacitor's capacity of the teleporter")
            .defineInRange("teleporterChargeRatePerCard", 20000, 0, Integer.MAX_VALUE);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    public static int teleportSendCost;
    public static int teleportRecieveCost;
    public static int teleportSwapCost;
    public static int teleportSendEntityCooldown;
    public static int teleportRecieveEntityCooldown;
    public static int teleportSpatialCooldown;
    public static double teleportCooldownReductionPerCard;
    public static int teleportChargeRate;
    public static double teleportChargeRatePerCard;
    public static int teleportInternalCapacitor;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        teleportSendCost = TELEPORT_SEND_COST_ENITITY_MODE.get();
        teleportRecieveCost = TELEPORT_RECIEVE_COST_ENITITY_MODE.get();
        teleportSwapCost = TELEPORT_SWAP_COST_SPACTIAL_MODE.get();
        teleportSendEntityCooldown = TELEPORT_SEND_ENITITY_COOLDOWN.get();
        teleportRecieveEntityCooldown = TELEPORT_RECIEVE_ENITITY_COOLDOWN.get();
        teleportSpatialCooldown = TELEPORT_SPATIAL_COOLDOWN.get();
        teleportCooldownReductionPerCard = TELEPORT_COOLDOWN_REDUCTION_PER_CARD.get();
        teleportChargeRate = TELEPORT_CHARGE_RATE.get();
        teleportChargeRatePerCard = TELEPORT_CHARGE_RATE_PER_CARD.get();
        teleportInternalCapacitor = TELEPORT_INTERNAL_CAPAPACITOR.get();
    }
}
