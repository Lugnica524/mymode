package com.example.client;

import net.minecraft.client.Minecraft;

import java.lang.reflect.Method;

public class LabelBob {
    private static Object opt;
    private static boolean prev;
    private static boolean active;

    private static Object findOption(Minecraft mc) {
        try {
            for (Method m : mc.options.getClass().getMethods()) {
                if (m.getParameterCount() == 0 && m.getName().toLowerCase().contains("bob")) {
                    Object o = m.invoke(mc.options);
                    if (o != null && o.getClass().getName().contains("OptionInstance")) return o;
                }
            }
        } catch (Throwable ignored) { }
        return null;
    }

    private static void set(Object o, boolean v) throws Exception {
        o.getClass().getMethod("set", Object.class).invoke(o, v);
    }

    public static void update(Minecraft mc, boolean want) {
        try {
            if (want && !active) {
                Object o = findOption(mc);
                if (o == null) return;
                prev = Boolean.TRUE.equals(o.getClass().getMethod("get").invoke(o));
                set(o, false);
                opt = o;
                active = true;
            } else if (!want && active) {
                set(opt, prev);
                active = false;
            }
        } catch (Throwable ignored) { }
    }
}
