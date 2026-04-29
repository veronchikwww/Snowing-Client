package com.snow.snowing.client.ui.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import java.awt.*;
import java.text.DecimalFormat;

public class InfoHud extends HudElement {
    private final Color accentColor = new Color(138, 43, 226);
    private final DecimalFormat df = new DecimalFormat("#.#");
    private float smoothFps = 0, smoothSpeed = 0;
    private float xPos = 0, yPos = 0, zPos = 0;
    
    public InfoHud() {
        this.x = 8;
        this.y = 120;
        this.width = 120;
        this.height = 70;
    }
    
    @Override
    public String getName() { return "Info"; }
    
    @Override
    public void update() {
        super.update();
        if (mc.player != null) {
            smoothFps = MathHelper.lerp(0.1f, smoothFps, mc.getCurrentFps());
            xPos = MathHelper.lerp(0.1f, xPos, (float)mc.player.getX());
            yPos = MathHelper.lerp(0.1f, yPos, (float)mc.player.getY());
            zPos = MathHelper.lerp(0.1f, zPos, (float)mc.player.getZ());
            double dx = mc.player.getX() - mc.player.prevX;
            double dz = mc.player.getZ() - mc.player.prevZ;
            smoothSpeed = MathHelper.lerp(0.1f, smoothSpeed, (float)(Math.sqrt(dx*dx + dz*dz) * 20));
        }
    }
    
    @Override
    public void render(DrawContext ctx, int sw, int sh, float delta, boolean inChat) {
        if (mc.player == null) return;
        
        float alpha = openAnim;
        if (alpha < 0.01f) return;
        
        drawShadow(ctx, x, y, width, height, 6);
        drawGradientRect(ctx, x, y, width, height, 6,
                new Color(15, 12, 22, (int)(230 * alpha)),
                new Color(10, 8, 18, (int)(230 * alpha)));
        
        float textY = y + 8;
        float lineH = 16;
        
        // FPS
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("FPS:"), (int)(x + 8), (int)textY, 
                new Color(160, 150, 200, (int)(200 * alpha)).getRGB());
        int fpsColor = smoothFps > 120 ? new Color(100, 255, 100).getRGB() : smoothFps > 60 ? new Color(255, 255, 100).getRGB() : new Color(255, 100, 100).getRGB();
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal(String.valueOf((int)smoothFps)), (int)(x + 50), (int)textY, fpsColor);
        textY += lineH;
        
        // XYZ
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("XYZ:"), (int)(x + 8), (int)textY, 
                new Color(160, 150, 200, (int)(200 * alpha)).getRGB());
        String coords = String.format("%.0f %.0f %.0f", xPos, yPos, zPos);
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal(coords), (int)(x + 50), (int)textY, new Color(220, 210, 240).getRGB());
        textY += lineH;
        
        // Speed
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("BPS:"), (int)(x + 8), (int)textY, 
                new Color(160, 150, 200, (int)(200 * alpha)).getRGB());
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal(df.format(smoothSpeed)), (int)(x + 50), (int)textY, accentColor.getRGB());
        
        width = Math.max(120, mc.textRenderer.getWidth(coords) + 60);
        height = 70;
        
        if (dragging || hoverAnim > 0.1f) {
            drawRoundedRect(ctx, x - 1, y - 1, width + 2, height + 2, 6, 
                    new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), (int)(80 * hoverAnim)).getRGB());
        }
    }
}
