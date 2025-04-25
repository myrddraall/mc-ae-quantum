package io.github.myrddraall.ae_quantum.client.gui.widgets;

import java.util.Collections;
import java.util.List;

import appeng.api.config.RedstoneMode;
import appeng.client.gui.Icon;
import appeng.client.gui.widgets.ServerSettingToggleButton;
import io.github.myrddraall.ae_quantum.common.config.AEQSettings;
import io.github.myrddraall.ae_quantum.common.localization.GuiText;
import net.minecraft.network.chat.Component;

public class TeleporterSendModeButton
        extends ServerSettingToggleButton<RedstoneMode> {

    public TeleporterSendModeButton() {
        super(AEQSettings.TELEPORTER_SEND_MODE, RedstoneMode.IGNORE);
    }

    @Override
    protected Icon getIcon() {
        switch (getCurrentValue()) {
            case HIGH_SIGNAL:
                return (Icon) Icon.REDSTONE_HIGH;
            case LOW_SIGNAL:
                return (Icon) Icon.REDSTONE_LOW;
            case SIGNAL_PULSE:
                return (Icon) Icon.REDSTONE_PULSE;
            case IGNORE:
            default:
                return (Icon) Icon.REDSTONE_IGNORE;
        }
    }

    @Override
    public List<Component> getTooltipMessage() {
        switch (getCurrentValue()) {
            case HIGH_SIGNAL:
                return List.of(GuiText.ScanWithSignal.text());
            case LOW_SIGNAL:
                return List.of(GuiText.ScanWithoutSignal.text());
            case SIGNAL_PULSE:
                return List.of(GuiText.ScanOnPulse.text());
            case IGNORE:
                return List.of(GuiText.ScanContinuously.text());
            default:
                return Collections.emptyList();
        }
    }
}
