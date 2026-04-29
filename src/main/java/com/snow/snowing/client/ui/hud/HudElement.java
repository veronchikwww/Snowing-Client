package com.snow.snowing.client.ui.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import java.awt.*;

public abstract class HudElement {
    protected final MinecraftClient mc = MinecraftClient.getInstance();
    public float x = 10, y = 10;
    public float width = 100, height = 20;
    protected boolean visible = true;
    protected boolean dragging;
    protected float dragOffsetX, dragOffsetY;
    protected float hoverAnim = 0f, openAnim = 0f;
    
    public abstract void render(DrawContext ctx, int screenWidth, int screenHeight, float tickDelta, boolean inChat);
    public abstract String getName();
    
    public void update() {
        hoverAnim = MathHelper.lerp(0.15f, hoverAnim, dragging ? 1f : 0f);
        openAnim = MathHelper.lerp(0.1f, openAnim, visible ? 1f : 0f);
    }
    
    public boolean handleMouseClick(double mx, double my, int button) {
        if (button == 0 && isHovered(mx, my)) { dragging = true; dragOffsetX = (float)(mx - x); dragOffsetY = (float)(my - y); return true; }
        return false;
    }
    
    public void handleMouseRelease(int button) { if (button == 0) dragging = false; }
    public void handleMouseDrag(double mx, double my) { if (dragging) { x = (float)mx - dragOffsetX; y = (float)my - dragOffsetY; clampToScreen(); } }
    private void clampToScreen() { int sw = mc.getWindow().getScaledWidth(), sh = mc.getWindow().getScaledHeight(); x = MathHelper.clamp(x, 0, sw - width); y = MathHelper.clamp(y, 0, sh - height); }
    public boolean isHovered(double mx, double my) { return mx >= x - 2 && mx <= x + width + 2 && my >= y - 2 && my <= y + height + 2; }
    public boolean isVisible() { return visible; }
    public void setVisible(boolean v) { visible = v; }
    
    protected void drawRoundedRect(DrawContext ctx, float x, float y, float w, float h, float r, int color) {
        int xi = (int)x, yi = (int)y, wi = (int)w, hi = (int)h, ri = (int)r;
        ctx.fill(xi + ri, yi, xi + wi - ri, yi + hi, color);
        ctx.fill(xi, yi + ri, xi + wi, yi + hi - ri, color);
        ctx.fill(xi, yi, xi + ri, yi + ri, color);
        ctx.fill(xi + wi - ri, yi, xi + wi, yi + ri, color);
        ctx.fill(xi, yi + hi - ri, xi + ri, yi + hi, color);
        ctx.fill(xi + wi - ri, yi + hi - ri, xi + wi, yi + hi, color);
    }
    
    protected void drawGradientRect(DrawContext ctx, float x, float y, float w, float h, float r, Color top, Color bottom) {
        drawRoundedRect(ctx, x, y, w, h, r, top.getRGB());
    }
    
    protected void drawShadow(DrawContext ctx, float x, float y, float w, float h, float r) {
        for (int i = 0; i < 4; i++) drawRoundedRect(ctx, x - i, y + i, w, h, r, new Color(0, 0, 0, 40 / (i + 1)).getRGB());
    }
}
