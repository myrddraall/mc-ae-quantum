package io.github.myrddraall.ae_quantum.client.gui.menus;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import appeng.api.config.RedstoneMode;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.api.util.IConfigManager;
import appeng.menu.SlotSemantics;
import appeng.menu.guisync.GuiSync;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.implementations.UpgradeableMenu;
import appeng.menu.slot.RestrictedInputSlot;
import appeng.util.ConfigInventory;
import io.github.myrddraall.ae_quantum.client.gui.slots.RestrictedSlot;
import io.github.myrddraall.ae_quantum.client.gui.slots.ViewOnlySlot;
import io.github.myrddraall.ae_quantum.common.config.AEQSettings;
import io.github.myrddraall.ae_quantum.common.data.teleporter.LinkStatus;
import io.github.myrddraall.ae_quantum.common.parts.TestPart;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class TestPartMenu extends UpgradeableMenu<TestPart> {
    private static final Logger logger = LoggerFactory.getLogger(TestPartMenu.class);

    public static final MenuType<TestPartMenu> TYPE = MenuTypeBuilder
            .create(TestPartMenu::new, TestPart.class)
            .build("test_part");

    private final TestPart _quantumTeleporter;

    @GuiSync(10)
    public double internalCapacitor = 0;

    @GuiSync(11)
    public double internalCapacitorMax = 0;

    @GuiSync(12)
    public double internalCapacitorChargeRate = 0;

    @GuiSync(13)
    public double internalCapacitorOther = 0;

    @GuiSync(14)
    public double internalCapacitorMaxOther = 0;

    @GuiSync(15)
    public double internalCapacitorChargeRateOther = 0;

    @GuiSync(16)
    public LinkStatus linkStatus = LinkStatus.EMPTY;

    @GuiSync(17)
    public RedstoneMode rsRecieveMode;

    private final ConfigInventory otherInventory = ConfigInventory.configTypes(3, () -> {
    });

    public TestPartMenu(MenuType<TestPartMenu> menuType, int id, Inventory ip, TestPart host) {
        super(menuType, id, ip, host);
        this._quantumTeleporter = host;

        logger.info("TestPartMenu created: {} {}", menuType, host);

        this.addSlot(
                new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.QE_SINGULARITY, host.getSingularityInv(),
                        0),
                SlotSemantics.MACHINE_INPUT);

        this.addSlot(
                new RestrictedSlot(RestrictedInputSlot.PlacableItemType.STORAGE_COMPONENT, host.getStorageInv(),
                        0),
                SlotSemantics.STORAGE_CELL);
        this.addSlot(
                new RestrictedSlot(RestrictedInputSlot.PlacableItemType.POWERED_TOOL, host.getEnergyInv(), 0),
                SlotSemantics.PROCESSING_INPUTS);

        var configWrapped = otherInventory.createMenuWrapper();

        this.addSlot(
                new ViewOnlySlot(RestrictedInputSlot.PlacableItemType.STORAGE_COMPONENT, configWrapped, 0),
                SlotSemantics.STORAGE);
        this.addSlot(
                new ViewOnlySlot(RestrictedInputSlot.PlacableItemType.POWERED_TOOL, configWrapped, 1),
                SlotSemantics.PROCESSING_OUTPUTS);

    }

    @Override
    protected void loadSettingsFromHost(IConfigManager cm) {
        this.setRedStoneMode(cm.getSetting(AEQSettings.TELEPORTER_SEND_MODE));
        this.setRedStoneRecieveMode(cm.getSetting(AEQSettings.TELEPORTER_RECIEVE_MODE));
    }

    public RedstoneMode getRedStoneRecieveMode() {
        return this.rsRecieveMode;
    }

    public void setRedStoneRecieveMode(RedstoneMode rsMode) {
        this.rsRecieveMode = rsMode;
    }

    @Override
    public void broadcastChanges() {
        if (isServerSide()) {
            this.internalCapacitor = this._quantumTeleporter.getInternalCapacitor();
            this.internalCapacitorMax = this._quantumTeleporter.getInternalCapacitorMax();
            this.internalCapacitorChargeRate = this._quantumTeleporter.getInternalCapacitorChargeRate();
            this.linkStatus = this._quantumTeleporter.getTeleporterLinkStatus();
            var otherSide = this._quantumTeleporter.getOtherSideTeleporterPadImpl();
            otherInventory.clear();
            if (otherSide != null) {
                this.internalCapacitorOther = otherSide.getInternalCapacitor();
                this.internalCapacitorMaxOther = otherSide.getInternalCapacitorMax();
                this.internalCapacitorChargeRateOther = otherSide.getInternalCapacitorChargeRate();
                var storageCell = otherSide.getTeleporterStorageCell();
                if (AEItemKey.of(storageCell) != null) {
                    otherInventory.setStack(0, new GenericStack(AEItemKey.of(storageCell), 1));
                }
                var energyCell = otherSide.getTeleporterEnergyCell();
                if (AEItemKey.of(energyCell) != null) {
                    otherInventory.setStack(1, new GenericStack(AEItemKey.of(energyCell), 1));
                }
            } else {
                this.internalCapacitorOther = 0;
                this.internalCapacitorMaxOther = 0;
                this.internalCapacitorChargeRateOther = 0;
            }
        }
        super.broadcastChanges();
    }

}
