package chai.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class MenuScreen extends Screen {
    private static final int W = 320, H = 216;
    private static final String[] CROSSHAIRS = {"обычный", "крест", "точка", "уголки"};
    private int count;

    public MenuScreen() {
        super(Text.literal("Chai Client"));
    }

    @Override
    protected void init() {
        Config c = ChaiVisuals.config;
        MinecraftClient mc = MinecraftClient.getInstance();
        count = 0;
        toggle("HUD", () -> c.hud, () -> c.hud = !c.hud);
        toggle("Вотермарка", () -> c.watermark, () -> c.watermark = !c.watermark);
        toggle("Инфо", () -> c.info, () -> c.info = !c.info);
        toggle("Броня", () -> c.armor, () -> c.armor = !c.armor);
        toggle("Эффекты", () -> c.effects, () -> c.effects = !c.effects);
        toggle("Клавиши", () -> c.keys, () -> c.keys = !c.keys);
        toggle("Перезарядка", () -> c.cooldown, () -> c.cooldown = !c.cooldown);
        toggle("CPS", () -> c.cps, () -> c.cps = !c.cps);
        toggle("Fullbright", () -> c.fullbright, () -> c.fullbright = !c.fullbright);
        toggle("Список меток", () -> c.marksList, () -> c.marksList = !c.marksList);
        toggle("TriggerBot [X]", () -> c.triggerbot, () -> c.triggerbot = !c.triggerbot);
        toggle("FreeCam [Z]", () -> c.freecam, () -> FreeCam.setEnabled(mc, !c.freecam));
        add(() -> "Прицел: " + CROSSHAIRS[Math.floorMod(c.crosshair, CROSSHAIRS.length)], null,
                () -> c.crosshair = Math.floorMod(c.crosshair + 1, CROSSHAIRS.length));
        add(() -> "Цвет: " + Style.themeName(), null, Style::nextTheme);
        add(() -> "Поставить метку", null, () -> ChaiVisuals.addMark(client));
        add(() -> "Удалить метки мира", null, () -> {
            String world = ChaiVisuals.worldId(client);
            c.marks.removeIf(m -> world.equals(m.world));
        });
    }

    private void toggle(String name, BooleanSupplier state, Runnable flip) {
        add(() -> name, state, flip);
    }

    private void add(Supplier<String> label, BooleanSupplier state, Runnable action) {
        int x = (width - W) / 2 + 8 + (count % 2) * 156;
        int y = (height - H) / 2 + 30 + (count / 2) * 22;
        addDrawableChild(new ChaiButton(x, y, 148, 20, label, state, action));
        count++;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int x = (width - W) / 2, y = (height - H) / 2;
        Style.round(context, x, y, W, H, Style.PANEL);
        context.fill(x + 8, y + 23, x + W - 8, y + 24, Style.accent());
        context.drawTextWithShadow(textRenderer, "Chai Client", x + 10, y + 9, Style.accent());
        context.drawTextWithShadow(textRenderer, "2.0", x + W - 10 - textRenderer.getWidth("2.0"), y + 9, Style.DIM);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
