package chai.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

import java.time.LocalTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public class Hud {
    private static final ArrayDeque<Long> leftClicks = new ArrayDeque<>(), rightClicks = new ArrayDeque<>();
    private static final String[] ARROWS = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};
    private static final long START = System.currentTimeMillis();
    private static boolean wasLeft, wasRight;
    private static String death;

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Config c = ChaiVisuals.config;
        if (mc.player == null || mc.world == null) return;
        // remember where the player died, even while the HUD is hidden
        if (mc.player.getHealth() <= 0) {
            death = mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ()
                    + " (" + mc.world.getRegistryKey().getValue().getPath() + ")";
        }
        if (!c.hud || mc.options.hudHidden) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();

        long now = System.currentTimeMillis();
        boolean left = mc.options.attackKey.isPressed(), right = mc.options.useKey.isPressed();
        if (left && !wasLeft) leftClicks.add(now);
        if (right && !wasRight) rightClicks.add(now);
        wasLeft = left;
        wasRight = right;
        while (!leftClicks.isEmpty() && now - leftClicks.peek() > 1000) leftClicks.poll();
        while (!rightClicks.isEmpty() && now - rightClicks.peek() > 1000) rightClicks.poll();

        int y = 4;
        if (c.watermark) y = watermark(ctx, mc, y);

        List<String> info = new ArrayList<>();
        if (c.info) {
            info.add("XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ());
            info.add("Смотришь: " + mc.player.getHorizontalFacing().asString());
            Runtime rt = Runtime.getRuntime();
            info.add("RAM: " + (rt.totalMemory() - rt.freeMemory()) / 1048576 + " / " + rt.maxMemory() / 1048576 + " MB");
            info.add("Сессия: " + clock((now - START) / 1000));
            if (death != null) info.add("Смерть: " + death);
        }
        if (c.cps) info.add("CPS: " + leftClicks.size() + " | " + rightClicks.size());
        if (c.triggerbot) info.add("TriggerBot: ВКЛ");
        if (c.freecam) info.add("FreeCam: ВКЛ");
        y = panel(ctx, mc, info, 4, y);

        if (c.marksList) {
            String world = ChaiVisuals.worldId(mc);
            List<String> marks = c.marks.stream()
                    .filter(m -> world.equals(m.world))
                    .sorted((a, b) -> Double.compare(dist(mc, a), dist(mc, b)))
                    .limit(5)
                    .map(m -> arrow(mc, m) + " " + m.x + " " + m.y + " " + m.z + "  " + (int) dist(mc, m) + "м")
                    .toList();
            panel(ctx, mc, marks, 4, y);
        }

        if (c.effects) {
            List<String> effects = new ArrayList<>();
            for (var effect : mc.player.getStatusEffects()) {
                effects.add(effect.getEffectType().value().getName().getString()
                        + " " + (effect.getAmplifier() + 1) + "  "
                        + (effect.isInfinite() ? "∞" : clock(effect.getDuration() / 20)));
            }
            int widest = 0;
            for (String s : effects) widest = Math.max(widest, mc.textRenderer.getWidth(s));
            // below the vanilla effect icons
            panel(ctx, mc, effects, w - widest - 16, 56);
        }

        if (c.armor) armor(ctx, mc, w, h);

        if (c.cooldown) {
            float p = mc.player.getAttackCooldownProgress(0f);
            if (p < 1f) {
                int x = w / 2 - 12, cy = h / 2 + 14;
                ctx.fill(x, cy, x + 24, cy + 2, Style.PANEL);
                ctx.fill(x, cy, x + (int) (24 * p), cy + 2, Style.accent());
            }
        }

        if (c.keys) {
            int x = 5, ky = h - 94;
            key(ctx, mc, "W", mc.options.forwardKey, x + 22, ky, 20);
            key(ctx, mc, "A", mc.options.leftKey, x, ky + 22, 20);
            key(ctx, mc, "S", mc.options.backKey, x + 22, ky + 22, 20);
            key(ctx, mc, "D", mc.options.rightKey, x + 44, ky + 22, 20);
            key(ctx, mc, "LMB", mc.options.attackKey, x, ky + 44, 31);
            key(ctx, mc, "RMB", mc.options.useKey, x + 33, ky + 44, 31);
            key(ctx, mc, "SPACE", mc.options.jumpKey, x, ky + 66, 64);
        }
    }

    public static void crosshair(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!mc.options.getPerspective().isFirstPerson()) return;
        int x = (ctx.getScaledWindowWidth() - 15) / 2 + 7, y = (ctx.getScaledWindowHeight() - 15) / 2 + 7;
        int color = Style.accent();
        int type = ChaiVisuals.config.crosshair;
        if (type == 2) {
            ctx.fill(x - 1, y - 1, x + 1, y + 1, color);
        } else if (type == 3) {
            for (int sx = -1; sx <= 1; sx += 2) {
                for (int sy = -1; sy <= 1; sy += 2) {
                    int px = x + sx * 4, py = y + sy * 4;
                    ctx.fill(Math.min(px, px - sx * 2), py, Math.max(px, px - sx * 2) + 1, py + 1, color);
                    ctx.fill(px, Math.min(py, py - sy * 2), px + 1, Math.max(py, py - sy * 2) + 1, color);
                }
            }
            ctx.fill(x, y, x + 1, y + 1, color);
        } else {
            ctx.fill(x - 5, y, x - 1, y + 1, color);
            ctx.fill(x + 2, y, x + 6, y + 1, color);
            ctx.fill(x, y - 5, x + 1, y - 1, color);
            ctx.fill(x, y + 2, x + 1, y + 6, color);
        }
    }

    private static int watermark(DrawContext ctx, MinecraftClient mc, int y) {
        String name = "Chai Client";
        var net = mc.getNetworkHandler();
        var entry = net == null ? null : net.getPlayerListEntry(mc.player.getUuid());
        LocalTime time = LocalTime.now();
        String rest = "  |  " + mc.getCurrentFps() + " fps"
                + (entry == null ? "" : "  |  " + entry.getLatency() + " ms")
                + "  |  " + String.format("%02d:%02d", time.getHour(), time.getMinute());
        int nameWidth = mc.textRenderer.getWidth(name);
        Style.round(ctx, 4, y, nameWidth + mc.textRenderer.getWidth(rest) + 14, 16, Style.PANEL);
        ctx.fill(7, y, 7 + nameWidth + 8, y + 1, Style.accent());
        ctx.drawTextWithShadow(mc.textRenderer, name, 11, y + 4, Style.accent());
        ctx.drawTextWithShadow(mc.textRenderer, rest, 11 + nameWidth, y + 4, Style.TEXT);
        return y + 19;
    }

    private static int panel(DrawContext ctx, MinecraftClient mc, List<String> lines, int x, int y) {
        if (lines.isEmpty()) return y;
        int widest = 0;
        for (String s : lines) widest = Math.max(widest, mc.textRenderer.getWidth(s));
        int height = lines.size() * 11 + 6;
        Style.round(ctx, x, y, widest + 12, height, Style.PANEL);
        ctx.fill(x, y + 3, x + 2, y + height - 3, Style.accent());
        for (int i = 0; i < lines.size(); i++) {
            ctx.drawTextWithShadow(mc.textRenderer, lines.get(i), x + 7, y + 4 + i * 11, Style.TEXT);
        }
        return y + height + 3;
    }

    private static void armor(DrawContext ctx, MinecraftClient mc, int w, int h) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
        List<ItemStack> items = new ArrayList<>();
        for (EquipmentSlot slot : slots) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            if (!stack.isEmpty()) items.add(stack);
        }
        int y = h - 12 - items.size() * 20;
        for (ItemStack stack : items) {
            Style.round(ctx, w - 62, y, 58, 19, Style.PANEL);
            ctx.drawItem(stack, w - 22, y + 1);
            if (stack.isDamageable()) {
                int left = stack.getMaxDamage() - stack.getDamage();
                float part = (float) left / stack.getMaxDamage();
                int color = part > 0.5f ? 0xFF8FBF6A : part > 0.2f ? 0xFFE0B04A : 0xFFE0605A;
                ctx.drawTextWithShadow(mc.textRenderer, String.valueOf(left), w - 58, y + 4, Style.TEXT);
                ctx.fill(w - 58, y + 14, w - 58 + (int) (32 * part), y + 16, color);
            }
            y += 20;
        }
    }

    private static void key(DrawContext ctx, MinecraftClient mc, String label, KeyBinding key, int x, int y, int width) {
        boolean down = key.isPressed();
        Style.round(ctx, x, y, width, 20, down ? Style.accent() : Style.PANEL);
        ctx.drawTextWithShadow(mc.textRenderer, label, x + (width - mc.textRenderer.getWidth(label)) / 2, y + 6,
                down ? 0xFFFFFFFF : Style.TEXT);
    }

    private static String arrow(MinecraftClient mc, Config.Mark m) {
        double dx = m.x + 0.5 - mc.player.getX(), dz = m.z + 0.5 - mc.player.getZ();
        double angle = Math.toDegrees(Math.atan2(-dx, dz)) - mc.player.getYaw();
        return ARROWS[Math.floorMod((int) Math.round(angle / 45.0), ARROWS.length)];
    }

    private static String clock(long seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    private static double dist(MinecraftClient mc, Config.Mark m) {
        double dx = m.x - mc.player.getX(), dy = m.y - mc.player.getY(), dz = m.z - mc.player.getZ();
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}
