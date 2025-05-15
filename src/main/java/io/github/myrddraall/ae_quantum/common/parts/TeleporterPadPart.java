package io.github.myrddraall.ae_quantum.common.parts;

import java.util.List;

import javax.annotation.Nullable;

import org.jetbrains.annotations.MustBeInvokedByOverriders;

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
import appeng.items.tools.MemoryCardItem;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import appeng.parts.PartModel;
import appeng.parts.automation.UpgradeablePart;
import appeng.util.CustomNameUtil;
import appeng.util.Platform;
import appeng.util.SettingsFrom;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.InternalInventoryHost;
import appeng.util.inv.filter.IAEItemFilter;
import io.github.myrddraall.ae_quantum.AEQMod;
import io.github.myrddraall.ae_quantum.client.gui.menus.TestPartMenu;
import io.github.myrddraall.ae_quantum.common.config.AEQSettings;
import io.github.myrddraall.ae_quantum.common.data.teleporter.ITeleporterEntity;
import io.github.myrddraall.ae_quantum.common.data.teleporter.InitTeleporterCapability;
import io.github.myrddraall.ae_quantum.common.data.teleporter.TeleporterLink.LinkMode;
import io.github.myrddraall.ae_quantum.common.data.teleporter.TeleporterMode;
import io.github.myrddraall.ae_quantum.common.data.teleporter.TeleporterState;
import io.github.myrddraall.ae_quantum.common.data.teleporter.Teleporters;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.LazyOptional;

public class TeleporterPadPart extends UpgradeablePart
        implements ITeleporterEntity, InternalInventoryHost, IGridTickable {
    protected static final double CREATIVE_CAP_MAX = 1000000000.0;

    @PartModels
    private static final IPartModel MODELS = new PartModel(AppEng.makeId("part/energy_acceptor"));
    private final TickRates _tickRates = TickRates.Charger;

    private long _teleporterId = 0;
    private boolean _connected = false;
    private boolean _isLoading = false;
    private boolean _isGridOnline = false;
    private boolean _isGidActive = false;
    private boolean _isGidPowered = false;
    private boolean _isCharging = false;
    private boolean _setChangedQueued = false;
    private boolean _rs = false;
    private boolean _hasPendingRedstonePulse = false;
    private TeleporterState _state;

    private final AppEngInternalInventory _singularityInv = new AppEngInternalInventory(this, 1, 1);
    private final AppEngInternalInventory _eneregyInv = new AppEngInternalInventory(this, 1, 1);
    private final AppEngInternalInventory _modeInv = new AppEngInternalInventory(this, 1, 1);

    public TeleporterPadPart(IPartItem<?> partItem) {
        super(partItem);
        _singularityInv.setFilter(new EntangledSingularityFilter());
        _eneregyInv.setFilter(new EnegyCellFilter());
        _modeInv.setFilter(new StorageCompomemtFilter());

        getConfigManager().registerSetting(AEQSettings.TELEPORTER_RECIEVE_MODE, RedstoneMode.IGNORE);
        getConfigManager().registerSetting(AEQSettings.TELEPORTER_SEND_MODE, RedstoneMode.IGNORE);

        getMainNode()
                .setFlags(GridFlags.REQUIRE_CHANNEL)
                .setIdlePowerUsage(1.0)
                .addService(IGridTickable.class, this);
    }

    @Override
    public List<Entity> scan() {
        return getTeleporterCapability().map(cap -> {
            var aoe = cap.calculateAreaOfEffect((ServerLevel) getLevel(), _state.getPosition(), _state.getSide(),
                    _state.getRange());
            return getLevel().getEntities(null, aoe);
        }).orElse(List.of());
    }

    @Override
    public void onTeleported(double energyCost, LinkMode mode) {
        useCapacitor(energyCost);
    }

    @Override
    protected final void onMainNodeStateChanged(IGridNodeListener.State reason) {
        super.onMainNodeStateChanged(reason);
        var updated = false;

        var currentDeviceOnline = isDeviceOnline();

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
        AEQMod.logger.info("Grid state changed: " + reason);

        if (updated) {
            if (currentDeviceOnline != isDeviceOnline()) {
                if (isDeviceOnline()) {
                    alertDevice();
                }
                updateTeleporterConnection();
            }
            markForUpdate();
        }
    }

    private boolean isDeviceOnline() {
        return _isGridOnline && _isGidActive && _isGidPowered;
    }

    private boolean isTeleporterOnline() {
        return isDeviceOnline() && _state != null && _state.getFrequency() > 0;
    }

    private void alertDevice() {
        getMainNode().ifPresent((grid, node) -> {
            grid.getTickManager().alertDevice(node);
        });
    }

    private void sleepDevice() {
        getMainNode().ifPresent((grid, node) -> {
            grid.getTickManager().sleepDevice(node);
        });
    }

    private void updateTeleporterConnection() {
        getTeleporterCapability().ifPresent(cap -> {
            var online = isDeviceOnline();
            if (_state == null && online) {
                if (_teleporterId == 0) {
                    _state = new TeleporterState();
                    _teleporterId = _state.getId();
                    _state.setRedstoneState(_rs);
                    _state.setPendingRedstonePulse(_hasPendingRedstonePulse);
                    _state.setFrequency(TeleporterState.frequencyFromSingularity(getTeleporterSingularity()));
                } else if (_state == null) {
                    _state = new TeleporterState(_teleporterId);
                    _state.setRedstoneState(_rs);
                    _state.setPendingRedstonePulse(_hasPendingRedstonePulse);
                    _state.setFrequency(TeleporterState.frequencyFromSingularity(getTeleporterSingularity()));
                }
            }
            if (_state != null) {
                updateTeleporterState();
                if (!_connected && isTeleporterOnline()) {

                    connectTeleporter();
                } else if (_connected && !isTeleporterOnline()) {

                    disconnectTeleporter();
                }
            }
        });
    }

    private void updateTeleporterState() {
        if (_state == null) {
            return;
        }
        _state.setSide(getSide());
        _state.setDimensionId(getLevel().dimension().location().toString());
        _state.setPosition(getBlockEntity().getBlockPos());
        _state.setOnline(isTeleporterOnline());
        _state.setMode(getTeleporterMode());
        _state.setSendMode(getTeleporterSendMode());
        _state.setRecieveMode(getTeleporterRecieveMode());
        _state.setRange(getTeleporterScanRange());

        _state.setEnergyUpgrades(getInstalledUpgrades(AEItems.ENERGY_CARD));
        _state.setCooldownUpgrades(getInstalledUpgrades(AEItems.SPEED_CARD));

        _state.setCanRecieveEntity(canRecieveEntity());
        _state.setCanSendEntity(canSendEntity());
        _state.setCanRecieveSpace(canRecieveSpace());
        _state.setCanSendSpace(canSendSpace());

        _state.setRedstoneState(getHost().hasRedstone());
        updateExternalCapacitorCharge();
        updateExternalCapacitorMax();
    }

    private void connectTeleporter() {
        getTeleporterCapability().ifPresent(cap -> {
            AEQMod.logger.info("Teleporter {} has come online.", _teleporterId);
            _connected = true;
            cap.connect(_state);
        });
    }

    private void disconnectTeleporter() {
        getTeleporterCapability().ifPresent(cap -> {
            AEQMod.logger.info("Teleporter {} has gone offline.", _teleporterId);
            cap.disconnect(_state);
            _connected = false;
        });

    }

    public int getTeleporterScanRange() {
        var stack = _modeInv.getStackInSlot(0);
        if (AEItems.CELL_COMPONENT_4K.isSameAs(stack) || AEItems.SPATIAL_16_CELL_COMPONENT.isSameAs(stack)) {
            return 3;
        }

        if (AEItems.CELL_COMPONENT_16K.isSameAs(stack) || AEItems.SPATIAL_128_CELL_COMPONENT.isSameAs(stack)) {
            return 5;
        }

        if (AEItems.CELL_COMPONENT_64K.isSameAs(stack)) {
            return 7;
        }

        if (AEItems.CELL_COMPONENT_256K.isSameAs(stack)) {
            return 9;
        }
        return 1;
    }

    private TeleporterMode getTeleporterMode() {
        var stack = _modeInv.getStackInSlot(0);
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

    public boolean canRecieveEntity() {
        return true;
    }

    public boolean canSendEntity() {
        return getTeleporterMode() == TeleporterMode.ENTITY || getTeleporterMode() == TeleporterMode.SPATIAL;
    }

    public boolean canRecieveSpace() {
        return getTeleporterMode() == TeleporterMode.SPATIAL;
    }

    public boolean canSendSpace() {
        return getTeleporterMode() == TeleporterMode.SPATIAL;
    }

    public RedstoneMode getTeleporterSendMode() {
        return getConfigManager().getSetting(AEQSettings.TELEPORTER_SEND_MODE);
    }

    public RedstoneMode getTeleporterRecieveMode() {
        return getConfigManager().getSetting(AEQSettings.TELEPORTER_RECIEVE_MODE);
    }

    @Override
    public void addAdditionalDrops(List<ItemStack> drops, boolean wrenched) {
        super.addAdditionalDrops(drops, wrenched);
        drops.add(_singularityInv.getStackInSlot(0));
        drops.add(_eneregyInv.getStackInSlot(0));
        drops.add(_modeInv.getStackInSlot(0));
    }

    private void markForUpdate() {
        getHost().markForUpdate();
    }

    @Override
    public void addToWorld() {
        super.addToWorld();
        if (_state == null) {
            _rs = getHost().hasRedstone();

        } else {
            _state.setRedstoneState(getHost().hasRedstone());
        }
        if (_hasPendingRedstonePulse) {
            alertDevice();
        }
    }

    @Override
    public void removeFromWorld() {
        if (getLevel().isLoaded(getBlockEntity().getBlockPos())) {
            disconnectTeleporter();
        }
        super.removeFromWorld();
        this.useStandardMemoryCard();
    }

    @Override
    protected void onSettingChanged(IConfigManager manager, Setting<?> setting) {
        super.onSettingChanged(manager, setting);
        updateRedstoneState();
        if (_state != null) {
            _state.setSendMode(getSendMode());
            _state.setRecieveMode(getRecieveMode());

            if (isInPulseMode()) {
                _state.setRedstoneState(getHost().hasRedstone());
            }
        }
    }

    @Override
    public void onNeighborChanged(BlockGetter level, BlockPos pos, BlockPos neighbor) {
        updateRedstoneState();
    }

    @Override
    public void onChangeInventory(InternalInventory inv, int arg1) {
        if (inv == _singularityInv) {
            handleSingularityInvetoryChange();
            saveChanges();
            markForUpdate();
        }
        if (inv == _eneregyInv) {
            handleEnergyInvetoryChange();
            saveChanges();
            markForUpdate();
        }
        if (inv == _modeInv) {
            handleStorageInvetoryChange();
            saveChanges();
            markForUpdate();
        }
    }

    private void handleSingularityInvetoryChange() {
        AEQMod.logger.info("Singularity inventory changed: {}", _teleporterId);
        _state.setFrequency(TeleporterState.frequencyFromSingularity(getTeleporterSingularity()));
        updateTeleporterConnection();
    }

    private void handleEnergyInvetoryChange() {
        AEQMod.logger.info("Energy inventory changed: {}", _eneregyInv.getStackInSlot(0));
        updateExternalCapacitorCharge();
        updateExternalCapacitorMax();
        if (!isCapacitorFull()) {
            alertDevice();
        } else {
            sleepDevice();
        }
        updateTeleporterState();
    }

    private void handleStorageInvetoryChange() {
        AEQMod.logger.info("Storage inventory changed: {}", _modeInv.getStackInSlot(0));
        updateTeleporterState();
    }

    public ItemStack getTeleporterSingularity() {
        return _singularityInv.getStackInSlot(0);
    }

    @Override
    public ItemStack getTeleporterModeUpgrade() {
        return _modeInv.getStackInSlot(0);
    }

    @Override
    public ItemStack getTeleporterEnergyStorageUpgrade() {
        return _eneregyInv.getStackInSlot(0);
    }

    public InternalInventory getTeleporterSingularityInventory() {
        return _singularityInv;
    }

    public InternalInventory getTeleporterModeUpgradeInventory() {
        return _modeInv;
    }

    public InternalInventory getTeleporterEnergyUpgradeInventory() {
        return _eneregyInv;
    }

    private boolean isCapacitorFull() {
        return isInternalCapacitorFull() && isExternalCapacitorFull();
    }

    private boolean isInternalCapacitorFull() {
        return isCreateEnergyCell() || _state.getInternalCapacitorCharge() >= _state.getInternalCapacitorMax();
    }

    private boolean isExternalCapacitorFull() {
        return isCreateEnergyCell() || _state.getExternalCapacitorCharge() >= _state.getExternalCapacitorMax();
    }

    private boolean isCreateEnergyCell() {
        var item = _eneregyInv.getStackInSlot(0);
        return AEBlocks.CREATIVE_ENERGY_CELL.isSameAs(item);
    }

    @Override
    public TeleporterState getTeleporterState() {
        return _state;
    }

    @Override
    public LazyOptional<Teleporters> getTeleporterCapability() {
        Level level = getLevel();
        if (level != null) {
            return level.getCapability(InitTeleporterCapability.TELEPORTER_CAPABILITY);
        }
        return LazyOptional.empty();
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
    public void getBoxes(IPartCollisionHelper bch) {
        bch.addBox(2, 2, 14, 14, 14, 16);
        bch.addBox(4, 4, 12, 12, 12, 14);
    }

    private static class EntangledSingularityFilter implements IAEItemFilter {
        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return TeleporterState.frequencyFromSingularity(stack) != 0;
        }
    }

    private static class EnegyCellFilter implements IAEItemFilter {
        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return AEBlocks.ENERGY_CELL.isSameAs(stack) || AEBlocks.DENSE_ENERGY_CELL.isSameAs(stack)
                    || AEBlocks.CREATIVE_ENERGY_CELL.isSameAs(stack);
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

    @Override
    public TickingRequest getTickingRequest(IGridNode arg0) {
        return new TickingRequest(_tickRates.getMin(), _tickRates.getMax(), isSleeping(), true);
    }

    @Override
    protected boolean isSleeping() {
        if (isInPulseMode() && _state.hasPendingRedstonePulse()) {
            return false;
        } else {
            return super.isSleeping();
        }
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode gridNode, int ticksElapsed) {
        if (!isDeviceOnline() || isCapacitorFull()) {
            return TickRateModulation.SLEEP;
        }

        if (!_isCharging) {
            _isCharging = true;
        } else {
            chargeCapacitor(gridNode, ticksElapsed);
            if (isCapacitorFull()) {
                return TickRateModulation.SLEEP;
            }
        }
        return TickRateModulation.URGENT;
    }

    private void chargeCapacitor(IGridNode gridNode, int ticksElapsed) {
        if (isCreateEnergyCell()) {
            _state.setInternalCapacitorCharge(_state.getInternalCapacitorMax());
            return;
        }
        var grid = gridNode.getGrid();
        var energyService = grid.getEnergyService();
        var currentPower = _state.getInternalCapacitorCharge();
        var maxPower = _state.getInternalCapacitorMax();
        if (currentPower < maxPower) {
            var requiredPower = maxPower - currentPower;
            var powerRequest = energyService.extractAEPower(
                    Math.min(_state.getCapacitorChargeRate() * ticksElapsed, requiredPower),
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
                        Math.min(_state.getCapacitorChargeRate() * ticksElapsed, requiredPower),
                        Actionable.MODULATE, PowerMultiplier.ONE);
                if (powerRequest > 0) {
                    chargeEnergyCell(powerRequest);
                }
            }
        }

    }

    private void chargeEnergyCell(double amount) {
        if (_state == null) {
            return;
        }
        var item = _eneregyInv.getStackInSlot(0);
        if (isCreateEnergyCell()) {
            return;
        }
        if (item != null && !item.isEmpty() && Platform.isChargeable(item)) {
            var energyCell = (IAEItemPowerStorage) item.getItem();
            energyCell.injectAEPower(item, amount, Actionable.MODULATE);
            updateExternalCapacitorCharge();
        }
    }

    private void updateExternalCapacitorCharge() {
        if (_state == null) {
            return;
        }
        var item = _eneregyInv.getStackInSlot(0);
        if (isCreateEnergyCell()) {
            _state.setExternalCapacitorCharge(CREATIVE_CAP_MAX);

        } else if (item != null && !item.isEmpty() && Platform.isChargeable(item)) {
            var energyCell = (IAEItemPowerStorage) item.getItem();
            var currentPower = energyCell.getAECurrentPower(item);
            _state.setExternalCapacitorCharge(currentPower);
        } else {
            _state.setExternalCapacitorCharge(0);
        }
    }

    private void updateExternalCapacitorMax() {
        if (_state == null) {
            return;
        }
        var item = _eneregyInv.getStackInSlot(0);
        if (isCreateEnergyCell()) {
            _state.setExternalCapacitorMax(CREATIVE_CAP_MAX);
        } else if (item != null && !item.isEmpty() && Platform.isChargeable(item)) {
            var energyCell = (IAEItemPowerStorage) item.getItem();
            var maxPower = energyCell.getAEMaxPower(item);
            _state.setExternalCapacitorMax(maxPower);
        } else {
            _state.setExternalCapacitorMax(0);
        }
    }

    private void useCapacitor(double amount) {
        if (isCreateEnergyCell() || _state == null) {
            return;
        }
        var currentPower = _state.getExternalCapacitorCharge();
        var removePower = Math.min(currentPower, amount);
        if (removePower > 0) {
            var item = _eneregyInv.getStackInSlot(0);
            if (item != null && !item.isEmpty() && Platform.isChargeable(item)) {
                var energyCell = (IAEItemPowerStorage) item.getItem();
                removePower = energyCell.extractAEPower(item, removePower, Actionable.MODULATE);
                var remaining = energyCell.getAECurrentPower(item);
                _state.setExternalCapacitorCharge(remaining);
                amount -= removePower;
            }
        }
        if (amount > 0) {
            currentPower = _state.getInternalCapacitorCharge();
            removePower = Math.min(currentPower, amount);
            if (removePower > 0) {
                _state.setInternalCapacitorCharge(currentPower - removePower);
                amount -= removePower;
                saveChanges();
            }
        }
        if (!this.isCapacitorFull() && this.isDeviceOnline()) {
            alertDevice();
        }
    }

    public RedstoneMode getSendMode() {
        return getConfigManager().getSetting(AEQSettings.TELEPORTER_SEND_MODE);
    }

    public RedstoneMode getRecieveMode() {
        return getConfigManager().getSetting(AEQSettings.TELEPORTER_RECIEVE_MODE);
    }

    private boolean isInPulseMode() {
        return getSendMode() == RedstoneMode.SIGNAL_PULSE;
    }

    private void updateRedstoneState() {
        var redstoneState = getHost().hasRedstone();

        if (isInPulseMode()) {
            var lastRedstoneState = _rs;
            if (redstoneState != lastRedstoneState) {
                if (redstoneState && !_hasPendingRedstonePulse) {
                    _hasPendingRedstonePulse = true;
                    if (_state != null) {
                        _state.setPendingRedstonePulse(true);
                    }
                    alertDevice();
                }
            }
        } else {
            _hasPendingRedstonePulse = false;
            if (_state != null) {
                _state.setPendingRedstonePulse(false);
            }
        }
        _rs = redstoneState;
        if (_state != null) {
            _state.setRedstoneState(redstoneState);

        }
    }

    @Override
    protected int getUpgradeSlots() {
        return 5;
    }

    @Override
    public void upgradesChanged() {
        updateRedstoneState();
        updateTeleporterState();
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

    @Override
    public void readFromNBT(CompoundTag data) {
        try {
            _isLoading = true;
            super.readFromNBT(data);
            _teleporterId = data.getLong("teleporterId");
            _singularityInv.readFromNBT(data, "singularityInv");
            _eneregyInv.readFromNBT(data, "energyInv");
            _modeInv.readFromNBT(data, "storageInv");
        } finally {
            _isLoading = false;
        }
    }

    @Override
    public void writeToNBT(CompoundTag data) {
        super.writeToNBT(data);
        data.putLong("teleporterId", _teleporterId);
        _singularityInv.writeToNBT(data, "singularityInv");
        _eneregyInv.writeToNBT(data, "energyInv");
        _modeInv.writeToNBT(data, "storageInv");
    }

    @Override
    public void importSettings(SettingsFrom mode, CompoundTag input, @Nullable Player player) {
        super.importSettings(mode, input, player);
        if (mode == SettingsFrom.MEMORY_CARD) {
            if (player == null) {
                return;
            }

            var item = _eneregyInv.extractItem(0, 1, false);
            if (item != null && !item.isEmpty()) {
                player.addItem(item);
            }

            var energy = ItemStack.of(input.getCompound("energyInv"));
            if (energy != null) {
                if (player.isCreative()) {
                    _eneregyInv.insertItem(0, energy, false);
                } else {
                    var slot = player.getInventory().findSlotMatchingItem(energy);
                    if (slot != -1) {
                        var stack = player.getInventory().removeItem(slot, 1);
                        _eneregyInv.insertItem(0, stack, false);
                    }
                }
            }

            item = _modeInv.extractItem(0, 1, false);
            if (item != null && !item.isEmpty()) {
                player.addItem(item);
            }
            var modeStack = ItemStack.of(input.getCompound("storageInv"));
            if (modeStack != null) {
                if (player.isCreative()) {
                    _modeInv.insertItem(0, modeStack, false);
                } else {
                    var slot = player.getInventory().findSlotMatchingItem(modeStack);
                    if (slot != -1) {
                        var stack = player.getInventory().removeItem(slot, 1);
                        _modeInv.insertItem(0, stack, false);
                    }
                }
            }

        }
    }

    @Override
    public void exportSettings(SettingsFrom mode, CompoundTag output) {
        super.exportSettings(mode, output);
        if (mode == SettingsFrom.MEMORY_CARD) {
            output.put("singularityInv", _singularityInv.getStackInSlot(0).serializeNBT());
            output.put("energyInv", _eneregyInv.getStackInSlot(0).serializeNBT());
            output.put("storageInv", _modeInv.getStackInSlot(0).serializeNBT());
        }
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

}
