package com.snow.snowing.client.ui.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class DesktopHud extends HudElement {
    private float fps = 0, xPos = 0, yPos = 0, zPos = 0, speed = 0, pulse = 0f;
    private final Color accentColor = new Color(138, 43, 226);
    public DesktopHud() { this.x = 8; this.y = 8; }
    @Override public String getName() { return "Desktop"; }
    @Override public void update() {
        super.update();
        if (mc.player != null) {
            fps = MathHelper.lerp(0.1f, fps, mc.getCurrentFps());
            xPos = MathHelper.lerp(0.1f, xPos, (float)mc.player.getX());
            yPos = MathHelper.lerp(0.1f, yPos, (float)mc.player.getY());
            zPos = MathHelper.lerp(0.1f, zPos, (float)mc.player.getZ());
            double dx = mc.player.getX() - mc.player.prevX, dz = mc.player.getZ() - mc.player.prevZ;
            speed = MathHelper.lerp(0.1f, speed, (float)(Math.sqrt(dx*dx + dz*dz) * 20));
        }
        pulse = (float)(Math.sin(System.currentTimeMillis() / 600.0) * 0.15 + 0.85);
    }
    @Override public void render(DrawContext ctx, int sw, int sh, float delta, boolean inChat) {
        float alpha = openAnim; if (alpha < 0.01f || mc.player == null) return;
        String pn = mc.getSession().getUsername(); if (pn.length() > 12) pn = pn.substring(0, 10) + "..";
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        float b1w = Math.max(80, mc.textRenderer.getWidth(pn) + 45);
        drawShadow(ctx, x, y, b1w, 20, 6); drawGradientRect(ctx, x, y, b1w, 20, 6, new Color(15,12,22,230), new Color(10,8,18,230));
        drawRoundedRect(ctx, x, y, 3, 20, 3, new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), (int)(200*pulse)).getRGB());
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal((int)fps+" FPS"), (int)(x+8), (int)(y+6), new Color(180,220,255).getRGB());
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal(pn), (int)(x+b1w-mc.textRenderer.getWidth(pn)-8), (int)(y+6), Color.WHITE.getRGB());
        float b2w = 60, b2x = x + b1w + 4;
        drawShadow(ctx, b2x, y, b2w, 20, 6); drawGradientRect(ctx, b2x, y, b2w, 20, 6, new Color(15,12,22,230), new Color(10,8,18,230));
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("🕒"), (int)(b2x+6), (int)(y+6), new Color(255,200,100).getRGB());
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal(time), (int)(b2x+22), (int)(y+6), Color.WHITE.getRGB());
        float b3y = y + 24; String xyz = String.format("%.0f %.0f %.0f", xPos, yPos, zPos);
        float b3w = Math.max(100, mc.textRenderer.getWidth(xyz)+20);
        drawShadow(ctx, x, b3y, b3w, 18, 6); drawGradientRect(ctx, x, b3y, b3w, 18, 6, new Color(15,12,22,230), new Color(10,8,18,230));
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("📍"), (int)(x+6), (int)(b3y+5), new Color(100,200,255).getRGB());
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal(xyz), (int)(x+22), (int)(b3y+5), new Color(200,200,200).getRGB());
        float b4y = b3y + 22; String spd = String.format("%.1f b/s", speed);
        float b4w = Math.max(80, mc.textRenderer.getWidth(spd)+20);
        drawShadow(ctx, x, b4y, b4w, 18, 6); drawGradientRect(ctx, x, b4y, b4w, 18, 6, new Color(15,12,22,230), new Color(10,8,18,230));
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("⚡"), (int)(x+6), (int)(b4y+5), new Color(255,255,100).getRGB());
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal(spd), (int)(x+22), (int)(b4y+5), Color.WHITE.getRGB());
        width = Math.max(b1w+b2w+4, Math.max(b3w,b4w)); height = b4y - y + 18;
        if (dragging) drawRoundedRect(ctx, x-1, y-1, width+2, height+2, 6, new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 100).getRGB());
    }
}
