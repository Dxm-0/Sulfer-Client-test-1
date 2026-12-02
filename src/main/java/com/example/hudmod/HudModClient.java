package com.example.hudmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class HudModClient implements ClientModInitializer {
    public static final String MOD_ID = "hudmod";

    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));

    private static KeyBinding toggleHudKey;
    private static KeyBinding toggleSprintKey;

    private static boolean hudVisible = true;
    private static boolean autoSprint = false;

    @Override
    public void onInitializeClient() {
        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key." + MOD_ID + ".toggle_hud",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                CATEGORY));

        toggleSprintKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key." + MOD_ID + ".toggle_sprint",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.of(MOD_ID, "info_hud"),
                HudModClient::renderHud);
    }

    private void onTick(MinecraftClient client) {
        if (client.player == null) return;

        while (toggleHudKey.wasPressed()) {
            hudVisible = !hudVisible;
            client.player.sendMessage(
                    Text.literal("HUD: " + (hudVisible ? "ON" : "OFF")), true);
        }

        while (toggleSprintKey.wasPressed()) {
            autoSprint = !autoSprint;
            client.player.sendMessage(
                    Text.literal("Auto-Sprint: " + (autoSprint ? "ON" : "OFF")), true);
        }

        if (autoSprint
                && client.options.forwardKey.isPressed()
                && !client.player.isSneaking()
                && !client.player.horizontalCollision
                && client.player.getHungerManager().getFoodLevel() > 6) {
            client.player.setSprinting(true);
        }
    }

    private static void renderHud(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!hudVisible || client.player == null || client.options.hudHidden) return;

        List<String> lines = new ArrayList<>();
        lines.add("FPS: " + client.getCurrentFps());
        lines.add(String.format("XYZ: %.1f / %.1f / %.1f",
                client.player.getX(), client.player.getY(), client.player.getZ()));
        lines.add("Facing: " + client.player.getHorizontalFacing().asString());
        if (autoSprint) lines.add("Auto-Sprint: ON");

        TextRenderer font = client.textRenderer;
        int padding = 3;
        int lineHeight = font.fontHeight + 2;
        int x = 4;
        int y = 4;

        int maxWidth = 0;
        for (String line : lines) maxWidth = Math.max(maxWidth, font.getWidth(line));

        // Semi-transparent background panel (ARGB)
        context.fill(x - padding, y - padding,
                x + maxWidth + padding, y + lines.size() * lineHeight + padding - 2,
                0x90000000);

        for (int i = 0; i < lines.size(); i++) {
            // Colors need the alpha byte set (0xFF...) in 1.21.6+
            context.drawTextWithShadow(font, lines.get(i), x, y + i * lineHeight, 0xFFFFFFFF);
        }
    }
}
