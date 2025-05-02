package io.github.myrddraall.ae_quantum.common.parts;

import java.util.List;

import javax.annotation.Nullable;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.config.RedstoneMode;
import appeng.api.config.Setting;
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
import io.github.myrddraall.ae_quantum.common.config.AEQSettings;
import io.github.myrddraall.ae_quantum.common.data.teleporter.InitTeleporterCapability;
import io.github.myrddraall.ae_quantum.common.data.teleporter.LinkStatus;
import io.github.myrddraall.ae_quantum.common.data.teleporter.TeleporterMode;
import io.github.myrddraall.ae_quantum.common.data.teleporter.TeleporterState;
import io.github.myrddraall.ae_quantum.common.data.teleporter.old.ITeleporterPad;
import io.github.myrddraall.ae_quantum.common.data.teleporter.old.TeleporterCapability;
import io.github.myrddraall.ae_quantum.common.data.teleporter.old.TeleporterSide;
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

    protected static final Logger logger = LogUtils.getLogger();

    @PartModels
    private static final IPartModel MODELS = new PartModel(AppEng.makeId("part/energy_acceptor"));

    private final TickRates _tickRates = TickRates.AnnihilationPlane;
    private boolean _isLoading = false;
    private boolean _setChangedQueued = false;
    private boolean _isGridOnline = false;
    private boolean _isGidActive = false;
    private boolean _isGidPowered = false;
    private boolean _pendingRedstonePulse = false;
    private boolean _lastRedstoneState = false;
    private boolean _isCharging = false;

    private TeleporterState _state = new TeleporterState();

    private final AppEngInternalInventory _singularityInv = new AppEngInternalInventory(this, 1, 1);
    private final AppEngInternalInventory _eneregyInv = new AppEngInternalInventory(this, 1, 1);
    private final AppEngInternalInventory _storageInv = new AppEngInternalInventory(this, 1, 1);

    public TestPart(IPartItem<?> partItem) {
        super(partItem);

        getMainNode()
                .setFlags(GridFlags.REQUIRE_CHANNEL)
                .setIdlePowerUsage(1.0)
                .addService(IGridTickable.class, this);

        getConfigManager().registerSetting(AEQSettings.TELEPORTER_RECIEVE_MODE, RedstoneMode.IGNORE);
        getConfigManager().registerSetting(AEQSettings.TELEPORTER_SEND_MODE, RedstoneMode.IGNORE);

        _singularityInv.setFilter(new EntangledSingularityFilter());
        _eneregyInv.setFilter(new EnegyCellFilter());
        _storageInv.setFilter(new StorageCompomemtFilter());
    }

    public BlockPos getPosition() {
        return getBlockEntity().getBlockPos();
    }

    @Override
    public void addToWorld() {
        logger.info("!!! Adding TestPart to world: {}", getHost().getLocation());
        super.addToWorld();
        initializeTeleporterState();

        _lastRedstoneState = getHost().hasRedstone();
        if (_pendingRedstonePulse) {
            alertDevice();
        }
    }

    @Override
    public void removeFromWorld() {
        if (getLevel().isLoaded(getBlockEntity().getBlockPos())) {
            logger.info("!!! Remove TestPart from world: {} - {}", getTeleporterId(), getHost().getLocation());

        }
        getTeleporterPadCapability().ifPresent(cap -> {
            // if the block isn't loaded then we it's do to unloading the chunk, so don't
            // remove the teleporter pad
            if (getTeleporterId() == 0 || !getLevel().isLoaded(getBlockEntity().getBlockPos())) {
                return;
            }
            cap.removeFromWorld(getTeleporterId());
            logger.info("TestPart removed: {} - {}", getTeleporterId(), getHost().getLocation());
            saveChanges();
        });
        super.removeFromWorld();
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

    private void updateExternalCapacitorCharge() {
        var item = _eneregyInv.getStackInSlot(0);
        if (item != null && !item.isEmpty() && Platform.isChargeable(item)) {
            var energyCell = (IAEItemPowerStorage) item.getItem();
            var currentPower = energyCell.getAECurrentPower(item);
            _state.setExternalCapacitorCharge(currentPower);
        } else {
            _state.setExternalCapacitorCharge(0);
        }
    }

    private void updateExternalCapacitorMax() {
        var item = _eneregyInv.getStackInSlot(0);
        if (item != null && !item.isEmpty() && Platform.isChargeable(item)) {
            var energyCell = (IAEItemPowerStorage) item.getItem();
            var maxPower = energyCell.getAEMaxPower(item);
            _state.setExternalCapacitorMax(maxPower);
        } else {
            _state.setExternalCapacitorMax(0);
        }
    }

    private void chargeEnergyCell(double amount) {
        var item = _eneregyInv.getStackInSlot(0);
        if (item != null && !item.isEmpty() && Platform.isChargeable(item)) {
            var energyCell = (IAEItemPowerStorage) item.getItem();
            energyCell.injectAEPower(item, amount, Actionable.MODULATE);
            updateExternalCapacitorCharge();
        }
    }

    private boolean isCapacitorFull() {
        return isInternalCapacitorFull() && isExternalCapacitorFull();
    }

    private boolean isInternalCapacitorFull() {
        return _state.getInternalCapacitorCharge() >= _state.getInternalCapacitorMax();
    }

    private boolean isExternalCapacitorFull() {
        return _state.getExternalCapacitorCharge() >= _state.getExternalCapacitorMax();
    }

    public void markForSave() {
        getHost().markForSave();
    }

    @Override
    protected void onSettingChanged(IConfigManager manager, Setting<?> setting) {
        super.onSettingChanged(manager, setting);
        logger.info("Setting changed: {}: {}", setting.getName(), setting.getValue(manager));
        updateRedstoneState();

        if (isInPulseMode()) {
            _lastRedstoneState = getHost().hasRedstone();
        }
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
            logger.info("Singularity inventory changed: {}", getTeleporterId());
            _state.setFrequency(TeleporterCapability.frequencyFromSingularity(getTeleporterSingularity()));

            var pad = cap.getTeleporterPad(getTeleporterId());
            logger.info("Updating teleporter pad: {}", pad);
            if (pad != null) {
                pad.updateFrequency();
            }
        });
    }

    private void handleEnergyInvetoryChange() {
        logger.info("Energy inventory changed: {}", _eneregyInv.getStackInSlot(0));
        updateExternalCapacitorCharge();
        updateExternalCapacitorMax();
    }

    private void handleStorageInvetoryChange() {
        logger.info("Storage inventory changed: {}", _storageInv.getStackInSlot(0));
    }

    @Override
    protected int getUpgradeSlots() {
        return 5;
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
    public RedstoneMode getRSMode() {
        return getConfigManager().getSetting(AEQSettings.TELEPORTER_SEND_MODE);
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

        if (reason == IGridNodeListener.State.CHANNEL || reason == IGridNodeListener.State.POWER) {
            if (isGridReady()) {
                connectTeleporter();
            } else {
                disconnectTeleporter();
            }
        }

        if (updated) {
            logger.info("Grid state changed: online={}, active={}, powered={}", _isGridOnline, _isGidActive,
                    _isGidPowered);
            if (isGridReady()) {
                alertDevice();
            }
            getHost().markForUpdate();
        }
    }

    public void disconnectTeleporter() {
        getTeleporterPadCapability().ifPresent(cap -> {
            cap.onDisconnected(getTeleporterId());
            _state.setOnline(false);
            saveChanges();
        });
    }

    public void connectTeleporter() {
        getTeleporterPadCapability().ifPresent(cap -> {
            if (isGridReady()) {
                _state.setOnline(true);
                _state.setFrequency(TeleporterCapability.frequencyFromSingularity(getTeleporterSingularity()));
                _state.setCanRecieveEntity(canRecieveEntity());
                _state.setCanSendEntity(canSendEntity());
                _state.setCanRecieveSpace(canRecieveSpace());
                _state.setCanSendSpace(canSendSpace());
                _state.setSendMode(getTeleporterSendMode());
                _state.setRecieveMode(getTeleporterRecieveMode());
                _state.setRange(getTeleporterScanRange());
                _state.setSide(getSide());
                _state.setDimensionId(getLevel().dimension().location().toString());
                _state.setPosition(getBlockEntity().getBlockPos());
                _state.setMode(getTeleporterMode());
                _state.setPosition(getBlockEntity().getBlockPos());
                cap.onConnected(this);
                saveChanges();
            }
        });
    }

    private boolean isGridReady() {
        return _isGridOnline && _isGidActive && _isGidPowered;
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
        MenuOpener.open(getMenuType(), player, MenuLocators.forPart(this));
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
        // AEQMod.logger.info("Ticking: {} - {}", isCapacitorFull());
        if (!isCapacitorFull()) {
            if (!_isCharging) {
                _isCharging = true;
                tickRate = TickRateModulation.URGENT;
            } else {
                var energyService = grid.getEnergyService();
                var currentPower = _state.getInternalCapacitorCharge();
                var maxPower = _state.getInternalCapacitorMax();
                if (currentPower < maxPower) {
                    var requiredPower = maxPower - currentPower;
                    var powerRequest = energyService.extractAEPower(
                            Math.min(_state.getInternalCapacitorRate() * ticksElapsed, requiredPower),
                            Actionable.MODULATE, PowerMultiplier.ONE);
                    if (powerRequest > 0) {
                        _state.setInternalCapacitorCharge(_state.getInternalCapacitorCharge() + powerRequest);
                        saveChanges();
                    }
                }

                maxPower = _state.getExternalCapacitorMax();
                if (maxPower > 0) {
                    currentPower = _state.getExternalCapacitorCharge();
                    if (currentPower < maxPower) {
                        var requiredPower = maxPower - currentPower;
                        var powerRequest = energyService.extractAEPower(
                                Math.min(_state.getExternalCapacitorRate() * ticksElapsed, requiredPower),
                                Actionable.MODULATE, PowerMultiplier.ONE);
                        if (powerRequest > 0) {
                            chargeEnergyCell(powerRequest);
                        }
                    }
                }
                if (!isCapacitorFull()) {
                    tickRate = TickRateModulation.URGENT;
                }
            }
        } else {
            _isCharging = false;
        }
        return tickRate;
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
        data.put("state", _state.serializeNBT());
    }

    public void readFromNBT(CompoundTag data) {
        logger.info("!!! Reading from NBT");
        _isLoading = true;
        try {
            super.readFromNBT(data);
            _singularityInv.readFromNBT(data, "singularityInv");
            _eneregyInv.readFromNBT(data, "energyInv");
            _storageInv.readFromNBT(data, "storageInv");
            _state = new TeleporterState(data.getCompound("state"));
            initializeTeleporterState();
        } finally {
            _isLoading = false;
        }
    }

    private void initializeTeleporterState() {
        getTeleporterPadCapability().ifPresent(cap -> {
            if (this._state == null) {
                _state = new TeleporterState();
            }
            _state.setFrequency(TeleporterCapability.frequencyFromSingularity(getTeleporterSingularity()));
        });
    }

    private LazyOptional<TeleporterCapability> getTeleporterPadCapability() {
        Level level = getLevel();
        if (level != null) {
            return level.getCapability(InitTeleporterCapability.TELEPORTER_PAD_CAPABILITY);
        }
        return LazyOptional.empty();
    }

    @Override
    public long getTeleporterId() {
        return _state.getId();
    }

    public TeleporterMode getTeleporterMode() {
        var stack = getStorageInv().getStackInSlot(0);
        if (AEItems.SPATIAL_2_CELL_COMPONENT.isSameAs(stack) || AEItems.SPATIAL_16_CELL_COMPONENT.isSameAs(stack)
                || AEItems.SPATIAL_128_CELL_COMPONENT.isSameAs(stack)) {
            return TeleporterMode.SPACIAL;
        } else if (AEItems.CELL_COMPONENT_1K.isSameAs(stack) || AEItems.CELL_COMPONENT_4K.isSameAs(stack)
                || AEItems.CELL_COMPONENT_16K.isSameAs(stack) || AEItems.CELL_COMPONENT_64K.isSameAs(stack)
                || AEItems.CELL_COMPONENT_256K.isSameAs(stack)) {
            return TeleporterMode.ENTITY;
        } else {
            return TeleporterMode.RECIEVE_ENTITY;
        }
    }

    public int getTeleporterScanRange() {
        var stack = getStorageInv().getStackInSlot(0);
        if (AEItems.CELL_COMPONENT_4K.isSameAs(stack) || AEItems.SPATIAL_16_CELL_COMPONENT.isSameAs(stack)) {
            return 2;
        }

        if (AEItems.CELL_COMPONENT_16K.isSameAs(stack) || AEItems.SPATIAL_128_CELL_COMPONENT.isSameAs(stack)) {
            return 3;
        }

        if (AEItems.CELL_COMPONENT_64K.isSameAs(stack)) {
            return 4;
        }

        if (AEItems.CELL_COMPONENT_256K.isSameAs(stack)) {
            return 5;
        }
        return 1;
    }

    public boolean canRecieveEntity() {
        switch (getTeleporterRecieveMode()) {
            case IGNORE:
                return true;
            case LOW_SIGNAL:
                return !_lastRedstoneState;
            case HIGH_SIGNAL:
                return _lastRedstoneState;
            default:
                return false;
        }
    }

    public boolean canSendEntity() {
        switch (getTeleporterSendMode()) {
            case IGNORE:
                return true;
            case LOW_SIGNAL:
                return !_lastRedstoneState;
            case HIGH_SIGNAL:
            case SIGNAL_PULSE:
                return _lastRedstoneState;
            default:
                return false;
        }
    }

    public boolean canRecieveSpace() {
        if (getTeleporterMode() != TeleporterMode.SPACIAL) {
            return false;
        }
        switch (getTeleporterRecieveMode()) {
            case IGNORE:
                return true;
            case LOW_SIGNAL:
                return !_lastRedstoneState;
            case HIGH_SIGNAL:
                return _lastRedstoneState;
            default:
                return false;
        }
    }

    public boolean canSendSpace() {
        if (getTeleporterMode() != TeleporterMode.SPACIAL) {
            return false;
        }
        switch (getTeleporterSendMode()) {
            case IGNORE:
                return true;
            case LOW_SIGNAL:
                return !_lastRedstoneState;
            case HIGH_SIGNAL:
            case SIGNAL_PULSE:
                return _lastRedstoneState;
            default:
                return false;
        }
    }

    public RedstoneMode getTeleporterSendMode() {
        return getConfigManager().getSetting(AEQSettings.TELEPORTER_SEND_MODE);
    }

    public RedstoneMode getTeleporterRecieveMode() {
        return getConfigManager().getSetting(AEQSettings.TELEPORTER_RECIEVE_MODE);
    }

    public ItemStack getTeleporterSingularity() {
        return _singularityInv.getStackInSlot(0);
    }

    @Override
    public void onTeleporterLinkUpdated(@Nullable TeleporterSide other) {
        this._state.setLinkStatus(getTeleporterLinkStatus());
    }

    public LinkStatus getTeleporterLinkStatus() {
        return getTeleporterPadCapability()
                .map(cap -> {
                    var a = cap.getTeleporterPad(getTeleporterId()) == null ? LinkStatus.EMPTY
                            : cap.getTeleporterPad(getTeleporterId()).getLinkStatus();

                    // logger.info("Link status: {} - {}", getTeleporterId(),
                    // cap.getTeleporterPad(getTeleporterId()) == null ? "" :
                    // cap.getTeleporterPad(getTeleporterId()).getLinkStatus());
                    return a;

                })
                .orElse(LinkStatus.EMPTY);
    }

    public TeleporterSide getOtherSideTeleporterPad() {
        return getTeleporterPadCapability()
                .filter(cap -> cap.getTeleporterPad(getTeleporterId()) != null)
                .map(cap -> cap.getTeleporterPad(getTeleporterId()).getOtherSide())
                .orElse(null);
    }

    public ITeleporterPad getOtherSideTeleporterPadImpl() {
        var other = getOtherSideTeleporterPad();
        return other == null ? null : other.getPad();
    }

    private static class EntangledSingularityFilter implements IAEItemFilter {
        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return TeleporterCapability.frequencyFromSingularity(stack) != 0;
        }
    }

    private static class EnegyCellFilter implements IAEItemFilter {
        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return AEBlocks.ENERGY_CELL.isSameAs(stack) || AEBlocks.DENSE_ENERGY_CELL.isSameAs(stack);
        }
    }

    @Override
    public TeleporterState getTeleporterState() {
        return _state;
    }

    @Override
    public ItemStack getTeleporterStorageCell() {
        return _storageInv.getStackInSlot(0);
    }

    @Override
    public ItemStack getTeleporterEnergyCell() {
        return _eneregyInv.getStackInSlot(0);
    }

    // @Override
    // public TeleporterStatePacket getTeleporterData() {
    // return new TeleporterStatePacket(
    // getTeleporterId(),
    // _frequency,
    // getLevel().dimension().location().toString(),
    // getBlockEntity().getBlockPos(),
    // getSide(),
    // getTeleporterMode(),
    // getTeleporterScanRange(),
    // canRecieveEntity(),
    // canSendEntity(),
    // canRecieveSpace(),
    // canSendSpace(),
    // getTeleporterSendMode(),
    // getTeleporterRecieveMode(),
    // getTeleporterLinkStatus(),
    // _internalCapacitorCharge,
    // _internalCapacitorMax,
    // _internalCapacitorRate);
    // }

}
