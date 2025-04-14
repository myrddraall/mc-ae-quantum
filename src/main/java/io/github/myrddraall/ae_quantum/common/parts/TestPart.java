package io.github.myrddraall.ae_quantum.common.parts;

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
import appeng.api.networking.GridFlags;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.security.IActionSource;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.parts.IPartCollisionHelper;
import appeng.api.parts.IPartItem;
import appeng.api.parts.IPartModel;
import appeng.api.util.AECableType;
import appeng.api.util.IConfigManager;
import appeng.core.AppEng;
import appeng.core.settings.TickRates;
import appeng.items.parts.PartModels;
import appeng.me.helpers.MachineSource;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import appeng.parts.PartModel;
import appeng.parts.automation.UpgradeablePart;
import io.github.myrddraall.ae_quantum.client.gui.menus.TestPartMenu;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TestPart extends UpgradeablePart implements IGridTickable
/* implements IConfigInvHost */ {
    protected static final Logger logger = LogUtils.getLogger();

    @PartModels
    private static final IPartModel MODELS = new PartModel(AppEng.makeId("part/energy_acceptor"));

    private final IActionSource actionSource = new MachineSource(this);
    private final TickRates _tickRates = TickRates.AnnihilationPlane;

    private boolean _isGridOnline = false;
    private boolean _isGidActive = false;
    private boolean _isGidPowered = false;

    private double _internalCapacitor = 0.0;
    private double _internalCapacitorChargeRate = 1.0;
    private double _internalCapacitorMax = 100.0;

    public TestPart(IPartItem<?> partItem) {
        super(partItem);
        getMainNode().addService(IGridTickable.class, this);
        getMainNode().setFlags(GridFlags.REQUIRE_CHANNEL);
        getMainNode().setIdlePowerUsage(1.0);

        this.getConfigManager().registerSetting(Settings.REDSTONE_CONTROLLED, RedstoneMode.IGNORE);
        this.getConfigManager().registerSetting(Settings.FUZZY_MODE, FuzzyMode.IGNORE_ALL);

    }

    @Override
    protected void onSettingChanged(IConfigManager manager, Setting<?> setting) {
        super.onSettingChanged(manager, setting);

        updateRedstoneState();

        // // Ensure we have an up-to-date last redstone state when pulse mode is activated
        // // to
        // // correctly detect subsequent pulses
        // if (isInPulseMode()) {
        //     this.lastRedstone = getHost().hasRedstone();
        // }
    }

    @Override
    public RedstoneMode getRSMode() {
        return this.getConfigManager().getSetting(Settings.REDSTONE_CONTROLLED);
    }

    @Override
    public void upgradesChanged() {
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
    //     return new ItemStack(getPartItem());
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

            _internalCapacitor += extracted;
        }
        if (canWork()) {
            var detected = detectEntities();
            if (detected != null && !detected.isEmpty()) {
                for (var entity : detected) {
                    logger.info("Detected entity: {}", entity);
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
