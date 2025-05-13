package io.github.myrddraall.ae_quantum.client.gui.screens;

import appeng.client.gui.implementations.UpgradeableScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ProgressBar;
import appeng.core.definitions.AEItems;
import appeng.menu.SlotSemantics;
import appeng.menu.interfaces.IProgressProvider;
import appeng.util.Platform;
import io.github.myrddraall.ae_quantum.client.gui.menus.TestPartMenu;
import io.github.myrddraall.ae_quantum.client.gui.widgets.BlitterWidget;
import io.github.myrddraall.ae_quantum.client.gui.widgets.ProgressBarWithTooltipFix;
import io.github.myrddraall.ae_quantum.client.gui.widgets.TeleporterRecieveModeButton;
import io.github.myrddraall.ae_quantum.client.gui.widgets.TeleporterSendModeButton;
import io.github.myrddraall.ae_quantum.common.data.teleporter.TeleporterMode;
import io.github.myrddraall.ae_quantum.common.localization.GuiText;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class TestPartScreen extends UpgradeableScreen<TestPartMenu> {
    private final ProgressBar cooldownBarThis;
    private final ProgressBar cooldownBarOther;
    private final ProgressBar energyBarThis;
    private final ProgressBar energyBarOther;
    private final BlitterWidget energySlotBg;
    private final BlitterWidget storageSlotBg;
    private final BlitterWidget energySlotBgOther;
    private final BlitterWidget storageSlotBgOther;
    private final BlitterWidget cooldownBarBgThis;
    private final BlitterWidget cooldownBarBgOther;
    private final BlitterWidget energyBarBgThis;
    private final BlitterWidget energyBarBgOther;
    private final TeleporterSendModeButton redstoneModeSend;
    private final TeleporterRecieveModeButton redstoneModeRecieve;

    public TestPartScreen(TestPartMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
        // logger.info("TestPartScreen created: {} {}", menu, playerInventory);

        energySlotBg = new BlitterWidget(style.getImage("slotBg"));
        widgets.add("energySlotBg", energySlotBg);

        energySlotBgOther = new BlitterWidget(style.getImage("slotBg"));
        widgets.add("energySlotBgOther", energySlotBgOther);

        storageSlotBg = new BlitterWidget(style.getImage("slotBg"));
        widgets.add("storageSlotBg", storageSlotBg);

        storageSlotBgOther = new BlitterWidget(style.getImage("slotBg"));
        widgets.add("storageSlotBgOther", storageSlotBgOther);

        cooldownBarBgThis = new BlitterWidget(style.getImage("energyBarBg"));
        widgets.add("cooldownBarBgThis", cooldownBarBgThis);

        cooldownBarBgOther = new BlitterWidget(style.getImage("energyBarBg"));
        widgets.add("cooldownBarBgOther", cooldownBarBgOther);

        energyBarBgThis = new BlitterWidget(style.getImage("energyBarBg"));
        widgets.add("energyBarBgThis", energyBarBgThis);

        energyBarBgOther = new BlitterWidget(style.getImage("energyBarBg"));
        widgets.add("energyBarBgOther", energyBarBgOther);

        cooldownBarThis = new ProgressBarWithTooltipFix(new IProgressProvider() {
            @Override
            public int getCurrentProgress() {
                return menu.thisSide != null ? (int) menu.thisSide.cooldown() : 0;
            }

            @Override
            public int getMaxProgress() {
                return menu.thisSide != null ? (int) menu.thisSide.cooldownMax() : 1;
            }
        }, style.getImage("cooldownBar"), ProgressBar.Direction.VERTICAL);
        widgets.add("cooldownBarThis", cooldownBarThis);

        cooldownBarOther = new ProgressBarWithTooltipFix(new IProgressProvider() {
            @Override
            public int getCurrentProgress() {
                return menu.otherSide != null ? (int) menu.otherSide.cooldown() : 0;
            }

            @Override
            public int getMaxProgress() {
                return menu.otherSide != null ? (int) menu.otherSide.cooldownMax() : 1;
            }
        }, style.getImage("cooldownBar"), ProgressBar.Direction.VERTICAL);
        widgets.add("cooldownBarOther", cooldownBarOther);

        energyBarThis = new ProgressBarWithTooltipFix(new IProgressProvider() {
            @Override
            public int getCurrentProgress() {
                return menu.thisSide != null
                        ? (int) (menu.thisSide.getCapacitorCharge() / menu.thisSide.getCapacitorChargeMax() * 100)
                        : 0;
            }

            @Override
            public int getMaxProgress() {
                return 100;
            }
        }, style.getImage("energyBar"), ProgressBar.Direction.VERTICAL);
        widgets.add("energyBarThis", energyBarThis);

        energyBarOther = new ProgressBarWithTooltipFix(new IProgressProvider() {
            @Override
            public int getCurrentProgress() {
                return menu.otherSide != null
                        ? (int) (menu.otherSide.getCapacitorCharge() / menu.otherSide.getCapacitorChargeMax() * 100)
                        : 0;
            }

            @Override
            public int getMaxProgress() {
                return 100;
            }
        }, style.getImage("energyBar"), ProgressBar.Direction.VERTICAL);
        widgets.add("energyBarOther", energyBarOther);

        this.redstoneModeSend = new TeleporterSendModeButton();
        addToLeftToolbar(redstoneModeSend);

        this.redstoneModeRecieve = new TeleporterRecieveModeButton();
        addToLeftToolbar(redstoneModeRecieve);

    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();

        var thisSide = menu.thisSide;
        var otherSide = menu.otherSide;

        var linked = thisSide.frequency() != 0 && thisSide.frequency() == otherSide.frequency();
        setTextHidden("link_status", !linked);

        setTextContent("freq_this", GuiText.Frequency.text(thisSide.frequency()));
        setTextContent("freq_other", GuiText.Frequency.text(otherSide.frequency()));

        updateSettingsGui();
        updateOtherSideGui(linked);
        updateCooldownProgressTooltips(linked);
        updateEnergyProgressTooltips(linked);
    }

    private void updateSettingsGui() {
        var thisSide = menu.thisSide;

        var redstoneSend = thisSide.sendMode();
        var redstoneRecieve = thisSide.recieveMode();

        redstoneModeSend.set(redstoneSend);
        redstoneModeRecieve.set(redstoneRecieve);

        redstoneModeSend.setVisibility(showSendModeButton());
        redstoneModeRecieve.setVisibility(showRecieveModeButton());
    }

    private void updateOtherSideGui(boolean linked) {
        if (!linked) {
            cooldownBarBgOther.visible = false;
            cooldownBarOther.visible = false;
            energyBarBgOther.visible = false;
            energyBarOther.visible = false;
            energySlotBgOther.visible = false;
            storageSlotBgOther.visible = false;
            setSlotsHidden(SlotSemantics.PROCESSING_OUTPUTS, true);
            setSlotsHidden(SlotSemantics.STORAGE, true);
        } else {
            cooldownBarBgOther.visible = true;
            cooldownBarOther.visible = true;
            energyBarBgOther.visible = true;
            energyBarOther.visible = true;
            energySlotBgOther.visible = true;
            storageSlotBgOther.visible = true;
            setSlotsHidden(SlotSemantics.PROCESSING_OUTPUTS, false);
            setSlotsHidden(SlotSemantics.STORAGE, false);
        }
    }

    private void updateEnergyProgressTooltips(boolean linked) {
        var thisSide = menu.thisSide;
        var powerThis = GuiText.PowerAmountTooltip.text(
                Platform.formatPower(thisSide.getCapacitorCharge(), false),
                Platform.formatPower(thisSide.getCapacitorChargeMax(), false));
        var rateThis = GuiText.PowerRateTooltip
                .text(Platform.formatPower(thisSide.capacitorChargeRate(), true));

        var tooltipThis = powerThis;
        if (thisSide.isCharging()) {
            tooltipThis = powerThis.append("\n").append(rateThis);
        }
        energyBarThis.setFullMsg(tooltipThis);

        if (linked) {
            var otherSide = menu.otherSide;

            var powerOther = GuiText.PowerAmountTooltip.text(
                    Platform.formatPower(otherSide.getCapacitorCharge(), false),
                    Platform.formatPower(otherSide.getCapacitorChargeMax(), false));
            var rateOther = GuiText.PowerRateTooltip
                    .text(Platform.formatPower(otherSide.capacitorChargeRate(), true));

            var tooltipOther = powerOther;
            if (otherSide.isCharging()) {
                tooltipOther = powerOther.append("\n").append(rateOther);
            }

            energyBarOther.setFullMsg(tooltipOther);
        }

    }

    private void updateCooldownProgressTooltips(boolean linked) {
        var cooldownText = GuiText.Cooldown.text();
        cooldownBarThis.setFullMsg(cooldownText);
        if (linked) {
            cooldownBarOther.setFullMsg(cooldownText);
        }

    }

    private boolean showSendModeButton() {
        if (!menu.hasUpgrade(AEItems.REDSTONE_CARD)) {
            return false;
        }
        return menu.thisSide.mode() != TeleporterMode.RECIEVE_ENTITY;
    }

    private boolean showRecieveModeButton() {
        return menu.hasUpgrade(AEItems.REDSTONE_CARD);
    }
}