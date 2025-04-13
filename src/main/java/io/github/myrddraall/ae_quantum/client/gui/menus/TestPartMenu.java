package io.github.myrddraall.ae_quantum.client.gui.menus;

import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.implementations.UpgradeableMenu;
import io.github.myrddraall.ae_quantum.common.parts.TestPart;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class TestPartMenu extends UpgradeableMenu<TestPart> {
    public static final MenuType<TestPartMenu> TYPE = MenuTypeBuilder
            .create(TestPartMenu::new, TestPart.class)
            .build("test_part");

    public TestPartMenu(MenuType<TestPartMenu> menuType, int id, Inventory ip, TestPart host) {
        super(menuType, id, ip, host);
    }

}
