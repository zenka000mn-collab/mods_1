package ru.aurora;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

final class Hud {
    private static final int BG = 0x90101018, WHITE = 0xFFFFFFFF;
    private static int line;

    private static void label(DrawContext ctx, String s) {
        var font = MinecraftClient.getInstance().textRenderer;
        ctx.fill(4, line, font.getWidth(s) + 14, line + 14, BG);
        ctx.fill(4, line, 6, line + 14, Aurora.config.color());
        ctx.drawTextWithShadow(font, s, 10, line + 3, WHITE);
        line += 16;
    }

    private static void key(DrawContext ctx, String name, KeyBinding k, int x, int y, int w) {
        ctx.fill(x, y, x + w, y + 18, k.isPressed() ? Aurora.config.color() : BG);
        ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, name, x + w / 2, y + 5, WHITE);
    }

    static void render(DrawContext ctx, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var p = mc.player;
        if (p == null || mc.options.hudHidden) return;
        Config c = Aurora.config;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight(), cx = w / 2, cy = h / 2;
        int color = c.color();
        line = 4;

        if (c.on(Feature.INFO)) label(ctx, "Aurora | " + mc.getCurrentFps() + " FPS | "
                + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ());
        if (c.on(Feature.PING) && mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
            if (entry != null) label(ctx, "Пинг: " + entry.getLatency() + " мс");
        }
        if (c.on(Feature.DIRECTION)) label(ctx, "Смотрю: " + p.getHorizontalFacing().asString());
        if (c.on(Feature.CPS)) label(ctx, "CPS: " + Aurora.clicks.size());
        if (c.on(Feature.TOTEMS)) label(ctx, "Тотемы: " + p.getInventory().count(Items.TOTEM_OF_UNDYING));
        if (c.on(Feature.CLOCK)) label(ctx, "Время: " + java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")));
        if (c.on(Feature.SESSION)) label(ctx, String.format("Сессия: %d:%02d", Aurora.age / 1200, Aurora.age / 20 % 60));
        if (c.on(Feature.SPEED)) label(ctx, String.format("Скорость: %.1f бл/с", p.getVelocity().horizontalLength() * 20));
        if (c.on(Feature.MEMORY)) {
            Runtime r = Runtime.getRuntime();
            label(ctx, "Память: " + (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " МБ");
        }
        if (c.on(Feature.DAY)) label(ctx, "День: " + mc.world.getTimeOfDay() / 24000);
        if (c.on(Feature.COMBO) && Aurora.combo > 1) label(ctx, "Комбо: x" + Aurora.combo);
        if (c.on(Feature.DISTANCE) && Aurora.target != null) label(ctx, String.format("До цели: %.1f", p.distanceTo(Aurora.target)));
        ItemStack held = p.getMainHandStack();
        if (c.on(Feature.DURABILITY) && held.isDamageable())
            label(ctx, "Прочность: " + (held.getMaxDamage() - held.getDamage()) + " / " + held.getMaxDamage());
        if (c.on(Feature.ARROWS)) label(ctx, "Стрелы: " + p.getInventory().count(Items.ARROW));
        if (c.on(Feature.GAPPLES)) label(ctx, "Золотые яблоки: " + p.getInventory().count(Items.GOLDEN_APPLE));
        if (c.on(Feature.VIGNETTE)) {
            for (int i = 0; i < 6; i++) {
                int col = (color & 0xFFFFFF) | ((60 - i * 10) << 24);
                ctx.fill(i, 0, i + 1, h, col);
                ctx.fill(w - i - 1, 0, w - i, h, col);
            }
        }
        if (c.on(Feature.BIOME)) mc.world.getBiome(p.getBlockPos()).getKey()
                .ifPresent(k -> label(ctx, "Биом: " + net.minecraft.text.Text.translatable(k.getValue().toTranslationKey("biome")).getString()));
        if (c.on(Feature.LIGHT)) label(ctx, "Свет: " + mc.world.getLightLevel(p.getBlockPos()));
        if (c.on(Feature.SATURATION)) label(ctx, String.format("Насыщение: %.1f", p.getHungerManager().getSaturationLevel()));
        if (c.on(Feature.NETHER)) {
            boolean nether = mc.world.getRegistryKey() == net.minecraft.world.World.NETHER;
            double k = nether ? 8 : 0.125;
            label(ctx, (nether ? "В обычном мире: " : "В Незере: ") + (int) Math.floor(p.getX() * k) + " " + (int) Math.floor(p.getZ() * k));
        }
        if (c.on(Feature.SERVER) && mc.getCurrentServerEntry() != null) label(ctx, "Сервер: " + mc.getCurrentServerEntry().address);
        if (c.on(Feature.HELD_COUNT) && !p.getMainHandStack().isEmpty())
            label(ctx, "Всего: " + p.getInventory().count(p.getMainHandStack().getItem()));
        if (c.on(Feature.CINEMA)) {
            ctx.fill(0, 0, w, h / 12, 0xFF000000);
            ctx.fill(0, h - h / 12, w, h, 0xFF000000);
        }
        if (c.on(Feature.COMPASS)) {
            String[] sides = {"Ю", "ЮЗ", "З", "СЗ", "С", "СВ", "В", "ЮВ"};
            float yaw = ((p.getYaw() % 360) + 360) % 360;
            for (int i = 0; i < 8; i++) {
                float diff = ((i * 45 - yaw + 540) % 360) - 180;
                if (Math.abs(diff) < 75) ctx.drawCenteredTextWithShadow(mc.textRenderer, sides[i], cx + (int) diff, 6, WHITE);
            }
            ctx.fill(cx, 16, cx + 1, 20, color);
        }
        if (c.on(Feature.RAINBOW)) {
            int rgb = java.awt.Color.HSBtoRGB(System.currentTimeMillis() % 3000 / 3000f, 0.6f, 1f);
            ctx.drawTextWithShadow(mc.textRenderer, "AURORA", w - mc.textRenderer.getWidth("AURORA") - 6, 6, rgb);
        }
        ItemStack hand = p.getMainHandStack();
        if (c.on(Feature.BREAK_ALERT) && hand.isDamageable() && hand.getMaxDamage() - hand.getDamage() <= hand.getMaxDamage() / 10)
            ctx.drawCenteredTextWithShadow(mc.textRenderer, "Предмет скоро сломается!", cx, cy - 45, 0xFFFFB13B);
        if (c.on(Feature.EFFECTS)) {
            for (var e : p.getStatusEffects()) {
                String time = e.isInfinite() ? "∞" : String.format("%d:%02d", e.getDuration() / 1200, e.getDuration() / 20 % 60);
                label(ctx, e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1) + "  " + time);
            }
        }
        if (c.on(Feature.ARMOR)) {
            int x = cx + 100;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = p.getEquippedStack(slot);
                if (stack.isEmpty()) continue;
                ctx.drawItem(stack, x, h - 20);
                ctx.drawStackOverlay(mc.textRenderer, stack, x, h - 20);
                x += 18;
            }
        }
        if (c.on(Feature.KEYS)) {
            int y = h - 90;
            key(ctx, "W", mc.options.forwardKey, 26, y, 18);
            key(ctx, "A", mc.options.leftKey, 6, y + 20, 18);
            key(ctx, "S", mc.options.backKey, 26, y + 20, 18);
            key(ctx, "D", mc.options.rightKey, 46, y + 20, 18);
            key(ctx, "ЛКМ", mc.options.attackKey, 6, y + 40, 28);
            key(ctx, "ПКМ", mc.options.useKey, 36, y + 40, 28);
        }
        var t = Aurora.target;
        if (c.on(Feature.TARGET) && t != null && t.isAlive()) {
            int x = cx + 20, y = cy + 20;
            float ratio = Math.max(0, Math.min(1, t.getHealth() / t.getMaxHealth()));
            ctx.fill(x, y, x + 130, y + 34, BG);
            ctx.fill(x, y, x + 130, y + 1, color);
            ctx.drawTextWithShadow(mc.textRenderer, t.getName().getString(), x + 6, y + 6, WHITE);
            ctx.drawTextWithShadow(mc.textRenderer, String.format("%.1f HP", t.getHealth()), x + 6, y + 17, color);
            ctx.fill(x + 6, y + 28, x + 6 + (int) (118 * ratio), y + 31, color);
        }
        if (c.on(Feature.CROSSHAIR) && mc.options.getPerspective().isFirstPerson()) {
            ctx.fill(cx - 6, cy, cx - 2, cy + 1, color);
            ctx.fill(cx + 3, cy, cx + 7, cy + 1, color);
            ctx.fill(cx, cy - 6, cx + 1, cy - 2, color);
            ctx.fill(cx, cy + 3, cx + 1, cy + 7, color);
        }
        if (c.on(Feature.HIT_MARKER) && Aurora.hitTicks > 0) {
            for (int i = 4; i < 9; i++) {
                for (int sx = -1; sx <= 1; sx += 2)
                    for (int sy = -1; sy <= 1; sy += 2)
                        ctx.fill(cx + sx * i, cy + sy * i, cx + sx * i + 1, cy + sy * i + 1, WHITE);
            }
        }
        if (c.on(Feature.LOW_HP) && p.getHealth() <= 6 && Aurora.age % 20 < 10) {
            ctx.fill(0, 0, w, 4, 0xC0FF2030);
            ctx.fill(0, h - 4, w, h, 0xC0FF2030);
            ctx.drawCenteredTextWithShadow(mc.textRenderer, "Мало здоровья!", cx, cy - 30, 0xFFFF5050);
        }
    }
}
