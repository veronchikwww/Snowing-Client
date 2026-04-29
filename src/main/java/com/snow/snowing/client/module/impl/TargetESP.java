package com.snow.snowing.client.module.impl;

import com.snow.snowing.client.module.api.Category;
import com.snow.snowing.client.module.api.Module;
import com.snow.snowing.client.module.setting.impl.BooleanSetting;
import com.snow.snowing.client.module.setting.impl.ModeSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import java.awt.*;

public class TargetESP extends Module {
    public ModeSetting mode = new ModeSetting("Mode", "Skull", this, "Skull", "Text", "Both");
    public BooleanSetting showDistance = new BooleanSetting("Show Distance", true, this);
    
    private static TargetESP instance;
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    
    public TargetESP() {
        super("Череп", "Shows skull inside KillAura target", Category.VISUALS, 0);
        instance = this;
    }
    
    @Override public void onEnable() {}
    @Override public void onDisable() {}
    
    public static void renderWorld(MatrixStack matrices, VertexConsumerProvider vertexConsumers, 
                                    Camera camera, float tickDelta) {
        if (instance == null || !instance.toggled) return;
        
        LivingEntity target = KillAura.getCurrentTarget();
        if (target == null || mc.player == null) return;
        
        String mode = instance.mode.getMode();
        boolean showDist = instance.showDistance.isToggled();
        float distance = mc.player.distanceTo(target);
        
        double x = target.prevX + (target.getX() - target.prevX) * tickDelta;
        double y = target.prevY + (target.getY() - target.prevY) * tickDelta + target.getHeight() / 2;
        double z = target.prevZ + (target.getZ() - target.prevZ) * tickDelta;
        
        double camX = camera.getPos().x;
        double camY = camera.getPos().y;
        double camZ = camera.getPos().z;
        
        matrices.push();
        matrices.translate(x - camX, y - camY, z - camZ);
        
        // Billboard (поворот к камере)
        matrices.multiply(camera.getRotation());
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180f));
        
        float pulse = (float)(Math.sin(System.currentTimeMillis() / 300.0) * 0.15 + 0.85);
        float scale = 0.06f * pulse;
        matrices.scale(-scale, -scale, scale);
        
        int skullColor = new Color(255, 255, 255, (int)(255 * pulse)).getRGB();
        int shadowColor = new Color(0, 0, 0, 120).getRGB();
        
        if (mode.equals("Skull") || mode.equals("Both")) {
            renderText(matrices, vertexConsumers, "💀", 0, -30, skullColor, shadowColor);
        }
        
        if (mode.equals("Text") || mode.equals("Both")) {
            String text = target.getName().getString();
            if (text.length() > 16) text = text.substring(0, 14) + "..";
            if (showDist) text += " [" + String.format("%.1f", distance) + "m]";
            renderText(matrices, vertexConsumers, text, 0, 5, 0xFFFFFF, 0x000000);
        }
        
        matrices.pop();
    }
    
    private static void renderText(MatrixStack matrices, VertexConsumerProvider vcp,
                                    String text, float offsetX, float offsetY, int color, int shadowColor) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        TextRenderer tr = mc.textRenderer;
        float x = offsetX - tr.getWidth(text) / 2f;
        
        // Тень
        tr.draw(text, x + 1, offsetY + 1, shadowColor, true, matrix, vcp, 
                TextRenderer.TextLayerType.SEE_THROUGH, 0, 0xF000F0);
        // Основной текст
        tr.draw(text, x, offsetY, color, false, matrix, vcp, 
                TextRenderer.TextLayerType.NORMAL, 0, 0xF000F0);
    }
}
