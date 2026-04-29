package com.snow.snowing.client.ui.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;
import java.awt.*;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class StaffListHud extends HudElement {
    private final Pattern p = Pattern.compile(".*(mod|admin|helper|owner|staff|curator|dev|support|хелп|адм).*");
    private final Color acc = new Color(138, 43, 226);
    public StaffListHud() { x = 8; y = 150; }
    @Override public String getName() { return "StaffList"; }
    
    @Override
    public void render(DrawContext ctx, int sw, int sh, float delta, boolean inChat) {
        java.util.List<StaffEntry> s = getStaff();
        if (!inChat && s.isEmpty()) return;
        float a = openAnim; if (a < 0.01f) return;
        
        float ih = 20, lh = 24 + s.size() * ih, mw = 100;
        drawShadow(ctx, x, y, width, lh, 6);
        drawGradientRect(ctx, x, y, width, lh, 6, new Color(15, 12, 22, 230), new Color(10, 8, 18, 230));
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("👥 STAFF"), (int)(x + 8), (int)(y + 7), acc.getRGB());
        ctx.fill((int)(x + 6), (int)(y + 20), (int)(x + width - 6), (int)(y + 21), new Color(60, 50, 80, 100).getRGB());
        
        if (inChat && s.isEmpty()) {
            height = 40; width = 110;
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal("No staff online"), (int)(x + 10), (int)(y + 30), new Color(160, 150, 180).getRGB());
        } else {
            float iy = y + 26;
            for (StaffEntry e : s) {
                drawRoundedRect(ctx, x + 6, iy + 4, 8, 8, 4, e.vanished ? Color.RED.getRGB() : Color.GREEN.getRGB());
                ctx.drawTextWithShadow(mc.textRenderer, Text.literal(e.prefix.replaceAll("§", "")), (int)(x + 18), (int)(iy + 4), getColor(e.prefix));
                ctx.drawTextWithShadow(mc.textRenderer, Text.literal(e.name), (int)(x + 18 + mc.textRenderer.getWidth(e.prefix.replaceAll("§", "")) + 4), (int)(iy + 4), Color.WHITE.getRGB());
                mw = Math.max(mw, 30 + mc.textRenderer.getWidth(e.prefix + e.name)); iy += ih;
            }
            height = iy - y + 4; width = mw;
        }
        if (dragging) drawRoundedRect(ctx, x - 1, y - 1, width + 2, height + 2, 6, new Color(acc.getRed(), acc.getGreen(), acc.getBlue(), 100).getRGB());
    }
    private java.util.List<StaffEntry> getStaff() { java.util.List<StaffEntry> l = new ArrayList<>(); if (mc.world == null || mc.getNetworkHandler() == null) return l; Set<String> on = mc.getNetworkHandler().getPlayerList().stream().map(e -> e.getProfile().getName()).collect(Collectors.toSet()); for (Team t : mc.world.getScoreboard().getTeams()) if (p.matcher(t.getPrefix().getString().toLowerCase()).matches()) for (String m : t.getPlayerList()) l.add(new StaffEntry(m, t.getPrefix().getString(), !on.contains(m))); l.sort(Comparator.comparing(e -> e.name)); return l; }
    private int getColor(String pr) { if (pr.contains("§c")||pr.contains("§4")) return 0xFF5555; if (pr.contains("§a")||pr.contains("§2")) return 0x55FF55; if (pr.contains("§b")||pr.contains("§3")) return 0x55FFFF; if (pr.contains("§e")||pr.contains("§6")) return 0xFFFF55; if (pr.contains("§d")||pr.contains("§5")) return 0xFF55FF; if (pr.contains("§9")||pr.contains("§1")) return 0x5555FF; return 0xFFFFFF; }
    private record StaffEntry(String name, String prefix, boolean vanished) {}
}
