package com.healvisuals;

import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class MenuScreen extends Screen {
    private static final int W = 470, H = 290;
    private static final int ACCENT = 0xFF8B6CFF;
    private static final int TEXT = 0xFFCCCCDD;

    private String category = Features.CATEGORIES[0];
    private Feature selected;
    private boolean prevL = true, prevR = true;
    private Setting dragging;
    private int dragX, dragW;

    public MenuScreen() {
        super(Text.literal("HealVisuals"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void removed() {
        Config.save();
    }

    private static boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void text(DrawContext c, String s, int x, int y, int col) {
        c.drawText(textRenderer, s, x, y, col, false);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        long handle = client.getWindow().getHandle();
        boolean l = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        boolean lc = l && !prevL, rc = r && !prevR;
        prevL = l;
        prevR = r;
        if (!l) dragging = null;

        int x0 = (width - W) / 2, y0 = (height - H) / 2;
        ctx.fill(0, 0, width, height, 0x77000000);
        ctx.fill(x0, y0, x0 + W, y0 + H, 0xF0111118);
        ctx.fill(x0, y0, x0 + W, y0 + 26, 0xFF181826);
        ctx.fill(x0, y0 + 26, x0 + W, y0 + 27, ACCENT);
        text(ctx, "HealVisuals", x0 + 10, y0 + 9, ACCENT);
        text(ctx, "Right Shift - close", x0 + W - 110, y0 + 9, 0xFF777788);

        // Категории
        int cy = y0 + 36;
        for (String c : Features.CATEGORIES) {
            boolean sel = c.equals(category);
            boolean hover = in(mx, my, x0 + 8, cy, 90, 22);
            ctx.fill(x0 + 8, cy, x0 + 98, cy + 22, sel ? 0xFF2B2550 : hover ? 0xFF1F1F30 : 0xFF161622);
            text(ctx, c, x0 + 16, cy + 7, sel ? ACCENT : TEXT);
            if (lc && hover) {
                category = c;
                selected = null;
            }
            cy += 26;
        }

        // Функции выбранной категории
        int lx = x0 + 106, fy = y0 + 36;
        for (Feature f : Features.ALL) {
            if (!f.category.equals(category)) continue;
            boolean hover = in(mx, my, lx, fy, 160, 22);
            ctx.fill(lx, fy, lx + 160, fy + 22, f.enabled ? 0xFF2B2550 : hover ? 0xFF222236 : 0xFF181826);
            ctx.fill(lx, fy, lx + 3, fy + 22, f.enabled ? ACCENT : 0xFF33334A);
            text(ctx, f.name, lx + 10, fy + 7, f.enabled ? 0xFFFFFFFF : 0xFFAAAABB);
            text(ctx, f.enabled ? "ON" : "OFF", lx + 160 - 24, fy + 7, f.enabled ? ACCENT : 0xFF666677);
            if (hover && lc) {
                f.enabled = !f.enabled;
                selected = f;
            }
            if (hover && rc) selected = f;
            fy += 26;
        }
        text(ctx, "LMB: on/off    RMB: settings", lx, y0 + H - 16, 0xFF666677);

        // Настройки
        int sx = x0 + 278, sw = W - 278 - 8;
        ctx.fill(sx - 6, y0 + 34, x0 + W - 6, y0 + H - 8, 0xFF151520);
        if (selected != null) drawSettings(ctx, selected, sx, sw, y0, mx, my, l, lc);
        else text(ctx, "Right-click a feature", sx + 2, y0 + 42, 0xFF666677);
    }

    private void drawSettings(DrawContext ctx, Feature f, int sx, int sw, int y0, int mx, int my, boolean l, boolean lc) {
        text(ctx, f.name, sx + 2, y0 + 42, ACCENT);
        List<OrderedText> lines = textRenderer.wrapLines(Text.literal(f.description), sw - 4);
        int ry = y0 + 56;
        for (OrderedText line : lines) {
            ctx.drawText(textRenderer, line, sx + 2, ry, 0xFF888899, false);
            ry += 10;
        }
        ry += 8;

        if (dragging != null && l) {
            double frac = Math.max(0, Math.min(1, (mx - dragX) / (double) dragW));
            double v = dragging.min + frac * (dragging.max - dragging.min);
            v = Math.round(v / dragging.step) * dragging.step;
            dragging.value = Math.max(dragging.min, Math.min(dragging.max, v));
        }

        for (Setting s : f.settings) {
            switch (s.type) {
                case BOOL -> {
                    boolean hover = in(mx, my, sx, ry - 2, sw, 16);
                    text(ctx, s.name, sx + 2, ry + 2, TEXT);
                    ctx.fill(sx + sw - 30, ry, sx + sw - 4, ry + 12, s.bool ? ACCENT : 0xFF33334A);
                    text(ctx, s.bool ? "ON" : "OFF", sx + sw - 26 + (s.bool ? 4 : 2), ry + 2, 0xFFFFFFFF);
                    if (hover && lc) s.bool = !s.bool;
                    ry += 20;
                }
                case MODE -> {
                    boolean hover = in(mx, my, sx, ry - 2, sw, 16);
                    text(ctx, s.name, sx + 2, ry + 2, TEXT);
                    String v = "< " + s.options[s.index] + " >";
                    text(ctx, v, sx + sw - 4 - textRenderer.getWidth(v), ry + 2, hover ? 0xFFFFFFFF : ACCENT);
                    if (hover && lc) s.index = (s.index + 1) % s.options.length;
                    ry += 20;
                }
                case NUM -> {
                    text(ctx, s.name, sx + 2, ry, TEXT);
                    String v = s.display();
                    text(ctx, v, sx + sw - 4 - textRenderer.getWidth(v), ry, ACCENT);
                    int bx = sx + 2, by = ry + 13, bw = sw - 8;
                    double frac = (s.value - s.min) / (s.max - s.min);
                    int knob = bx + (int) (bw * frac);
                    ctx.fill(bx, by, bx + bw, by + 5, 0xFF2A2A3C);
                    ctx.fill(bx, by, knob, by + 5, ACCENT);
                    ctx.fill(knob - 2, by - 2, knob + 2, by + 7, 0xFFFFFFFF);
                    if (lc && in(mx, my, bx - 3, by - 5, bw + 6, 16)) {
                        dragging = s;
                        dragX = bx;
                        dragW = bw;
                    }
                    ry += 30;
                }
            }
        }
    }
}
