package chai.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

import java.util.ArrayDeque;

public class Hud {
    private static final int BG = 0x90201510, TEXT = 0xFFF3DFC1, ACCENT = 0xFFD89A4E;
    private static final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private static boolean wasAttacking;

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Config c = ChaiVisuals.config;
        if (!c.hud || mc.player == null || mc.world == null || mc.options.hudHidden) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();

        long now = System.currentTimeMillis();
        boolean attacking = mc.options.attackKey.isPressed();
        if (attacking && !wasAttacking) clicks.add(now);
        wasAttacking = attacking;
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();

        int y = 5;
        if (c.info) {
            y = line(ctx, mc, "Chai Visuals", 5, y, ACCENT);
            y = line(ctx, mc, "FPS: " + mc.getCurrentFps(), 5, y, TEXT);
            y = line(ctx, mc, "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ(), 5, y, TEXT);
            y = line(ctx, mc, "Facing: " + mc.player.getHorizontalFacing().asString(), 5, y, TEXT);
        }
        if (c.cps) y = line(ctx, mc, "CPS: " + clicks.size(), 5, y, TEXT);

        if (c.marksList) {
            String world = ChaiVisuals.worldId(mc);
            var nearest = c.marks.stream()
                    .filter(m -> world.equals(m.world))
                    .sorted((a, b) -> Double.compare(dist(mc, a), dist(mc, b)))
                    .limit(5).toList();
            for (Config.Mark m : nearest) {
                y = line(ctx, mc, m.x + " " + m.y + " " + m.z + " (" + (int) dist(mc, m) + "m)", 5, y, ACCENT);
            }
        }

        if (c.armor) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                    EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
            int ay = h - 100;
            for (EquipmentSlot slot : slots) {
                ItemStack stack = mc.player.getEquippedStack(slot);
                if (stack.isEmpty()) continue;
                ctx.drawItem(stack, w - 22, ay);
                if (stack.isDamageable()) {
                    String left = String.valueOf(stack.getMaxDamage() - stack.getDamage());
                    ctx.drawTextWithShadow(mc.textRenderer, left, w - 26 - mc.textRenderer.getWidth(left), ay + 4, TEXT);
                }
                ay += 18;
            }
        }

        if (c.cooldown) {
            float p = mc.player.getAttackCooldownProgress(0f);
            if (p < 1f) {
                int x = w / 2 - 10, cy = h / 2 + 18;
                ctx.fill(x, cy, x + 20, cy + 3, BG);
                ctx.fill(x, cy, x + (int) (20 * p), cy + 3, ACCENT);
            }
        }

        if (c.keys) {
            int x = 5, ky = h - 80;
            box(ctx, mc, "W", mc.options.forwardKey, x + 22, ky, 20);
            box(ctx, mc, "A", mc.options.leftKey, x, ky + 22, 20);
            box(ctx, mc, "S", mc.options.backKey, x + 22, ky + 22, 20);
            box(ctx, mc, "D", mc.options.rightKey, x + 44, ky + 22, 20);
            box(ctx, mc, "LMB", mc.options.attackKey, x, ky + 44, 31);
            box(ctx, mc, "RMB", mc.options.useKey, x + 33, ky + 44, 31);
        }
    }

    private static double dist(MinecraftClient mc, Config.Mark m) {
        double dx = m.x - mc.player.getX(), dy = m.y - mc.player.getY(), dz = m.z - mc.player.getZ();
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private static int line(DrawContext ctx, MinecraftClient mc, String s, int x, int y, int color) {
        ctx.fill(x - 2, y - 2, x + mc.textRenderer.getWidth(s) + 2, y + 9, BG);
        ctx.drawTextWithShadow(mc.textRenderer, s, x, y, color);
        return y + 12;
    }

    private static void box(DrawContext ctx, MinecraftClient mc, String label, KeyBinding key, int x, int y, int width) {
        ctx.fill(x, y, x + width, y + 20, key.isPressed() ? ACCENT : BG);
        ctx.drawTextWithShadow(mc.textRenderer, label, x + (width - mc.textRenderer.getWidth(label)) / 2, y + 6, TEXT);
    }
}
