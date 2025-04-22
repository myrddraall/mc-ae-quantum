package io.github.myrddraall.ae_quantum.client.gui.screens;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import appeng.client.gui.implementations.UpgradeableScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ProgressBar;
import appeng.core.localization.GuiText;
import appeng.menu.interfaces.IProgressProvider;
import io.github.myrddraall.ae_quantum.client.gui.menus.TestPartMenu;
import io.github.myrddraall.ae_quantum.common.data.TeleporterPads.FrequencyStatus;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class TestPartScreen extends UpgradeableScreen<TestPartMenu> {
    private static final Logger logger = LoggerFactory.getLogger(TestPartScreen.class);

    public TestPartScreen(TestPartMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
        logger.info("TestPartScreen created: {} {}", menu, playerInventory);

        widgets.add("energyBarThis",
                new ProgressBar(new IProgressProvider() {
                    @Override
                    public int getCurrentProgress() {
                        return (int) menu.internalCapacitor;
                    }

                    @Override
                    public int getMaxProgress() {
                        return (int) menu.internalCapacitorMax;
                    }
                }, style.getImage("energyBar"), ProgressBar.Direction.VERTICAL,
                        GuiText.StoredEnergy.text()));
        widgets.add("energyBarOther",
                new ProgressBar(new IProgressProvider() {
                    @Override
                    public int getCurrentProgress() {
                        return (int) menu.internalCapacitorOther;
                    }

                    @Override
                    public int getMaxProgress() {
                        return (int) menu.internalCapacitorMaxOther;
                    }
                }, style.getImage("energyBar"), ProgressBar.Direction.VERTICAL,
                        GuiText.StoredEnergy.text()));
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();
        updateLinkStatus();
    }

    private void updateLinkStatus() {
        setTextHidden("link_status", menu.linkStatus != FrequencyStatus.LINKED);
    }
}