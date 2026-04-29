package com.snow.snowing.client.ui.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import java.awt.*;

public class WatermarkHud extends HudElement {
    private float pulse = 0f;
    private final Color accentColor = new Color(138, 43, 226);
    
    public WatermarkHud() {
        this.x = 8;
        this.y = 8;
        this.width = 160;
        this.height = 24;
    }
    
    @Override
    public String getName() { return "Watermark"; }
    
    @Override
    public void update() {
        super.update();
        pulse = (float) (Math.sin(System.currentTimeMillis() / 600.0) * 0.15 + 0.85);
    }
    
    @Override
    public void render(DrawContext ctx, int sw, int sh, float delta, boolean inChat) {
        String playerName = mc.getSession().getUsername();
        String text = "SNOWING • " + playerName;
        
        int textWidth = mc.textRenderer.getWidth(text);
        width = textWidth + 24;
        
        float alpha = openAnim;
        if (alpha < 0.01f) return;
        
        // Тень
        drawShadow(ctx, x, y, width, height, 6);
        
        // Основной фон с градиентом
        drawGradientRect(ctx, x, y, width, height, 6, 
                new Color(15, 12, 22, (int)(240 * alpha)), 
                new Color(10, 8, 18, (int)(240 * alpha)));
        
        // Акцентная полоса (пульсирует)
        int accent = new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), (int)(200 * alpha * pulse)).getRGB();
        drawRoundedRect(ctx, x, y, 3, height, 3, accent);
        
        // Иконка
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("❄"), (int)(x + 8), (int)(y + height/2 - 4), 
                new Color(180, 220, 255, (int)(255 * alpha)).getRGB());
        
        // Текст
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal(text), (int)(x + 20), (int)(y + height/2 - 4), 
                new Color(230, 225, 245, (int)(255 * alpha)).getRGB());
        
        // Обводка при перетаскивании
        if (dragging || hoverAnim > 0.1f) {
            drawRoundedRect(ctx, x - 1, y - 1, width + 2, height + 2, 6, 
                    new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), (int)(80 * hoverAnim)).getRGB());
        }
    }
}
