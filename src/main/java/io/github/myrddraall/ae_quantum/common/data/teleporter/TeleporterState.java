package io.github.myrddraall.ae_quantum.common.data.teleporter;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

import appeng.api.config.RedstoneMode;
import appeng.api.implementations.items.IAEItemPowerStorage;
import appeng.core.definitions.AEItems;
import appeng.util.Platform;
import io.github.myrddraall.ae_quantum.AEQMod;
import io.github.myrddraall.ae_quantum.common.config.Config;
import io.github.myrddraall.ae_quantum.common.data.teleporter.TeleporterLink.LinkMode;
import io.github.myrddraall.ae_quantum.common.network.AEQNetwork;
import io.github.myrddraall.ae_quantum.common.network.ISyncable;
import io.github.myrddraall.ae_quantum.common.network.SyncDirection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.PacketDistributor.PacketTarget;
import net.minecraftforge.network.PacketDistributor.TargetPoint;

@Mod.EventBusSubscriber
public class TeleporterState implements ISyncable<TeleporterStatePacket> {
    private static int messageTypes = 0;
    private static Map<Long, TeleporterState> _instances = new HashMap<>();

    // private static void registerForSync(TeleporterState state) {
    // if (_instances.containsKey(state.getId())) {
    // AEQMod.logger.warn("TeleporterState with id " + state.getId() + " already
    // registered for sync.");
    // return;
    // }
    // _instances.put(state.getId(), state);
    // AEQMod.logger.info("TeleporterState with id " + state.getId() + " registered
    // for sync.");
    // }

    // @SubscribeEvent
    // public static void onLevelUnload(LevelEvent.Unload event) {

    // var lvl = event.getLevel();
    // if (lvl instanceof ServerLevel serverLevel) {
    // var dim = serverLevel.dimension().location().toString();
    // if (dim.equals("minecraft:overworld")) {
    // _instances.clear();
    // AEQMod.logger.info("Cleared teleporter states");
    // }
    // }
    // }

    // private static void unregisterForSync(TeleporterState state) {
    // _instances.remove(state.getId());
    // }

    // private static void handleSync(TeleporterStatePacket message,
    // Supplier<NetworkEvent.Context> ctx) {
    // ctx.get().enqueueWork(() -> {
    // var state = _instances.get(message.id());
    // if (state != null) {
    // state.readFromPacket(message);
    // AEQMod.logger.info("TeleporterState with id " + message.id() + " updated from
    // sync.");
    // } else {
    // AEQMod.logger.warn("TeleporterState with id " + message.id() + " not found
    // for sync.");
    // }
    // });
    // ctx.get().setPacketHandled(true);
    // }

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
    private boolean _syncScheduled = false;
    private TeleporterStatePacket _packet = new TeleporterStatePacket();
    private long _id;

    private ItemStack _singularity;
    private ItemStack _modeUpgrade;
    private ItemStack _energyUpgrade;

    private String _dimensionId;
    private BlockPos _position;
    private Direction _side;

    private int _cooldown;
    private int _cooldownMax;
    private int _energyUpgrades;
    private int _cooldownUpgrades;
    private RedstoneMode _sendMode = RedstoneMode.IGNORE;
    private RedstoneMode _recieveMode = RedstoneMode.LOW_SIGNAL;
    private double _internalCapacitorCharge;
    private boolean _showAreaOfEffect;
    private boolean _hasRedstoneSignal;
    private boolean _isOnline;
    private LinkStatus _linkStatus = LinkStatus.EMPTY;
    private LinkMode _linkMode = LinkMode.NONE;

    // private long _frequency;
    // private TeleporterMode _mode;
    // private boolean _isOnline;
    // private int _range;
    // private int _cooldown;
    // private int _cooldownMax;
    // private boolean _canRecieveEntity;
    // private boolean _canSendEntity;
    // private boolean _canRecieveSpace;
    // private boolean _canSendSpace;
    // private double _externalCapacitorCharge;
    // private double _externalCapacitorMax;

    private BiConsumer<LinkStatus, LinkStatus> _onLinkStatusUpdate = (status, oldStatus) -> {
    };

    public void setOnLinkStatusUpdate(BiConsumer<LinkStatus, LinkStatus> _onLinkStatusUpdate) {
        this._onLinkStatusUpdate = _onLinkStatusUpdate;
    }

    public TeleporterState() {
        this._showAreaOfEffect = true;
        this._id = generateNewId();
        this._dimensionId = "";
        this._position = BlockPos.ZERO;
        this._side = Direction.UP;
        this._energyUpgrades = 0;
        this._cooldownUpgrades = 0;
        this._sendMode = RedstoneMode.IGNORE;
        this._recieveMode = RedstoneMode.LOW_SIGNAL;
        this._linkStatus = LinkStatus.EMPTY;
        this._singularity = ItemStack.EMPTY;
        this._modeUpgrade = ItemStack.EMPTY;
        this._energyUpgrade = ItemStack.EMPTY;
        this._energyUpgrade = ItemStack.EMPTY;

        // this._frequency = 0;
        // this._mode = TeleporterMode.RECIEVE_ENTITY;
        // this._isOnline = false;
        // this._range = 1;
        // this._cooldown = 0;
        // this._cooldownMax = 200;
        // this._canRecieveEntity = true;
        // this._canSendEntity = false;
        // this._canRecieveSpace = false;
        // this._canSendSpace = false;
        // this._internalCapacitorCharge = 0.0;
        // this._externalCapacitorCharge = 0.0;
        // this._externalCapacitorMax = 50000;
        AEQNetwork.registerForSync(this);
    }

    public TeleporterState(CompoundTag data) {
        this.deserializeNBT(data);
        AEQNetwork.registerForSync(this);
    }

    public void dispose() {
        AEQNetwork.unregisterFromSync(this);
    }

    public void markDirty() {
        _dirty = true;
        AEQNetwork.sync(this);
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

    public boolean getShowAreaOfEffect() {
        return _showAreaOfEffect;
    }

    public void setShowAreaOfEffect(boolean showAreaOfEffect) {
        if (this._showAreaOfEffect != showAreaOfEffect) {
            this._showAreaOfEffect = showAreaOfEffect;
            markDirty();
        }
    }

    public long getFrequency() {
        return frequencyFromSingularity(_singularity);
    }

    public void setSingularity(ItemStack singularity) {
        if (this._singularity != singularity) {
            this._singularity = singularity;
            markDirty();
        }
    }

    public ItemStack getSingularity() {
        return _singularity;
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

    public ItemStack getModeUpgrade() {
        return _modeUpgrade;
    }

    public void setModeUpgrade(ItemStack modeUpgrade) {
        if (this._modeUpgrade != modeUpgrade) {
            this._modeUpgrade = modeUpgrade;
            markDirty();
        }
    }

    public TeleporterMode getMode() {
        var stack = getModeUpgrade();
        if (AEItems.SPATIAL_2_CELL_COMPONENT.isSameAs(stack) || AEItems.SPATIAL_16_CELL_COMPONENT.isSameAs(stack)
                || AEItems.SPATIAL_128_CELL_COMPONENT.isSameAs(stack)) {
            return TeleporterMode.SPATIAL;
        } else if (AEItems.CELL_COMPONENT_1K.isSameAs(stack) || AEItems.CELL_COMPONENT_4K.isSameAs(stack)
                || AEItems.CELL_COMPONENT_16K.isSameAs(stack) || AEItems.CELL_COMPONENT_64K.isSameAs(stack)
                || AEItems.CELL_COMPONENT_256K.isSameAs(stack)) {
            return TeleporterMode.ENTITY;
        } else {
            return TeleporterMode.RECIEVE_ENTITY;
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
        var stack = getModeUpgrade();
        AEQMod.logger.info("stack: {}", stack);

        if (AEItems.CELL_COMPONENT_4K.isSameAs(stack) || AEItems.SPATIAL_16_CELL_COMPONENT.isSameAs(stack)) {
            AEQMod.logger.info("Teleporter scan range: 3");
            return 3;
        }

        if (AEItems.CELL_COMPONENT_16K.isSameAs(stack) || AEItems.SPATIAL_128_CELL_COMPONENT.isSameAs(stack)) {
            AEQMod.logger.info("Teleporter scan range: 5");
            return 5;
        }

        if (AEItems.CELL_COMPONENT_64K.isSameAs(stack)) {
            AEQMod.logger.info("Teleporter scan range: 7");
            return 7;
        }

        if (AEItems.CELL_COMPONENT_256K.isSameAs(stack)) {
            AEQMod.logger.info("Teleporter scan range: 9");
            return 9;
        }
        AEQMod.logger.info("Teleporter scan range: 1");
        return 1;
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

    public int getCooldownUpgrades() {
        return _cooldownUpgrades;
    }

    public void setCooldownUpgrades(int cooldown) {
        if (this._cooldownUpgrades != cooldown) {
            this._cooldownUpgrades = cooldown;
            markDirty();
        }
    }

    public boolean canRecieveEntity() {
        switch (getRecieveMode()) {
            case IGNORE:
                return true;
            case LOW_SIGNAL:
                return !_hasRedstoneSignal;
            case HIGH_SIGNAL:
                return _hasRedstoneSignal;
            default:
                return false;
        }
    }

    public boolean canSendEntity() {
        if (getMode() != TeleporterMode.ENTITY && getMode() != TeleporterMode.SPATIAL) {
            return false;
        }
        switch (getSendMode()) {
            case IGNORE:
                return true;
            case LOW_SIGNAL:
                return !_hasRedstoneSignal;
            case HIGH_SIGNAL:
            case SIGNAL_PULSE:
                return _hasRedstoneSignal;
            default:
                return false;
        }
    }

    public boolean canRecieveSpace() {
        if (getMode() != TeleporterMode.SPATIAL) {
            return false;
        }
        switch (getRecieveMode()) {
            case IGNORE:
                return true;
            case LOW_SIGNAL:
                return !_hasRedstoneSignal;
            case HIGH_SIGNAL:
                return _hasRedstoneSignal;
            default:
                return false;
        }
    }

    public boolean canSendSpace() {
        if (getMode() != TeleporterMode.SPATIAL) {
            return false;
        }
        switch (getSendMode()) {
            case IGNORE:
                return true;
            case LOW_SIGNAL:
                return !_hasRedstoneSignal;
            case HIGH_SIGNAL:
            case SIGNAL_PULSE:
                return _hasRedstoneSignal;
            default:
                return false;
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

    public LinkMode getLinkMode() {
        return _linkMode;
    }

    public void setLinkMode(LinkMode linkMode) {
        if (this._linkMode != linkMode) {
            this._linkMode = linkMode;
            markDirty();
        }
    }

    public int getEnergyUpgrades() {
        return _energyUpgrades;
    }

    public void setEnergyUpgrades(int energyUpgrades) {
        if (this._energyUpgrades != energyUpgrades) {
            this._energyUpgrades = energyUpgrades;
            markDirty();
        }
    }

    public double getCapacitorChargeRate() {
        return Config.teleportChargeRate
                + (Config.teleportChargeRate * Config.teleportCooldownReductionPerCard * getCooldownUpgrades());
    }

    public double getCapacitorCharge() {
        return getInternalCapacitorCharge() + getExternalCapacitorCharge();
    }

    public double getCapacitorMax() {
        return getInternalCapacitorMax() + getExternalCapacitorMax();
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
        return Config.teleportInternalCapacitor;
    }

    public ItemStack getExternalCapacitorUpgrade() {
        return _energyUpgrade;
    }

    public void setExternalCapacitorUpgrade(ItemStack externalCapacitorUpgrade) {
        if (this._energyUpgrade != externalCapacitorUpgrade) {
            this._energyUpgrade = externalCapacitorUpgrade;
            markDirty();
        }
    }

    public double getExternalCapacitorCharge() {
        var item = getExternalCapacitorUpgrade();
        if (item != null && !item.isEmpty() && Platform.isChargeable(item)) {
            var energyCell = (IAEItemPowerStorage) item.getItem();
            return energyCell.getAECurrentPower(item);
        }
        return 0;
    }

    public double getExternalCapacitorMax() {
        var item = getExternalCapacitorUpgrade();
        if (item != null && !item.isEmpty() && Platform.isChargeable(item)) {
            var energyCell = (IAEItemPowerStorage) item.getItem();
            return energyCell.getAEMaxPower(item);
        }
        return 0;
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

    public TeleporterStatePacket getPacket() {
        if (_packet == null || _dirty) {
            _packet = new TeleporterStatePacket(
                    getId(),
                    getFrequency(),
                    getDimensionId(),
                    getPosition(),
                    getSide(),
                    getMode(),
                    isOnline(),
                    getRange(),
                    getCooldown(),
                    getCooldownMax(),
                    canRecieveEntity(),
                    canSendEntity(),
                    canRecieveSpace(),
                    canSendSpace(),
                    getSendMode(),
                    getRecieveMode(),
                    getLinkStatus(),
                    getLinkMode(),
                    getInternalCapacitorCharge(),
                    getInternalCapacitorMax(),
                    getCapacitorChargeRate(),
                    getExternalCapacitorCharge(),
                    getExternalCapacitorMax(),
                    getShowAreaOfEffect());
            markPristine();
        }
        return _packet;
    }

    public void readFromPacket(TeleporterStatePacket packet) {
        _id = packet.id();
        _dimensionId = packet.dimensionId();
        _position = packet.position();
        _side = packet.side();
        _isOnline = packet.isOnline();
        _cooldown = packet.cooldown();
        _cooldownMax = packet.cooldownMax();
        _sendMode = packet.sendMode();
        _recieveMode = packet.recieveMode();
        _linkStatus = packet.linkStatus();
        _internalCapacitorCharge = packet.internalCapacitorCharge();
        _showAreaOfEffect = packet.showAreaOfEffect();
        _linkMode = packet.linkMode();
        markPristine();
    }

    public ResourceKey<Level> getDimensionKey() {
        return ResourceKey.create(Registries.DIMENSION, new ResourceLocation(_dimensionId));
    }

    public boolean isLinked() {
        return _linkStatus == LinkStatus.LINKED;
    }

    public boolean isOnCooldown() {

        return _cooldown > 0;
    }

    public boolean canScan() {
        return this.isOnline() && isLinked() && (canSendEntity() || canSendSpace());
    }

    public boolean canRecieve() {
        return this.isOnline() && isLinked() && (canRecieveEntity() || canRecieveSpace());
    }

    public boolean isReadyToScan() {
        return this.canScan() && !this.isOnCooldown();
    }

    public boolean isReadyToRecieve() {
        return this.canRecieve() && !this.isOnCooldown();
    }

    public List<Entity> scan(Teleporters cap) {
        if (!this.isLinked()) {
            return List.of();
        }
        var entity = cap.getTeleporterEntity(this);
        this.setCooldown(_cooldownMax);
        return entity.scan();
    }

    public void onTeleported(Teleporters cap, double energyCost, LinkMode mode) {
        var entity = cap.getTeleporterEntity(this);
        this.setCooldown(_cooldownMax);
        entity.onTeleported(energyCost, mode);
    }

    public ServerLevel getLevel(Teleporters cap) {
        return cap.getLevel(this);
    }

    public TeleporterArea getAreaOfEffect(Teleporters cap) {
        return new TeleporterArea(getLevel(cap), getAreaOfEffect());
    }

    public AABB getAreaOfEffect() {
        var halfRange = getRange() / 2f;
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

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("id", _id);

        tag.put("singularity", _singularity.serializeNBT());
        tag.put("_modeUpgrade", _modeUpgrade.serializeNBT());
        tag.put("energyUpgrade", _energyUpgrade.serializeNBT());

        tag.putString("dimensionId", _dimensionId);
        tag.putIntArray("position", new int[] { _position.getX(), _position.getY(), _position.getZ() });
        tag.putString("side", _side.getName());
        tag.putInt("cooldown", _cooldown);
        tag.putInt("cooldownMax", _cooldownMax);

        tag.putInt("energyUpgrades", _energyUpgrades);
        tag.putInt("cooldownUpgrades", _cooldownUpgrades);
        tag.putString("sendMode", _sendMode.name());
        tag.putString("recieveMode", _recieveMode.name());
        tag.putDouble("internalCapacitorCharge", _internalCapacitorCharge);
        tag.putBoolean("showAreaOfEffect", _showAreaOfEffect);
        tag.putBoolean("hasRedstoneSignal", _hasRedstoneSignal);
        tag.putBoolean("isOnline", _isOnline);
        tag.putString("linkStatus", _linkStatus.name());
        tag.putString("linkMode", _linkMode.name());

        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        _id = tag.getLong("id");
        _singularity = ItemStack.of(tag.getCompound("singularity"));
        _modeUpgrade = ItemStack.of(tag.getCompound("_modeUpgrade"));
        _energyUpgrade = ItemStack.of(tag.getCompound("energyUpgrade"));

        _dimensionId = tag.getString("dimensionId");
        int[] pos = tag.getIntArray("position");
        _position = new BlockPos(pos[0], pos[1], pos[2]);
        _side = Direction.byName(tag.getString("side"));
        _cooldown = tag.getInt("cooldown");
        _cooldownMax = tag.getInt("cooldownMax");
        _energyUpgrades = tag.getInt("energyUpgrades");
        _cooldownUpgrades = tag.getInt("cooldownUpgrades");
        _sendMode = RedstoneMode.valueOf(tag.getString("sendMode"));
        _recieveMode = RedstoneMode.valueOf(tag.getString("recieveMode"));
        _internalCapacitorCharge = tag.getDouble("internalCapacitorCharge");
        _showAreaOfEffect = tag.getBoolean("showAreaOfEffect");
        _hasRedstoneSignal = tag.getBoolean("hasRedstoneSignal");
        _isOnline = tag.getBoolean("isOnline");
        _linkStatus = LinkStatus.valueOf(tag.getString("linkStatus"));
        _linkMode = LinkMode.valueOf(tag.getString("linkMode"));

        markDirty();
    }

    @Override
    public SyncDirection getSyncDirection() {
        return SyncDirection.TO_CLIENT;
    }

    @Override
    public PacketTarget getPacketTarget() {
        return PacketDistributor.NEAR.with(
                () -> new TargetPoint(
                        getPosition().getX(),
                        getPosition().getY(),
                        getPosition().getZ(),
                        16, getDimensionKey()));
    }
}