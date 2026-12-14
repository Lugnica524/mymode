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
        super(Component.literal("Neon Client"));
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

    private static final int G_PURPLE = 0xB88C4BF2, G_BLUE = 0xB83E86F7;
    private static final int T_WHITE = 0xFFFFFFFF, T_SOFT = 0xFFE4DAFF, T_DIM = 0xB8FFFFFF, T_ON = 0xFFC9F4FF;

    private static int lerp(int c0, int c1, float t) {
        int a = (int) (((c0 >>> 24) & 255) + (((c1 >>> 24) & 255) - ((c0 >>> 24) & 255)) * t);
        int r = (int) (((c0 >>> 16) & 255) + (((c1 >>> 16) & 255) - ((c0 >>> 16) & 255)) * t);
        int g = (int) (((c0 >>> 8) & 255) + (((c1 >>> 8) & 255) - ((c0 >>> 8) & 255)) * t);
        int b = (int) ((c0 & 255) + ((c1 & 255) - (c0 & 255)) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int inset(int i, int w, int r) {
        int d = Math.min(i, w - 1 - i);
        if (d >= r) return 0;
        double dx = r - d - 0.5;
        return (int) Math.ceil(r - Math.sqrt(Math.max(0.0, (double) r * r - dx * dx)));
    }

    private static void roundFill(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int col) {
        r = Math.max(1, Math.min(r, Math.min(w, h) / 2));
        g.fill(x + r, y, x + w - r, y + h, col);
        for (int i = 0; i < r; i++) {
            int ins = inset(i, w, r);
            g.fill(x + i, y + ins, x + i + 1, y + h - ins, col);
            g.fill(x + w - 1 - i, y + ins, x + w - i, y + h - ins, col);
        }
    }

    private static void ring(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int col) {
        r = Math.max(1, Math.min(r, Math.min(w, h) / 2));
        g.fill(x + r, y, x + w - r, y + 1, col);
        g.fill(x + r, y + h - 1, x + w - r, y + h, col);
        g.fill(x, y + r, x + 1, y + h - r, col);
        g.fill(x + w - 1, y + r, x + w, y + h - r, col);
        int prev = r;
        for (int i = 0; i < r; i++) {
            int ins = inset(i, w, r);
            int end = Math.max(ins + 1, prev);
            g.fill(x + i, y + ins, x + i + 1, y + end, col);
            g.fill(x + i, y + h - end, x + i + 1, y + h - ins, col);
            g.fill(x + w - 1 - i, y + ins, x + w - i, y + end, col);
            g.fill(x + w - 1 - i, y + h - end, x + w - i, y + h - ins, col);
            prev = ins;
        }
    }

    private static void glass(GuiGraphicsExtractor g, int x, int y, int w, int h, int r) {
        for (int i = 0; i < w; i += 2) {
            int sw = Math.min(2, w - i);
            int ins = Math.min(inset(i, w, r), inset(i + sw - 1, w, r));
            float u = (i + sw / 2.0f) / w;
            g.fillGradient(x + i, y + ins, x + i + sw, y + h - ins, lerp(G_PURPLE, G_BLUE, u), lerp(G_PURPLE, G_BLUE, 1.0f - u));
        }
    }

    private static void toggle(GuiGraphicsExtractor g, int x, int y, boolean on) {
        roundFill(g, x, y, 26, 12, 6, on ? 0xFF7CF0FF : 0x55000020);
        roundFill(g, on ? x + 16 : x + 2, y + 2, 8, 8, 4, T_WHITE);
    }

    private static void slider(GuiGraphicsExtractor g, int x, int y, int w, Settings.S s) {
        double t = (Settings.get(s.key()) - s.min()) / (s.max() - s.min());
        t = Math.max(0, Math.min(1, t));
        int fw = (int) (t * w);
        g.fill(x, y, x + w, y + 4, 0x55000020);
        g.fillGradient(x, y, x + fw, y + 4, 0xFFFFFFFF, 0xFFBFD8FF);
        int kx = Math.max(x, Math.min(x + w - 5, x + fw - 2));
        roundFill(g, kx, y - 3, 5, 10, 2, T_WHITE);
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
        g.fill(0, 0, this.width, this.height, 0x38080818);

        int R = 10;
        ring(g, px - 4, py - 4, pw + 8, ph + 8, R + 4, 0x10808CFF);
        ring(g, px - 3, py - 3, pw + 6, ph + 6, R + 3, 0x20958CFF);
        ring(g, px - 2, py - 2, pw + 4, ph + 4, R + 2, 0x38A58CFF);
        ring(g, px - 1, py - 1, pw + 2, ph + 2, R + 1, 0x70B8A8FF);
        glass(g, px, py, pw, ph, R);
        ring(g, px, py, pw, ph, R, 0x90D2C8FF);
        g.fillGradient(px + R, py + 1, px + pw - R, py + 26, 0x22FFFFFF, 0x00FFFFFF);

        g.text(this.font, "NEON", px + PAD, py + 6, T_WHITE);
        g.text(this.font, "CLIENT", px + PAD + this.font.width("NEON "), py + 6, T_SOFT);
        g.text(this.font, "v1.0", px + PAD, py + 16, T_DIM);

        int cx = px + pw - PAD - 14;
        roundFill(g, cx, py + 6, 14, 14, 4, in(mx, my, cx, py + 6, 14, 14) ? 0xCCE0465A : 0x40FFFFFF);
        g.centeredText(this.font, "X", cx + 7, py + 9, T_WHITE);
        int sx = cx - 4 - 78;
        roundFill(g, sx, py + 6, 78, 14, 4, in(mx, my, sx, py + 6, 78, 14) ? 0x70FFFFFF : 0x40FFFFFF);
        g.centeredText(this.font, "OP Shulker", sx + 39, py + 9, T_WHITE);

        int tw = tabW();
        for (int i = 0; i < TABS.length; i++) {
            int x = px + PAD + i * tw;
            boolean h = in(mx, my, x, py + 28, tw, 16);
            if (i == tab) roundFill(g, x + 1, py + 28, tw - 2, 16, 5, 0x48FFFFFF);
            g.centeredText(this.font, TABS[i], x + tw / 2, py + 32, i == tab || h ? T_WHITE : T_DIM);
        }
        if (pages > 1) {
            int nx = px + pw - PAD - 52;
            roundFill(g, nx, py + 29, 14, 14, 4, 0x38FFFFFF);
            g.centeredText(this.font, "<", nx + 7, py + 32, T_WHITE);
            g.centeredText(this.font, (page + 1) + "/" + pages, nx + 26, py + 32, T_DIM);
            roundFill(g, nx + 38, py + 29, 14, 14, 4, 0x38FFFFFF);
            g.centeredText(this.font, ">", nx + 45, py + 32, T_WHITE);
        }

        String hoverName = null;
        for (Card c : cards) {
            boolean hov = in(mx, my, c.x, c.y, c.w, c.h);
            if (c.s != null) {
                roundFill(g, c.x, c.y, c.w, c.h, 5, hov ? 0x44FFFFFF : 0x2CFFFFFF);
                g.text(this.font, c.s.label() + ": " + Settings.fmt(c.s), c.x + 6, c.y + 3, T_WHITE);
                slider(g, c.x + 6, c.y + 16, c.w - 12, c.s);
                continue;
            }
            boolean on = ExampleModClient.MODULES.getOrDefault(c.name, false);
            if (hov) hoverName = c.name;
            roundFill(g, c.x, c.y, c.w, c.h, 5, on ? (hov ? 0x58FFFFFF : 0x4CFFFFFF) : (hov ? 0x3CFFFFFF : 0x26FFFFFF));
            if (on) ring(g, c.x, c.y, c.w, c.h, 5, 0xB0DDF6FF);
            else if (c.name.equals(sel)) ring(g, c.x, c.y, c.w, c.h, 5, 0x80FFFFFF);
            g.text(this.font, c.name, c.x + 8, c.y + 4, T_WHITE);
            g.text(this.font, on ? "AÇIK" : "KAPALI", c.x + 8, c.y + 14, on ? T_ON : T_DIM);
            toggle(g, c.x + c.w - 32, c.y + 6, on);
        }

        int by = barY();
        roundFill(g, px + 6, by, pw - 12, py + ph - 6 - by, 5, 0x40000028);
        String dn = hoverName != null ? hoverName : (tab != 5 ? sel : null);
        if (dn != null) {
            g.text(this.font, dn, px + PAD, by + 4, T_ON);
            String d = DESC.get(dn);
            if (d != null) g.text(this.font, d, px + PAD + this.font.width(dn) + 8, by + 4, T_WHITE);
        } else {
            g.text(this.font, tab == 5 ? "Çubuğa dokunarak ayarı değiştir." : "Bir hileye dokun: açıklama ve ayarı burada çıkar.", px + PAD, by + 4, T_DIM);
        }
        if (dn != null) {
            String[] keys = SET.get(dn);
            if (keys == null) {
                g.text(this.font, dn + ": ayarı yok.", px + PAD, by + 20, T_DIM);
            } else {
                int n = keys.length;
                for (int k = 0; k < n; k++) {
                    Settings.S s = find(keys[k]);
                    if (s == null) continue;
                    int x = barSx(k, n);
                    g.text(this.font, s.label() + ": " + Settings.fmt(s), x, by + 17, T_WHITE);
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
