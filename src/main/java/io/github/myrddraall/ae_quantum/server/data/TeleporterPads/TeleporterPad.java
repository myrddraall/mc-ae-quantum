package io.github.myrddraall.ae_quantum.server.data.TeleporterPads;

import java.util.Date;

import appeng.api.parts.IPartHost;
import appeng.core.definitions.AEItems;
import io.github.myrddraall.ae_quantum.common.data.TeleporterPads.ITeleporterPad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class TeleporterPad {
    public static final String SIGNULARITY_FREQUENCY = "freq";
    private static int _seed = 0;

    public static long getNewId() {
        return new Date().getTime() * 100 + _seed++ % 100;
    }

    public static long frequencyFromSingularity(ItemStack singularity) {
        if (singularity == null || singularity.isEmpty()
                || !AEItems.QUANTUM_ENTANGLED_SINGULARITY.isSameAs(singularity)) {
            return 0;
        }
        var tag = singularity.getTag();
        if (tag == null || !tag.contains(SIGNULARITY_FREQUENCY, Tag.TAG_LONG)) {
            return 0;
        }
        return tag.getLong(SIGNULARITY_FREQUENCY);
    }

    private final ServerLevel _overworld;
    private long _id = 0;
    private long _frequency = 0;
    private String _dimensionId = "";
    private BlockPos _position = BlockPos.ZERO;
    private Direction _side = Direction.UP;
    private ITeleporterPad _pad = null;

    public TeleporterPad(ServerLevel overworld, CompoundTag tag) {
        this._overworld = overworld;
        this.deserializeNBT(tag);
    }

    public TeleporterPad(ServerLevel overworld, ITeleporterPad pad) {
        this._overworld = overworld;
        _id = getNewId();
        updateFrom(pad);
    }

    private void updateFrom(ITeleporterPad pad) {
        _pad = pad;
        var be = pad.getBlockEntity();
        if (be != null) {
            _position = be.getBlockPos();
            var lvl = be.getLevel();
            if (lvl != null) {
                _dimensionId = lvl.dimension().location().toString();
            } else {
                _dimensionId = _overworld.dimension().location().toString();
            }
        }
        _frequency = frequencyFromSingularity(pad.getTeleporterSingularity());
        _side = pad.getSide();
        markDirty();
    }

    private ITeleporterPad getPad() {
        if (_pad == null) {
            var pos = this.getPosition();
            var dim = this.createDimensionKey();
            if (pos != null && dim != null) {
                var be = _overworld.getBlockEntity(pos);
                if (be instanceof IPartHost partHost) {
                    var part = partHost.getPart(_side);
                    if (part instanceof ITeleporterPad pad) {
                        updateFrom(pad);
                    }
                }
            }
        }
        return _pad;
    }

    private TeleporterPadData getData() {
        return TeleporterPadData.get(_overworld);
    }

    private void markDirty() {
        getData().setDirty();
    }

    public long getId() {
        return _id;
    }

    public void setFrequency(long frequency) {
        this._frequency = frequency;
        markDirty();
    }

    public long getFrequency() {
        return _frequency;
    }

    public void updateFrequency() {
        var pad = getPad();
        if (pad == null) {
            return;
        }
        var newFreq = frequencyFromSingularity(pad.getTeleporterSingularity());
        if (newFreq != _frequency) {
            setFrequency(newFreq);
        }
    }

    public String getDimensionId() {
        return _dimensionId;
    }

    public void setDimensionId(String dimensionId) {
        this._dimensionId = dimensionId;
        markDirty();
    }

    public BlockPos getPosition() {
        return _position;
    }

    public void setPosition(BlockPos pos) {
        this._position = pos;
        markDirty();
    }

    public ResourceLocation createDimensionLocation() {
        return new ResourceLocation(_dimensionId);
    }

    public ResourceKey<Level> createDimensionKey() {
        return ResourceKey.create(Registries.DIMENSION, createDimensionLocation());
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("id", _id);
        tag.putLong("frequency", _frequency);
        tag.putString("dimension", _dimensionId);
        tag.putIntArray("position", new int[] { _position.getX(), _position.getY(), _position.getZ() });
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        _id = tag.getLong("id");
        _frequency = tag.getLong("frequency");
        _dimensionId = tag.getString("dimension");
        int[] posArray = tag.getIntArray("position");
        if (posArray.length == 3) {
            _position = new BlockPos(posArray[0], posArray[1], posArray[2]);
        } else {
            throw new IllegalArgumentException("Invalid position array length: " + posArray.length);
        }
    }

}