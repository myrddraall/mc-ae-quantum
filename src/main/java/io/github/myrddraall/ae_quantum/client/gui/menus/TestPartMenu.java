package io.github.myrddraall.ae_quantum.client.gui.menus;

import appeng.menu.implementations.UpgradeableMenu;
import appeng.parts.automation.IOBusPart;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class TestPartMenu extends UpgradeableMenu<IOBusPart> {

    public TestPartMenu(MenuType<?> menuType, int id, Inventory ip, IOBusPart host) {
        super(menuType, id, ip, host);
    }

}
