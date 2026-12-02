package com.example.sulferclient.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds Sulfer Client's matte-black treatment to vanilla submenus.
 * Vanilla screen widgets and navigation are left intact.
 */
@Mixin(Screen.class)
public abstract class ScreenThemeMixin {
    @Inject(method = "renderBackground", at = @At("TAIL"))
    private void sulfer$darkenMenuBackground(
            DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Screen screen = (Screen) (Object) this;
        context.fill(0, 0, screen.width, screen.height, 0x88000000);
    }
}
