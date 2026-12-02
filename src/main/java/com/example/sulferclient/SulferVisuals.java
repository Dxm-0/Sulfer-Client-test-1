package com.example.sulferclient;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/** Shared monochrome background and lightweight animated decoration. */
public final class SulferVisuals {
    private static final int WHITE = 0xFFEDEDED;
    private static final int SOFT = 0x887F7F7F;

    private SulferVisuals() {}

    public static void drawBackground(DrawContext context, int width, int height) {
        context.fill(0, 0, width, height, 0xFF030405);
        // Layered flowing ribbons, drawn as softly highlighted curved strokes.
        long time = System.currentTimeMillis();
        for (int ribbon = 0; ribbon < 5; ribbon++) {
            int previousY = -1;
            for (int x = 0; x <= width; x += 3) {
                double wave = Math.sin((x / (double) Math.max(1, width)) * Math.PI * 2.0
                        + ribbon * 0.82 + time / 5200.0);
                double wave2 = Math.sin((x / (double) Math.max(1, width)) * Math.PI * 3.0
                        - ribbon * 0.4 + time / 7300.0);
                int y = (int) (height * (0.30 + ribbon * 0.105)
                        + wave * height * 0.105 + wave2 * height * 0.035);
                if (previousY >= 0) {
                    int top = Math.min(previousY, y);
                    int bottom = Math.max(previousY, y);
                    context.fill(x - 3, top, x, bottom + 1, ribbon % 2 == 0 ? 0x55777777 : 0x33666666);
                    context.fill(x - 3, top, x, Math.min(bottom + 1, top + 1), 0x99DADADA);
                }
                previousY = y;
            }
        }

        // Drifting monochrome dust and square particles.
        for (int i = 0; i < 74; i++) {
            int seed = i * 7919 + 31;
            int x = Math.floorMod(seed * 37, Math.max(1, width));
            int baseY = Math.floorMod(seed * 71, Math.max(1, height));
            int drift = (int) ((time / (45 + i % 90)) % Math.max(1, height));
            int y = Math.floorMod(baseY + drift, Math.max(1, height));
            int size = i % 11 == 0 ? 3 : (i % 4 == 0 ? 2 : 1);
            int alpha = 65 + (int) ((Math.sin(time / (400.0 + i * 17) + i) + 1) * 85);
            int color = (alpha << 24) | (i % 7 == 0 ? 0x00AFAFAF : 0x00FFFFFF);
            context.fill(x, y, x + size, y + size, color);
        }
    }

    public static void drawGlowBorder(DrawContext context, int x, int y, int width, int height) {
        context.fill(x - 2, y - 2, x + width + 2, y + height + 2, 0x18777777);
        context.fill(x, y, x + width, y + 1, WHITE);
        context.fill(x, y + height - 1, x + width, y + height, WHITE);
        context.fill(x, y, x + 1, y + height, SOFT);
        context.fill(x + width - 1, y, x + width, y + height, SOFT);
    }

    public static void drawGlowText(DrawContext context, TextRenderer renderer, Text text,
                                    int centerX, int y, int color) {
        int x = centerX - renderer.getWidth(text) / 2;
        context.drawTextWithShadow(renderer, text, x - 1, y, 0x66777777);
        context.drawTextWithShadow(renderer, text, x + 1, y, 0x66777777);
        context.drawTextWithShadow(renderer, text, x, y, color);
    }

    public static void drawSubscreenHeader(DrawContext context, TextRenderer renderer,
                                           String title, int width) {
        Text text = Text.literal(title);
        int y = 22;
        drawGlowText(context, renderer, text, width / 2, y, WHITE);
        int center = width / 2;
        context.fill(center - 150, y + 18, center - 65, y + 19, SOFT);
        context.fill(center + 65, y + 18, center + 150, y + 19, SOFT);
    }
}
