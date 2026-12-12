package de.kobyakov.vads_smartphones.client.gui.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public class EmptyWidget extends AbstractWidget implements Renderable {
    public EmptyWidget(int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty());
    }

    public EmptyWidget(int width, int height) {
        this(0, 0, width, height);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        // Do nothing. Invisble spaces
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        // Do nothing. Invisible spacer
    }
}
