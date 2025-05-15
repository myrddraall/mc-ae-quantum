// package io.github.myrddraall.ae_quantum.common.parts.old;

// import java.util.List;

// import org.slf4j.Logger;

// import com.mojang.logging.LogUtils;

// import appeng.api.config.Actionable;
// import appeng.api.config.PowerMultiplier;
// import appeng.api.config.RedstoneMode;
// import appeng.api.config.Setting;
// import appeng.api.implementations.items.IAEItemPowerStorage;
// import appeng.api.inventories.InternalInventory;
// import appeng.api.networking.GridFlags;
// import appeng.api.networking.IGridNode;
// import appeng.api.networking.IGridNodeListener;
// import appeng.api.networking.ticking.IGridTickable;
// import appeng.api.networking.ticking.TickRateModulation;
// import appeng.api.networking.ticking.TickingRequest;
// import appeng.api.parts.IPartCollisionHelper;
// import appeng.api.parts.IPartItem;
// import appeng.api.parts.IPartModel;
// import appeng.api.util.AECableType;
// import appeng.api.util.IConfigManager;
// import appeng.core.AppEng;
// import appeng.core.definitions.AEBlocks;
// import appeng.core.definitions.AEItems;
// import appeng.core.settings.TickRates;
// import appeng.hooks.ticking.TickHandler;
// import appeng.items.parts.PartModels;
// import appeng.menu.MenuOpener;
// import appeng.menu.locator.MenuLocators;
// import appeng.parts.PartModel;
// import appeng.parts.automation.UpgradeablePart;
// import appeng.util.Platform;
// import appeng.util.inv.AppEngInternalInventory;
// import appeng.util.inv.InternalInventoryHost;
// import appeng.util.inv.filter.IAEItemFilter;
// import io.github.myrddraall.ae_quantum.AEQMod;
// import io.github.myrddraall.ae_quantum.client.gui.menus.TestPartMenu;
// import io.github.myrddraall.ae_quantum.common.config.AEQSettings;
// import io.github.myrddraall.ae_quantum.common.data.teleporter.ITeleporterEntity;
// import io.github.myrddraall.ae_quantum.common.data.teleporter.InitTeleporterCapability;
// import io.github.myrddraall.ae_quantum.common.data.teleporter.LinkStatus;
// import io.github.myrddraall.ae_quantum.common.data.teleporter.TeleporterLink.LinkMode;
// import io.github.myrddraall.ae_quantum.common.data.teleporter.TeleporterMode;
// import io.github.myrddraall.ae_quantum.common.data.teleporter.TeleporterState;
// import io.github.myrddraall.ae_quantum.common.data.teleporter.Teleporters;
// import net.minecraft.core.BlockPos;
// import net.minecraft.nbt.CompoundTag;
// import net.minecraft.server.level.ServerLevel;
// import net.minecraft.world.InteractionHand;
// import net.minecraft.world.entity.Entity;
// import net.minecraft.world.entity.player.Player;
// import net.minecraft.world.inventory.MenuType;
// import net.minecraft.world.item.ItemStack;
// import net.minecraft.world.level.BlockGetter;
// import net.minecraft.world.level.Level;
// import net.minecraft.world.level.LevelAccessor;
// import net.minecraft.world.phys.Vec3;
// import net.minecraftforge.common.util.LazyOptional;

// public class TestPart extends UpgradeablePart implements ITeleporterEntity, IGridTickable, InternalInventoryHost {

//     protected static final Logger logger = LogUtils.getLogger();
//     protected static final double CREATIVE_CAP_MAX = 1000000000.0;

//     @PartModels
//     private static final IPartModel MODELS = new PartModel(AppEng.makeId("part/energy_acceptor"));

//     private final TickRates _tickRates = TickRates.AnnihilationPlane;
//     private boolean _isLoading = false;
//     private boolean _initialized = false;
//     private boolean _setChangedQueued = false;
//     private boolean _isGridOnline = false;
//     private boolean _isGidActive = false;
//     private boolean _isGidPowered = false;
//     // private boolean _pendingRedstonePulse = false;
//     // private boolean _lastRedstoneState = false;
//     private boolean _isCharging = false;

//     private TeleporterState _state = new TeleporterState();

//     private final AppEngInternalInventory _singularityInv = new AppEngInternalInventory(this, 1, 1);
//     private final AppEngInternalInventory _eneregyInv = new AppEngInternalInventory(this, 1, 1);
//     private final AppEngInternalInventory _storageInv = new AppEngInternalInventory(this, 1, 1);

//     public TestPart(IPartItem<?> partItem) {
//         super(partItem);

//         getMainNode()
//                 .setFlags(GridFlags.REQUIRE_CHANNEL)
//                 .setIdlePowerUsage(1.0)
//                 .addService(IGridTickable.class, this);

//         getConfigManager().registerSetting(AEQSettings.TELEPORTER_RECIEVE_MODE, RedstoneMode.IGNORE);
//         getConfigManager().registerSetting(AEQSettings.TELEPORTER_SEND_MODE, RedstoneMode.IGNORE);

//         _singularityInv.setFilter(new EntangledSingularityFilter());
//         _eneregyInv.setFilter(new EnegyCellFilter());
//         _storageInv.setFilter(new StorageCompomemtFilter());
//     }

//     public BlockPos getPosition() {
//         return getBlockEntity().getBlockPos();
//     }

//     @Override
//     public void addToWorld() {
//         super.addToWorld();
//         _state.setRedstoneState(getHost().hasRedstone());
//         initializeTeleporterState();
//         if (_state.hasPendingRedstonePulse()) {
//             alertDevice();
//         }
//     }

//     @Override
//     public void removeFromWorld() {
//         AEQMod.logger.info("Remove from world: {} - {}", getTeleporterId(), _state.getFrequency());
//         if (getLevel().isLoaded(getBlockEntity().getBlockPos())) {
//             disconnectTeleporter();
//         }
//         super.removeFromWorld();
//     }

//     public AppEngInternalInventory getSingularityInv() {
//         return _singularityInv;
//     }

//     public AppEngInternalInventory getEnergyInv() {
//         return _eneregyInv;
//     }

//     public AppEngInternalInventory getStorageInv() {
//         return _storageInv;
//     }

//     private void updateExternalCapacitorCharge() {
//         var item = _eneregyInv.getStackInSlot(0);
//         if (isCreateEnergyCell()) {
//             _state.setExternalCapacitorCharge(CREATIVE_CAP_MAX);

//         } else if (item != null && !item.isEmpty() && Platform.isChargeable(item)) {
//             var energyCell = (IAEItemPowerStorage) item.getItem();
//             var currentPower = energyCell.getAECurrentPower(item);
//             _state.setExternalCapacitorCharge(currentPower);
//         } else {
//             _state.setExternalCapacitorCharge(0);
//         }
//     }

//     private void updateExternalCapacitorMax() {
//         var item = _eneregyInv.getStackInSlot(0);
//         if (isCreateEnergyCell()) {
//             _state.setExternalCapacitorMax(CREATIVE_CAP_MAX);
//         } else if (item != null && !item.isEmpty() && Platform.isChargeable(item)) {
//             var energyCell = (IAEItemPowerStorage) item.getItem();
//             var maxPower = energyCell.getAEMaxPower(item);
//             _state.setExternalCapacitorMax(maxPower);
//         } else {
//             _state.setExternalCapacitorMax(0);
//         }
//     }

//     private void chargeEnergyCell(double amount) {
//         var item = _eneregyInv.getStackInSlot(0);
//         if (isCreateEnergyCell()) {
//             return;
//         }
//         if (item != null && !item.isEmpty() && Platform.isChargeable(item)) {
//             var energyCell = (IAEItemPowerStorage) item.getItem();
//             energyCell.injectAEPower(item, amount, Actionable.MODULATE);
//             updateExternalCapacitorCharge();
//         }
//     }

//     private boolean isCapacitorFull() {
//         return isInternalCapacitorFull() && isExternalCapacitorFull();
//     }

//     private boolean isInternalCapacitorFull() {
//         return isCreateEnergyCell() || _state.getInternalCapacitorCharge() >= _state.getInternalCapacitorMax();
//     }

//     private boolean isExternalCapacitorFull() {
//         return isCreateEnergyCell() || _state.getExternalCapacitorCharge() >= _state.getExternalCapacitorMax();
//     }

//     public void markForSave() {
//         getHost().markForSave();
//     }

//     @Override
//     protected void onSettingChanged(IConfigManager manager, Setting<?> setting) {
//         super.onSettingChanged(manager, setting);
//         // logger.info("Setting changed: {}: {}", setting.getName(),
//         // setting.getValue(manager));
//         updateRedstoneState();

//         _state.setSendMode(getTeleporterSendMode());
//         _state.setRecieveMode(getTeleporterRecieveMode());

//         if (isInPulseMode()) {
//             _state.setRedstoneState(getHost().hasRedstone());
//         }
//     }

//     @Override
//     public void onChangeInventory(InternalInventory inv, int slot) {
//         if (inv == _singularityInv) {
//             handleSingularityInvetoryChange();
//             getHost().markForUpdate();
//             saveChanges();
//         }
//         if (inv == _eneregyInv) {
//             handleEnergyInvetoryChange();
//             getHost().markForUpdate();
//             if (!isCapacitorFull()) {
//                 alertDevice();
//             }
//             saveChanges();
//         }
//         if (inv == _storageInv) {
//             handleStorageInvetoryChange();
//             getHost().markForUpdate();
//             saveChanges();
//         }
//     }

//     private void handleSingularityInvetoryChange() {
//         getTeleporterCapability().ifPresent(cap -> {
//             logger.info("Singularity inventory changed: {}", getTeleporterId());
//             updateTeleporterConnection();
//         });
//     }

//     private void handleEnergyInvetoryChange() {
//         logger.info("Energy inventory changed: {}", _eneregyInv.getStackInSlot(0));
//         updateExternalCapacitorCharge();
//         updateExternalCapacitorMax();
//         updateTeleporterState();
//     }

//     private void handleStorageInvetoryChange() {
//         logger.info("Storage inventory changed: {}", _storageInv.getStackInSlot(0));
//         updateTeleporterState();
//     }

//     @Override
//     protected int getUpgradeSlots() {
//         return 5;
//     }

//     @Override
//     public void onNeighborChanged(BlockGetter level, BlockPos pos, BlockPos neighbor) {

//         updateRedstoneState();

//     }

//     @Override
//     public RedstoneMode getRSMode() {
//         return getConfigManager().getSetting(AEQSettings.TELEPORTER_SEND_MODE);
//     }

//     private boolean isInPulseMode() {
//         return getRSMode() == RedstoneMode.SIGNAL_PULSE;
//     }

//     @Override
//     public void upgradesChanged() {
//         updateState();
//         updateTeleporterState();
//     }

//     private void updateState() {
//         updateRedstoneState();
//     }

//     private void updateRedstoneState() {
//         if (isInPulseMode()) {
//             var redstoneState = getHost().hasRedstone();
//             var lastRedstoneState = _state.getRedstoneState();
//             if (redstoneState != lastRedstoneState) {
//                 if (redstoneState && !_state.hasPendingRedstonePulse()) {
//                     _state.setPendingRedstonePulse(true);
//                     alertDevice();
//                 }
//             }
//         } else {
//             _state.setPendingRedstonePulse(false);
//         }

//         // if (!isSleeping()) {
//         // wakeDevice();
//         // } else {
//         // sleepDevice();
//         // }
//         if (getLevel() != null) {
//             updateTeleporterState();
//         }
//     }

//     @Override
//     protected boolean isSleeping() {
//         if (isInPulseMode() && _state.hasPendingRedstonePulse()) {
//             return false;
//         } else {
//             return super.isSleeping();
//         }
//     }

//     @Override
//     protected final void onMainNodeStateChanged(IGridNodeListener.State reason) {
//         super.onMainNodeStateChanged(reason);

//         // logger.info("onMainNodeStateChanged: {}", reason);

//         var updated = false;

//         var currentOnline = getMainNode().isOnline();
//         if (_isGridOnline != currentOnline) {
//             _isGridOnline = currentOnline;
//             updated = true;
//         }
//         var currentActive = getMainNode().isActive();
//         if (_isGidActive != currentActive) {
//             _isGidActive = currentActive;
//             updated = true;
//         }
//         var currentPowered = getMainNode().isPowered();
//         if (_isGidPowered != currentPowered) {
//             _isGidPowered = currentPowered;
//             updated = true;
//         }

//         if (reason == IGridNodeListener.State.CHANNEL || reason == IGridNodeListener.State.POWER) {
//             updateTeleporterConnection();
//         }

//         if (updated) {
//             if (isGridReady()) {
//                 alertDevice();
//             }
//             getHost().markForUpdate();
//         }
//     }

//     public void updateTeleporterState() {
//         _state.setFrequency(TeleporterState.frequencyFromSingularity(getTeleporterSingularity()));
//         _state.setCanRecieveEntity(canRecieveEntity());
//         _state.setCanSendEntity(canSendEntity());
//         _state.setCanRecieveSpace(canRecieveSpace());
//         _state.setCanSendSpace(canSendSpace());
//         _state.setSendMode(getTeleporterSendMode());
//         _state.setRecieveMode(getTeleporterRecieveMode());
//         _state.setRange(getTeleporterScanRange());
//         _state.setSide(getSide());
//         _state.setDimensionId(getLevel().dimension().location().toString());
//         _state.setPosition(getBlockEntity().getBlockPos());
//         _state.setMode(getTeleporterMode());
//         _state.setPosition(getBlockEntity().getBlockPos());
//         _state.setOnline(isGridReady() && _state.getFrequency() != 0);
//         _state.setEnergyUpgrades(getInstalledUpgrades(AEItems.ENERGY_CARD));
//         _state.setCooldownUpgrades(getInstalledUpgrades(AEItems.SPEED_CARD));
//         _state.setRedstoneState(getHost().hasRedstone());
//         if (isCreateEnergyCell()) {
//             _state.setInternalCapacitorCharge(_state.getInternalCapacitorMax());
//         }
//         if (_state.isDirty()) {
//             saveChanges();
//         }
//     }

//     public void updateTeleporterConnection() {
//         if (isGridReady() && TeleporterState.frequencyFromSingularity(getTeleporterSingularity()) != 0) {
//             _state.setFrequency(TeleporterState.frequencyFromSingularity(getTeleporterSingularity()));
//             connectTeleporter();
//         } else {
//             disconnectTeleporter();
//         }
//         this.updateTeleporterState();
//     }

//     public void disconnectTeleporter() {
//         if (!_initialized) {
//             return;
//         }
//         getTeleporterCapability().ifPresent(cap -> {
//             logger.info("---------- Disconnect teleporter: {} - {} - online: {}", _state.getId(), _state.getFrequency(),
//                     _state.isOnline());
//             cap.disconnect(_state);
//         });
//     }

//     public void connectTeleporter() {
//         getTeleporterCapability().ifPresent(cap -> {

//             logger.info("---------- Connect teleporter: {} - {} - online: {}", _state.getId(), _state.getFrequency(),
//                     isGridReady() && TeleporterState.frequencyFromSingularity(getTeleporterSingularity()) != 0);
//             if (isGridReady() && TeleporterState.frequencyFromSingularity(getTeleporterSingularity()) != 0) {
//                 _initialized = true;
//                 cap.connect(_state);
//             }
//         });
//     }

//     private boolean isGridReady() {
//         return _isGridOnline && _isGidActive && _isGidPowered;
//     }

//     @Override
//     public void getBoxes(IPartCollisionHelper bch) {
//         bch.addBox(2, 2, 14, 14, 14, 16);
//         bch.addBox(4, 4, 12, 12, 12, 14);
//     }

//     @Override
//     public float getCableConnectionLength(AECableType cable) {
//         return 2;
//     }

//     @Override
//     public IPartModel getStaticModels() {
//         return MODELS;
//     }

//     @Override
//     public boolean onPartActivate(Player player, InteractionHand hand, Vec3 pos) {
//         if (!isClientSide()) {
//             openConfigMenu(player);
//         }
//         return true;
//     }

//     protected final void openConfigMenu(Player player) {
//         MenuOpener.open(getMenuType(), player, MenuLocators.forPart(this));
//     }

//     public MenuType<?> getMenuType() {
//         return TestPartMenu.TYPE;
//     }

//     private boolean canCharge() {
//         return isOnline() && !isCapacitorFull();
//     }

//     private boolean isLinked() {
//         return isOnline() && _state.getLinkStatus() == LinkStatus.LINKED;
//     }

//     private boolean isOnline() {
//         return isGridReady() && _state.isOnline();
//     }

//     private void chargeCapacitor(IGridNode gridNode, int ticksElapsed) {
//         if (isCreateEnergyCell()) {
//             _state.setInternalCapacitorCharge(_state.getInternalCapacitorMax());
//             return;
//         }
//         var grid = gridNode.getGrid();
//         var energyService = grid.getEnergyService();
//         var currentPower = _state.getInternalCapacitorCharge();
//         var maxPower = _state.getInternalCapacitorMax();
//         if (currentPower < maxPower) {
//             var requiredPower = maxPower - currentPower;
//             var powerRequest = energyService.extractAEPower(
//                     Math.min(_state.getCapacitorChargeRate() * ticksElapsed, requiredPower),
//                     Actionable.MODULATE, PowerMultiplier.ONE);
//             if (powerRequest > 0) {
//                 _state.setInternalCapacitorCharge(_state.getInternalCapacitorCharge() + powerRequest);
//                 saveChanges();
//             }
//         }

//         maxPower = _state.getExternalCapacitorMax();
//         if (maxPower > 0) {
//             currentPower = _state.getExternalCapacitorCharge();
//             if (currentPower < maxPower) {
//                 var requiredPower = maxPower - currentPower;
//                 var powerRequest = energyService.extractAEPower(
//                         Math.min(_state.getCapacitorChargeRate() * ticksElapsed, requiredPower),
//                         Actionable.MODULATE, PowerMultiplier.ONE);
//                 if (powerRequest > 0) {
//                     chargeEnergyCell(powerRequest);
//                 }
//             }
//         }

//     }

//     private boolean isCreateEnergyCell() {
//         var item = _eneregyInv.getStackInSlot(0);
//         return AEBlocks.CREATIVE_ENERGY_CELL.isSameAs(item);
//     }

//     private void useCapacitor(double amount) {
//         if (isCreateEnergyCell()) {
//             return;
//         }
//         var currentPower = _state.getExternalCapacitorCharge();
//         var removePower = Math.min(currentPower, amount);
//         if (removePower > 0) {
//             var item = _eneregyInv.getStackInSlot(0);
//             if (item != null && !item.isEmpty() && Platform.isChargeable(item)) {
//                 var energyCell = (IAEItemPowerStorage) item.getItem();
//                 removePower = energyCell.extractAEPower(item, removePower, Actionable.MODULATE);
//                 var remaining = energyCell.getAECurrentPower(item);
//                 _state.setExternalCapacitorCharge(remaining);
//                 amount -= removePower;
//             }
//         }
//         if (amount > 0) {
//             currentPower = _state.getInternalCapacitorCharge();
//             removePower = Math.min(currentPower, amount);
//             if (removePower > 0) {
//                 _state.setInternalCapacitorCharge(currentPower - removePower);
//                 amount -= removePower;
//                 saveChanges();
//             }
//         }
//         if (!this.isCapacitorFull() && this.canCharge()) {
//             alertDevice();
//         }
//     }

//     public List<Entity> scan() {
//         var entities = detectEntities();
//         return entities != null ? entities : List.of();
//     }

//     @Override
//     public TickingRequest getTickingRequest(IGridNode arg0) {
//         return new TickingRequest(_tickRates.getMin(), _tickRates.getMax(), isSleeping(), true);
//     }

//     @Override
//     public TickRateModulation tickingRequest(IGridNode gridNode, int ticksElapsed) {
//         if (!canCharge()) {
//             return TickRateModulation.SLEEP;
//         }
//         TickRateModulation tickRate = TickRateModulation.IDLE;

//         if (!_isCharging) {
//             _isCharging = true;
//             tickRate = TickRateModulation.URGENT;
//         } else {
//             chargeCapacitor(gridNode, ticksElapsed);
//             if (!isCapacitorFull()) {
//                 tickRate = TickRateModulation.URGENT;
//             }
//         }
//         return tickRate;
//     }

//     private void alertDevice() {
//         getMainNode().ifPresent((grid, node) -> {
//             grid.getTickManager().alertDevice(node);
//         });
//     }

//     private void wakeDevice() {
//         getMainNode().ifPresent((grid, node) -> {
//             grid.getTickManager().wakeDevice(node);
//         });
//     }

//     private void sleepDevice() {
//         getMainNode().ifPresent((grid, node) -> {
//             grid.getTickManager().sleepDevice(node);
//         });
//     }

//     private List<Entity> detectEntities() {
//         return getTeleporterCapability().map(cap -> {
//             var aoe = cap.calculateAreaOfEffect((ServerLevel) getLevel(), getPosition(), getSide(),
//                     getTeleporterScanRange());
//             // AEQMod.logger.info("Detect entities: {} - {}", getTeleporterId(), aoe);
//             return getLevel().getEntities(null, aoe);
//         }).orElse(List.of());
//     }

//     @Override
//     public void saveChanges() {
//         if (!_isLoading) {
//             var level = getLevel();
//             if (level != null) {
//                 if (level.isClientSide) {
//                     getBlockEntity().setChanged();
//                 } else {
//                     level.blockEntityChanged(getBlockEntity().getBlockPos());
//                     if (!_setChangedQueued) {
//                         TickHandler.instance().addCallable((LevelAccessor) null, this::setChangedAtEndOfTick);
//                         _setChangedQueued = true;
//                     }
//                 }
//             }
//         }
//     }

//     private Object setChangedAtEndOfTick(Level level) {
//         getBlockEntity().setChanged();
//         _setChangedQueued = false;
//         return null;
//     }

//     private static class StorageCompomemtFilter implements IAEItemFilter {
//         @Override
//         public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
//             return AEItems.SPATIAL_128_CELL_COMPONENT.isSameAs(stack)
//                     || AEItems.SPATIAL_16_CELL_COMPONENT.isSameAs(stack)
//                     || AEItems.SPATIAL_2_CELL_COMPONENT.isSameAs(stack)
//                     || AEItems.CELL_COMPONENT_256K.isSameAs(stack)
//                     || AEItems.CELL_COMPONENT_64K.isSameAs(stack)
//                     || AEItems.CELL_COMPONENT_16K.isSameAs(stack)
//                     || AEItems.CELL_COMPONENT_4K.isSameAs(stack)
//                     || AEItems.CELL_COMPONENT_1K.isSameAs(stack);
//         }
//     }

//     public void writeToNBT(CompoundTag data) {
//         super.writeToNBT(data);
//         _singularityInv.writeToNBT(data, "singularityInv");
//         _eneregyInv.writeToNBT(data, "energyInv");
//         _storageInv.writeToNBT(data, "storageInv");
//         data.put("state", _state.serializeNBT());
//     }

//     public void readFromNBT(CompoundTag data) {
//         _isLoading = true;
//         try {
//             super.readFromNBT(data);
//             _singularityInv.readFromNBT(data, "singularityInv");
//             _eneregyInv.readFromNBT(data, "energyInv");
//             _storageInv.readFromNBT(data, "storageInv");
//             _state = new TeleporterState(data.getCompound("state"));
//             initializeTeleporterState();
//         } finally {
//             _isLoading = false;
//         }
//     }

//     private void initializeTeleporterState() {
//         getTeleporterCapability().ifPresent(cap -> {
//             if (this._state == null) {
//                 _state = new TeleporterState();
//             }
//             _state.setFrequency(TeleporterState.frequencyFromSingularity(getTeleporterSingularity()));
//             updateExternalCapacitorCharge();
//             updateExternalCapacitorMax();
//         });
//     }

//     public LazyOptional<Teleporters> getTeleporterCapability() {
//         Level level = getLevel();
//         if (level != null) {
//             return level.getCapability(InitTeleporterCapability.TELEPORTER_CAPABILITY);
//         }
//         return LazyOptional.empty();
//     }

//     public long getTeleporterId() {
//         return _state.getId();
//     }

//     public TeleporterMode getTeleporterMode() {
//         var stack = getStorageInv().getStackInSlot(0);
//         if (AEItems.SPATIAL_2_CELL_COMPONENT.isSameAs(stack) || AEItems.SPATIAL_16_CELL_COMPONENT.isSameAs(stack)
//                 || AEItems.SPATIAL_128_CELL_COMPONENT.isSameAs(stack)) {
//             return TeleporterMode.SPATIAL;
//         } else if (AEItems.CELL_COMPONENT_1K.isSameAs(stack) || AEItems.CELL_COMPONENT_4K.isSameAs(stack)
//                 || AEItems.CELL_COMPONENT_16K.isSameAs(stack) || AEItems.CELL_COMPONENT_64K.isSameAs(stack)
//                 || AEItems.CELL_COMPONENT_256K.isSameAs(stack)) {
//             return TeleporterMode.ENTITY;
//         } else {
//             return TeleporterMode.RECIEVE_ENTITY;
//         }
//     }

//     public int getTeleporterScanRange() {
//         var stack = getStorageInv().getStackInSlot(0);
//         if (AEItems.CELL_COMPONENT_4K.isSameAs(stack) || AEItems.SPATIAL_16_CELL_COMPONENT.isSameAs(stack)) {
//             return 3;
//         }

//         if (AEItems.CELL_COMPONENT_16K.isSameAs(stack) || AEItems.SPATIAL_128_CELL_COMPONENT.isSameAs(stack)) {
//             return 5;
//         }

//         if (AEItems.CELL_COMPONENT_64K.isSameAs(stack)) {
//             return 7;
//         }

//         if (AEItems.CELL_COMPONENT_256K.isSameAs(stack)) {
//             return 9;
//         }
//         return 1;
//     }

//     public boolean canRecieveEntity() {
//         return true;
//     }

//     public boolean canSendEntity() {
//         return getTeleporterMode() == TeleporterMode.ENTITY || getTeleporterMode() == TeleporterMode.SPATIAL;
//     }

//     public boolean canRecieveSpace() {
//         return getTeleporterMode() == TeleporterMode.SPATIAL;
//     }

//     public boolean canSendSpace() {
//         return getTeleporterMode() == TeleporterMode.SPATIAL;
//     }

//     public RedstoneMode getTeleporterSendMode() {
//         return getConfigManager().getSetting(AEQSettings.TELEPORTER_SEND_MODE);
//     }

//     public RedstoneMode getTeleporterRecieveMode() {
//         return getConfigManager().getSetting(AEQSettings.TELEPORTER_RECIEVE_MODE);
//     }

//     public ItemStack getTeleporterSingularity() {
//         return _singularityInv.getStackInSlot(0);
//     }

//     public LinkStatus getTeleporterLinkStatus() {
//         return getTeleporterCapability()
//                 .map(cap -> cap.getLinkStatus(_state.getFrequency()))
//                 .orElse(LinkStatus.EMPTY);
//     }

//     private static class EntangledSingularityFilter implements IAEItemFilter {
//         @Override
//         public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
//             return TeleporterState.frequencyFromSingularity(stack) != 0;
//         }
//     }

//     private static class EnegyCellFilter implements IAEItemFilter {
//         @Override
//         public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
//             return AEBlocks.ENERGY_CELL.isSameAs(stack) || AEBlocks.DENSE_ENERGY_CELL.isSameAs(stack)
//                     || AEBlocks.CREATIVE_ENERGY_CELL.isSameAs(stack);
//         }
//     }

//     public TeleporterState getTeleporterState() {
//         return _state;
//     }

//     public ItemStack getTeleporterModeUpgrade() {
//         return _storageInv.getStackInSlot(0);
//     }

//     public ItemStack getTeleporterEnergyStorageUpgrade() {
//         return _eneregyInv.getStackInSlot(0);
//     }

//     @Override
//     public void onTeleported(double energyCost, LinkMode mode) {
//         // logger.info("Teleported: {} - {} - {}", getTeleporterId(), energyCost, mode);
//         useCapacitor(energyCost);
//         this.renderDynamic(getTeleporterId(), null, null, getUpgradeSlots(), getTeleporterScanRange());

//     }

//     @Override
//     public boolean requireDynamicRender() {
//         // logger.info("Require dynamic render: {} - {}", getTeleporterId(),
//         // getTeleporterLinkStatus());
//         return false;
//     }
// }
// // @Override
// // public void renderDynamic(float partialTicks, PoseStack poseStack,
// // MultiBufferSource buffers, int combinedLightIn,
// // // int combinedOverlayIn) {
// // // // logger.info("Render dynamic: {} - {}", getTeleporterId(),
// // // // getTeleporterLinkStatus());

// // // if (poseStack == null) {
// // // return;
// // // }

// // // var state = new TeleporterState();
// // // state.setRange(3);
// // // state.setPosition(getPosition());

// // // var area = state.getAreaOfEffect();

// // // if (area != null) {
// // // // Render the box with thick edges and transparent sides
// // // poseStack.pushPose();
// // // // poseStack.translate(area.minX, area.minY, area.minZ);
// // // var posMat = poseStack.last().pose();

// // // var buffer = buffers.getBuffer(RenderType.lines());

// // // var x1 = (float) area.minX;
// // // var y1 = (float) area.minY;
// // // var z1 = (float) area.minZ;
// // // var x2 = (float) area.maxX;
// // // var y2 = (float) area.maxY;
// // // var z2 = (float) area.maxZ;

// // // // n
// // // buffer
// // // .vertex(posMat, x1, y1, z1)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(1, 0, 0)
// // // .endVertex();
// // // buffer
// // // .vertex(posMat, x2, y1, z1)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(1, 0, 0)
// // // .endVertex();

// // // buffer
// // // .vertex(posMat, x2, y2, z1)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(-1, 0, 0)
// // // .endVertex();
// // // buffer
// // // .vertex(posMat, x1, y2, z1)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(-1, 0, 0)
// // // .endVertex();

// // // // s

// // // buffer
// // // .vertex(posMat, x2, y1, z2)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(-1, 0, 0)
// // // .endVertex();
// // // buffer
// // // .vertex(posMat, x1, y1, z2)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(-1, 0, 0)
// // // .endVertex();

// // // buffer
// // // .vertex(posMat, x1, y2, z2)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(1, 0, 0)
// // // .endVertex();
// // // buffer
// // // .vertex(posMat, x2, y2, z2)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(1, 0, 0)
// // // .endVertex();
// // // // w

// // // buffer
// // // .vertex(posMat, x1, y1, z1)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(0, 0, 1)
// // // .endVertex();
// // // buffer
// // // .vertex(posMat, x1, y1, z2)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(0, 0, 1)
// // // .endVertex();

// // // buffer
// // // .vertex(posMat, x1, y2, z2)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(0, 0, -1)
// // // .endVertex();
// // // buffer
// // // .vertex(posMat, x1, y2, z1)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(0, 0, -1)
// // // .endVertex();
// // // // e

// // // buffer
// // // .vertex(posMat, x2, y1, z2)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(0, 0, -1)
// // // .endVertex();
// // // buffer
// // // .vertex(posMat, x2, y1, z1)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(0, 0, -1)
// // // .endVertex();

// // // buffer
// // // .vertex(posMat, x2, y2, z1)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(0, 0, 1)
// // // .endVertex();
// // // buffer
// // // .vertex(posMat, x2, y2, z2)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(0, 0, 1)
// // // .endVertex();

// // // // nw
// // // buffer
// // // .vertex(posMat, x1, y1, z1)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(0, 1, 0)
// // // .endVertex();
// // // buffer
// // // .vertex(posMat, x1, y2, z1)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(0, 1, 0)
// // // .endVertex();

// // // // ne
// // // buffer
// // // .vertex(posMat, x2, y2, z1)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(0, -1, 0)
// // // .endVertex();
// // // buffer
// // // .vertex(posMat, x2, y1, z1)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(0, -1, 0)
// // // .endVertex();
// // // // se
// // // buffer
// // // .vertex(posMat, x2, y1, z2)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(0, 1, 0)
// // // .endVertex();
// // // buffer
// // // .vertex(posMat, x2, y2, z2)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(0, 1, 0)
// // // .endVertex();
// // // // sw
// // // buffer
// // // .vertex(posMat, x1, y2, z2)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(0, -1, 0)
// // // .endVertex();
// // // buffer
// // // .vertex(posMat, x1, y1, z2)
// // // .color(0, 255, 0, 255)
// // // .uv(0, 0)
// // // .uv2(0, 0)
// // // .normal(0, -1, 0)
// // // .endVertex();

// // // // buffer
// // // // .vertex(area.maxX, area.minY, area.minZ)
// // // // .color(0, 255, 0, 255)
// // // // .uv(0, 0)
// // // // .uv2(0, 0)

// // // // .endVertex();

// // // poseStack.popPose();
// // // }
// // }
// // }
