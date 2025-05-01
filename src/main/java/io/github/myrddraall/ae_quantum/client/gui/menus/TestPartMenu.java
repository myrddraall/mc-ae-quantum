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
import io.github.myrddraall.ae_quantum.AEQMod;
import io.github.myrddraall.ae_quantum.client.gui.slots.RestrictedSlot;
import io.github.myrddraall.ae_quantum.client.gui.slots.ViewOnlySlot;
import io.github.myrddraall.ae_quantum.common.config.AEQSettings;
import io.github.myrddraall.ae_quantum.common.data.teleporter.TeleporterStatePacket;
import io.github.myrddraall.ae_quantum.common.parts.TestPart;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class TestPartMenu extends UpgradeableMenu<TestPart> {
        public static final MenuType<TestPartMenu> TYPE = MenuTypeBuilder
                        .create(TestPartMenu::new, TestPart.class)
                        .build("test_part");

        private final TestPart _quantumTeleporter;

        @GuiSync(10)
        public TeleporterStatePacket thisSide = new TeleporterStatePacket();
        @GuiSync(11)
        public TeleporterStatePacket otherSide = new TeleporterStatePacket();

        private final ConfigInventory otherInventory = ConfigInventory.configTypes(3, () -> {
        });

        public TestPartMenu(MenuType<TestPartMenu> menuType, int id, Inventory ip, TestPart host) {
                super(menuType, id, ip, host);
                this._quantumTeleporter = host;
                this.addSlot(
                        new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.QE_SINGULARITY,
                                        host.getSingularityInv(),
                                        0),
                        SlotSemantics.MACHINE_INPUT);

                this.addSlot(
                        new RestrictedSlot(RestrictedInputSlot.PlacableItemType.STORAGE_COMPONENT,
                                        host.getStorageInv(),
                                        0),
                        SlotSemantics.STORAGE_CELL);
                this.addSlot(
                        new RestrictedSlot(RestrictedInputSlot.PlacableItemType.POWERED_TOOL,
                                        host.getEnergyInv(), 0),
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
                var thisState = this._quantumTeleporter.getTeleporterState();
                thisState.setSendMode(cm.getSetting(AEQSettings.TELEPORTER_SEND_MODE));
                thisState.setRecieveMode(cm.getSetting(AEQSettings.TELEPORTER_RECIEVE_MODE));
        }

        @Override
        public void broadcastChanges() {
                if (isServerSide()) {
                        broadcastState();
                        otherInventory.clear();

                        var otherSide = this._quantumTeleporter.getOtherSideTeleporterPadImpl();
                        if (otherSide != null) {
                                var storageCell = otherSide.getTeleporterStorageCell();
                                if (AEItemKey.of(storageCell) != null) {
                                        otherInventory.setStack(0, new GenericStack(AEItemKey.of(storageCell), 1));
                                }
                                var energyCell = otherSide.getTeleporterEnergyCell();
                                if (AEItemKey.of(energyCell) != null) {
                                        otherInventory.setStack(1, new GenericStack(AEItemKey.of(energyCell), 1));
                                }
                        }
                }
                super.broadcastChanges();
        }

        private void broadcastState() {
                if (isServerSide()) {
                        var thisState = this._quantumTeleporter.getTeleporterState();
                        this.thisSide = thisState.getPacket();

                        AEQMod.logger.info("TestPartMenu: thisSide: " + this.thisSide.toString());

                        var otherSide = this._quantumTeleporter.getOtherSideTeleporterPadImpl();
                        if (otherSide != null) {
                                var otherState = otherSide.getTeleporterState();
                                this.otherSide = otherState.getPacket();
                        }
                }
        }

}
