package chai.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;

public class MenuScreen extends Screen {
    private int row;

    public MenuScreen() {
        super(Text.literal("Chai Visuals"));
    }

    @Override
    protected void init() {
        Config c = ChaiVisuals.config;
        row = 0;
        toggle("HUD", () -> c.hud, () -> c.hud = !c.hud);
        toggle("Инфо", () -> c.info, () -> c.info = !c.info);
        toggle("Броня", () -> c.armor, () -> c.armor = !c.armor);
        toggle("Перезарядка", () -> c.cooldown, () -> c.cooldown = !c.cooldown);
        toggle("CPS", () -> c.cps, () -> c.cps = !c.cps);
        toggle("Клавиши", () -> c.keys, () -> c.keys = !c.keys);
        toggle("Fullbright", () -> c.fullbright, () -> c.fullbright = !c.fullbright);
        toggle("Список меток", () -> c.marksList, () -> c.marksList = !c.marksList);
        button("Поставить метку", () -> ChaiVisuals.addMark(client));
        button("Удалить метки этого мира", () -> {
            String world = ChaiVisuals.worldId(client);
            c.marks.removeIf(m -> world.equals(m.world));
            c.save();
        });
    }

    private void toggle(String name, BooleanSupplier value, Runnable flip) {
        addDrawableChild(ButtonWidget.builder(label(name, value.getAsBoolean()), b -> {
            flip.run();
            ChaiVisuals.config.save();
            b.setMessage(label(name, value.getAsBoolean()));
        }).dimensions(x(), y(), 150, 20).build());
        row++;
    }

    private void button(String name, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(name), b -> action.run())
                .dimensions(x(), y(), 150, 20).build());
        row++;
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + (on ? ": вкл" : ": выкл"));
    }

    private int x() {
        return width / 2 - 154 + (row % 2) * 158;
    }

    private int y() {
        return 40 + (row / 2) * 24;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, 0xFFD89A4E);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
