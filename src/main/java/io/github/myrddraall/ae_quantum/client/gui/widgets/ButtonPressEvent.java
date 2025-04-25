package io.github.myrddraall.ae_quantum.client.gui.widgets;

import net.minecraft.client.gui.components.Button;

public class ButtonPressEvent<TButton extends Button> 
{
    private final TButton _button;
    private final boolean _rightClick;

    public ButtonPressEvent(TButton button, boolean rightClick) {
        _button = button;
        _rightClick = rightClick;
    }

    public TButton getButton() {
        return _button;
    }

    public boolean isRightClick() {
        return _rightClick;
    }
}