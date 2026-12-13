package com.example.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class FreecamFix {
    private static int sx = Integer.MIN_VALUE, sy, sz;
    private static Method method;
    private static boolean tried;

    public static void reset() {
        sx = Integer.MIN_VALUE;
    }

    public static void refresh(Minecraft mc, double x, double y, double z, boolean force) {
        int cx = (int) Math.floor(x) >> 4, cy = (int) Math.floor(y) >> 4, cz = (int) Math.floor(z) >> 4;
        if (!force && cx == sx && cy == sy && cz == sz) return;
        sx = cx; sy = cy; sz = cz;
        try {
            Object lr = null;
            for (Field f : Minecraft.class.getDeclaredFields()) {
                if (f.getType() == LevelRenderer.class) {
                    f.setAccessible(true);
                    lr = f.get(mc);
                    break;
                }
            }
            if (lr == null) return;
            if (!tried) {
                tried = true;
                for (Method m : LevelRenderer.class.getDeclaredMethods()) {
                    if (m.getName().equals("needsUpdate") && m.getParameterCount() == 0) {
                        m.setAccessible(true);
                        method = m;
                        break;
                    }
                }
            }
            if (method != null) method.invoke(lr);
        } catch (Throwable ignored) { }
    }
}
