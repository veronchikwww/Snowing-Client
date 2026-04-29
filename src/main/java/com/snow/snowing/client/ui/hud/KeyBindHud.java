package com.snow.snowing.client.ui.hud;

import com.snow.snowing.client.Heiligtum;
import com.snow.snowing.client.module.api.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class KeyBindHud extends HudElement {
    private final Color acc = new Color(138, 43, 226), bind = new Color(100, 200, 255);
    private final Map<Module, Float> moduleAlphas = new HashMap<>();
    private final Map<Module, Float> moduleSlide = new HashMap<>();
    private final Map<Module, Float> moduleScale = new HashMap<>();
    
    public KeyBindHud() { x = 8; y = 40; }
    @Override public String getName() { return "KeyBind"; }
    
    @Override
    public void update() {
        super.update();
        List<Module> current = Heiligtum.getInstance().getModuleManager().getModules().stream()
                .filter(m -> m.isToggled() && m.getBind() != 0)
                .collect(Collectors.toList());
        
        for (Module m : current) {
            float alpha = moduleAlphas.getOrDefault(m, 0f);
            float slide = moduleSlide.getOrDefault(m, 15f);
            float scale = moduleScale.getOrDefault(m, 0.8f);
            alpha = MathHelper.lerp(0.12f, alpha, 1f);
            slide = MathHelper.lerp(0.12f, slide, 0f);
            scale = MathHelper.lerp(0.12f, scale, 1f);
            moduleAlphas.put(m, alpha); moduleSlide.put(m, slide); moduleScale.put(m, scale);
        }
        Set<Module> toRemove = new HashSet<>(moduleAlphas.keySet());
        toRemove.removeAll(current);
        for (Module m : toRemove) { moduleAlphas.remove(m); moduleSlide.remove(m); moduleScale.remove(m); }
    }
    
    @Override
    public void render(DrawContext ctx, int sw, int sh, float delta, boolean inChat) {
        List<Module> current = Heiligtum.getInstance().getModuleManager().getModules().stream()
                .filter(m -> m.isToggled() && m.getBind() != 0)
                .collect(Collectors.toList());
        
        if (!inChat && current.isEmpty()) return;
        float a = openAnim; if (a < 0.01f) return;
        
        List<Module> sorted = new ArrayList<>(current);
        sorted.sort(Comparator.comparing(Module::getName));
        
        float ih = 20, lh = 24 + sorted.size() * ih, mw = 100;
        drawShadow(ctx, x, y, width, lh, 6);
        drawGradientRect(ctx, x, y, width, lh, 6, new Color(15, 12, 22, 230), new Color(10, 8, 18, 230));
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("⌨ KEYBINDS"), (int)(x + 8), (int)(y + 7), acc.getRGB());
        ctx.fill((int)(x + 6), (int)(y + 20), (int)(x + width - 6), (int)(y + 21), new Color(60, 50, 80, 100).getRGB());
        
        if (inChat && sorted.isEmpty()) {
            height = 40; width = 130;
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal("No active binds"), (int)(x + 10), (int)(y + 30), new Color(160, 150, 180).getRGB());
        } else {
            float iy = y + 26;
            for (Module m : sorted) {
                float ma = moduleAlphas.getOrDefault(m, 1f);
                float ms = moduleSlide.getOrDefault(m, 0f);
                float msc = moduleScale.getOrDefault(m, 1f);
                String kb = GLFW.glfwGetKeyName(m.getBind(), 0); if (kb == null) kb = "KEY_" + m.getBind();
                int tc = new Color(255, 255, 255, (int)(255 * ma)).getRGB();
                int bc = new Color(bind.getRed(), bind.getGreen(), bind.getBlue(), (int)(255 * ma)).getRGB();
                float sx = (1 - ma) * 25 + ms;
                
                ctx.getMatrices().push();
                ctx.getMatrices().translate(x + 8 + sx + mc.textRenderer.getWidth(m.getName()) * (1 - msc) / 2, iy + 4 + (ih/2) * (1 - msc), 0);
                ctx.getMatrices().scale(msc, msc, 1f);
                ctx.drawTextWithShadow(mc.textRenderer, Text.literal(m.getName()), 0, 0, tc);
                ctx.getMatrices().pop();
                
                ctx.getMatrices().push();
                float bx = x + width - mc.textRenderer.getWidth(kb) - 8 - sx;
                ctx.getMatrices().translate(bx + mc.textRenderer.getWidth(kb) * (1 - msc) / 2, iy + 4 + (ih/2) * (1 - msc), 0);
                ctx.getMatrices().scale(msc, msc, 1f);
                ctx.drawTextWithShadow(mc.textRenderer, Text.literal(kb), 0, 0, bc);
                ctx.getMatrices().pop();
                
                ctx.fill((int)(x + width/2 - 1), (int)(iy + 2), (int)(x + width/2), (int)(iy + 16), new Color(60, 50, 80, (int)(80 * ma)).getRGB());
                mw = Math.max(mw, mc.textRenderer.getWidth(m.getName()) + mc.textRenderer.getWidth(kb) + 30);
                iy += ih;
            }
            height = iy - y + 4; width = mw;
        }
        if (dragging || hoverAnim > 0.1f) drawRoundedRect(ctx, x - 1, y - 1, width + 2, height + 2, 6, new Color(acc.getRed(), acc.getGreen(), acc.getBlue(), (int)(80 * hoverAnim)).getRGB());
    }
}
