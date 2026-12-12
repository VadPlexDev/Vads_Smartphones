package de.kobyakov.vads_smartphones.client.gui.widget.rounded_button;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class RoundedImageButton extends ImageButton {
    private final float rounding;

    public RoundedImageButton(int x, int y, int width, int height, WidgetSprites sprites, OnPress onPress, Component message, float rounding) {
        super(x, y, width, height, sprites, onPress, message);
        this.rounding = rounding;
    }

    public RoundedImageButton(int width, int height, WidgetSprites sprites, OnPress onPress, Component message, float rounding) {
        super(width, height, sprites, onPress, message);

        this.rounding = rounding;
    }

    public RoundedImageButton(int x, int y, int width, int height, WidgetSprites sprites, OnPress onPress, float rounding) {
        super(x, y, width, height, sprites, onPress);

        this.rounding = rounding;
    }

    @Override
    public void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        Identifier spriteLocation = this.sprites.get(this.isActive(), this.isHoveredOrFocused());
        TextureAtlasSprite sprite = ((GuiGraphicsExtractorSpriteResolvingExposure) graphics).vads_smartphones$spriteAtLocation(spriteLocation);
        graphics.axolotlclient_rendering$roundedBlit(sprite.atlasLocation(), this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, sprite.getU0(), sprite.getU1(), sprite.getV0(), sprite.getV1(), rounding);
    }
}
