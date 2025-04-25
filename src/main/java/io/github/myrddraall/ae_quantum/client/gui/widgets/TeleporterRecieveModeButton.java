package io.github.myrddraall.ae_quantum.client.gui.widgets;

import java.util.Collections;
import java.util.List;

import appeng.api.config.RedstoneMode;
import appeng.client.gui.Icon;
import appeng.client.gui.widgets.ServerSettingToggleButton;
import io.github.myrddraall.ae_quantum.common.config.AEQSettings;
import io.github.myrddraall.ae_quantum.common.localization.GuiText;
import net.minecraft.network.chat.Component;

public class TeleporterRecieveModeButton
        extends ServerSettingToggleButton<RedstoneMode> {

    public TeleporterRecieveModeButton() {
        super(AEQSettings.TELEPORTER_RECIEVE_MODE, RedstoneMode.IGNORE);
    }

    @Override
    protected Icon getIcon() {
        switch (getCurrentValue()) {
            case HIGH_SIGNAL:
                return (Icon) Icon.REDSTONE_HIGH;
            case LOW_SIGNAL:
                return (Icon) Icon.REDSTONE_LOW;
            case IGNORE:
            default:
                return (Icon) Icon.REDSTONE_IGNORE;
        }
    }

    @Override
    public List<Component> getTooltipMessage() {
        switch (getCurrentValue()) {
            case HIGH_SIGNAL:
                return List.of(GuiText.RecieveWithSignal.text());
            case LOW_SIGNAL:
                return List.of(GuiText.RecieveWithoutSignal.text());
            case IGNORE:
                return List.of(GuiText.RecieveContinuously.text());
            default:
                return Collections.emptyList();
        }
    }
}
