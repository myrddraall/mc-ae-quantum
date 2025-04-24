package io.github.myrddraall.ae_quantum.client.gui.screens;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import appeng.api.config.RedstoneMode;
import appeng.api.config.Setting;
import appeng.api.config.Settings;

import appeng.client.gui.implementations.UpgradeableScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ProgressBar;
import appeng.client.gui.widgets.ServerSettingToggleButton;
import appeng.client.gui.widgets.SettingToggleButton;
import appeng.core.definitions.AEItems;
import appeng.menu.SlotSemantics;
import appeng.menu.interfaces.IProgressProvider;
import appeng.util.Platform;
import io.github.myrddraall.ae_quantum.client.gui.menus.TestPartMenu;
import io.github.myrddraall.ae_quantum.client.gui.widgets.BlitterWidget;
import io.github.myrddraall.ae_quantum.client.gui.widgets.ProgressBarWithTooltipFix;
import io.github.myrddraall.ae_quantum.client.gui.widgets.TeleporterSendRedstoneToggleButton;
import io.github.myrddraall.ae_quantum.common.data.teleporter.LinkStatus;
import io.github.myrddraall.ae_quantum.common.localization.GuiText;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class TestPartScreen extends UpgradeableScreen<TestPartMenu> {
    private static final Logger logger = LoggerFactory.getLogger(TestPartScreen.class);

    private final ProgressBar energyBarThis;
    private final ProgressBar energyBarOther;
    private final BlitterWidget energySlotBg;
    private final BlitterWidget storageSlotBg;
    private final BlitterWidget energySlotBgOther;
    private final BlitterWidget storageSlotBgOther;
    private final BlitterWidget energyBarBgThis;
    private final BlitterWidget energyBarBgOther;
    private final TeleporterSendRedstoneToggleButton redstoneModeSend;
    private final SettingToggleButton<RedstoneMode> redstoneModeRecieve;

    public TestPartScreen(TestPartMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
        logger.info("TestPartScreen created: {} {}", menu, playerInventory);

        energySlotBg = new BlitterWidget(style.getImage("slotBg"));
        widgets.add("energySlotBg", energySlotBg);

        energySlotBgOther = new BlitterWidget(style.getImage("slotBg"));
        widgets.add("energySlotBgOther", energySlotBgOther);

        storageSlotBg = new BlitterWidget(style.getImage("slotBg"));
        widgets.add("storageSlotBg", storageSlotBg);

        storageSlotBgOther = new BlitterWidget(style.getImage("slotBg"));
        widgets.add("storageSlotBgOther", storageSlotBgOther);

        energyBarBgThis = new BlitterWidget(style.getImage("energyBarBg"));
        widgets.add("energyBarBgThis", energyBarBgThis);

        energyBarBgOther = new BlitterWidget(style.getImage("energyBarBg"));
        widgets.add("energyBarBgOther", energyBarBgOther);

        energyBarThis = new ProgressBarWithTooltipFix(new IProgressProvider() {
            @Override
            public int getCurrentProgress() {
                return (int) menu.internalCapacitor;
            }

            @Override
            public int getMaxProgress() {
                return (int) menu.internalCapacitorMax;
            }
        }, style.getImage("energyBar"), ProgressBar.Direction.VERTICAL);
        widgets.add("energyBarThis", energyBarThis);

        energyBarOther = new ProgressBarWithTooltipFix(new IProgressProvider() {
            @Override
            public int getCurrentProgress() {
                return (int) menu.internalCapacitorOther;
            }

            @Override
            public int getMaxProgress() {
                return (int) menu.internalCapacitorMaxOther;
            }
        }, style.getImage("energyBar"), ProgressBar.Direction.VERTICAL);
        widgets.add("energyBarOther", energyBarOther);

        this.redstoneModeSend = new TeleporterSendRedstoneToggleButton();
        addToLeftToolbar(this.redstoneModeSend);

        this.redstoneModeRecieve = new ServerSettingToggleButton<>(
                Settings.REDSTONE_EMITTER, RedstoneMode.LOW_SIGNAL);
        addToLeftToolbar(this.redstoneModeRecieve);

    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();
        var redstoneSend = this.menu.getRedStoneMode();
        var redstoneRecieve = this.menu.getRedStoneRecieveMode();

        this.redstoneModeSend.set(redstoneSend);
        this.redstoneModeRecieve.set(redstoneRecieve);
        if(redstoneRecieve == RedstoneMode.LOW_SIGNAL) {
            this.redstoneModeRecieve.setTooltip(Tooltip.create(GuiText.Linked.text()));
        } else {
            this.redstoneModeRecieve.setTooltip(Tooltip.create(GuiText.TeleporterPads.text()));
            
        }



        this.redstoneModeSend.setVisibility(menu.hasUpgrade(AEItems.REDSTONE_CARD));
        this.redstoneModeRecieve.setVisibility(menu.hasUpgrade(AEItems.REDSTONE_CARD));

        setTextHidden("link_status", menu.linkStatus != LinkStatus.LINKED);

        updateOtherSideGui();
        updateProgressBars();
    }

    private void updateOtherSideGui() {
        if (menu.linkStatus != LinkStatus.LINKED) {
            energyBarBgOther.visible = false;
            energyBarOther.visible = false;
            energySlotBgOther.visible = false;
            storageSlotBgOther.visible = false;
            this.setSlotsHidden(SlotSemantics.PROCESSING_OUTPUTS, true);
            this.setSlotsHidden(SlotSemantics.STORAGE, true);
        } else {
            energyBarBgOther.visible = true;
            energyBarOther.visible = true;
            energySlotBgOther.visible = true;
            storageSlotBgOther.visible = true;
            this.setSlotsHidden(SlotSemantics.PROCESSING_OUTPUTS, false);
            this.setSlotsHidden(SlotSemantics.STORAGE, false);
        }
    }

    private void updateProgressBars() {
        var powerThis = GuiText.PowerAmountTooltip.text(Platform.formatPower(menu.internalCapacitor, false),
                Platform.formatPower(menu.internalCapacitorMax, false));
        var rateThis = GuiText.PowerRateTooltip.text(Platform.formatPower(menu.internalCapacitorChargeRate, true));
        var powerOther = GuiText.PowerAmountTooltip.text(Platform.formatPower(menu.internalCapacitorOther, false),
                Platform.formatPower(menu.internalCapacitorMaxOther, false));
        var rateOther = GuiText.PowerRateTooltip
                .text(Platform.formatPower(menu.internalCapacitorChargeRateOther, true));

        var tooltipThis = powerThis;
        if (menu.internalCapacitor < menu.internalCapacitorMax) {
            tooltipThis = powerThis.append("\n").append(rateThis);
        }

        var tooltipOther = powerOther;
        if (menu.internalCapacitorOther < menu.internalCapacitorMaxOther) {
            tooltipOther = powerOther.append("\n").append(rateOther);
        }

        this.energyBarThis.setFullMsg(tooltipThis);
        this.energyBarOther.setFullMsg(tooltipOther);
    }
}