package io.github.myrddraall.ae_quantum.client.gui.widgets;

import javax.annotation.Nonnull;

import appeng.client.gui.style.Blitter;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public class BlitterWidget extends AbstractWidget {
    private final Blitter background;

    public BlitterWidget(Blitter background) {
        super(0, 0, background.getSrcWidth(), background.getSrcHeight(), Component.empty());
        this.background = background;
        this.active = false;
    }

    @Override
    protected void renderWidget(@Nonnull GuiGraphics api, int mouseX, int mouseY, float partialTicks) {
        if (this.visible) {
            int x = this.getX();
            int y = this.getY();
            background.dest(x, y);
            background.blit(api);
        }
    }

    @Override
    protected void updateWidgetNarration(@Nonnull NarrationElementOutput arg0) {
    }

}
