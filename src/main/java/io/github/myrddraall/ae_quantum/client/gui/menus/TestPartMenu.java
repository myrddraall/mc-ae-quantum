package io.github.myrddraall.ae_quantum.client.gui.menus;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import appeng.menu.SlotSemantics;
import appeng.menu.guisync.GuiSync;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.implementations.UpgradeableMenu;
import appeng.menu.interfaces.IProgressProvider;
import appeng.menu.slot.RestrictedInputSlot;
import io.github.myrddraall.ae_quantum.common.parts.TestPart;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class TestPartMenu extends UpgradeableMenu<TestPart> implements IProgressProvider {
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

    public TestPartMenu(MenuType<TestPartMenu> menuType, int id, Inventory ip, TestPart host) {
        super(menuType, id, ip, host);
        this._quantumTeleporter = host;
        logger.info("TestPartMenu created: {} {}", menuType, host);
        var inv = host.getSingularityInv();
        this.addSlot(new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.QE_SINGULARITY, inv, 0),
                SlotSemantics.MACHINE_INPUT);
    }

    @Override
    public void broadcastChanges() {
        if (isServerSide()) {
            this.internalCapacitor = this._quantumTeleporter.getInternalCapacitor();
            this.internalCapacitorMax = this._quantumTeleporter.getInternalCapacitorMax();
            this.internalCapacitorChargeRate = this._quantumTeleporter.getInternalCapacitorChargeRate();
        }
        super.broadcastChanges();
    }

    @Override
    public int getCurrentProgress() {
        return (int) this.internalCapacitor;
    }

    @Override
    public int getMaxProgress() {
        return (int) this.internalCapacitorMax;
    }

}
