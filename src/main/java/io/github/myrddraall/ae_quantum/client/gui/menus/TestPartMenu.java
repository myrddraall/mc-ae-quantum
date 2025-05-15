package io.github.myrddraall.ae_quantum.client.gui.menus;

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
import io.github.myrddraall.ae_quantum.common.data.teleporter.ITeleporterEntity;
import io.github.myrddraall.ae_quantum.common.data.teleporter.TeleporterStatePacket;
import io.github.myrddraall.ae_quantum.common.parts.TeleporterPadPart;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class TestPartMenu extends UpgradeableMenu<TeleporterPadPart> {
    public static final MenuType<TestPartMenu> TYPE = MenuTypeBuilder
            .create(TestPartMenu::new, TeleporterPadPart.class)
            .build("test_part");

    private final ITeleporterEntity _thisSideEntity;

    @GuiSync(10)
    public TeleporterStatePacket thisSide = new TeleporterStatePacket();
    @GuiSync(11)
    public TeleporterStatePacket otherSide = new TeleporterStatePacket();

    private final ConfigInventory otherInventory = ConfigInventory.configTypes(3, () -> {
    });

    public TestPartMenu(MenuType<TestPartMenu> menuType, int id, Inventory ip, TeleporterPadPart host) {
        super(menuType, id, ip, host);
        this._thisSideEntity = host;
        this.addSlot(
                new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.QE_SINGULARITY,
                        host.getTeleporterSingularityInventory(),
                        0),
                SlotSemantics.MACHINE_INPUT);

        this.addSlot(
                new RestrictedSlot(RestrictedInputSlot.PlacableItemType.STORAGE_COMPONENT,
                        host.getTeleporterModeUpgradeInventory(),
                        0),
                SlotSemantics.STORAGE_CELL);
        this.addSlot(
                new RestrictedSlot(RestrictedInputSlot.PlacableItemType.POWERED_TOOL,
                        host.getTeleporterEnergyUpgradeInventory(), 0),
                SlotSemantics.PROCESSING_INPUTS);

        var configWrapped = otherInventory.createMenuWrapper();

        this.addSlot(
                new ViewOnlySlot(RestrictedInputSlot.PlacableItemType.STORAGE_COMPONENT, configWrapped,
                        0),
                SlotSemantics.STORAGE);
        this.addSlot(
                new ViewOnlySlot(RestrictedInputSlot.PlacableItemType.POWERED_TOOL, configWrapped, 1),
                SlotSemantics.PROCESSING_OUTPUTS);
        broadcastState();
    }

    @Override
    protected void loadSettingsFromHost(IConfigManager cm) {
        var thisState = this._thisSideEntity.getTeleporterState();
        thisState.setSendMode(cm.getSetting(AEQSettings.TELEPORTER_SEND_MODE));
        thisState.setRecieveMode(cm.getSetting(AEQSettings.TELEPORTER_RECIEVE_MODE));
    }

    @Override
    public void broadcastChanges() {
        if (isServerSide()) {
            broadcastState();
            otherInventory.clear();
            var thisState = this._thisSideEntity.getTeleporterState();
            this._thisSideEntity.getTeleporterCapability().ifPresent(cap -> {
                var link = cap.getLink(thisState.getFrequency());
                if (link == null) {
                    return;
                }
                var otherSideState = link.getOtherState(thisState);
                if (otherSideState != null) {
                    var otherSide = cap.getTeleporterEntity(otherSideState);
                    if (otherSide != null) {
                        var modeUpgrade = otherSide.getTeleporterModeUpgrade();
                        if (AEItemKey.of(modeUpgrade) != null) {
                            otherInventory.setStack(0,
                                    new GenericStack(AEItemKey.of(modeUpgrade), 1));
                        }

                        var energyStorageUpgrade = otherSide.getTeleporterEnergyStorageUpgrade();
                        if (AEItemKey.of(energyStorageUpgrade) != null) {
                            otherInventory.setStack(1,
                                    new GenericStack(AEItemKey.of(energyStorageUpgrade), 1));
                        }
                    }
                }

            });
        }
        super.broadcastChanges();

    }

    private void broadcastState() {
        if (isServerSide()) {
            this._thisSideEntity.getTeleporterCapability().ifPresent(cap -> {
                var thisState = this._thisSideEntity.getTeleporterState();
                this.thisSide = thisState.getPacket();

                var link = cap.getLink(thisState.getFrequency());
                if (link != null) {
                    var otherState = link.getOtherState(thisState);

                    if (otherState != null) {
                        this.otherSide = otherState.getPacket();
                    }else{
                        this.otherSide =  new TeleporterStatePacket();
                    }
                }else{
                    this.otherSide =  new TeleporterStatePacket();
                }
            });
        }
    }

}
