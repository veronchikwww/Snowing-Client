package com.snow.snowing.client.ui.hud;

import com.snow.snowing.client.module.impl.KillAura;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TargetHud extends HudElement {
    private final Color accentColor = new Color(138, 43, 226);
    private LivingEntity currentTarget = null;
    private float healthAnim = 0f, appearAnim = 0f;
    
    public TargetHud() { x = 20; y = 20; width = 155; height = 90; }
    @Override public String getName() { return "TargetHUD"; }
    
    @Override
    public void update() {
        super.update();
        LivingEntity nt = KillAura.getCurrentTarget();
        if (nt != currentTarget) { currentTarget = nt; appearAnim = 0f; }
        if (currentTarget != null) {
            appearAnim = MathHelper.lerp(0.15f, appearAnim, 1f);
            healthAnim = MathHelper.lerp(0.1f, healthAnim, currentTarget.getHealth() / currentTarget.getMaxHealth());
        } else {
            appearAnim = MathHelper.lerp(0.15f, appearAnim, 0f);
        }
    }
    
    @Override
    public void render(DrawContext ctx, int sw, int sh, float delta, boolean inChat) {
        if (!inChat && currentTarget == null && appearAnim < 0.01f) return;
        float alpha = openAnim * (inChat ? 1f : appearAnim);
        if (alpha < 0.01f) return;
        
        float tx = sw / 2f + 100, ty = sh / 2f - 55;
        width = 155;
        
        if (currentTarget == null) {
            drawShadow(ctx, tx, ty, width, 60, 12);
            drawGradientRect(ctx, tx, ty, width, 60, 12,
                    new Color(15, 12, 25, (int)(240 * alpha)), new Color(10, 8, 18, (int)(240 * alpha)));
            drawRoundedRect(ctx, tx, ty, width, 2, 12,
                    new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), (int)(180 * alpha)).getRGB());
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal("⊙ No Target"),
                    (int)(tx + width/2 - 26), (int)(ty + 28),
                    new Color(160, 150, 180, (int)(200 * alpha)).getRGB());
            height = 60;
            return;
        }
        
        String name = currentTarget.getName().getString();
        if (name.length() > 14) name = name.substring(0, 12) + "..";
        
        // Считаем высоту
        float yOff = 48f;
        if (currentTarget instanceof PlayerEntity) yOff += 18;
        yOff += 18;
        if (!currentTarget.getStatusEffects().isEmpty()) yOff += 18;
        height = yOff + 10;
        
        // Тень и фон
        drawShadow(ctx, tx, ty, width, height, 12);
        drawGradientRect(ctx, tx, ty, width, height, 12,
                new Color(15, 12, 25, (int)(245 * alpha)), new Color(10, 8, 18, (int)(245 * alpha)));
        drawRoundedRect(ctx, tx, ty, width, 2, 12,
                new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), (int)(200 * alpha)).getRGB());
        
        // Аватар
        drawRoundedRect(ctx, tx + 8, ty + 8, 22, 22, 11,
                new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), (int)(180 * alpha)).getRGB());
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("👤"), (int)(tx + 14), (int)(ty + 15), Color.WHITE.getRGB());
        
        // Имя
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal(name), (int)(tx + 36), (int)(ty + 10),
                new Color(240, 235, 250, (int)(255 * alpha)).getRGB());
        
        // Тип и дистанция
        String type = currentTarget instanceof PlayerEntity ? "Player" : "Mob";
        float dist = mc.player.distanceTo(currentTarget);
        String subInfo = type + " • " + String.format("%.1fm", dist);
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal(subInfo),
                (int)(tx + 36), (int)(ty + 24),
                new Color(150, 140, 180, (int)(200 * alpha)).getRGB());
        
        // ХП числом
        String hpText = String.format("%.0f", currentTarget.getHealth());
        float hpTextW = mc.textRenderer.getWidth(hpText);
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal(hpText),
                (int)(tx + width - hpTextW - 12), (int)(ty + 10),
                new Color(255, 90, 90, (int)(255 * alpha)).getRGB());
        
        // Полоска здоровья
        float barX = tx + 10, barY = ty + 36, barW = width - 20;
        drawRoundedRect(ctx, barX, barY, barW, 5, 3, new Color(25, 20, 35, (int)(220 * alpha)).getRGB());
        float hpP = currentTarget.getHealth() / currentTarget.getMaxHealth();
        Color hpColor = hpP > 0.5f ? new Color((int)(255 * (1 - hpP) * 2), 255, 70) : new Color(255, (int)(255 * hpP * 2), 70);
        drawRoundedRect(ctx, barX, barY, barW * healthAnim, 5, 3,
                new Color(hpColor.getRed(), hpColor.getGreen(), hpColor.getBlue(), (int)(230 * alpha)).getRGB());
        
        yOff = 48f;
        
        // Броня
        if (currentTarget instanceof PlayerEntity player) {
            int armor = player.getArmor();
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal("🛡 " + armor),
                    (int)(tx + 12), (int)(ty + yOff),
                    new Color(100, 200, 255, (int)(220 * alpha)).getRGB());
            yOff += 18;
        }
        
        // Предмет
        ItemStack hand = currentTarget.getMainHandStack();
        String handName = hand.isEmpty() ? "Empty" : hand.getName().getString();
        if (handName.length() > 18) handName = handName.substring(0, 16) + "..";
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("⚔ " + handName),
                (int)(tx + 12), (int)(ty + yOff),
                new Color(200, 190, 220, (int)(220 * alpha)).getRGB());
        yOff += 18;
        
        // Эффекты
        if (!currentTarget.getStatusEffects().isEmpty()) {
            List<String> effs = new ArrayList<>();
            for (var ef : currentTarget.getStatusEffects()) {
                effs.add(ef.getEffectType().value().getName().getString());
            }
            String effText = String.join(", ", effs);
            if (effText.length() > 24) effText = effText.substring(0, 22) + "..";
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal("✦ " + effText),
                    (int)(tx + 12), (int)(ty + yOff),
                    new Color(180, 160, 255, (int)(200 * alpha)).getRGB());
            yOff += 18;
        }
        
        // Пинг
        if (currentTarget instanceof PlayerEntity player) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
            if (entry != null) {
                int ping = entry.getLatency();
                String pingText = ping + "ms";
                Color pingColor = ping < 60 ? new Color(100, 255, 100) : ping < 120 ? new Color(255, 220, 50) : new Color(255, 100, 100);
                ctx.drawTextWithShadow(mc.textRenderer, Text.literal(pingText),
                        (int)(tx + width - mc.textRenderer.getWidth(pingText) - 12), (int)(ty + yOff - 18),
                        pingColor.getRGB());
            }
        }
        
        height = yOff + 8;
        
        if (dragging || hoverAnim > 0.1f) {
            drawRoundedRect(ctx, tx - 1, ty - 1, width + 2, height + 2, 12,
                    new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), (int)(80 * hoverAnim)).getRGB());
        }
    }
}
