package io.github.myrddraall.ae_quantum.common.parts;

import java.util.List;

import javax.annotation.Nullable;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.config.RedstoneMode;
import appeng.api.config.Setting;
import appeng.api.config.Settings;
import appeng.api.implementations.items.IAEItemPowerStorage;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.GridFlags;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.parts.IPartCollisionHelper;
import appeng.api.parts.IPartItem;
import appeng.api.parts.IPartModel;
import appeng.api.util.AECableType;
import appeng.api.util.IConfigManager;
import appeng.core.AppEng;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.settings.TickRates;
import appeng.hooks.ticking.TickHandler;
import appeng.items.parts.PartModels;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import appeng.parts.PartModel;
import appeng.parts.automation.UpgradeablePart;
import appeng.util.Platform;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.InternalInventoryHost;
import appeng.util.inv.filter.IAEItemFilter;
import io.github.myrddraall.ae_quantum.client.gui.menus.TestPartMenu;
import io.github.myrddraall.ae_quantum.common.data.teleporter.ITeleporterPad;
import io.github.myrddraall.ae_quantum.common.data.teleporter.InitTeleporterCapability;
import io.github.myrddraall.ae_quantum.common.data.teleporter.LinkStatus;
import io.github.myrddraall.ae_quantum.common.data.teleporter.TeleporterCapability;
import io.github.myrddraall.ae_quantum.common.data.teleporter.TeleporterSide;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.LazyOptional;

public class TestPart extends UpgradeablePart implements ITeleporterPad, IGridTickable, InternalInventoryHost {
    public static final String TELEPORTER_ID = "teleporterId";
    protected static final Logger logger = LogUtils.getLogger();

    @PartModels
    private static final IPartModel MODELS = new PartModel(AppEng.makeId("part/energy_acceptor"));

    private final TickRates _tickRates = TickRates.AnnihilationPlane;
    private long _teleporterId = 0;
    private boolean _isLoading = false;
    private boolean _setChangedQueued = false;
    private boolean _isGridOnline = false;
    private boolean _isGidActive = false;
    private boolean _isGidPowered = false;
    private boolean _isCharging = false;
    private boolean _pendingRedstonePulse = false;
    private boolean _lastRedstoneState = false;

    private final AppEngInternalInventory _singularityInv = new AppEngInternalInventory(this, 1, 1);
    private final AppEngInternalInventory _eneregyInv = new AppEngInternalInventory(this, 1, 1);
    private final AppEngInternalInventory _storageInv = new AppEngInternalInventory(this, 1, 1);

    public TestPart(IPartItem<?> partItem) {
        super(partItem);

        getMainNode()
                .setFlags(GridFlags.REQUIRE_CHANNEL)
                .setIdlePowerUsage(1.0)
                .addService(IGridTickable.class, this);

        getConfigManager().registerSetting(Settings.REDSTONE_CONTROLLED, RedstoneMode.IGNORE);
        getConfigManager().registerSetting(Settings.REDSTONE_EMITTER, RedstoneMode.IGNORE);

        _singularityInv.setFilter(new EntangledSingularityFilter());
        _eneregyInv.setFilter(new EnegyCellFilter());
        _storageInv.setFilter(new StorageCompomemtFilter());

    }

    public AppEngInternalInventory getSingularityInv() {
        return _singularityInv;
    }

    public AppEngInternalInventory getEnergyInv() {
        return _eneregyInv;
    }

    public AppEngInternalInventory getStorageInv() {
        return _storageInv;
    }

    private double _internalCapacitor = 0.0;

    public double getInternalCapacitor() {
        var item = _eneregyInv.getStackInSlot(0);
        if (item != null && !item.isEmpty() && Platform.isChargeable(item)) {
            var energyCell = (IAEItemPowerStorage) item.getItem();
            var currentPower = energyCell.getAECurrentPower(item);
            return _internalCapacitor + currentPower;
        }

        return _internalCapacitor;
    }

    private double _internalCapacitorChargeRate = 100.0;

    public double getInternalCapacitorChargeRate() {
        return _internalCapacitorChargeRate;
    }

    private double _internalCapacitorMax = 50000.0;

    public double getInternalCapacitorMax() {
        var item = _eneregyInv.getStackInSlot(0);
        if (item != null && !item.isEmpty() && Platform.isChargeable(item)) {
            var energyCell = (IAEItemPowerStorage) item.getItem();
            var maxPower = energyCell.getAEMaxPower(item);
            return _internalCapacitorMax + maxPower;
        }
        return _internalCapacitorMax;
    }

    private void chargeEnergyCell(double amount) {
        var item = _eneregyInv.getStackInSlot(0);
        if (item != null && !item.isEmpty() && Platform.isChargeable(item)) {
            var energyCell = (IAEItemPowerStorage) item.getItem();
            energyCell.injectAEPower(item, amount, Actionable.MODULATE);
        }
    }

    public void markForSave() {
        getHost().markForSave();
    }

    

    @Override
    public void onNeighborChanged(BlockGetter level, BlockPos pos, BlockPos neighbor) {
        if (isInPulseMode()) {
            var redstoneState = getHost().hasRedstone();
            if (redstoneState != _lastRedstoneState) {
                _lastRedstoneState = redstoneState;
                if (_lastRedstoneState && !_pendingRedstonePulse) {
                    _pendingRedstonePulse = true;
                    alertDevice();
                }
            }
        } else {
            updateRedstoneState();
        }
    }

    @Override
    protected void onSettingChanged(IConfigManager manager, Setting<?> setting) {
        super.onSettingChanged(manager, setting);
        updateRedstoneState();

        if (isInPulseMode()) {
            _lastRedstoneState = getHost().hasRedstone();
        }
    }

    @Override
    protected int getUpgradeSlots() {
        return 5;
    }

    @Override
    public void onPlacement(Player player) {
        super.onPlacement(player);
    }

    @Override
    public void addToWorld() {
        super.addToWorld();
        _lastRedstoneState = getHost().hasRedstone();
        if (_pendingRedstonePulse) {
            alertDevice();
        }
    }

    @Override
    public void removeFromWorld() {
        getTeleporterPadCapability().ifPresent(cap -> {
            // if the block isn't loaded then we it's do to unloading the chunk, so don't
            // remove the teleporter pad
            if (_teleporterId == 0 || !getLevel().isLoaded(getBlockEntity().getBlockPos())) {
                return;
            }
            cap.removeFromWorld(_teleporterId);
            logger.info("TestPart removed: {} - {}", _teleporterId, getHost().getLocation());
            _teleporterId = 0;
            saveChanges();
        });
        super.removeFromWorld();
    }

    private LazyOptional<TeleporterCapability> getTeleporterPadCapability() {
        Level level = getLevel();
        if (level != null) {
            return level.getCapability(InitTeleporterCapability.TELEPORTER_PAD_CAPABILITY);
        }
        return LazyOptional.empty();
    }

    @Override
    public RedstoneMode getRSMode() {
        return getConfigManager().getSetting(Settings.REDSTONE_CONTROLLED);
    }

    private boolean isInPulseMode() {
        return getRSMode() == RedstoneMode.SIGNAL_PULSE;
    }

    @Override
    public void upgradesChanged() {
        updateState();
    }

    private void updateState() {
        updateRedstoneState();
    }

    private void updateRedstoneState() {
        if (!isInPulseMode()) {
            _pendingRedstonePulse = false;
        }
        if (!isSleeping()) {
            wakeDevice();
        } else {
            sleepDevice();
        }
    }

    @Override
    protected boolean isSleeping() {
        if (isInPulseMode() && _pendingRedstonePulse) {
            return false;
        } else {
            return super.isSleeping();
        }
    }

    @Override
    protected final void onMainNodeStateChanged(IGridNodeListener.State reason) {
        super.onMainNodeStateChanged(reason);

        logger.info("onMainNodeStateChanged: {}", reason);

        var updated = false;

        var currentOnline = getMainNode().isOnline();
        if (_isGridOnline != currentOnline) {
            _isGridOnline = currentOnline;
            updated = true;
        }
        var currentActive = getMainNode().isActive();
        if (_isGidActive != currentActive) {
            _isGidActive = currentActive;
            updated = true;
        }
        var currentPowered = getMainNode().isPowered();
        if (_isGidPowered != currentPowered) {
            _isGidPowered = currentPowered;
            updated = true;
        }

        getTeleporterPadCapability().ifPresent(cap -> {
            if (reason == IGridNodeListener.State.CHANNEL || reason == IGridNodeListener.State.POWER) {
                if (_teleporterId == 0 && currentOnline && currentActive && currentPowered) {
                    var pad = cap.onConnected(this);
                    _teleporterId = pad.getId();
                    saveChanges();
                } else if (_teleporterId != 0 && (!currentOnline || !currentActive || !currentPowered)) {
                    cap.onDisconnected(_teleporterId);
                    _teleporterId = 0;
                    saveChanges();
                }
            }
        });

        if (updated) {
            logger.info("Grid state changed: online={}, active={}, powered={}", _isGridOnline, _isGidActive,
                    _isGidPowered);
            if (isGridReady()) {
                alertDevice();
            }
            getHost().markForUpdate();
        }
    }

    private boolean isGridReady() {
        return _isGridOnline && _isGidActive && _isGidPowered;
    }

    private boolean isCapacitorFull() {
        return getInternalCapacitor() >= getInternalCapacitorMax();
    }

    private boolean canWork() {
        return _isGridOnline;
    }

    @Override
    public void getBoxes(IPartCollisionHelper bch) {
        bch.addBox(2, 2, 14, 14, 14, 16);
        bch.addBox(4, 4, 12, 12, 12, 14);
    }

    @Override
    public float getCableConnectionLength(AECableType cable) {
        return 2;
    }

    @Override
    public IPartModel getStaticModels() {
        return MODELS;
    }

    @Override
    public boolean onPartActivate(Player player, InteractionHand hand, Vec3 pos) {
        if (!isClientSide()) {
            openConfigMenu(player);
        }

        return true;
    }

    protected final void openConfigMenu(Player player) {
        var opened = MenuOpener.open(getMenuType(), player, MenuLocators.forPart(this));
        logger.info("Opening config menu: {}", opened);
    }

    public MenuType<?> getMenuType() {
        return TestPartMenu.TYPE;
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode arg0) {
        return new TickingRequest(_tickRates.getMin(), _tickRates.getMax(), isSleeping(), true);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode gridNode, int ticksElapsed) {
        if (!isGridReady() || (!canWork() && !isCapacitorFull())) {
            return TickRateModulation.SLEEP;
        }
        TickRateModulation tickRate = TickRateModulation.IDLE;
        var grid = gridNode.getGrid();
        if (!isCapacitorFull()) {
            if (!_isCharging) {
                _isCharging = true;
                tickRate = TickRateModulation.URGENT;
            } else {
                var currentPower = getInternalCapacitor();
                var maxPower = getInternalCapacitorMax();
                var requiredPower = maxPower - currentPower;
                var energyService = grid.getEnergyService();

                var powerRequest = Math.min(_internalCapacitorChargeRate * ticksElapsed, requiredPower);

                powerRequest = energyService.extractAEPower(powerRequest, Actionable.MODULATE, PowerMultiplier.ONE);
                if (powerRequest > 0) {
                    var requiredPowerInternal = _internalCapacitorMax - _internalCapacitor;
                    if (requiredPowerInternal > 0) {
                        var transfer = Math.min(powerRequest, requiredPowerInternal);
                        _internalCapacitor += transfer;
                        powerRequest -= transfer;
                        saveChanges();
                    }
                    if (powerRequest > 0) {
                        chargeEnergyCell(powerRequest);
                    }
                }

                if (!isCapacitorFull()) {
                    tickRate = TickRateModulation.URGENT;
                } else {
                    _isCharging = false;
                }
            }
        }

        return tickRate;
        // if (canWork()) {
        // var detected = detectEntities();
        // if (detected != null && !detected.isEmpty()) {
        // for (var entity : detected) {
        // logger.info("Detected entity: {}", entity);
        // }
        // if (this._internalCapacitor == this._internalCapacitorMax) {

        // // this.teleporterLocations
        // // .ifPresent(cap -> {
        // // cap.swap(_singularityFrequency, 1);
        // // });
        // // if (teleporters.size() == 2) {
        // // var teloporterA = teleporters.get(0);
        // // var teloporterB = teleporters.get(1);

        // // var levelA = this.getLevel().getServer().getLevel(
        // // ResourceKey.create(Registries.DIMENSION, new
        // // ResourceLocation(teloporterA.dimension)));
        // // var levelB = this.getLevel().getServer().getLevel(
        // // ResourceKey.create(Registries.DIMENSION, new
        // // ResourceLocation(teloporterB.dimension)));

        // // final AABB srcBox = new AABB(teloporterA.position.getX(),
        // // teloporterA.position.getY(),
        // // teloporterA.position.getZ(), teloporterA.position.getX(),
        // // teloporterA.position.getY(),
        // // teloporterA.position.getZ());
        // // final AABB destBox = new AABB(teloporterB.position.getX(),
        // // teloporterB.position.getY(),
        // // teloporterB.position.getZ(), teloporterB.position.getX(),
        // // teloporterB.position.getY(),
        // // teloporterB.position.getZ());

        // // final CachedPlane cSrc = new CachedPlane(levelA,
        // teloporterA.position.getX(),
        // // teloporterA.position.getY(), teloporterA.position.getZ(),
        // // teloporterA.position.getX(),
        // // teloporterA.position.getY(), teloporterA.position.getZ());
        // // final CachedPlane cDest = new CachedPlane(levelB,
        // // teloporterB.position.getX(),
        // // teloporterB.position.getY(), teloporterB.position.getZ(),
        // // teloporterB.position.getX(),
        // // teloporterB.position.getY(), teloporterB.position.getZ());

        // // var loadedSrcChunks = loadEntityChunksSynchronously(levelA, srcBox);
        // // var loadedDestChunks = loadEntityChunksSynchronously(levelB, dstBox);

        // // try {
        // // Method swap = CachedPlane.class.getDeclaredMethod("swap",
        // CachedPlane.class);
        // // swap.setAccessible(true);
        // // swap.invoke(cSrc, cDest);
        // // } catch (NoSuchMethodException e) {
        // // e.printStackTrace();
        // // } catch (IllegalAccessException e) {
        // // e.printStackTrace();
        // // } catch (InvocationTargetException e) {
        // // e.printStackTrace();
        // // }

        // // SpatialStorageHelper.getInstance().swapRegions(levelA,
        // // teloporterA.position.getX(), teloporterA.position.getY(),
        // // teloporterA.position.getZ(),
        // // levelB, teloporterB.position.getX(), teloporterB.position.getY(),
        // // teloporterB.position.getZ(), 1, 1, 1);
        // // }

        // this._internalCapacitor = 0;
        // saveChanges();
        // if (!this.isClientSide()) {
        // //

        // }

        // }
        // return TickRateModulation.URGENT;
        // } else {
        // logger.info("No entities detected.");
        // return isCapacitorFull() ? TickRateModulation.IDLE :
        // TickRateModulation.URGENT;
        // }
        // }
        // return TickRateModulation.URGENT;
    }

    private void alertDevice() {
        getMainNode().ifPresent((grid, node) -> {
            grid.getTickManager().alertDevice(node);
        });
    }

    private void wakeDevice() {
        getMainNode().ifPresent((grid, node) -> {
            grid.getTickManager().wakeDevice(node);
        });
    }

    private void sleepDevice() {
        getMainNode().ifPresent((grid, node) -> {
            grid.getTickManager().sleepDevice(node);
        });
    }

    @Nullable
    private List<Entity> detectEntities() {

        var blockEntity = getBlockEntity();
        if (blockEntity != null) {
            // logger.info("Search for entities in front of TestPart");
            var adjacentPos = blockEntity.getBlockPos().relative(getSide());
            var level = blockEntity.getLevel();
            // level.addParticle(ParticleTypes.GLOW, adjacentPos.getX() + 0.5,
            // adjacentPos.getY() + 0.5,
            // adjacentPos.getZ() + 0.5, 0, 0, 0);

            var boundingBox = new AABB(adjacentPos);
            // logger.info("Bounding box: {}", boundingBox);
            return getLevel().getEntities(null, boundingBox);
        }
        return null;
    }

    @Override
    public void onChangeInventory(InternalInventory inv, int slot) {
        if (inv == _singularityInv) {
            handleSingularityInvetoryChange();
            getHost().markForUpdate();
            saveChanges();
        }
        if (inv == _eneregyInv) {
            handleEnergyInvetoryChange();
            getHost().markForUpdate();
            if (!isCapacitorFull()) {
                alertDevice();
            }
            saveChanges();
        }
        if (inv == _storageInv) {
            handleStorageInvetoryChange();
            getHost().markForUpdate();
            saveChanges();
        }
    }

    private void handleSingularityInvetoryChange() {
        getTeleporterPadCapability().ifPresent(cap -> {
            var pad = cap.getTeleporterPad(_teleporterId);
            if (pad != null) {
                pad.updateFrequency();
            }
        });
    }

    private void handleEnergyInvetoryChange() {
        logger.info("Energy inventory changed: {}", _eneregyInv.getStackInSlot(0));
        // getTeleporterPadCapability().ifPresent(cap -> {
        // var pad = cap.getTeleporterPad(_teleporterId);
        // if (pad != null) {
        // pad.updateEnergy();
        // }
        // });
    }

    private void handleStorageInvetoryChange() {
        logger.info("Storage inventory changed: {}", _storageInv.getStackInSlot(0));
        // getTeleporterPadCapability().ifPresent(cap -> {
        // var pad = cap.getTeleporterPad(_teleporterId);
        // if (pad != null) {
        // pad.updateStorage();
        // }
        // });
    }

    @Override
    public void saveChanges() {
        if (!_isLoading) {
            var level = getLevel();
            if (level != null) {
                if (level.isClientSide) {
                    getBlockEntity().setChanged();
                } else {
                    level.blockEntityChanged(getBlockEntity().getBlockPos());
                    if (!_setChangedQueued) {
                        TickHandler.instance().addCallable((LevelAccessor) null, this::setChangedAtEndOfTick);
                        _setChangedQueued = true;
                    }
                }
            }
        }
    }

    private Object setChangedAtEndOfTick(Level level) {
        getBlockEntity().setChanged();
        _setChangedQueued = false;
        return null;
    }

    private static class EntangledSingularityFilter implements IAEItemFilter {
        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return TeleporterSide.frequencyFromSingularity(stack) != 0;
        }
    }

    private static class EnegyCellFilter implements IAEItemFilter {
        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return AEBlocks.ENERGY_CELL.isSameAs(stack) || AEBlocks.DENSE_ENERGY_CELL.isSameAs(stack);
        }
    }

    private static class StorageCompomemtFilter implements IAEItemFilter {
        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return AEItems.SPATIAL_128_CELL_COMPONENT.isSameAs(stack)
                    || AEItems.SPATIAL_16_CELL_COMPONENT.isSameAs(stack)
                    || AEItems.SPATIAL_2_CELL_COMPONENT.isSameAs(stack)
                    || AEItems.CELL_COMPONENT_256K.isSameAs(stack)
                    || AEItems.CELL_COMPONENT_64K.isSameAs(stack)
                    || AEItems.CELL_COMPONENT_16K.isSameAs(stack)
                    || AEItems.CELL_COMPONENT_4K.isSameAs(stack)
                    || AEItems.CELL_COMPONENT_1K.isSameAs(stack);
        }
    }

    public void writeToNBT(CompoundTag data) {
        super.writeToNBT(data);
        _singularityInv.writeToNBT(data, "singularityInv");
        _eneregyInv.writeToNBT(data, "energyInv");
        _storageInv.writeToNBT(data, "storageInv");

        data.putLong(TELEPORTER_ID, _teleporterId);
        data.putDouble("internalCapacitor", _internalCapacitor);
        if (isInPulseMode() && _pendingRedstonePulse) {
            data.putBoolean("pendingPulse", true);
        }
    }

    public void readFromNBT(CompoundTag data) {
        logger.info("Reading from NBT");
        _isLoading = true;
        try {
            super.readFromNBT(data);
            _singularityInv.readFromNBT(data, "singularityInv");
            _eneregyInv.readFromNBT(data, "energyInv");
            _storageInv.readFromNBT(data, "storageInv");

            _teleporterId = data.getLong(TELEPORTER_ID);
            _pendingRedstonePulse = isInPulseMode() && data.getBoolean("pendingPulse");
            _internalCapacitor = data.getDouble("internalCapacitor");
            if (_internalCapacitor > _internalCapacitorMax) {
                _internalCapacitor = _internalCapacitorMax;
            }
        } finally {
            _isLoading = false;
        }

    }

    // public long getTeleporterFrequency() {
    // var pad = getTeleporterPad();
    // return pad != null ? pad.getFrequency() : 0;
    // }

    public ItemStack getTeleporterSingularity() {
        return _singularityInv.getStackInSlot(0);
    }

    @Override
    public long getTeleporterId() {
        return _teleporterId;
    }

    @Override
    public void onTeleporterLinkUpdated(@Nullable TeleporterSide other) {

        logger.info("onTeleporterLinkUpdated: {} - {}", other, getHost().getLocation());
    }

    public LinkStatus getTeleporterLinkStatus() {
        return getTeleporterPadCapability()
                .map(cap -> cap.getTeleporterPad(_teleporterId) == null ? LinkStatus.EMPTY
                        : cap.getTeleporterPad(_teleporterId).getLinkStatus())
                .orElse(LinkStatus.EMPTY);
    }

    public TeleporterSide getOtherSideTeleporterPad() {
        return getTeleporterPadCapability()
                .filter(cap -> cap.getTeleporterPad(_teleporterId) != null)
                .map(cap -> cap.getTeleporterPad(_teleporterId).getOtherSide())
                .orElse(null);
    }

    public ITeleporterPad getOtherSideTeleporterPadImpl() {
        var other = getOtherSideTeleporterPad();
        return other == null ? null : other.getPad();
    }

    @Override
    public ItemStack getTeleporterEnergyCell() {
        return _eneregyInv.getStackInSlot(0);
    }

    @Override
    public ItemStack getTeleporterStorageCell() {
        return _storageInv.getStackInSlot(0);
    }

    @Override
    public BlockPos getPosition() {
        return getBlockEntity().getBlockPos();
    }
}
