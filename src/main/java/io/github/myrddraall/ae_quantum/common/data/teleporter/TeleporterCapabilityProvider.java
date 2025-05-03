package io.github.myrddraall.ae_quantum.common.data.teleporter;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;

public class TeleporterCapabilityProvider implements ICapabilityProvider {
    private Teleporters data;
    private final LazyOptional<Teleporters> optional;

    public TeleporterCapabilityProvider(ServerLevel level) {
        this.optional = LazyOptional.of(() -> {
            if (this.data == null) {
                var overworld = level.getServer().getLevel(Level.OVERWORLD);
                this.data = Teleporters.get(overworld);
            }
            return this.data;
        });
    }

    @Nonnull
    @Override
    @SuppressWarnings("null")
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
        return cap == InitTeleporterCapability.TELEPORTER_CAPABILITY ? optional.cast() : LazyOptional.empty();
    }

}