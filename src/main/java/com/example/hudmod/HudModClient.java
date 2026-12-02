package com.example.hudmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class HudModClient implements ClientModInitializer {
    public static final String MOD_ID = "hudmod";
    private static final Identifier SULFER_FONT = Identifier.of(MOD_ID, "mochi_boom");
    private static final int[] THEMES = {
            0xFFB58AFF, // purple
            0xFFFF5577, // red/pink
            0xFF39C8FF, // blue
            0xFF42D68A, // green
            0xFFFFBD45  // gold
    };
    private static final String[] THEME_NAMES = {"Purple", "Rose", "Blue", "Green", "Gold"};
    private static int themeIndex = 0;
    private static final Path CONFIG_FILE =
            FabricLoader.getInstance().getConfigDir().resolve("sulfer-client-theme.txt");

    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
    private static KeyBinding toggleHudKey;
    private static KeyBinding toggleSprintKey;
    private static boolean hudVisible = true;
    private static boolean autoSprint = false;

    private static int accent() {
        return THEMES[Math.floorMod(themeIndex, THEMES.length)];
    }

    private static Text sulferText(String value) {
        return Text.literal(value).setStyle(Style.EMPTY.withFont(SULFER_FONT));
    }

    private static void loadTheme() {
        try {
            if (Files.exists(CONFIG_FILE)) {
                themeIndex = Math.floorMod(Integer.parseInt(Files.readString(CONFIG_FILE).trim()), THEMES.length);
            }
        } catch (Exception ignored) {
            themeIndex = 0;
        }
    }

    private static void saveTheme() {
        try {
            Files.createDirectories(CONFIG_FILE.getParent());
            Files.writeString(CONFIG_FILE, Integer.toString(themeIndex));
        } catch (IOException ignored) {
            // The theme still works for this session if saving is unavailable.
        }
    }

    @Override
    public void onInitializeClient() {
        loadTheme();

        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key." + MOD_ID + ".toggle_hud", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY));
        toggleSprintKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key." + MOD_ID + ".toggle_sprint", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.currentScreen instanceof TitleScreen) {
                client.setScreen(new SulferHomeScreen());
            }
            onTick(client);
        });

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT, Identifier.of(MOD_ID, "info_hud"), HudModClient::renderHud);
    }

    private void onTick(MinecraftClient client) {
        if (client.player == null) return;

        while (toggleHudKey.wasPressed()) {
            hudVisible = !hudVisible;
            client.player.sendMessage(sulferText("HUD: " + (hudVisible ? "ON" : "OFF")), true);
        }
        while (toggleSprintKey.wasPressed()) {
            autoSprint = !autoSprint;
            client.player.sendMessage(sulferText("Auto-Sprint: " + (autoSprint ? "ON" : "OFF")), true);
        }
        if (autoSprint && client.options.forwardKey.isPressed()
                && !client.player.isSneaking() && !client.player.horizontalCollision
                && client.player.getHungerManager().getFoodLevel() > 6) {
            client.player.setSprinting(true);
        }
    }

    private static void renderHud(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!hudVisible || client.player == null || client.options.hudHidden) return;

        List<String> lines = new ArrayList<>();
        lines.add("SULFER CLIENT");
        lines.add("FPS: " + client.getCurrentFps());
        lines.add(String.format("XYZ: %.1f / %.1f / %.1f",
                client.player.getX(), client.player.getY(), client.player.getZ()));
        lines.add("Facing: " + client.player.getHorizontalFacing().asString());
        if (autoSprint) lines.add("Auto-Sprint: ON");

        TextRenderer renderer = client.textRenderer;
        List<Text> styled = lines.stream().map(HudModClient::sulferText).toList();
        int padding = 5;
        int lineHeight = 13;
        int x = 8, y = 8, maxWidth = 0;
        for (Text line : styled) maxWidth = Math.max(maxWidth, renderer.getWidth(line));

        context.fill(x - padding, y - padding, x + maxWidth + padding,
                y + lines.size() * lineHeight + padding - 2, 0xB0101420);
        context.fill(x - padding, y - padding, x + maxWidth + padding, y - padding + 2, accent());
        for (int i = 0; i < styled.size(); i++) {
            context.drawTextWithShadow(renderer, styled.get(i), x, y + i * lineHeight,
                    i == 0 ? accent() : 0xFFFFFFFF);
        }
    }

    private static class SulferHomeScreen extends Screen {
        private SulferHomeScreen() {
            super(sulferText("Sulfer Client"));
        }

        @Override
        protected void init() {
            int buttonWidth = 230;
            int buttonHeight = 23;
            int x = (this.width - buttonWidth) / 2;
            int y = this.height / 2 - 8;

            // Top-right palette control: click to cycle through five accent colours.
            this.addDrawableChild(ButtonWidget.builder(sulferText("✿"),
                    button -> {
                        themeIndex = (themeIndex + 1) % THEMES.length;
                        saveTheme();
                        button.setMessage(sulferText("✿"));
                    }).dimensions(this.width - 36, 8, 28, 24).build());

            this.addDrawableChild(ButtonWidget.builder(sulferText("Singleplayer"),
                    button -> this.client.setScreen(new SelectWorldScreen(this)))
                    .dimensions(x, y, buttonWidth, buttonHeight).build());
            this.addDrawableChild(ButtonWidget.builder(sulferText("Multiplayer"),
                    button -> this.client.setScreen(new MultiplayerScreen(this)))
                    .dimensions(x, y + 28, buttonWidth, buttonHeight).build());
            this.addDrawableChild(ButtonWidget.builder(sulferText("Options"),
                    button -> this.client.setScreen(new OptionsScreen(this, this.client.options)))
                    .dimensions(x, y + 56, buttonWidth, buttonHeight).build());
            this.addDrawableChild(ButtonWidget.builder(sulferText("Quit Game"),
                    button -> this.client.scheduleStop())
                    .dimensions(x, y + 84, buttonWidth, buttonHeight).build());
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            this.renderBackground(context, mouseX, mouseY, delta);
            int centerX = this.width / 2;
            int titleY = this.height / 2 - 83;
            int color = accent();

            context.fill(centerX - 165, titleY - 12, centerX + 165, titleY + 43, 0xC0101420);
            context.fill(centerX - 165, titleY - 12, centerX + 165, titleY - 8, color);
            context.drawCenteredTextWithShadow(this.textRenderer,
                    sulferText("SULFER CLIENT"), centerX, titleY, 0xFFFFFFFF);
            context.drawCenteredTextWithShadow(this.textRenderer,
                    sulferText("Minecraft 1.21.11  •  Fabric Edition"),
                    centerX, titleY + 23, 0xFFD0C8E8);

            super.render(context, mouseX, mouseY, delta);
            context.drawCenteredTextWithShadow(this.textRenderer,
                    sulferText("Theme: " + THEME_NAMES[themeIndex] + "  •  Click ✿ to change"),
                    centerX, this.height - 28, color);
        }
    }
}
