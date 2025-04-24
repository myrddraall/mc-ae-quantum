package io.github.myrddraall.ae_quantum.client.gui.widgets;

import java.util.function.Function;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import appeng.api.config.RedstoneMode;
import appeng.client.gui.widgets.SettingToggleButton;
import io.github.myrddraall.ae_quantum.common.config.AEQSettings;

public class TeleporterSendRedstoneToggleButton extends SettingToggleButton<RedstoneMode> {
    private static final Logger logger = LoggerFactory.getLogger(TeleporterSendRedstoneToggleButton.class);

    private final Function<TeleporterSendRedstoneToggleButton, Boolean> _onPress;

    public TeleporterSendRedstoneToggleButton() {
        this(RedstoneMode.IGNORE);
    }

    public TeleporterSendRedstoneToggleButton(RedstoneMode val) {
        this(val, (btn) -> {
            return false;
        });
    }

    public TeleporterSendRedstoneToggleButton(RedstoneMode val,
            Function<TeleporterSendRedstoneToggleButton, Boolean> onPress) {
        super(AEQSettings.TELEPORTER_SEND_MODE, val, new IHandler<SettingToggleButton<RedstoneMode>>() {
            @Override
            public void handle(SettingToggleButton<RedstoneMode> button, boolean rightClick) {
                ((TeleporterSendRedstoneToggleButton) button).handlePress(rightClick);
            }
        });
        this._onPress = onPress;
    }

    private void handlePress(boolean rightClick) {
        logger.info("Button '{}' {} clicked", getSetting().getName(), rightClick ? "right" : "left");
        // super.onPress();
    }

}
