package com.example.sulferclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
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
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class SulferClientMod implements ClientModInitializer {
    public static final String MOD_ID = "sulfer-client";
    private static final Identifier LOGO_FONT = Identifier.of("minecraft", "uniform");
    private static final int[] THEMES = {
            0xFFE5E5E5, // matte white
            0xFFB45CFF, // purple
            0xFF29A8FF, // blue
            0xFFFF3939  // red
    };
    private static final String[] THEME_NAMES = {"Matte", "Purple", "Blue", "Red"};
    private static int themeIndex = 0;
    private static long menuOpenedAt = System.currentTimeMillis();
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
        return Text.literal(value);
    }

    private static Text logoText(String value) {
        return Text.literal(value).setStyle(Style.EMPTY.withFont(
                new StyleSpriteSource.Font(LOGO_FONT)).withBold(true).withItalic(true));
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
                VanillaHudElements.CHAT, Identifier.of(MOD_ID, "info_hud"), SulferClientMod::renderHud);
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
        List<Text> styled = lines.stream().map(SulferClientMod::sulferText).toList();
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
        private static final int[] STAR_SEEDS = {
                13, 29, 47, 61, 83, 101, 127, 149, 173, 197, 223, 251,
                277, 307, 331, 353, 379, 401, 431, 457, 479, 503, 523, 547,
                571, 593, 617, 641, 661, 683, 709, 733, 757, 787, 809, 827
        };

        private SulferHomeScreen() {
            super(sulferText("Sulfer Client"));
            menuOpenedAt = System.currentTimeMillis();
        }

        @Override
        protected void init() {
            int buttonWidth = Math.min(390, this.width - 80);
            int buttonHeight = 34;
            int x = (this.width - buttonWidth) / 2;
            int y = this.height / 2 - 4;

            this.addDrawableChild(ButtonWidget.builder(sulferText("Singleplayer"),
                    button -> this.client.setScreen(new SelectWorldScreen(this)))
                    .dimensions(x, y, buttonWidth, buttonHeight).build());
            this.addDrawableChild(ButtonWidget.builder(sulferText("Multiplayer"),
                    button -> this.client.setScreen(new MultiplayerScreen(this)))
                    .dimensions(x, y + 43, buttonWidth, buttonHeight).build());
            this.addDrawableChild(ButtonWidget.builder(sulferText("Options"),
                    button -> this.client.setScreen(new OptionsScreen(this, this.client.options)))
                    .dimensions(x, y + 86, buttonWidth, buttonHeight).build());
            this.addDrawableChild(ButtonWidget.builder(sulferText("Quit Game"),
                    button -> this.client.scheduleStop())
                    .dimensions(x, y + 129, buttonWidth, buttonHeight).build());
        }

        private void drawCircle(DrawContext context, int cx, int cy, int radius, int color) {
            for (int dy = -radius; dy <= radius; dy++) {
                int half = (int) Math.floor(Math.sqrt(radius * radius - dy * dy));
                context.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
            }
        }

        private void drawRing(DrawContext context, int cx, int cy, int radius, int color) {
            for (int dy = -radius; dy <= radius; dy++) {
                int outer = (int) Math.floor(Math.sqrt(radius * radius - dy * dy));
                int inner = (int) Math.floor(Math.sqrt(Math.max(0, (radius - 2) * (radius - 2) - dy * dy)));
                context.fill(cx - outer, cy + dy, cx - inner + 1, cy + dy + 1, color);
                context.fill(cx + inner, cy + dy, cx + outer + 1, cy + dy + 1, color);
            }
        }

        private void renderStars(DrawContext context) {
            long elapsed = System.currentTimeMillis() - menuOpenedAt;
            for (int i = 0; i < STAR_SEEDS.length; i++) {
                int seed = STAR_SEEDS[i];
                double phase = elapsed / (2400.0 + (seed % 1700)) + seed;
                int x = Math.floorMod(seed * 37, Math.max(1, this.width));
                int baseY = Math.floorMod(seed * 71, Math.max(1, this.height));
                int drift = (int) ((elapsed / (65.0 + seed % 80)) % Math.max(1, this.height));
                int y = Math.floorMod(baseY + drift, Math.max(1, this.height));
                int size = seed % 9 == 0 ? 2 : 1;
                int alpha = 95 + (int) ((Math.sin(phase) + 1.0) * 75);
                int color = (alpha << 24) | 0x00FFFFFF;
                context.fill(x, y, x + size, y + size, color);
            }
        }

        @Override
        public boolean mouseClicked(Click click, boolean doubled) {
            double mouseX = click.x();
            double mouseY = click.y();
            if (click.button() == 0) {
                int cy = this.height - 28;
                int startX = this.width - 112;
                for (int i = 0; i < THEMES.length; i++) {
                    int cx = startX + i * 28;
                    if (Math.hypot(mouseX - cx, mouseY - cy) <= 11) {
                        themeIndex = i;
                        saveTheme();
                        return true;
                    }
                }
            }
            return super.mouseClicked(click, doubled);
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            context.fill(0, 0, this.width, this.height, 0xFF050608);
            // Low-contrast horizontal light bands keep the background understated.
            for (int i = 0; i < 8; i++) {
                int y = this.height * (i + 1) / 9;
                context.fill(0, y, this.width, y + 1, 0x12000000);
            }
            renderStars(context);

            int centerX = this.width / 2;
            int titleY = Math.max(38, this.height / 2 - 142);
            Text logo = logoText("SULFER CLIENT");
            context.drawCenteredTextWithShadow(this.textRenderer, logo, centerX, titleY, 0xFFFFFFFF);
            context.fill(centerX - 120, titleY + 31, centerX + 120, titleY + 32, accent());

            super.render(context, mouseX, mouseY, delta);

            int cy = this.height - 28;
            int startX = this.width - 112;
            for (int i = 0; i < THEMES.length; i++) {
                int cx = startX + i * 28;
                drawCircle(context, cx, cy, 8, THEMES[i]);
                drawRing(context, cx, cy, 11, i == themeIndex ? 0xFFFFFFFF : 0xFF55585E);
            }
        }
    }
}
