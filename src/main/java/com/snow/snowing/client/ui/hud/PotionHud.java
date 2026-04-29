package com.snow.snowing.client.ui.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.text.Text;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PotionHud extends HudElement {
    private final Color acc = new Color(138, 43, 226);
    public PotionHud() { x = 8; y = 200; }
    @Override public String getName() { return "Potion"; }
    
    @Override
    public void render(DrawContext ctx, int sw, int sh, float delta, boolean inChat) {
        List<StatusEffectInstance> e = new ArrayList<>();
        if (mc.player != null) e.addAll(mc.player.getStatusEffects());
        
        if (!inChat && e.isEmpty()) return;
        float a = openAnim; if (a < 0.01f) return;
        
        float ih = 22, lh = 24 + e.size() * ih, mw = 80;
        drawShadow(ctx, x, y, width, lh, 6);
        drawGradientRect(ctx, x, y, width, lh, 6, new Color(15, 12, 22, 230), new Color(10, 8, 18, 230));
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("⚗ POTIONS"), (int)(x + 8), (int)(y + 7), acc.getRGB());
        ctx.fill((int)(x + 6), (int)(y + 20), (int)(x + width - 6), (int)(y + 21), new Color(60, 50, 80, 100).getRGB());
        
        if (inChat && e.isEmpty()) {
            height = 40; width = 110;
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal("No effects"), (int)(x + 10), (int)(y + 30), new Color(160, 150, 180).getRGB());
        } else {
            float iy = y + 26;
            for (StatusEffectInstance ef : e) {
                String n = ef.getEffectType().value().getName().getString();
                int l = ef.getAmplifier() + 1;
                String t = n + (l > 1 ? " " + toRoman(l) : ""), d = format(ef.getDuration() / 20);
                int icon = getEffectColor(ef);
                drawRoundedRect(ctx, x + 6, iy + 4, 12, 12, 3, icon);
                ctx.drawTextWithShadow(mc.textRenderer, Text.literal(t), (int)(x + 24), (int)(iy + 6), Color.WHITE.getRGB());
                ctx.drawTextWithShadow(mc.textRenderer, Text.literal(d), (int)(x + width - mc.textRenderer.getWidth(d) - 8), (int)(iy + 6), new Color(255, 200, 100).getRGB());
                mw = Math.max(mw, 30 + mc.textRenderer.getWidth(t) + mc.textRenderer.getWidth(d));
                iy += ih;
            }
            height = iy - y + 4; width = mw;
        }
        if (dragging) drawRoundedRect(ctx, x - 1, y - 1, width + 2, height + 2, 6, new Color(acc.getRed(), acc.getGreen(), acc.getBlue(), 100).getRGB());
    }
    private int getEffectColor(StatusEffectInstance ef) { String n = ef.getEffectType().value().getName().getString().toLowerCase(); if (n.contains("speed")) return 0x64C8FF; if (n.contains("strength")) return 0xFF6464; if (n.contains("regeneration")) return 0xFF64FF; if (n.contains("poison")) return 0x649632; if (n.contains("fire")) return 0xFF9600; return 0x969696; }
    private String format(int s) { return String.format("%d:%02d", s / 60, s % 60); }
    private String toRoman(int n) { return switch (n) { case 1 -> "I"; case 2 -> "II"; case 3 -> "III"; case 4 -> "IV"; default -> String.valueOf(n); }; }
}
