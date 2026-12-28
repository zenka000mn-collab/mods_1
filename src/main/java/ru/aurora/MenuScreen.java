package ru.aurora;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

class MenuScreen extends Screen {
    private static int page;

    MenuScreen() { super(Text.literal("Aurora Visuals")); }

    @Override
    protected void init() {
        preset("Набор PvP", 0, Feature.INFO, Feature.PING, Feature.CPS, Feature.KEYS, Feature.ARMOR,
                Feature.EFFECTS, Feature.TOTEMS, Feature.TARGET, Feature.COMBO, Feature.HIT_MARKER, Feature.LOW_HP);
        preset("Набор Красота", 1, Feature.JUMP_CIRCLE, Feature.HIT_PARTICLES, Feature.AURA, Feature.CHERRY,
                Feature.FIREFLIES, Feature.LAND_EFFECT, Feature.TARGET_RING, Feature.VIGNETTE);
        preset("Выключить всё", 2);
        Config c = Aurora.config;
        Feature[] all = Feature.values();
        int pages = (all.length + 13) / 14;
        for (int i = page * 14; i < Math.min(all.length, page * 14 + 14); i++) {
            Feature f = all[i];
            int n = i - page * 14;
            addDrawableChild(ButtonWidget.builder(label(f), btn -> {
                if (!c.enabled.remove(f)) c.enabled.add(f);
                c.save();
                btn.setMessage(label(f));
            }).dimensions(width / 2 - 154 + 156 * (n % 2), 20 + 22 * (n / 2), 152, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Страница " + (page + 1) + "/" + pages + " →"), btn -> {
            page = (page + 1) % pages;
            clearAndInit();
        }).dimensions(width / 2 - 154, 180, 152, 20).build());
        addDrawableChild(ButtonWidget.builder(theme(), b -> {
            c.theme = (c.theme + 1) % Config.THEMES.length;
            c.save();
            b.setMessage(theme());
        }).dimensions(width / 2 + 2, 180, 152, 20).build());
    }

    private void preset(String name, int column, Feature... features) {
        addDrawableChild(ButtonWidget.builder(Text.literal(name), btn -> {
            Aurora.config.enabled.clear();
            java.util.Collections.addAll(Aurora.config.enabled, features);
            Aurora.config.save();
            clearAndInit();
        }).dimensions(width / 2 - 154 + 104 * column, 204, 100, 20).build());
    }

    private static Text theme() {
        return Text.literal("Тема: " + Config.THEMES[Math.floorMod(Aurora.config.theme, Config.THEMES.length)]);
    }

    private static Text label(Feature f) {
        return Text.literal((Aurora.config.on(f) ? "§a● " : "§7○ ") + f.title);
    }

    @Override
    public boolean shouldPause() { return false; }
}
