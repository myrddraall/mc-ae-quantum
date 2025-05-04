package io.github.myrddraall.ae_quantum.common.data.teleporter;

import java.util.Date;
import java.util.function.BiConsumer;

import appeng.api.config.RedstoneMode;
import appeng.core.definitions.AEItems;
import io.github.myrddraall.ae_quantum.AEQMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class TeleporterState {
    private static int _seed = 0;

    public static long generateNewId() {
        return new Date().getTime() * 100 + _seed++ % 100;
    }

    public static long frequencyFromSingularity(ItemStack singularity) {
        if (singularity == null || singularity.isEmpty()
                || !AEItems.QUANTUM_ENTANGLED_SINGULARITY.isSameAs(singularity)) {
            return 0;
        }
        var tag = singularity.getTag();
        if (tag == null || !tag.contains("freq", Tag.TAG_LONG)) {
            return 0;
        }
        return tag.getLong("freq");
    }

    private boolean _dirty = false;
    private TeleporterStatePacket _packet = new TeleporterStatePacket();
    private long _id;
    private long _frequency;
    private String _dimensionId;
    private BlockPos _position;
    private Direction _side;
    private TeleporterMode _mode;
    private boolean _isOnline;
    private int _range;
    private int _cooldown;
    private int _cooldownMax;
    private boolean _canRecieveEntity;
    private boolean _canSendEntity;
    private boolean _canRecieveSpace;
    private boolean _canSendSpace;
    private RedstoneMode _sendMode;
    private RedstoneMode _recieveMode;
    private LinkStatus _linkStatus;
    private double _internalCapacitorCharge;
    private double _internalCapacitorMax;
    private double _internalCapacitorRate;
    private double _externalCapacitorCharge;
    private double _externalCapacitorMax;
    private double _externalCapacitorRate;
    private BiConsumer<LinkStatus, LinkStatus> _onLinkStatusUpdate = (status, oldStatus) -> {
    };

    public void setOnLinkStatusUpdate(BiConsumer<LinkStatus, LinkStatus> _onLinkStatusUpdate) {
        this._onLinkStatusUpdate = _onLinkStatusUpdate;
    }

    public TeleporterState() {
        this._id = generateNewId();
        this._frequency = 0;
        this._dimensionId = "";
        this._position = BlockPos.ZERO;
        this._side = Direction.UP;
        this._mode = TeleporterMode.RECIEVE_ENTITY;
        this._isOnline = false;
        this._range = 1;
        this._cooldown = 0;
        this._cooldownMax = 200;
        this._canRecieveEntity = true;
        this._canSendEntity = false;
        this._canRecieveSpace = false;
        this._canSendSpace = false;
        this._sendMode = RedstoneMode.IGNORE;
        this._recieveMode = RedstoneMode.LOW_SIGNAL;
        this._linkStatus = LinkStatus.EMPTY;
        this._internalCapacitorCharge = 0.0;
        this._internalCapacitorMax = 50000;
        this._internalCapacitorRate = 250;
        this._externalCapacitorCharge = 0.0;
        this._externalCapacitorMax = 50000;
        this._externalCapacitorRate = 250;
    }

    public TeleporterState(CompoundTag data) {
        this.deserializeNBT(data);
    }

    public void markDirty() {
        _dirty = true;
    }

    public boolean isDirty() {
        return _dirty;
    }

    public void markPristine() {
        _dirty = false;
    }

    public long getId() {
        return _id;
    }

    public void setId(long id) {
        if (this._id != id) {
            this._id = id;
            markDirty();
        }

    }

    public long getFrequency() {
        return _frequency;
    }

    public void setFrequency(long frequency) {
        if (this._frequency != frequency) {
            this._frequency = frequency;
            markDirty();
        }
    }

    public String getDimensionId() {
        return _dimensionId;
    }

    public void setDimensionId(String dimensionId) {
        if (this._dimensionId != dimensionId) {
            this._dimensionId = dimensionId;
            markDirty();
        }
    }

    public BlockPos getPosition() {
        return _position;
    }

    public void setPosition(BlockPos position) {
        if (this._position != position) {
            this._position = position;
            markDirty();
        }
    }

    public Direction getSide() {
        return _side;
    }

    public void setSide(Direction side) {
        if (this._side != side) {
            this._side = side;
            markDirty();
        }
    }

    public TeleporterMode getMode() {
        return _mode;
    }

    public void setMode(TeleporterMode mode) {
        if (this._mode != mode) {
            this._mode = mode;
            markDirty();
        }
    }

    public boolean isOnline() {
        return _isOnline;
    }

    public void setOnline(boolean isOnline) {
        if (this._isOnline != isOnline) {
            this._isOnline = isOnline;
            markDirty();
        }
    }

    public int getRange() {
        return _range;
    }

    public void setRange(int range) {
        if (this._range != range) {
            this._range = range;
            markDirty();
        }
    }

    public int getCooldown() {
        return _cooldown;
    }

    public void setCooldown(int cooldown) {
        if (this._cooldown != cooldown) {
            this._cooldown = cooldown;
            markDirty();
        }
    }

    public int getCooldownMax() {
        return _cooldownMax;
    }

    public void setCooldownMax(int cooldownMax) {
        if (this._cooldownMax != cooldownMax) {
            this._cooldownMax = cooldownMax;
            markDirty();
        }
    }

    public boolean canRecieveEntity() {
        return _canRecieveEntity;
    }

    public void setCanRecieveEntity(boolean canRecieveEntity) {
        if (this._canRecieveEntity != canRecieveEntity) {
            this._canRecieveEntity = canRecieveEntity;
            markDirty();
        }
    }

    public boolean canSendEntity() {
        return _canSendEntity;
    }

    public void setCanSendEntity(boolean canSendEntity) {
        if (this._canSendEntity != canSendEntity) {
            this._canSendEntity = canSendEntity;
            markDirty();
        }
    }

    public boolean canRecieveSpace() {
        return _canRecieveSpace;
    }

    public void setCanRecieveSpace(boolean canRecieveSpace) {
        if (this._canRecieveSpace != canRecieveSpace) {
            this._canRecieveSpace = canRecieveSpace;
            markDirty();
        }
    }

    public boolean canSendSpace() {
        return _canSendSpace;
    }

    public void setCanSendSpace(boolean canSendSpace) {
        if (this._canSendSpace != canSendSpace) {
            this._canSendSpace = canSendSpace;
            markDirty();
        }
    }

    public RedstoneMode getSendMode() {
        return _sendMode;
    }

    public void setSendMode(RedstoneMode sendMode) {
        if (this._sendMode != sendMode) {
            this._sendMode = sendMode;
            markDirty();
        }
    }

    public RedstoneMode getRecieveMode() {
        return _recieveMode;
    }

    public void setRecieveMode(RedstoneMode recieveMode) {
        if (this._recieveMode != recieveMode) {
            this._recieveMode = recieveMode;
            markDirty();
        }
    }

    public LinkStatus getLinkStatus() {
        return _linkStatus;
    }

    public void setLinkStatus(LinkStatus linkStatus) {
        if (this._linkStatus != linkStatus) {
            var oldStatus = this._linkStatus;
            this._linkStatus = linkStatus;
            markDirty();
            this._onLinkStatusUpdate.accept(linkStatus, oldStatus);
        }
    }

    public double getInternalCapacitorCharge() {
        return _internalCapacitorCharge;
    }

    public void setInternalCapacitorCharge(double internalCapacitorCharge) {
        if (this._internalCapacitorCharge != internalCapacitorCharge) {
            this._internalCapacitorCharge = internalCapacitorCharge;
            markDirty();
        }
    }

    public double getInternalCapacitorMax() {
        return _internalCapacitorMax;
    }

    public void setInternalCapacitorMax(double internalCapacitorMax) {
        if (this._internalCapacitorMax != internalCapacitorMax) {
            this._internalCapacitorMax = internalCapacitorMax;
            markDirty();
        }
    }

    public double getInternalCapacitorRate() {
        return _internalCapacitorRate;
    }

    public void setInternalCapacitorRate(double internalCapacitorRate) {
        if (this._internalCapacitorRate != internalCapacitorRate) {
            this._internalCapacitorRate = internalCapacitorRate;
            markDirty();
        }
    }

    public double getExternalCapacitorCharge() {
        return _externalCapacitorCharge;
    }

    public void setExternalCapacitorCharge(double externalCapacitorCharge) {
        if (this._externalCapacitorCharge != externalCapacitorCharge) {
            this._externalCapacitorCharge = externalCapacitorCharge;
            markDirty();
        }
    }

    public double getExternalCapacitorMax() {
        return _externalCapacitorMax;
    }

    public void setExternalCapacitorMax(double externalCapacitorMax) {
        if (this._externalCapacitorMax != externalCapacitorMax) {
            this._externalCapacitorMax = externalCapacitorMax;
            markDirty();
        }
    }

    public double getExternalCapacitorRate() {
        return _externalCapacitorRate;
    }

    public void setExternalCapacitorRate(double externalCapacitorRate) {
        if (this._externalCapacitorRate != externalCapacitorRate) {
            this._externalCapacitorRate = externalCapacitorRate;
            markDirty();
        }
    }

    public TeleporterStatePacket getPacket() {
        if (_packet == null || _dirty) {
            _packet = new TeleporterStatePacket(
                    _id, _frequency, _dimensionId, _position, _side, _mode, _isOnline, _range, _cooldown, _cooldownMax,
                    _canRecieveEntity,
                    _canSendEntity, _canRecieveSpace, _canSendSpace, _sendMode, _recieveMode, _linkStatus,
                    _internalCapacitorCharge, _internalCapacitorMax, _internalCapacitorRate, _externalCapacitorCharge,
                    _externalCapacitorMax, _externalCapacitorRate);
            AEQMod.logger.info("update packet: " + _packet);
            markPristine();
        }
        return _packet;
    }

    public ResourceKey<Level> getDimensionKey() {
        return ResourceKey.create(Registries.DIMENSION, new ResourceLocation(_dimensionId));
    }

    public AABB getAreaOfEffect() {
        var halfRange = _range / 2f;
        var centerPos = getPosition().relative(getSide(), Math.round(halfRange));
        var centerX = centerPos.getX() + 0.5f;
        var centerY = centerPos.getY() + 0.5f;
        var centerZ = centerPos.getZ() + 0.5f;

        var minX = centerX - halfRange;
        var minY = centerY - halfRange;
        var minZ = centerZ - halfRange;

        var maxX = centerX + halfRange;
        var maxY = centerY + halfRange;
        var maxZ = centerZ + halfRange;

        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public boolean isLinked() {
        return _linkStatus == LinkStatus.LINKED;
    }

    public boolean isOnCooldown() {

        return _cooldown > 0;
    }

    public boolean canScan() {
        return this.isOnline() && isLinked() && _canSendEntity;
    }

    public boolean isReadyToScan() {
        return this.canScan() && !this.isOnCooldown();
    }

    public boolean scan(Teleporters cap) {
        if (!this.isLinked()) {
            return false;
        }

        var entity = cap.getTeleporterEntity(this);
        return entity.scan();
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("id", _id);
        tag.putLong("frequency", _frequency);
        tag.putString("dimensionId", _dimensionId);
        tag.putIntArray("position", new int[] { _position.getX(), _position.getY(), _position.getZ() });
        tag.putString("side", _side.getName());
        tag.putString("mode", _mode.name());
        tag.putBoolean("isOnline", _isOnline);
        tag.putInt("range", _range);
        tag.putInt("cooldown", _cooldown);
        tag.putInt("cooldownMax", _cooldownMax);
        tag.putBoolean("canRecieveEntity", _canRecieveEntity);
        tag.putBoolean("canSendEntity", _canSendEntity);
        tag.putBoolean("canRecieveSpace", _canRecieveSpace);
        tag.putBoolean("canSendSpace", _canSendSpace);
        tag.putString("sendMode", _sendMode.name());
        tag.putString("recieveMode", _recieveMode.name());
        tag.putString("linkStatus", _linkStatus.name());
        tag.putDouble("internalCapacitorCharge", _internalCapacitorCharge);
        tag.putDouble("internalCapacitorMax", _internalCapacitorMax);
        tag.putDouble("internalCapacitorRate", _internalCapacitorRate);
        tag.putDouble("externalCapacitorCharge", _externalCapacitorCharge);
        tag.putDouble("externalCapacitorMax", _externalCapacitorMax);
        tag.putDouble("externalCapacitorRate", _externalCapacitorRate);

        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        _id = tag.getLong("id");
        _frequency = tag.getLong("frequency");
        _dimensionId = tag.getString("dimensionId");
        int[] pos = tag.getIntArray("position");
        _position = new BlockPos(pos[0], pos[1], pos[2]);
        _side = Direction.byName(tag.getString("side"));
        _mode = TeleporterMode.valueOf(tag.getString("mode"));
        _isOnline = tag.getBoolean("isOnline");
        _range = tag.getInt("range");
        _cooldown = tag.getInt("cooldown");
        _cooldown = tag.getInt("cooldownMax");
        _canRecieveEntity = tag.getBoolean("canRecieveEntity");
        _canSendEntity = tag.getBoolean("canSendEntity");
        _canRecieveSpace = tag.getBoolean("canRecieveSpace");
        _canSendSpace = tag.getBoolean("canSendSpace");
        _sendMode = RedstoneMode.valueOf(tag.getString("sendMode"));
        _recieveMode = RedstoneMode.valueOf(tag.getString("recieveMode"));
        _linkStatus = LinkStatus.valueOf(tag.getString("linkStatus"));
        _internalCapacitorCharge = tag.getDouble("internalCapacitorCharge");
        _internalCapacitorMax = tag.getDouble("internalCapacitorMax");
        _internalCapacitorRate = tag.getDouble("internalCapacitorRate");
        _externalCapacitorCharge = tag.getDouble("externalCapacitorCharge");
        _externalCapacitorMax = tag.getDouble("externalCapacitorMax");
        _externalCapacitorRate = tag.getDouble("externalCapacitorRate");
        markDirty();
    }
}