package com.example.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class LineDraw {
    private static final int LIM = 4000;

    public static void solid(GuiGraphicsExtractor g, float x0, float y0, float x1, float y1, int col) {
        int t = Math.max(1, (int) Settings.get("TracerSize"));
        int ax = Math.round(x0), ay = Math.round(y0), bx = Math.round(x1), by = Math.round(y1);
        int dx = bx - ax, dy = by - ay;
        int adx = Math.abs(dx), ady = Math.abs(dy);
        if (adx > LIM || ady > LIM) return;
        if (adx == 0 && ady == 0) {
            g.fill(ax, ay, ax + t, ay + t, col);
            return;
        }
        if (ady >= adx) {
            int sy = dy > 0 ? 1 : -1;
            int runX = ax, runY = ay;
            for (int i = 1; i <= ady; i++) {
                int y = ay + i * sy;
                int x = ax + Math.round(dx * (float) i / ady);
                if (x != runX) {
                    v(g, runX, runY, y - sy, t, col);
                    runX = x;
                    runY = y;
                }
            }
            v(g, runX, runY, by, t, col);
        } else {
            int sx = dx > 0 ? 1 : -1;
            int runX = ax, runY = ay;
            for (int i = 1; i <= adx; i++) {
                int x = ax + i * sx;
                int y = ay + Math.round(dy * (float) i / adx);
                if (y != runY) {
                    h(g, runX, x - sx, runY, t, col);
                    runY = y;
                    runX = x;
                }
            }
            h(g, runX, bx, runY, t, col);
        }
    }

    private static void v(GuiGraphicsExtractor g, int x, int y0, int y1, int t, int col) {
        g.fill(x, Math.min(y0, y1), x + t, Math.max(y0, y1) + 1, col);
    }

    private static void h(GuiGraphicsExtractor g, int x0, int x1, int y, int t, int col) {
        g.fill(Math.min(x0, x1), y, Math.max(x0, x1) + 1, y + t, col);
    }
}
