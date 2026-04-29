package com.snow.snowing.client.ui.clickgui;

import com.snow.snowing.client.Heiligtum;
import com.snow.snowing.client.module.api.Category;
import com.snow.snowing.client.module.api.Module;
import com.snow.snowing.client.module.setting.api.Setting;
import com.snow.snowing.client.module.setting.impl.BooleanSetting;
import com.snow.snowing.client.module.setting.impl.ModeSetting;
import com.snow.snowing.client.module.setting.impl.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SnowingClickGuiScreen extends Screen {
    private float x, y;
    private final float guiWidth = 500;
    private final float guiHeight = 320;
    
    private Category current = Category.COMBAT;
    private final List<ModuleButton> moduleButtons = new ArrayList<>();
    
    private float scrollAnim = 0;
    private float targetScroll = 0;
    private float maxScroll = 0;
    
    private float openAnim = 0;
    private float pulseAnim = 0;
    
    private String searchText = "";
    private boolean typing;
    
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private final Color accentColor = new Color(138, 43, 226);
    private final Color accentLight = new Color(160, 80, 255);
    
    private SettingsMenu activeSettingsMenu = null;
    
    public SnowingClickGuiScreen() { super(Text.literal("Snowing")); }

    @Override
    protected void init() {
        x = (width - guiWidth) / 2f;
        y = (height - guiHeight) / 2f;
        rebuildModules();
    }

    private void rebuildModules() {
        moduleButtons.clear();
        List<Module> modules = Heiligtum.getInstance().getModuleManager().getModulesByCategory(current);
        modules = modules.stream()
                .filter(m -> searchText.isEmpty() || m.getName().toLowerCase().contains(searchText.toLowerCase()))
                .toList();
        
        float colWidth = (guiWidth - 150) / 2f;
        float leftX = x + 120;
        float rightX = x + 120 + colWidth + 6;
        float leftY = y + 40, rightY = y + 40;
        
        for (int i = 0; i < modules.size(); i++) {
            Module m = modules.get(i);
            boolean leftColumn = (i % 2 == 0);
            float btnX = leftColumn ? leftX : rightX;
            float btnY = leftColumn ? leftY : rightY;
            ModuleButton btn = new ModuleButton(m, btnX, btnY, colWidth, 28);
            moduleButtons.add(btn);
            if (leftColumn) leftY += btn.getTotalHeight() + 6;
            else rightY += btn.getTotalHeight() + 6;
        }
        maxScroll = Math.max(0, Math.max(leftY, rightY) - (y + guiHeight - 20));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        pulseAnim = (float) (Math.sin(System.currentTimeMillis() / 800.0) * 0.03 + 0.97);
        openAnim = MathHelper.lerp(0.12f, openAnim, 1f);
        float scale = 0.92f + openAnim * 0.08f;
        
        ctx.getMatrices().push();
        ctx.getMatrices().translate(width / 2f, height / 2f, 0);
        ctx.getMatrices().scale(scale, scale, 1f);
        ctx.getMatrices().translate(-width / 2f, -height / 2f, 0);
        
        drawGradientBackground(ctx);
        drawShadow(ctx, x, y, guiWidth, guiHeight, 14, 60);
        drawGradientRect(ctx, x, y, guiWidth, guiHeight, 14, new Color(18, 15, 28), new Color(12, 10, 20));
        int borderColor = new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), (int)(40 * pulseAnim)).getRGB();
        drawRoundedRect(ctx, x + 1, y + 1, guiWidth - 2, guiHeight - 2, 13, borderColor);
        
        String title = "✦ SNOWING CLIENT ✦";
        int titleWidth = textRenderer.getWidth(title);
        drawGradientText(ctx, title, (int)(x + guiWidth/2 - titleWidth/2), (int)(y - 14), accentLight, new Color(180, 120, 255));
        ctx.fill((int)(x + 12), (int)(y + 10), (int)(x + guiWidth - 12), (int)(y + 11), new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 50).getRGB());
        
        drawRoundedRect(ctx, x + 6, y + 16, 105, guiHeight - 28, 10, new Color(12, 10, 18, 240).getRGB());
        float catY = y + 22;
        for (Category cat : Category.values()) {
            boolean selected = cat == current;
            boolean hovered = isHovered(mouseX, mouseY, x + 10, catY, 97, 26);
            int bgColor = selected ? new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 200).getRGB() : (hovered ? new Color(70, 60, 90, 200).getRGB() : new Color(22, 18, 30, 200).getRGB());
            drawRoundedRect(ctx, x + 10, catY, 97, 26, 8, bgColor);
            int textColor = selected ? Color.WHITE.getRGB() : new Color(200, 190, 220).getRGB();
            String icon = getCategoryIcon(cat);
            ctx.drawTextWithShadow(textRenderer, Text.literal(icon), (int)(x + 18), (int)(catY + 9), textColor);
            ctx.drawTextWithShadow(textRenderer, Text.literal(cat.getName()), (int)(x + 34), (int)(catY + 9), textColor);
            catY += 32;
        }
        
        drawRoundedRect(ctx, x + 6, y + guiHeight - 36, 105, 28, 8, new Color(14, 12, 20, 240).getRGB());
        drawRoundedRect(ctx, x + 12, y + guiHeight - 30, 18, 18, 9, new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 200).getRGB());
        ctx.drawTextWithShadow(textRenderer, Text.literal("👤"), (int)(x + 16), (int)(y + guiHeight - 26), Color.WHITE.getRGB());
        String playerName = mc.getSession().getUsername();
        if (playerName.length() > 10) playerName = playerName.substring(0, 8) + "..";
        ctx.drawTextWithShadow(textRenderer, Text.literal(playerName), (int)(x + 36), (int)(y + guiHeight - 26), new Color(200, 190, 220).getRGB());
        
        drawRoundedRect(ctx, x + 115, y + 16, guiWidth - 125, guiHeight - 28, 10, new Color(12, 10, 18, 240).getRGB());
        
        float searchX = x + guiWidth - 115;
        float searchY = y + 20;
        drawRoundedRect(ctx, searchX, searchY, 90, 18, 6, new Color(20, 16, 28, 200).getRGB());
        if (!typing && searchText.isEmpty()) {
            ctx.drawTextWithShadow(textRenderer, Text.literal("🔍 Search"), (int)(searchX + 8), (int)(searchY + 5), new Color(160, 150, 180).getRGB());
        } else {
            String display = searchText + (typing && System.currentTimeMillis() % 800 > 400 ? "|" : "");
            if (display.length() > 10) display = display.substring(0, 10);
            ctx.drawTextWithShadow(textRenderer, Text.literal(display), (int)(searchX + 8), (int)(searchY + 5), new Color(200, 190, 220).getRGB());
        }
        
        scrollAnim = MathHelper.lerp(0.12f, scrollAnim, targetScroll);
        ctx.enableScissor((int)(x + 115), (int)(y + 42), (int)(x + guiWidth - 8), (int)(y + guiHeight - 12));
        for (ModuleButton btn : moduleButtons) { btn.y = btn.originalY - scrollAnim; btn.render(ctx, mouseX, mouseY); }
        ctx.disableScissor();
        
        if (maxScroll > 0) {
            float barHeight = (guiHeight - 58) * ((guiHeight - 58) / (guiHeight - 58 + maxScroll));
            float barY = y + 42 + (scrollAnim / maxScroll) * (guiHeight - 58 - barHeight);
            drawRoundedRect(ctx, x + guiWidth - 8, barY, 3, barHeight, 2, new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 150).getRGB());
        }
        
        if (activeSettingsMenu != null) {
            activeSettingsMenu.render(ctx, mouseX, mouseY);
        }
        
        ctx.getMatrices().pop();
        super.render(ctx, mouseX, mouseY, delta);
    }

    private String getCategoryIcon(Category cat) {
        return switch (cat) { case COMBAT -> "⚔"; case MOVEMENT -> "➤"; case VISUALS -> "👁"; case PLAYER -> "👤"; case MISCELLANEOUS -> "✦"; };
    }

    private void drawGradientBackground(DrawContext ctx) {}
    private void drawGradientRect(DrawContext ctx, float x, float y, float w, float h, float r, Color top, Color bottom) { drawRoundedRect(ctx, x, y, w, h, r, top.getRGB()); }
    private void drawShadow(DrawContext ctx, float x, float y, float w, float h, float r, int alpha) { for (int i = 0; i < 5; i++) drawRoundedRect(ctx, x - i, y + i, w, h, r, new Color(0, 0, 0, alpha / (i + 2)).getRGB()); }
    private void drawGradientText(DrawContext ctx, String text, int x, int y, Color c1, Color c2) { ctx.drawTextWithShadow(textRenderer, Text.literal(text), x, y, c1.getRGB()); }
    private void drawRoundedRect(DrawContext ctx, float x, float y, float w, float h, float r, int color) {
        int xi = (int)x, yi = (int)y, wi = (int)w, hi = (int)h, ri = (int)r;
        ctx.fill(xi + ri, yi, xi + wi - ri, yi + hi, color);
        ctx.fill(xi, yi + ri, xi + wi, yi + hi - ri, color);
        ctx.fill(xi, yi, xi + ri, yi + ri, color);
        ctx.fill(xi + wi - ri, yi, xi + wi, yi + ri, color);
        ctx.fill(xi, yi + hi - ri, xi + ri, yi + hi, color);
        ctx.fill(xi + wi - ri, yi + hi - ri, xi + wi, yi + hi, color);
    }
    private boolean isHovered(double mx, double my, float x, float y, float w, float h) { return mx >= x && mx <= x + w && my >= y && my <= y + h; }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (activeSettingsMenu != null) {
            if (activeSettingsMenu.mouseClicked((int)mx, (int)my, button)) return true;
            activeSettingsMenu = null;
            return true;
        }
        float catY = y + 22;
        for (Category cat : Category.values()) {
            if (isHovered(mx, my, x + 10, catY, 97, 26)) {
                if (current != cat) { current = cat; targetScroll = 0; scrollAnim = 0; rebuildModules(); }
                return true;
            }
            catY += 32;
        }
        if (isHovered(mx, my, x + guiWidth - 115, y + 20, 90, 18)) { typing = !typing; return true; }
        for (ModuleButton btn : moduleButtons) if (btn.mouseClicked((int)mx, (int)my, button)) return true;
        return super.mouseClicked(mx, my, button);
    }

    // ВАЖНО: mouseReleased для остановки слайдера
    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (activeSettingsMenu != null) {
            activeSettingsMenu.mouseReleased((int)mx, (int)my, button);
        }
        for (ModuleButton btn : moduleButtons) {
            btn.mouseReleased((int)mx, (int)my, button);
        }
        return super.mouseReleased(mx, my, button);
    }

    @Override public boolean mouseScrolled(double mx, double my, double horiz, double vert) { if (mx >= x + 115 && mx <= x + guiWidth - 8) { targetScroll -= vert * 35; targetScroll = MathHelper.clamp(targetScroll, 0, maxScroll); } return true; }
    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        if (typing) { if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchText.isEmpty()) { searchText = searchText.substring(0, searchText.length() - 1); rebuildModules(); } else if (keyCode == GLFW.GLFW_KEY_ENTER) typing = false; return true; }
        for (ModuleButton btn : moduleButtons) if (btn.binding) { btn.module.setBind(keyCode == GLFW.GLFW_KEY_DELETE ? 0 : keyCode); btn.binding = false; return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    @Override public boolean charTyped(char chr, int modifiers) { if (typing && !Character.isISOControl(chr)) { searchText += chr; rebuildModules(); return true; } return super.charTyped(chr, modifiers); }
    @Override public boolean shouldPause() { return false; }
    @Override public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {}
    @Override public void close() { super.close(); typing = false; activeSettingsMenu = null; }

    // ModuleButton
    private class ModuleButton {
        final Module module;
        float x, originalY, y, width, height;
        boolean binding, expanded;
        private float hoverAnim = 0, toggleAnim = 0;
        private final List<SettingButton> settingButtons = new ArrayList<>();
        
        ModuleButton(Module module, float x, float y, float width, float height) {
            this.module = module; this.x = x; this.originalY = y; this.y = y; this.width = width; this.height = height;
            this.toggleAnim = module.isToggled() ? 1f : 0f;
        }
        float getTotalHeight() { return height; }
        boolean isHovered(int mx, int my) { return mx >= x && mx <= x + width && my >= y && my <= y + height; }
        boolean mouseClicked(int mx, int my, int button) {
            if (mx >= x && mx <= x + width && my >= y && my <= y + height) {
                if (button == 0) { module.toggle(); return true; }
                if (button == 1) { activeSettingsMenu = new SettingsMenu(module, x + width + 5, y); return true; }
                if (button == 2) { binding = true; return true; }
            }
            return false;
        }
        void mouseReleased(int mx, int my, int button) {
            // Освобождаем слайдеры если были захвачены
            if (activeSettingsMenu != null) {
                activeSettingsMenu.mouseReleased(mx, my, button);
            }
        }
        void render(DrawContext ctx, int mx, int my) {
            boolean hovered = mx >= x && mx <= x + width && my >= y && my <= y + height;
            hoverAnim = MathHelper.lerp(0.15f, hoverAnim, hovered ? 1f : 0f);
            toggleAnim = MathHelper.lerp(0.15f, toggleAnim, module.isToggled() ? 1f : 0f);
            Color enabled = accentColor, disabled = new Color(30, 25, 40);
            Color current = interpolateColor(disabled, enabled, toggleAnim);
            int bgColor = new Color(current.getRed(), current.getGreen(), current.getBlue(), 200).getRGB();
            if (hoverAnim > 0.01f) drawRoundedRect(ctx, x - 1, y - 1, width + 2, height + 2, 6, new Color(accentLight.getRed(), accentLight.getGreen(), accentLight.getBlue(), (int)(hoverAnim * 40)).getRGB());
            drawRoundedRect(ctx, x, y, width, height, 6, bgColor);
            int textColor = module.isToggled() ? Color.WHITE.getRGB() : new Color(200, 190, 220).getRGB();
            ctx.drawTextWithShadow(textRenderer, Text.literal(module.getName()), (int)(x + 10), (int)(y + height/2 - 4), textColor);
            if (module.getBind() != 0) { String bind = GLFW.glfwGetKeyName(module.getBind(), 0); if (bind != null) { int w = textRenderer.getWidth(bind); ctx.drawTextWithShadow(textRenderer, Text.literal(bind), (int)(x + width - w - 10), (int)(y + height/2 - 4), new Color(160, 150, 180).getRGB()); } }
            if (binding) { drawRoundedRect(ctx, x, y, width, height, 6, new Color(255, 200, 100, 100).getRGB()); ctx.drawTextWithShadow(textRenderer, Text.literal("⚑ Press key..."), (int)(x + width/2 - 35), (int)(y + height/2 - 4), Color.YELLOW.getRGB()); }
        }
        private Color interpolateColor(Color a, Color b, float p) { return new Color((int)MathHelper.lerp(p, a.getRed(), b.getRed()), (int)MathHelper.lerp(p, a.getGreen(), b.getGreen()), (int)MathHelper.lerp(p, a.getBlue(), b.getBlue())); }
    }

    // SettingsMenu
    private class SettingsMenu {
        private final Module module;
        private float x, y;
        private float width = 170;
        private float height;
        private final List<SettingButton> buttons = new ArrayList<>();
        
        SettingsMenu(Module module, float x, float y) {
            this.module = module;
            this.x = Math.min(x, SnowingClickGuiScreen.this.width - width - 10);
            this.y = Math.max(y, 20);
            float btnY = this.y + 25;
            for (Setting s : module.getSettings()) {
                SettingButton btn = new SettingButton(s, this.x + 5, btnY, width - 10, 22);
                buttons.add(btn);
                btnY += 26;
            }
            this.height = btnY - this.y + 5;
        }
        void render(DrawContext ctx, int mx, int my) {
            drawShadow(ctx, x, y, width, height, 8, 80);
            drawRoundedRect(ctx, x, y, width, height, 8, new Color(18, 15, 28, 250).getRGB());
            drawRoundedRect(ctx, x + 1, y + 1, width - 2, height - 2, 7, new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 40).getRGB());
            ctx.drawTextWithShadow(textRenderer, Text.literal(module.getName()), (int)(x + 8), (int)(y + 8), accentLight.getRGB());
            ctx.fill((int)(x + 5), (int)(y + 20), (int)(x + width - 5), (int)(y + 21), new Color(60, 50, 80, 100).getRGB());
            for (SettingButton btn : buttons) btn.render(ctx, mx, my);
        }
        boolean mouseClicked(int mx, int my, int button) {
            for (SettingButton btn : buttons) if (btn.mouseClicked(mx, my, button)) return true;
            return isHovered(mx, my, x, y, width, height);
        }
        void mouseReleased(int mx, int my, int button) {
            for (SettingButton btn : buttons) btn.mouseReleased(mx, my, button);
        }
    }

    // SettingButton
    private class SettingButton {
        final Setting setting;
        float x, y, width, height;
        boolean dragging;
        float hoverAnim = 0;
        
        SettingButton(Setting s, float x, float y, float w, float h) { this.setting = s; this.x = x; this.y = y; this.width = w; this.height = h; }
        boolean isHovered(int mx, int my) { return mx >= x && mx <= x + width && my >= y && my <= y + height; }
        boolean mouseClicked(int mx, int my, int button) {
            if (!isHovered(mx, my)) return false;
            if (setting instanceof BooleanSetting bs) { bs.toggle(); return true; }
            if (setting instanceof ModeSetting ms) { ms.cycle(); return true; }
            if (setting instanceof NumberSetting ns) { dragging = true; updateNumber(mx); return true; }
            return false;
        }
        // ВАЖНО: mouseReleased для остановки слайдера
        void mouseReleased(int mx, int my, int button) {
            dragging = false;
        }
        void updateNumber(int mx) {
            if (setting instanceof NumberSetting ns && dragging) {
                float p = MathHelper.clamp((mx - x) / width, 0f, 1f);
                ns.setValue(Math.round((ns.getMin() + (ns.getMax() - ns.getMin()) * p) / ns.getIncrement()) * ns.getIncrement());
            }
        }
        void render(DrawContext ctx, int mx, int my) {
            boolean hov = isHovered(mx, my); hoverAnim = MathHelper.lerp(0.15f, hoverAnim, hov ? 1f : 0f);
            int bg = hov ? new Color(50, 40, 65, 200).getRGB() : new Color(22, 18, 30, 200).getRGB();
            drawRoundedRect(ctx, x, y, width, height, 5, bg);
            if (setting instanceof BooleanSetting bs) {
                ctx.drawTextWithShadow(textRenderer, Text.literal(setting.getName()), (int)(x + 6), (int)(y + 7), new Color(200, 190, 220).getRGB());
                String v = bs.isToggled() ? "ON" : "OFF"; int c = bs.isToggled() ? accentLight.getRGB() : new Color(160, 150, 170).getRGB();
                ctx.drawTextWithShadow(textRenderer, Text.literal(v), (int)(x + width - textRenderer.getWidth(v) - 6), (int)(y + 7), c);
            } else if (setting instanceof ModeSetting ms) {
                ctx.drawTextWithShadow(textRenderer, Text.literal(setting.getName()), (int)(x + 6), (int)(y + 7), new Color(200, 190, 220).getRGB());
                String m = ms.getMode();
                ctx.drawTextWithShadow(textRenderer, Text.literal(m), (int)(x + width - textRenderer.getWidth(m) - 6), (int)(y + 7), accentLight.getRGB());
            } else if (setting instanceof NumberSetting ns) {
                ctx.drawTextWithShadow(textRenderer, Text.literal(setting.getName()), (int)(x + 6), (int)(y + 5), new Color(200, 190, 220).getRGB());
                String v = String.format("%.1f", ns.getValue());
                ctx.drawTextWithShadow(textRenderer, Text.literal(v), (int)(x + width - textRenderer.getWidth(v) - 6), (int)(y + 5), accentLight.getRGB());
                float sy = y + height - 5;
                drawRoundedRect(ctx, x + 6, sy, width - 12, 3, 2, new Color(40, 35, 50).getRGB());
                float p = (ns.getValue() - ns.getMin()) / (ns.getMax() - ns.getMin());
                drawRoundedRect(ctx, x + 6, sy, (width - 12) * p, 3, 2, accentColor.getRGB());
                drawRoundedRect(ctx, x + 6 + (width - 12) * p - 4, sy - 2, 8, 7, 4, Color.WHITE.getRGB());
                if (dragging) updateNumber(mx);
            }
            if (hoverAnim > 0.01f) drawRoundedRect(ctx, x - 1, y - 1, width + 2, height + 2, 5, new Color(accentLight.getRed(), accentLight.getGreen(), accentLight.getBlue(), (int)(hoverAnim * 30)).getRGB());
        }
    }
}