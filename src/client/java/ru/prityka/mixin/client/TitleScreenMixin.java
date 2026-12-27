package ru.prityka.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.prityka.PritykaMod;

@Mixin(Screen.class)
public abstract class TitleScreenMixin {
    @Inject(method = "extractPanorama", at = @At("HEAD"), cancellable = true)
    private void prityka$renderCustomTitleBackground(GuiGraphicsExtractor graphics, float partialTick, CallbackInfo ci) {
        if ((Object) this instanceof TitleScreen titleScreen) {
            Identifier texture = PritykaMod.id("textures/gui/title_background.png");
            graphics.blit(texture, 0, 0, titleScreen.width, titleScreen.height,
                    0.0F, 1.0F, 0.0F, 1.0F);
            ci.cancel();
        }
    }
}