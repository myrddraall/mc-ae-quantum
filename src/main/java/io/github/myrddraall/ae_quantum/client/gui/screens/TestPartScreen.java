package io.github.myrddraall.ae_quantum.client.gui.screens;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import appeng.client.gui.implementations.UpgradeableScreen;
import appeng.client.gui.style.ScreenStyle;
import io.github.myrddraall.ae_quantum.client.gui.menus.TestPartMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class TestPartScreen extends UpgradeableScreen<TestPartMenu>  {
    private static final Logger logger = LoggerFactory.getLogger(TestPartScreen.class);

    public TestPartScreen(TestPartMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
        logger.info("TestPartScreen created: {} {}", menu, playerInventory);
    }

}
