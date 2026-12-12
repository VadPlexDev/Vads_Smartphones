package de.kobyakov.vads_smartphones.client.mixin;

import de.kobyakov.vads_smartphones.client.gui.widget.rounded_button.GuiGraphicsExtractorSpriteResolvingExposure;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(GuiGraphicsExtractor.class)
public class GuiGraphicsExtractorMixin implements GuiGraphicsExtractorSpriteResolvingExposure {


    @Shadow
    @Final
    private TextureAtlas guiSprites;

    @Override
    public TextureAtlasSprite vads_smartphones$spriteAtLocation(Identifier location) {
        return this.guiSprites.getSprite(location);
    }
}
