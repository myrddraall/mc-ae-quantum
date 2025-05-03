package io.github.myrddraall.ae_quantum.client.gui.widgets;

import java.util.function.Function;

import javax.annotation.Nullable;

import org.checkerframework.checker.nullness.qual.NonNull;

import appeng.api.config.Setting;
import appeng.client.gui.widgets.SettingToggleButton;

public class SettingsToggleButtonBase<T extends Enum<T>, TButton extends SettingsToggleButtonBase<T, TButton>>
        extends SettingToggleButton<T> {
    private final Function<ButtonPressEvent<TButton>, Boolean> _onPress;

    public SettingsToggleButtonBase(Setting<T> setting) {
        this(setting, null, (evt) -> {
            return false;
        });
    }

    public SettingsToggleButtonBase(Setting<T> setting, Function<ButtonPressEvent<TButton>, Boolean> onPress) {
        this(setting, null, onPress);
    }

    public SettingsToggleButtonBase(Setting<T> setting, T initialValue) {
        this(setting, initialValue, (evt) -> {
            return false;
        });
    }

    public SettingsToggleButtonBase(Setting<T> setting, @Nullable T initialValue,
            @NonNull Function<ButtonPressEvent<TButton>, Boolean> onPress) {
        super(setting, initialValue, new IHandler<SettingToggleButton<T>>() {
            @Override
            @SuppressWarnings("unchecked")
            public void handle(SettingToggleButton<T> button, boolean rightClick) {
                ((TButton) button).handlePress(rightClick);
            }
        });
        this._onPress = onPress;
    }

    protected void handlePress(boolean rightClick) {
        @SuppressWarnings("unchecked")
        var event = new ButtonPressEvent<TButton>((TButton) this, rightClick);
        if (!this._onPress.apply(event)) {
            var next = this.getNextValue(rightClick);
            if (next != null) {
                this.set(next);
            }
        }

    }
}
