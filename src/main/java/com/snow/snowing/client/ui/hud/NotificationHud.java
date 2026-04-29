package com.snow.snowing.client.ui.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationHud extends HudElement {
    private static final List<Notification> notifications = new ArrayList<>();
    private static final Color accentColor = new Color(138, 43, 226);
    
    public NotificationHud() { this.x = 0; this.y = 0; this.width = 220; this.height = 30; }
    @Override public String getName() { return "Notifications"; }
    
    public static void addNotification(String moduleName, boolean enabled) {
        notifications.add(0, new Notification(moduleName, enabled, System.currentTimeMillis()));
        if (notifications.size() > 6) notifications.remove(notifications.size() - 1);
    }
    
    @Override
    public void update() {
        super.update();
        notifications.removeIf(n -> n.isExpired());
        for (Notification n : notifications) n.update();
    }
    
    @Override
    public void render(DrawContext ctx, int sw, int sh, float delta, boolean inChat) {
        if (notifications.isEmpty()) return;
        
        float startY = sh / 2f - (notifications.size() * 36) / 2f + 40;
        
        for (int i = 0; i < notifications.size(); i++) {
            Notification n = notifications.get(i);
            float na = n.getAlpha() * openAnim;
            if (na < 0.01f) continue;
            
            String name = n.moduleName;
            if (name.length() > 16) name = name.substring(0, 14) + "..";
            
            String status = n.enabled ? "Enabled" : "Disabled";
            int nameWidth = mc.textRenderer.getWidth(name);
            int statusWidth = mc.textRenderer.getWidth(status);
            float nw = 14 + 6 + nameWidth + 10 + statusWidth + 24;
            nw = Math.max(nw, 140);
            nw = Math.min(nw, 250);
            
            float nx = (sw - nw) / 2f;
            float ny = startY + i * 36;
            
            float slide = (1 - n.getAlpha()) * 20;
            float scale = 0.9f + n.getAlpha() * 0.1f;
            
            ctx.getMatrices().push();
            ctx.getMatrices().translate(nx + nw/2 + slide, ny + 13, 0);
            ctx.getMatrices().scale(scale, scale, 1f);
            ctx.getMatrices().translate(-(nx + nw/2), -ny - 13, 0);
            
            // Тень
            for (int j = 0; j < 3; j++) {
                drawRoundedRect(ctx, nx - j, ny + j, nw, 26, 8,
                        new Color(0, 0, 0, (int)(40 * na / (j + 1))).getRGB());
            }
            
            // Фон
            Color bg = n.enabled ? new Color(18, 28, 18) : new Color(28, 18, 18);
            drawGradientRect(ctx, nx, ny, nw, 26, 8,
                    new Color(bg.getRed(), bg.getGreen(), bg.getBlue(), (int)(235 * na)),
                    new Color(bg.getRed()/2, bg.getGreen()/2, bg.getBlue()/2, (int)(235 * na)));
            
            // Акцент слева
            Color acc = n.enabled ? new Color(100, 255, 100) : new Color(255, 100, 100);
            drawRoundedRect(ctx, nx, ny, 3, 26, 8,
                    new Color(acc.getRed(), acc.getGreen(), acc.getBlue(), (int)(220 * na)).getRGB());
            
            // Круглая иконка
            drawRoundedRect(ctx, nx + 8, ny + 5, 16, 16, 8,
                    new Color(acc.getRed(), acc.getGreen(), acc.getBlue(), (int)(160 * na)).getRGB());
            String icon = n.enabled ? "✓" : "✕";
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal(icon),
                    (int)(nx + 12), (int)(ny + 9),
                    new Color(255, 255, 255, (int)(255 * na)).getRGB());
            
            // Имя модуля
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal(name),
                    (int)(nx + 28), (int)(ny + 9),
                    new Color(230, 225, 245, (int)(255 * na)).getRGB());
            
            // Статус
            int statusColor = n.enabled ? new Color(120, 255, 120).getRGB() : new Color(255, 120, 120).getRGB();
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal(status),
                    (int)(nx + nw - statusWidth - 12), (int)(ny + 9),
                    new Color(statusColor >> 16 & 0xFF, statusColor >> 8 & 0xFF, statusColor & 0xFF, (int)(220 * na)).getRGB());
            
            ctx.getMatrices().pop();
        }
    }
    
    private static class Notification {
        final String moduleName;
        final boolean enabled;
        final long startTime;
        float alpha = 0f;
        
        Notification(String name, boolean enabled, long time) {
            this.moduleName = name; this.enabled = enabled; this.startTime = time;
        }
        void update() {
            float elapsed = (System.currentTimeMillis() - startTime) / 1000f;
            if (elapsed < 0.2f) alpha = MathHelper.lerp(0.2f, alpha, 1f);
            else if (elapsed > 2.0f) alpha = MathHelper.lerp(0.15f, alpha, 0f);
            else alpha = MathHelper.lerp(0.1f, alpha, 1f);
        }
        float getAlpha() { return alpha; }
        boolean isExpired() { return alpha < 0.01f && System.currentTimeMillis() - startTime > 2500; }
    }
}
