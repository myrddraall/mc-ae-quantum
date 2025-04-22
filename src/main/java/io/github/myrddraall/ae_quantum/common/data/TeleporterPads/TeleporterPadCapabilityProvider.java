package io.github.myrddraall.ae_quantum.common.data.TeleporterPads;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;

public class TeleporterPadCapabilityProvider implements ICapabilityProvider {
    // private static final Logger logger = LoggerFactory.getLogger(TeleporterPadCapabilityProvider.class);

    private TeleporterPadCapability data;
    private final LazyOptional<TeleporterPadCapability> optional;

    public TeleporterPadCapabilityProvider(ServerLevel level) {
        this.optional = LazyOptional.of(() -> {
            if (this.data == null) {
                var overworld = level.getServer().getLevel(Level.OVERWORLD);
                this.data = TeleporterPadCapability.get(overworld);
            }
            return this.data;
        });
    }

    @Nonnull
    @Override
    @SuppressWarnings("null")
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
        return cap == InitTeleporterPadCapability.TELEPORTER_PAD_CAPABILITY ? optional.cast() : LazyOptional.empty();
    }

}