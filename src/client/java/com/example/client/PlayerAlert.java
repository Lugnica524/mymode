package com.example.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlayerAlert {
    private static final Map<String, Integer> FIRST = new HashMap<>();
    private static final List<String> NAMES = new ArrayList<>();
    private static final List<Integer> DISTS = new ArrayList<>();
    private static int tick = 0;

    public static void tick(Minecraft mc) {
        if (!Hacks.on("PlayerAlert") || mc.player == null || mc.level == null) {
            FIRST.clear();
            NAMES.clear();
            DISTS.clear();
            return;
        }
        tick++;
        if (tick % 5 != 0) return;
        double r = Settings.get("AlertRange");
        List<Player> list = new ArrayList<>(mc.level.getEntitiesOfClass(
                Player.class, mc.player.getBoundingBox().inflate(r)));
        list.removeIf(p -> p == mc.player || !p.isAlive() || p.distanceToSqr(mc.player) > r * r);
        list.sort(Comparator.comparingDouble(p -> p.distanceToSqr(mc.player)));
        NAMES.clear();
        DISTS.clear();
        Map<String, Integer> now = new HashMap<>();
        for (Player p : list) {
            String n = p.getName().getString();
            now.put(n, FIRST.getOrDefault(n, tick));
            NAMES.add(n);
            DISTS.add((int) Math.sqrt(p.distanceToSqr(mc.player)));
        }
        FIRST.clear();
        FIRST.putAll(now);
    }

    public static void draw(GuiGraphicsExtractor g, Minecraft mc) {
        if (!Hacks.on("PlayerAlert") || mc.player == null || mc.options.hideGui || NAMES.isEmpty()) return;
        int cx = mc.getWindow().getGuiScaledWidth() / 2;
        int y = 22;
        int n = Math.min(5, NAMES.size());
        for (int i = 0; i < n; i++) {
            boolean fresh = tick - FIRST.getOrDefault(NAMES.get(i), tick) < 10;
            String line = "! " + NAMES.get(i) + "  " + DISTS.get(i) + "m";
            int w = mc.font.width(line);
            g.fill(cx - w / 2 - 4, y - 2, cx + w / 2 + 4, y + 10, 0x99000000);
            g.text(mc.font, line, cx - w / 2, y, fresh ? 0xFFFF4444 : 0xFFFFAA33);
            y += 13;
        }
    }
}
