package com.example.sulferclient.mixin;

import com.example.sulferclient.SulferVisuals;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenThemeMixin {
    @Inject(method = "renderBackground", at = @At("TAIL"))
    private void sulfer$drawMonochromeBackground(
            DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Screen screen = (Screen) (Object) this;
        SulferVisuals.drawBackground(context, screen.width, screen.height);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void sulfer$decorateWorldAndServerScreens(
            DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Screen screen = (Screen) (Object) this;
        if (screen instanceof SelectWorldScreen) {
            SulferVisuals.drawSubscreenHeader(context, MinecraftClient.getInstance().textRenderer,
                    "SINGLEPLAYER", screen.width);
            SulferVisuals.drawGlowBorder(context, 18, 55, screen.width - 36,
                    Math.max(40, screen.height - 125));
        } else if (screen instanceof MultiplayerScreen) {
            SulferVisuals.drawSubscreenHeader(context, MinecraftClient.getInstance().textRenderer,
                    "MULTIPLAYER", screen.width);
            SulferVisuals.drawGlowBorder(context, 18, 55, screen.width - 36,
                    Math.max(40, screen.height - 125));
        }
    }
}
