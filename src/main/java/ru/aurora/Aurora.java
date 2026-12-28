package ru.aurora;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayDeque;

public class Aurora implements ClientModInitializer {
    static Config config;
    static LivingEntity target;
    static int targetTicks, hitTicks, age, combo, comboTicks;
    private float fall;
    static final ArrayDeque<Integer> clicks = new ArrayDeque<>();
    private boolean wasOnGround, wasAttack, addedVision;
    private Integer oldFov;

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(name, InputUtil.Type.KEYSYM, code,
                KeyBinding.Category.MISC));
    }

    @Override
    public void onInitializeClient() {
        config = Config.load();
        KeyBinding menu = key("Aurora: меню", GLFW.GLFW_KEY_RIGHT_SHIFT);
        KeyBinding zoom = key("Aurora: зум", GLFW.GLFW_KEY_C);
        HudElementRegistry.addLast(Identifier.of("aurora", "hud"), Hud::render);

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && entity instanceof LivingEntity living) {
                target = living;
                targetTicks = 100;
                hitTicks = 8;
                combo++;
                comboTicks = 60;
                double half = living.getHeight() / 2;
                for (int i = 0; i < 6; i++) {
                    double vx = (Math.random() - 0.5) * 0.2, vz = (Math.random() - 0.5) * 0.2;
                    if (config.on(Feature.HEARTS)) spawn(ParticleTypes.HEART, living, half + Math.random(), vx, 0.1, vz);
                    if (config.on(Feature.SPARKS)) spawn(ParticleTypes.ELECTRIC_SPARK, living, half, vx * 3, 0.2, vz * 3);
                    if (config.on(Feature.SOULS)) spawn(ParticleTypes.SOUL_FIRE_FLAME, living, half, vx, 0.05, vz);
                    if (config.on(Feature.NOTES)) spawn(ParticleTypes.NOTE, living, half + Math.random(), Math.random(), 0, 0);
                    if (config.on(Feature.FLAMES)) spawn(ParticleTypes.FLAME, living, half, vx, 0.05, vz);
                }
                if (config.on(Feature.HIT_PARTICLES)) {
                    for (int i = 0; i < 16; i++) {
                        spawn(ParticleTypes.END_ROD, living, living.getHeight() / 2,
                                (Math.random() - 0.5) * 0.3, Math.random() * 0.2, (Math.random() - 0.5) * 0.3);
                    }
                }
                if (config.on(Feature.HIT_SOUND)) player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.4f, 1.7f);
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) client.setScreen(new MenuScreen());

            var fov = client.options.getFov();
            if (zoom.isPressed() && oldFov == null) {
                oldFov = fov.getValue();
                fov.setValue(30);
            } else if (!zoom.isPressed() && oldFov != null) {
                fov.setValue(oldFov);
                oldFov = null;
            }

            var p = client.player;
            if (p == null || client.world == null) {
                target = null;
                addedVision = false;
                return;
            }
            age++;
            if (hitTicks > 0) hitTicks--;
            if (comboTicks > 0 && --comboTicks == 0) combo = 0;
            if (target != null && !target.isAlive()) {
                if (config.on(Feature.KILL_EFFECT)) {
                    for (int i = 0; i < 50; i++)
                        spawn(ParticleTypes.TOTEM_OF_UNDYING, target, 1, (Math.random() - 0.5) * 0.6,
                                Math.random() * 0.6, (Math.random() - 0.5) * 0.6);
                }
                target = null;
            }
            if (!p.isOnGround()) {
                if (p.getVelocity().y < 0) fall -= (float) p.getVelocity().y;
                else fall = 0;
            } else {
                if (config.on(Feature.LAND_EFFECT) && fall > 1.5f) {
                    for (int i = 0; i < 30; i++) {
                        double a = Math.PI * 2 * i / 30;
                        spawn(ParticleTypes.CLOUD, p, 0.1, Math.cos(a) * 0.2, 0, Math.sin(a) * 0.2);
                    }
                }
                fall = 0;
            }
            if (config.on(Feature.ELYTRA_TRAIL) && p.isGliding()) spawn(ParticleTypes.END_ROD, p, 0.3, 0, 0, 0);
            if (targetTicks > 0 && --targetTicks == 0) target = null;

            boolean attack = client.options.attackKey.isPressed();
            if (attack && !wasAttack) clicks.add(age);
            wasAttack = attack;
            while (!clicks.isEmpty() && age - clicks.peek() >= 20) clicks.poll();

            if (config.on(Feature.AUTO_SPRINT) && client.options.forwardKey.isPressed()) p.setSprinting(true);

            // Только визуальный эффект на клиенте; настоящее зелье не трогаем
            if (config.on(Feature.NIGHT_VISION)) {
                if (!p.hasStatusEffect(StatusEffects.NIGHT_VISION) || addedVision) {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
                    addedVision = true;
                }
            } else if (addedVision) {
                p.removeStatusEffect(StatusEffects.NIGHT_VISION);
                addedVision = false;
            }

            if (config.on(Feature.JUMP_CIRCLE) && wasOnGround && !p.isOnGround() && p.getVelocity().y > 0) {
                for (int i = 0; i < 40; i++) {
                    double a = Math.PI * 2 * i / 40;
                    spawn(ParticleTypes.END_ROD, p, 0.05, Math.cos(a) * 0.15, 0, Math.sin(a) * 0.15);
                }
            }
            wasOnGround = p.isOnGround();

            if (config.on(Feature.TRAIL) && p.getVelocity().horizontalLengthSquared() > 0.005)
                spawn(ParticleTypes.WITCH, p, 0.1, 0, 0, 0);
            if (age % 2 == 0) {
                if (config.on(Feature.SNOW)) around(ParticleTypes.SNOWFLAKE, p, 4);
                if (config.on(Feature.CHERRY)) around(ParticleTypes.CHERRY_LEAVES, p, 4);
                if (config.on(Feature.FIREFLIES)) around(ParticleTypes.FIREFLY, p, 1.5);
                if (config.on(Feature.MAGIC)) around(ParticleTypes.ENCHANT, p, 1.5);
            }
            if (config.on(Feature.FIRE_STEPS) && age % 4 == 0 && p.isOnGround()
                    && p.getVelocity().horizontalLengthSquared() > 0.005) spawn(ParticleTypes.FLAME, p, 0.05, 0, 0, 0);
            if (config.on(Feature.AURA)) orbit(p, age * 0.25, 0.8, 1.0 + Math.sin(age * 0.1) * 0.8);
            if (config.on(Feature.TARGET_RING) && target != null && target.isAlive())
                orbit(target, age * 0.35, target.getWidth(), target.getHeight() * (0.5 + 0.45 * Math.sin(age * 0.15)));
        });
    }

    private static void around(ParticleEffect type, Entity e, double top) {
        MinecraftClient.getInstance().world.addParticleClient(type, e.getX() + (Math.random() - 0.5) * 8,
                e.getY() + Math.random() * top, e.getZ() + (Math.random() - 0.5) * 8, 0, 0, 0);
    }

    private static void orbit(Entity e, double angle, double radius, double height) {
        for (int i = 0; i < 2; i++) {
            double a = angle + Math.PI * i;
            MinecraftClient.getInstance().world.addParticleClient(ParticleTypes.END_ROD,
                    e.getX() + Math.cos(a) * radius, e.getY() + height, e.getZ() + Math.sin(a) * radius, 0, 0, 0);
        }
    }

    private static void spawn(ParticleEffect type, Entity e, double dy, double vx, double vy, double vz) {
        MinecraftClient.getInstance().world.addParticleClient(type, e.getX(), e.getY() + dy, e.getZ(), vx, vy, vz);
    }
}
