package com.snow.snowing.client.util.impl.render;

import net.minecraft.client.gui.DrawContext;
import java.awt.*;

public class RenderUtil {
    public static void drawRoundedRect(DrawContext context, float x, float y, float width, float height, float radius, int color) {
        int xi = (int) x;
        int yi = (int) y;
        int wi = (int) width;
        int hi = (int) height;
        int r = (int) radius;
        
        context.fill(xi + r, yi, xi + wi - r, yi + hi, color);
        context.fill(xi, yi + r, xi + wi, yi + hi - r, color);
        context.fill(xi, yi, xi + r, yi + r, color);
        context.fill(xi + wi - r, yi, xi + wi, yi + r, color);
        context.fill(xi, yi + hi - r, xi + r, yi + hi, color);
        context.fill(xi + wi - r, yi + hi - r, xi + wi, yi + hi, color);
    }

    public static void drawRoundedRectOutline(DrawContext context, float x, float y, float width, float height, float radius, float outlineThickness, int color, int outlineAlpha) {
        drawRoundedRect(context, x, y, width, height, radius, color);
    }

    // Заглушка для Blur — больше не рисует размытие
    public static class Blur {
        public static void drawBlur(DrawContext context, float x, float y, float width, float height, float radius, int strength, int color) {
            // Ничего не делаем — без размытия
        }
    }
}
