package io.github.myrddraall.ae_quantum.common.parts;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Date;
import java.util.List;

import javax.annotation.Nullable;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import appeng.api.config.Actionable;
import appeng.api.config.FuzzyMode;
import appeng.api.config.PowerMultiplier;
import appeng.api.config.RedstoneMode;
import appeng.api.config.Setting;
import appeng.api.config.Settings;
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
import appeng.core.definitions.AEItems;
import appeng.core.settings.TickRates;
import appeng.hooks.ticking.TickHandler;
import appeng.items.parts.PartModels;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import appeng.parts.PartModel;
import appeng.parts.automation.UpgradeablePart;
import appeng.spatial.CachedPlane;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.InternalInventoryHost;
import appeng.util.inv.filter.IAEItemFilter;
import io.github.myrddraall.ae_quantum.client.gui.menus.TestPartMenu;
import io.github.myrddraall.ae_quantum.common.capabilities.TeleporterLocation;
import io.github.myrddraall.ae_quantum.common.capabilities.TeleporterLocationCapability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.LazyOptional;

public class TestPart extends UpgradeablePart implements IGridTickable, InternalInventoryHost
/* implements IConfigInvHost */ {
    protected static final Logger logger = LogUtils.getLogger();
    private static int _teleporterSeed = 0;
    private LazyOptional<TeleporterLocationCapability> teleporterLocations;

    public static long getNewFrequency() {
        return new Date().getTime() * 100 + _teleporterSeed++ % 100;
    }

    @PartModels
    private static final IPartModel MODELS = new PartModel(AppEng.makeId("part/energy_acceptor"));

    // private final IActionSource actionSource = new MachineSource(this);
    private final TickRates _tickRates = TickRates.AnnihilationPlane;
    private boolean _isLoading = false;
    private boolean setChangedQueued = false;
    private boolean _isGridOnline = false;
    private boolean _isGidActive = false;
    private boolean _isGidPowered = false;
    private long _singularityFrequency = 0;
    private long _teleporterId = 0;
    private final AppEngInternalInventory _singularityInv = new AppEngInternalInventory(this, 1, 1);

    public AppEngInternalInventory getSingularityInv() {
        return _singularityInv;
    }

    public static final String SIGNULARITY_FREQUENCY = "freq";
    public static final String TELEPORTER_ID = "teleporterId";

    private double _internalCapacitor = 0.0;

    public double getInternalCapacitor() {
        return _internalCapacitor;
    }

    private double _internalCapacitorChargeRate = 1.0;

    public double getInternalCapacitorChargeRate() {
        return _internalCapacitorChargeRate;
    }

    private double _internalCapacitorMax = 100.0;

    public double getInternalCapacitorMax() {
        return _internalCapacitorMax;
    }

    public void markForSave() {
        getHost().markForSave();
    }

    public TestPart(IPartItem<?> partItem) {
        super(partItem);
        getMainNode().addService(IGridTickable.class, this);
        getMainNode().setFlags(GridFlags.REQUIRE_CHANNEL);
        getMainNode().setIdlePowerUsage(1.0);

        this.getConfigManager().registerSetting(Settings.REDSTONE_CONTROLLED, RedstoneMode.IGNORE);
        this.getConfigManager().registerSetting(Settings.FUZZY_MODE, FuzzyMode.IGNORE_ALL);
        this._singularityInv.setFilter(new EntangledSingularityFilter());

    }

    @Override
    protected void onSettingChanged(IConfigManager manager, Setting<?> setting) {
        super.onSettingChanged(manager, setting);

        updateRedstoneState();

        // // Ensure we have an up-to-date last redstone state when pulse mode is
        // activated
        // // to
        // // correctly detect subsequent pulses
        // if (isInPulseMode()) {
        // this.lastRedstone = getHost().hasRedstone();
        // }
    }

    @Override
    public void onPlacement(Player player) {
        super.onPlacement(player);
        if (this.isClientSide())
            return;
        this.teleporterLocations = this.getLevel().getServer().getLevel(Level.OVERWORLD)
                .getCapability(TeleporterLocationCapability.INSTANCE);
        this._teleporterId = getNewFrequency();
        logger.info("TestPart placed: {}", this._teleporterId);
        saveChanges();
    }

    @Override
    public RedstoneMode getRSMode() {
        return this.getConfigManager().getSetting(Settings.REDSTONE_CONTROLLED);
    }

    @Override
    public void upgradesChanged() {
        super.upgradesChanged();
        this.updateState();
    }

    private void updateState() {
        updateRedstoneState();
    }

    private void updateRedstoneState() {
        // Clear the pending pulse flag if the upgrade is removed or the config is
        // toggled off
        // if (!this.isInPulseMode()) {
        // this.pendingPulse = false;
        // }

        getMainNode().ifPresent((grid, node) -> {
            if (!this.isSleeping()) {
                grid.getTickManager().wakeDevice(node);
            } else {
                grid.getTickManager().sleepDevice(node);
            }
        });
    }

    // @Override
    // protected void registerSettings(IConfigManagerBuilder builder) {
    // super.registerSettings(builder);
    // builder.registerSetting(Settings.REDSTONE_CONTROLLED, RedstoneMode.IGNORE);
    // builder.registerSetting(Settings.FUZZY_MODE, FuzzyMode.IGNORE_ALL);
    // }

    @Override
    protected final void onMainNodeStateChanged(IGridNodeListener.State reason) {
        var updated = false;
        if (this.getLevel() != null) {
            this.teleporterLocations = this.getLevel().getServer().getLevel(Level.OVERWORLD)
                    .getCapability(TeleporterLocationCapability.INSTANCE);
        }

        var currentOnline = this.getMainNode().isOnline();
        if (_isGridOnline != currentOnline) {
            _isGridOnline = currentOnline;
            updated = true;
        }
        var currentActive = this.getMainNode().isActive();
        if (_isGidActive != currentActive) {
            _isGidActive = currentActive;
            updated = true;
        }
        var currentPowered = this.getMainNode().isPowered();
        if (_isGidPowered != currentPowered) {
            _isGidPowered = currentPowered;
            updated = true;
        }

        if (updated) {
            logger.info("Grid state changed: online={}, active={}, powered={}", _isGridOnline, _isGidActive,
                    _isGidPowered);
            if (isGridReady()) {
                wakeup();
            }
            this.getHost().markForUpdate();
        }
    }

    private boolean isGridReady() {
        return _isGridOnline && _isGidActive && _isGidPowered;
    }

    private boolean isCapacitorFull() {
        return _internalCapacitor >= _internalCapacitorMax;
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
    // @Override
    // public ItemStack getMainMenuIcon() {
    // return new ItemStack(getPartItem());
    // }

    protected final void openConfigMenu(Player player) {
        var opened = MenuOpener.open(getMenuType(), player, MenuLocators.forPart(this));
        logger.info("Opening config menu: {}", opened);
    }

    public MenuType<?> getMenuType() {
        return TestPartMenu.TYPE;
    }

    // public void onEntityCollision(Entity entity) {
    // logger.info("Entity collided with TestPart: {}", entity);
    // }

    @Override
    public TickingRequest getTickingRequest(IGridNode arg0) {
        return new TickingRequest(_tickRates.getMin(), _tickRates.getMax(), isSleeping(), true);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode gridNode, int ticksElapsed) {
        if (!isGridReady() || (!canWork() && !isCapacitorFull())) {
            return TickRateModulation.SLEEP;
        }

        var grid = gridNode.getGrid();
        if (!isCapacitorFull()) {
            var energyService = grid.getEnergyService();
            var availablePower = energyService.getStoredPower();
            var missingPower = _internalCapacitorMax - _internalCapacitor;
            var powerRequest = Math.min(Math.min(_internalCapacitorChargeRate * ticksElapsed, missingPower),
                    availablePower);
            var extracted = energyService.extractAEPower(powerRequest, Actionable.MODULATE, PowerMultiplier.ONE);
            if (extracted > 0) {
                _internalCapacitor += extracted;
                saveChanges();
            }
        }
        if (canWork()) {
            var detected = detectEntities();
            if (detected != null && !detected.isEmpty()) {
                for (var entity : detected) {
                    logger.info("Detected entity: {}", entity);
                }
                if (this._internalCapacitor == this._internalCapacitorMax) {

                    this.teleporterLocations
                            .ifPresent(cap -> {
                                cap.swap(_singularityFrequency, 1);
                            });
                    // if (teleporters.size() == 2) {
                    // var teloporterA = teleporters.get(0);
                    // var teloporterB = teleporters.get(1);

                    // var levelA = this.getLevel().getServer().getLevel(
                    // ResourceKey.create(Registries.DIMENSION, new
                    // ResourceLocation(teloporterA.dimension)));
                    // var levelB = this.getLevel().getServer().getLevel(
                    // ResourceKey.create(Registries.DIMENSION, new
                    // ResourceLocation(teloporterB.dimension)));

                    // final AABB srcBox = new AABB(teloporterA.position.getX(),
                    // teloporterA.position.getY(),
                    // teloporterA.position.getZ(), teloporterA.position.getX(),
                    // teloporterA.position.getY(),
                    // teloporterA.position.getZ());
                    // final AABB destBox = new AABB(teloporterB.position.getX(),
                    // teloporterB.position.getY(),
                    // teloporterB.position.getZ(), teloporterB.position.getX(),
                    // teloporterB.position.getY(),
                    // teloporterB.position.getZ());

                    // final CachedPlane cSrc = new CachedPlane(levelA, teloporterA.position.getX(),
                    // teloporterA.position.getY(), teloporterA.position.getZ(),
                    // teloporterA.position.getX(),
                    // teloporterA.position.getY(), teloporterA.position.getZ());
                    // final CachedPlane cDest = new CachedPlane(levelB,
                    // teloporterB.position.getX(),
                    // teloporterB.position.getY(), teloporterB.position.getZ(),
                    // teloporterB.position.getX(),
                    // teloporterB.position.getY(), teloporterB.position.getZ());

                    // var loadedSrcChunks = loadEntityChunksSynchronously(levelA, srcBox);
                    // var loadedDestChunks = loadEntityChunksSynchronously(levelB, dstBox);

                    // try {
                    // Method swap = CachedPlane.class.getDeclaredMethod("swap", CachedPlane.class);
                    // swap.setAccessible(true);
                    // swap.invoke(cSrc, cDest);
                    // } catch (NoSuchMethodException e) {
                    // e.printStackTrace();
                    // } catch (IllegalAccessException e) {
                    // e.printStackTrace();
                    // } catch (InvocationTargetException e) {
                    // e.printStackTrace();
                    // }

                    // SpatialStorageHelper.getInstance().swapRegions(levelA,
                    // teloporterA.position.getX(), teloporterA.position.getY(),
                    // teloporterA.position.getZ(),
                    // levelB, teloporterB.position.getX(), teloporterB.position.getY(),
                    // teloporterB.position.getZ(), 1, 1, 1);
                    // }

                    this._internalCapacitor = 0;
                    saveChanges();
                    if (!this.isClientSide()) {
                        //

                    }

                }
                return TickRateModulation.URGENT;
            } else {
                logger.info("No entities detected.");
                return isCapacitorFull() ? TickRateModulation.IDLE : TickRateModulation.URGENT;
            }
        }
        return TickRateModulation.URGENT;
    }

    private void wakeup() {
        getMainNode().ifPresent((grid, node) -> {
            grid.getTickManager().alertDevice(node);
        });
    }

    @Nullable
    private List<Entity> detectEntities() {
        // logger.info("Detecting entities in TestPart");
        var blockEntity = this.getBlockEntity();
        if (blockEntity != null) {
            // logger.info("Search for entities in front of TestPart");
            var adjacentPos = blockEntity.getBlockPos().relative(this.getSide());
            var level = blockEntity.getLevel();
            level.addParticle(ParticleTypes.GLOW, adjacentPos.getX() + 0.5, adjacentPos.getY() + 0.5,
                    adjacentPos.getZ() + 0.5, 0, 0, 0);

            var boundingBox = new AABB(adjacentPos);
            return this.getLevel().getEntities(null, boundingBox);
        }
        return null;
    }

    public void removeFromWorld() {
        super.removeFromWorld();
        if (this.isClientSide()) {
            return;
        }
        if (this._singularityFrequency != 0) {
            logger.info("Removing singularity frequency: {}", this._singularityFrequency);
            teleporterLocations.ifPresent(cap -> {
                var location = cap.getLocation(_teleporterId);
                if (location != null) {
                    cap.removeLocation(location.teleporterId);
                }
            });
        }
    }

    @Override
    public void onChangeInventory(InternalInventory inv, int slot) {
        if (inv == this._singularityInv) {
            var level = this.getLevel();
            if (level != null) {
                // Platform.notifyBlocksOfNeighbors(level, this.getBlockEntity().getBlockPos());
                this.getHost().markForUpdate();
            }
            this.handleSingularityInvetoryChange();
        }
    }

    private void handleSingularityInvetoryChange() {
        if (this.isClientSide()) {
            return;
        }
        var stack = this._singularityInv.getStackInSlot(0);
        var freq = isValidEntangledSingularity(stack) ? stack.getTag().getLong(SIGNULARITY_FREQUENCY) : 0;
        var oldFreq = _singularityFrequency;
        if (oldFreq != freq) {
            _singularityFrequency = freq;

            if (oldFreq == 0) {
                // new connection
                logger.info("New singularity frequency: {}", freq);
                teleporterLocations.ifPresent(cap -> {
                    var location = new TeleporterLocation(_teleporterId, freq, this.getLevel(),
                            this.getBlockEntity().getBlockPos(), this.getSide());
                    if (!cap.addLocation(location)) {
                        logger.warn("Failed to register teleporter location: already registered or invalid frequency.");
                    } else {
                        logger.info("Registered teleporter location: {}", location);
                    }
                });
            } else if (freq == 0) {
                // lost connectionz
                logger.info("Lost singularity frequency: {}", oldFreq);
                teleporterLocations.ifPresent(cap -> {
                    var location = cap.getLocation(_teleporterId);
                    if (location != null) {
                        cap.removeLocation(location.teleporterId);
                    }
                });
            } else {
                // changed connection
                logger.info("Singularity frequency changed: {} -> {}", oldFreq, freq);
                teleporterLocations.ifPresent(cap -> {
                    var location = cap.getLocation(_teleporterId);
                    if (location != null) {
                        cap.removeLocation(location.teleporterId);
                    }
                    location = new TeleporterLocation(_teleporterId, freq, this.getLevel(),
                            this.getBlockEntity().getBlockPos(), this.getSide());
                    cap.addLocation(location);
                });
            }
        }

        if (isValidEntangledSingularity(stack)) {
            if (_singularityFrequency != freq) {
                _singularityFrequency = freq;
                logger.info("Singularity frequency changed: {}", freq);
            }
        } else {
            logger.info("Singularity inventory changed: invalid singularity");
        }
    }

    @Override
    public void saveChanges() {
        if (!_isLoading) {
            var level = this.getLevel();
            if (level != null) {
                if (level.isClientSide) {
                    this.getBlockEntity().setChanged();
                } else {
                    level.blockEntityChanged(this.getBlockEntity().getBlockPos());
                    if (!this.setChangedQueued) {
                        TickHandler.instance().addCallable((LevelAccessor) null, this::setChangedAtEndOfTick);
                        this.setChangedQueued = true;
                    }
                }
            }
        }
    }

    private Object setChangedAtEndOfTick(Level level) {
        this.getBlockEntity().setChanged();
        this.setChangedQueued = false;
        return null;
    }

    private static class EntangledSingularityFilter implements IAEItemFilter {
        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return isValidEntangledSingularity(stack);
        }
    }

    public static boolean isValidEntangledSingularity(ItemStack stack) {
        return AEItems.QUANTUM_ENTANGLED_SINGULARITY.isSameAs(stack)
                && stack.getTag() != null
                && stack.getTag().contains(SIGNULARITY_FREQUENCY, Tag.TAG_LONG);
    }

    public void writeToNBT(CompoundTag data) {
        super.writeToNBT(data);
        data.putDouble("internalCapacitor", _internalCapacitor);
        data.putDouble("internalCapacitorMax", _internalCapacitorMax);
        data.putDouble("internalCapacitorChargeRate", _internalCapacitorChargeRate);
        data.putLong(TELEPORTER_ID, _teleporterId);
        _singularityInv.writeToNBT(data, "singularityInv");
    }

    public void readFromNBT(CompoundTag data) {
        // this.teleporterLocations =
        // this.getLevel().getServer().getLevel(Level.OVERWORLD)
        // .getCapability(TeleporterLocationCapability.INSTANCE);
        _isLoading = true;
        try {
            super.readFromNBT(data);
            _internalCapacitor = data.getDouble("internalCapacitor");
            _internalCapacitorMax = data.getDouble("internalCapacitorMax");
            _internalCapacitorChargeRate = data.getDouble("internalCapacitorChargeRate");
            _singularityInv.readFromNBT(data, "singularityInv");
            var stack = this._singularityInv.getStackInSlot(0);
            _singularityFrequency = isValidEntangledSingularity(stack) ? stack.getTag().getLong(SIGNULARITY_FREQUENCY)
                    : 0;
            _teleporterId = data.getLong(TELEPORTER_ID);
        } finally {
            _isLoading = false;
        }

    }

    // public final boolean onActivate(Player player, InteractionHand hand, Vec3
    // pos) {
    // // if (!isClientSide()) {
    // // openConfigMenu(player);
    // // }
    // return true;
    // }

    // @Override
    // public GenericStackInv getConfig() {
    // // TODO Auto-generated method stub
    // throw new UnsupportedOperationException("Unimplemented method 'getConfig'");
    // }

    // @Override
    // public final boolean onUseWithoutItem(Player player, Vec3 pos) {
    // // if (!isClientSide()) {
    // // openConfigMenu(player);
    // // }
    // return true;
    // }

    // @Override
    // public void returnToMainMenu(Player player, ISubMenu subMenu) {
    // MenuOpener.returnTo(getMenuType(), player, MenuLocators.forPart(this));
    // }

    // @Override
    // public ItemStack getMainMenuIcon() {
    // return new ItemStack(getPartItem());
    // }

}
