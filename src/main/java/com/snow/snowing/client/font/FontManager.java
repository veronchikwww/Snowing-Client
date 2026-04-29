package com.snow.snowing.client.font;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class FontManager {
    private static final FontManager INSTANCE = new FontManager();
    
    public final CustomFontRenderer TITLE = new CustomFontRenderer(1.5f);
    public final CustomFontRenderer HEADER = new CustomFontRenderer(1.2f);
    public final CustomFontRenderer NORMAL = new CustomFontRenderer(1.0f);
    public final CustomFontRenderer SMALL = new CustomFontRenderer(0.8f);
    public final CustomFontRenderer ICONS = new CustomFontRenderer(1.2f);
    
    public static FontManager getInstance() {
        return INSTANCE;
    }
    
    public static class CustomFontRenderer {
        private final float scale;
        private final TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
        
        public CustomFontRenderer(float scale) {
            this.scale = scale;
        }
        
        public void drawString(DrawContext context, String text, float x, float y, int color) {
            context.getMatrices().push();
            context.getMatrices().translate(x, y, 0);
            context.getMatrices().scale(scale, scale, 1f);
            context.drawTextWithShadow(textRenderer, Text.literal(text), 0, 0, color);
            context.getMatrices().pop();
        }
        
        public void drawCenteredString(DrawContext context, String text, float x, float y, int color) {
            float width = getStringWidth(text);
            drawString(context, text, x - width / 2f, y, color);
        }
        
        public void drawStringWithShadow(DrawContext context, String text, float x, float y, int color) {
            drawString(context, text, x, y, color);
        }
        
        public int getStringWidth(String text) {
            return (int)(textRenderer.getWidth(text) * scale);
        }
        
        public float getHeight() {
            return textRenderer.fontHeight * scale;
        }
    }
}
