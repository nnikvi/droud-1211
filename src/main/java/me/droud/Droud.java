package me.droud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Droud implements ClientModInitializer {
    public static boolean customSky;
    public static int color, aspect;
    public static final int[] COLORS = {0x000000, 0x1030FF, 0x8020E0, 0xC01030};
    static final String[] COLOR_NAMES = {"чёрный", "синий", "фиолетовый", "красный"};
    public static final float[] ASPECT = {0f, 4f / 3f, 16f / 10f, 1f};
    static final String[] ASPECT_NAMES = {"обычное", "4:3", "16:10", "1:1"};
    static boolean night, nightApplied, boost, esp;
    static boolean oldShadows;
    static int oldDistance, ticks;

    @Override
    public void onInitializeClient() {
        var category = KeyBinding.Category.create(Identifier.of("droudvisual", "main"));
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Droud menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.wasPressed()) mc.setScreen(new Menu());
            if (mc.player == null || mc.world == null) return;
            if (night) {
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
                nightApplied = true;
            } else if (nightApplied) {
                mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
                nightApplied = false;
            }
            if (esp && mc.targetedEntity instanceof LivingEntity e) {
                double a = ++ticks * 0.4;
                double y = e.getY() + e.getHeight() * (0.5 + 0.5 * Math.sin(ticks * 0.15));
                for (int i = 0; i < 3; i++) {
                    double b = a + i * Math.PI * 2 / 3;
                    mc.world.addParticleClient(ParticleTypes.END_ROD,
                            e.getX() + Math.cos(b) * 0.7, y, e.getZ() + Math.sin(b) * 0.7, 0, 0, 0);
                }
            }
        });
    }

    static class Menu extends Screen {
        Menu() {
            super(Text.literal("Droud Visual"));
        }

        @Override
        public void render(DrawContext c, int mouseX, int mouseY, float delta) {
            super.render(c, mouseX, mouseY, delta);
            String[] rows = {
                    "Ночное зрение: " + (night ? "вкл" : "выкл"),
                    "Буст FPS: " + (boost ? "вкл" : "выкл"),
                    "Соотношение сторон: " + ASPECT_NAMES[aspect],
                    "Target ESP: " + (esp ? "вкл" : "выкл"),
                    "Кастомное небо: " + (customSky ? "вкл" : "выкл"),
                    "Цвет неба: " + COLOR_NAMES[color]};
            int x = width / 2 - 100, y = height / 2 - 95;
            c.fill(x - 10, y - 10, x + 210, y + 200, 0xF0101213);
            c.drawCenteredTextWithShadow(textRenderer, "DROUD VISUAL", width / 2, y, 0xFFFFFFFF);
            c.drawCenteredTextWithShadow(textRenderer, "ClickGUI • вкладка Visuals", width / 2, y + 12, 0xFF808486);
            c.fill(x, y + 26, x + 200, y + 27, 0xFF606466);
            for (int i = 0; i < rows.length; i++) {
                int row = y + 34 + i * 24;
                c.fill(x, row, x + 200, row + 21, 0xFF25282A);
                c.drawCenteredTextWithShadow(textRenderer, rows[i], width / 2, row + 6, 0xFFE8EAEB);
                c.drawTextWithShadow(textRenderer, ">", x + 188, row + 6, 0xFF808486);
            }
            c.drawTextWithShadow(textRenderer, "v1.0", x + 178, y + 184, 0xFF808486);
        }

        @Override
        public boolean mouseClicked(Click click, boolean doubled) {
            int x = width / 2 - 100, y = height / 2 - 95;
            for (int i = 0; i < 6; i++) {
                int row = y + 34 + i * 24;
                if (click.x() >= x && click.x() <= x + 200 && click.y() >= row && click.y() <= row + 21) {
                    press(i);
                    return true;
                }
            }
            return super.mouseClicked(click, doubled);
        }

        private void press(int i) {
            if (i == 0) night = !night;
            if (i == 2) aspect = (aspect + 1) % ASPECT.length;
            if (i == 3) esp = !esp;
            if (i == 4) customSky = !customSky;
            if (i == 5) color = (color + 1) % COLORS.length;
            if (i != 1) return;
            boost = !boost;
            var o = client.options;
            if (boost) {
                oldShadows = o.getEntityShadows().getValue();
                oldDistance = o.getViewDistance().getValue();
                o.getEntityShadows().setValue(false);
                o.getViewDistance().setValue(6);
            } else {
                o.getEntityShadows().setValue(oldShadows);
                o.getViewDistance().setValue(oldDistance);
            }
        }
    }
}
