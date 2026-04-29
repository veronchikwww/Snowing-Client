package com.snow.snowing.client.ui.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import java.util.*;

public class HudManager {
    private static HudManager i;
    private final MinecraftClient m = MinecraftClient.getInstance();
    private final Map<String, HudElement> e = new LinkedHashMap<>();
    private boolean v = false;
    private boolean style2 = false;
    
    private HudManager() {
        e.put("Watermark", new WatermarkHud());
        e.put("Info", new InfoHud());
        e.put("TargetHUD", new TargetHud());
        e.put("Notification", new NotificationHud());
        e.put("Desktop", new DesktopHud());
        e.put("StaffList", new StaffListHud());
        e.put("KeyBind", new KeyBindHud());
        e.put("Potion", new PotionHud());
    }
    
    public static HudManager getInstance() { if (i == null) i = new HudManager(); return i; }
    
    public void render(DrawContext c, float d) {
        if (!v || m.player == null) return;
        
        boolean inChat = m.currentScreen instanceof ChatScreen;
        
        for (HudElement el : e.values()) {
            el.update();
            if (!el.isVisible()) continue;
            
            // В чате ВСЕГДА вызываем render, даже если элемент обычно скрыт
            el.render(c, m.getWindow().getScaledWidth(), m.getWindow().getScaledHeight(), d, inChat);
        }
    }
    
    public boolean handleMouseClick(double x, double y, int b) {
        if (!v || !(m.currentScreen instanceof ChatScreen)) return false;
        int ww = m.getWindow().getScaledWidth(), wh = m.getWindow().getScaledHeight();
        double s = m.getWindow().getScaleFactor(), sx = x / s, sy = (m.getWindow().getHeight() - y) / s;
        sy = wh - sy;
        for (HudElement el : e.values()) {
            if (el.isVisible() && el.isHovered(sx, sy)) {
                return el.handleMouseClick(sx, sy, b);
            }
        }
        return false;
    }
    
    public void handleMouseRelease(int b) { for (HudElement el : e.values()) el.handleMouseRelease(b); }
    public void handleMouseDrag(double x, double y) {
        if (!(m.currentScreen instanceof ChatScreen)) return;
        double s = m.getWindow().getScaleFactor(), sx = x / s, sy = (m.getWindow().getHeight() - y) / s;
        sy = m.getWindow().getScaledHeight() - sy;
        for (HudElement el : e.values()) el.handleMouseDrag(sx, sy);
    }
    
    public void setVisible(boolean vis) { v = vis; }
    public void setStyle2(boolean s2) { style2 = s2; }
    public void setElementVisible(String n, boolean vis) { HudElement el = e.get(n); if (el != null) el.setVisible(vis); }
    public void setAllVisible(boolean vis) { for (HudElement el : e.values()) el.setVisible(vis); }
    public static void showNotification(String mod, boolean on) { NotificationHud.addNotification(mod, on); }
}
