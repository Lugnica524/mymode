package com.example.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NeoMenu extends Screen {
    private static final int PAD = 8, GAP = 6;
    private static final int CYAN = 0xFF2DE2E6, PURPLE = 0xFFB44DFF, VIOLET = 0xFF7B5CFF;
    private static final int GRAY = 0xFF8A93B8, WHITE = 0xFFFFFFFF, DIM = 0xFF6B7394;

    private static final String[] TABS = {"Savaş", "Hareket", "Oyuncu", "Dünya", "Görsel", "Ayarlar"};
    private static final String[][] CATS = {
        {"KillAura", "TriggerBot", "AutoTotem", "Velocity", "AutoArmor", "AutoClicker", "Criticals", "AimBot", "AutoSword", "FastBow"},
        {"Flight", "Speed", "Step", "Jesus", "Spider", "NoFall", "AutoSprint", "AutoWalk", "Strafe", "AutoJump", "Parkour", "SafeWalk", "LongJump", "FastFall", "Blink"},
        {"AutoEat", "AutoRespawn", "AutoTool", "FastPlace", "AutoReplenish", "Scaffold"},
        {"Nuker", "Lawnmower", "FastBreak", "Reach", "NoWeather"},
        {"Fullbright", "ESP", "HUD", "Freecam", "Tracers", "Nametags", "ChestESP", "ChestLabels", "PlayerAlert"},
        {}
    };

    private static final Map<String, String[]> SET = new HashMap<>();
    private static final Map<String, String> DESC = new HashMap<>();

    static {
        String[][] st = {
            {"Flight", "FlightSpeed"}, {"Speed", "SpeedValue"}, {"Step", "StepHeight"},
            {"KillAura", "KillAuraRange", "KillAuraDelay"}, {"Reach", "Reach"},
            {"Nuker", "NukerRange", "NukerDelay"}, {"Zoom", "ZoomFactor"}, {"AimBot", "AimSpeed"},
            {"AutoEat", "AutoEatLevel"}, {"LongJump", "LongJumpBoost"}, {"FastFall", "FastFallSpeed"},
            {"Tracers", "TracerRange", "MaxTargets", "TracerDots"}, {"ChestESP", "ChestRange", "ChestMax"}, {"PlayerAlert", "AlertRange"}
        };
        for (String[] r : st) SET.put(r[0], Arrays.copyOfRange(r, 1, r.length));
        String[][] d = {
            {"KillAura", "Yakındaki canlılara otomatik vurur."},
            {"TriggerBot", "Nişan aldığın canlıya otomatik vurur."},
            {"AutoTotem", "Totemi otomatik sol ele geçirir."},
            {"Velocity", "Vurulunca geri savrulmazsın."},
            {"AutoArmor", "Envanterdeki en iyi zırhı giyer."},
            {"AutoClicker", "Sol tık basılıyken otomatik vurur."},
            {"Criticals", "Vuruşları kritik vuruşa çevirir."},
            {"AimBot", "Sol tıkta en yakın canlıya nişan alır."},
            {"AutoSword", "Vururken en iyi kılıcı seçer."},
            {"FastBow", "Yayı çok hızlı çekip bırakır."},
            {"Flight", "Uçarsın. Space: yukarı, Shift: aşağı."},
            {"Speed", "Yerde ve havada çok hızlı koşarsın."},
            {"Step", "Blokların üstüne zıplamadan çıkarsın."},
            {"Jesus", "Suyun ve lavın üstünde yürürsün."},
            {"Spider", "Duvara yapışıp tırmanırsın."},
            {"NoFall", "Düşme hasarını engeller."},
            {"AutoSprint", "Sürekli koşar."},
            {"AutoWalk", "Otomatik ileri yürür."},
            {"Strafe", "Hareket kontrolünü geliştirir."},
            {"AutoJump", "Otomatik zıplar."},
            {"Parkour", "Blok kenarında otomatik zıplar."},
            {"SafeWalk", "Blok kenarından düşmezsin."},
            {"LongJump", "Daha uzağa zıplarsın."},
            {"FastFall", "Havadan hızlı düşersin."},
            {"Blink", "Paketleri tutar, kapatınca gönderir."},
            {"AutoEat", "Açlık düşünce otomatik yemek yer."},
            {"AutoRespawn", "Ölünce otomatik yeniden doğarsın."},
            {"AutoTool", "Bloğa en uygun aleti seçer."},
            {"FastPlace", "Blokları çok hızlı koyarsın."},
            {"AutoReplenish", "Biten blokları envanterden doldurur."},
            {"Scaffold", "Ayağının altına otomatik blok koyar."},
            {"Nuker", "Etraftaki blokları otomatik kırar."},
            {"Lawnmower", "Çevredeki çimen ve çiçekleri keser."},
            {"FastBreak", "Blok kırma gecikmesini kaldırır."},
            {"Reach", "Vurma ve blok menzilini artırır."},
            {"NoWeather", "Yağmur ve fırtına görünmez."},
            {"Fullbright", "Her yer aydınlık görünür."},
            {"ESP", "Canlıları duvar arkasından parlatır."},
            {"HUD", "Ekranda açık hileleri listeler."},
            {"Freecam", "Karakterden bağımsız serbest kamera."},
            {"Tracers", "Canlılara çizgi çeker."},
            {"Nametags", "Canlıların üstünde isim ve can gösterir."},
            {"Zoom", "Ekranı yakınlaştırır."},
            {"ChestESP", "Sandık, ender, shulker ve fıçıları kutuya alır."},
            {"PlayerAlert", "Yakına oyuncu girince ekranda uyarır."},
            {"ChestLabels", "Sandık, shulker vb. üstündeki yazıları açar."}
        };
        for (String[] r : d) DESC.put(r[0], r[1]);
    }

    private static int tab = 0, page = 0;
    private static String sel = null;

    private static final class Card { String name; Settings.S s; int x, y, w, h; }

    private int px, py, pw, ph, rows, pages = 1;
    private final List<Card> cards = new ArrayList<>();
    private Settings.S dragS;
    private int dragX, dragW;

    public NeoMenu() {
        super(Component.literal("Neon Menu"));
    }

    private static boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static Settings.S find(String key) {
        for (Settings.S s : Settings.ALL) if (s.key().equals(key)) return s;
        return null;
    }

    private int tabW() { return (pw - PAD * 2 - 56) / TABS.length; }
    private int barY() { return py + ph - 52; }
    private int barSw(int n) { return (pw - PAD * 2 - (n - 1) * 10) / n; }
    private int barSx(int k, int n) { return px + PAD + k * (barSw(n) + 10); }

    private void layout() {
        pw = Math.min(340, this.width - 8);
        ph = Math.min(236, this.height - 8);
        px = (this.width - pw) / 2;
        py = (this.height - ph) / 2;
        rows = Math.max(2, (ph - 100) / 27);
        int total = tab == 5 ? Settings.ALL.size() : CATS[tab].length;
        int per = rows * 2;
        pages = Math.max(1, (total + per - 1) / per);
        if (page >= pages) page = pages - 1;
        int cw = (pw - PAD * 2 - GAP) / 2;
        cards.clear();
        for (int i = 0; i < per; i++) {
            int idx = page * per + i;
            if (idx >= total) break;
            Card c = new Card();
            c.x = px + PAD + (i % 2) * (cw + GAP);
            c.y = py + 48 + (i / 2) * 27;
            c.w = cw;
            c.h = 24;
            if (tab == 5) c.s = Settings.ALL.get(idx); else c.name = CATS[tab][idx];
            cards.add(c);
        }
    }

    private static void frame(GuiGraphicsExtractor g, int x, int y, int w, int h, int c) {
        g.fill(x, y, x + w, y + 1, c);
        g.fill(x, y + h - 1, x + w, y + h, c);
        g.fill(x, y, x + 1, y + h, c);
        g.fill(x + w - 1, y, x + w, y + h, c);
    }

    private static void pill(GuiGraphicsExtractor g, int x, int y, int w, int h, int c) {
        g.fill(x + 1, y, x + w - 1, y + h, c);
        g.fill(x, y + 1, x + w, y + h - 1, c);
    }

    private static void toggle(GuiGraphicsExtractor g, int x, int y, boolean on) {
        pill(g, x, y, 26, 12, on ? VIOLET : 0xFF2A3050);
        pill(g, on ? x + 15 : x + 2, y + 2, 9, 8, on ? WHITE : DIM);
    }

    private static void slider(GuiGraphicsExtractor g, int x, int y, int w, Settings.S s) {
        double t = (Settings.get(s.key()) - s.min()) / (s.max() - s.min());
        t = Math.max(0, Math.min(1, t));
        int fw = (int) (t * w);
        g.fill(x, y, x + w, y + 4, 0xFF1E2542);
        g.fill(x, y, x + fw, y + 4, VIOLET);
        g.fill(x, y, x + fw, y + 2, CYAN);
        int kx = Math.max(x, Math.min(x + w - 4, x + fw - 2));
        g.fill(kx, y - 3, kx + 4, y + 7, WHITE);
    }

    private static void setFromMouse(Settings.S s, int x, int w, int mx) {
        double t = Math.max(0, Math.min(1, (mx - x) / (double) w));
        double v = s.min() + t * (s.max() - s.min());
        v = Math.round((v - s.min()) / s.step()) * s.step() + s.min();
        v = Math.max(s.min(), Math.min(s.max(), v));
        v = Math.round(v * 1000.0) / 1000.0;
        Settings.put(s.key(), v);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float dt) {
        super.extractRenderState(g, mx, my, dt);
        layout();

        g.fill(px - 2, py - 2, px + pw + 2, py + ph + 2, 0x142DE2E6);
        g.fill(px - 1, py - 1, px + pw + 1, py + ph + 1, 0x302DE2E6);
        g.fill(px, py, px + pw, py + ph, 0xEE0B0F1C);
        g.fillGradient(px, py, px + pw, py + 27, 0xFF1B1446, 0xEE0B0F1C);
        g.fillGradient(px, py, px + 1, py + ph, CYAN, PURPLE);
        g.fillGradient(px + pw - 1, py, px + pw, py + ph, CYAN, PURPLE);
        g.fill(px, py, px + pw, py + 1, CYAN);
        g.fill(px, py + ph - 1, px + pw, py + ph, PURPLE);
        g.fill(px - 2, py - 2, px + 14, py, CYAN);
        g.fill(px - 2, py - 2, px, py + 14, CYAN);
        g.fill(px + pw - 14, py - 2, px + pw + 2, py, PURPLE);
        g.fill(px + pw, py - 2, px + pw + 2, py + 14, PURPLE);
        g.fill(px - 2, py + ph, px + 14, py + ph + 2, CYAN);
        g.fill(px - 2, py + ph - 14, px, py + ph + 2, CYAN);
        g.fill(px + pw - 14, py + ph, px + pw + 2, py + ph + 2, PURPLE);
        g.fill(px + pw, py + ph - 14, px + pw + 2, py + ph + 2, PURPLE);

        g.text(this.font, "NEON", px + PAD, py + 6, CYAN);
        g.text(this.font, "MENU", px + PAD + this.font.width("NEON "), py + 6, PURPLE);
        g.text(this.font, "mymode  v1.0", px + PAD, py + 16, DIM);

        int cx = px + pw - PAD - 14;
        pill(g, cx, py + 6, 14, 14, in(mx, my, cx, py + 6, 14, 14) ? 0xFFE0465A : 0xFF2A3050);
        g.centeredText(this.font, "X", cx + 7, py + 9, WHITE);
        int sx = cx - 4 - 78;
        pill(g, sx, py + 6, 78, 14, in(mx, my, sx, py + 6, 78, 14) ? PURPLE : VIOLET);
        g.centeredText(this.font, "OP Shulker", sx + 39, py + 9, WHITE);

        int tw = tabW();
        for (int i = 0; i < TABS.length; i++) {
            int x = px + PAD + i * tw;
            boolean h = in(mx, my, x, py + 28, tw, 16);
            g.centeredText(this.font, TABS[i], x + tw / 2, py + 31, i == tab ? CYAN : (h ? WHITE : GRAY));
            if (i == tab) {
                g.fill(x + 3, py + 42, x + tw - 3, py + 43, CYAN);
                g.fill(x + 3, py + 43, x + tw - 3, py + 44, PURPLE);
            }
        }
        if (pages > 1) {
            int nx = px + pw - PAD - 52;
            pill(g, nx, py + 29, 14, 14, 0xFF1E2542);
            g.centeredText(this.font, "<", nx + 7, py + 32, WHITE);
            g.centeredText(this.font, (page + 1) + "/" + pages, nx + 26, py + 32, GRAY);
            pill(g, nx + 38, py + 29, 14, 14, 0xFF1E2542);
            g.centeredText(this.font, ">", nx + 45, py + 32, WHITE);
        }

        String hoverName = null;
        for (Card c : cards) {
            boolean hov = in(mx, my, c.x, c.y, c.w, c.h);
            if (c.s != null) {
                g.fill(c.x, c.y, c.x + c.w, c.y + c.h, hov ? 0xDD1A2142 : 0xDD121830);
                frame(g, c.x, c.y, c.w, c.h, hov ? PURPLE : 0xFF2A3355);
                g.text(this.font, c.s.label() + ": " + Settings.fmt(c.s), c.x + 6, c.y + 3, WHITE);
                slider(g, c.x + 6, c.y + 16, c.w - 12, c.s);
                continue;
            }
            boolean on = ExampleModClient.MODULES.getOrDefault(c.name, false);
            if (hov) hoverName = c.name;
            g.fill(c.x, c.y, c.x + c.w, c.y + c.h, on ? 0xDD0F2D3D : (hov ? 0xDD1A2142 : 0xDD121830));
            int bc = on ? 0xFF1FB5BA : (c.name.equals(sel) ? PURPLE : (hov ? 0xFF4A5588 : 0xFF2A3355));
            frame(g, c.x, c.y, c.w, c.h, bc);
            if (on) g.fillGradient(c.x + 1, c.y + 1, c.x + 3, c.y + c.h - 1, CYAN, PURPLE);
            g.text(this.font, c.name, c.x + 8, c.y + 4, WHITE);
            g.text(this.font, on ? "AÇIK" : "KAPALI", c.x + 8, c.y + 14, on ? CYAN : DIM);
            toggle(g, c.x + c.w - 32, c.y + 6, on);
        }

        int by = barY();
        g.fill(px + 1, by - 1, px + pw - 1, by, 0x552DE2E6);
        g.fill(px + 1, by, px + pw - 1, py + ph - 1, 0x66000010);
        String dn = hoverName != null ? hoverName : (tab != 5 ? sel : null);
        if (dn != null) {
            g.text(this.font, dn, px + PAD, by + 4, CYAN);
            String d = DESC.get(dn);
            if (d != null) g.text(this.font, d, px + PAD + this.font.width(dn) + 8, by + 4, WHITE);
        } else {
            g.text(this.font, tab == 5 ? "Çubuğa dokunarak ayarı değiştir." : "Bir hileye dokun: açıklama ve ayarı burada çıkar.", px + PAD, by + 4, DIM);
        }
        if (dn != null) {
            String[] keys = SET.get(dn);
            if (keys == null) {
                g.text(this.font, dn + ": ayarı yok.", px + PAD, by + 20, DIM);
            } else {
                int n = keys.length;
                for (int k = 0; k < n; k++) {
                    Settings.S s = find(keys[k]);
                    if (s == null) continue;
                    int x = barSx(k, n);
                    g.text(this.font, s.label() + ": " + Settings.fmt(s), x, by + 17, WHITE);
                    slider(g, x, by + 30, barSw(n), s);
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean dbl) {
        if (event.button() != 0) return super.mouseClicked(event, dbl);
        int mx = (int) event.x(), my = (int) event.y();
        layout();
        int cx = px + pw - PAD - 14;
        if (in(mx, my, cx, py + 6, 14, 14)) { onClose(); return true; }
        if (in(mx, my, cx - 4 - 78, py + 6, 78, 14)) { giveShulker(); return true; }
        int tw = tabW();
        for (int i = 0; i < TABS.length; i++) {
            if (in(mx, my, px + PAD + i * tw, py + 28, tw, 16)) {
                tab = i; page = 0; sel = null;
                return true;
            }
        }
        if (pages > 1) {
            int nx = px + pw - PAD - 52;
            if (in(mx, my, nx, py + 28, 14, 16)) { page = (page + pages - 1) % pages; return true; }
            if (in(mx, my, nx + 38, py + 28, 14, 16)) { page = (page + 1) % pages; return true; }
        }
        for (Card c : cards) {
            if (!in(mx, my, c.x, c.y, c.w, c.h)) continue;
            if (c.s != null) {
                dragS = c.s; dragX = c.x + 6; dragW = c.w - 12;
                setFromMouse(dragS, dragX, dragW, mx);
            } else {
                if (mx >= c.x + c.w - 36) {
                    boolean on = ExampleModClient.MODULES.getOrDefault(c.name, false);
                    ExampleModClient.MODULES.put(c.name, !on);
                    Config.save();
                }
                sel = c.name;
            }
            return true;
        }
        if (tab != 5 && sel != null) {
            String[] keys = SET.get(sel);
            if (keys != null) {
                int n = keys.length;
                for (int k = 0; k < n; k++) {
                    Settings.S s = find(keys[k]);
                    if (s == null) continue;
                    int x = barSx(k, n), w = barSw(n);
                    if (in(mx, my, x, barY() + 14, w, 26)) {
                        dragS = s; dragX = x; dragW = w;
                        setFromMouse(s, x, w, mx);
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(event, dbl);
    }

    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragS != null) {
            setFromMouse(dragS, dragX, dragW, (int) event.x());
            return true;
        }
        return false;
    }

    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragS != null) {
            dragS = null;
            Config.save();
            return true;
        }
        return false;
    }

    @Override
    public void onClose() {
        Config.save();
        super.onClose();
    }

    private void giveShulker() {
        Minecraft mc = Minecraft.getInstance();
        try {
            String cmd = ShulkerKit.build();
            var server = mc.getSingleplayerServer();
            if (server != null) {
                final String c = cmd.replaceFirst("@s", "@a");
                server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), c));
            } else if (mc.getConnection() != null) {
                mc.getConnection().sendCommand(cmd);
            }
        } catch (Throwable ignored) { }
    }
}
