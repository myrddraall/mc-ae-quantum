package io.github.myrddraall.ae_quantum.client.gui.screens;

import appeng.client.gui.implementations.UpgradeableScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.menu.implementations.IOPortMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class TestPartScreen extends UpgradeableScreen<IOPortMenu> {

    public TestPartScreen(IOPortMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
    }
    
}
