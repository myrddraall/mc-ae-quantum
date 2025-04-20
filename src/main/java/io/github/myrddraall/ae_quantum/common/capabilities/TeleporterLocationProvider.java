package io.github.myrddraall.ae_quantum.common.capabilities;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;

public class TeleporterLocationProvider implements ICapabilityProvider {

    private final TeleporterLocationCapability instance;
    private final LazyOptional<TeleporterLocationCapability> optional;

    public TeleporterLocationProvider(ServerLevel overworld) {
        instance = new TeleporterLocationCapability(overworld);
        optional = LazyOptional.of(() -> instance);
    }

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
        return cap == TeleporterLocationCapability.INSTANCE ? optional.cast() : LazyOptional.empty();
    }
}