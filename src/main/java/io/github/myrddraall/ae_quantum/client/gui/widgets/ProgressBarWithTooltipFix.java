package io.github.myrddraall.ae_quantum.client.gui.widgets;

import appeng.client.gui.style.Blitter;
import appeng.client.gui.widgets.ProgressBar;
import appeng.menu.interfaces.IProgressProvider;
import net.minecraft.network.chat.Component;

public class ProgressBarWithTooltipFix extends ProgressBar {

    public ProgressBarWithTooltipFix(IProgressProvider source, Blitter blitter, Direction dir) {
        super(source, blitter, dir);
    }

    public ProgressBarWithTooltipFix(IProgressProvider source, Blitter blitter, Direction dir, Component title) {
        super(source, blitter, dir, title);
    }

    @Override
    public boolean isTooltipAreaVisible() {
        return this.visible && this.active;
     }

}
