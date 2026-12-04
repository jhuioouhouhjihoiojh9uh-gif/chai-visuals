package chai.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** Own button: with a switch when it has a state, plain centered button otherwise. */
public class ChaiButton extends ClickableWidget {
    private final Supplier<String> label;
    private final BooleanSupplier state;
    private final Runnable action;
    private float slide;
    private long lastFrame = System.currentTimeMillis();

    public ChaiButton(int x, int y, int w, int h, Supplier<String> label, BooleanSupplier state, Runnable action) {
        super(x, y, w, h, Text.literal(label.get()));
        this.label = label;
        this.state = state;
        this.action = action;
        this.slide = state != null && state.getAsBoolean() ? 1f : 0f;
    }

    @Override
    protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float deltaTicks) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        Style.round(ctx, x, y, w, h, isSelected() ? Style.HOVER : Style.BUTTON);
        if (isSelected()) ctx.fill(x, y + 4, x + 2, y + h - 4, Style.accent());

        long now = System.currentTimeMillis();
        float step = (now - lastFrame) / 120f;
        lastFrame = now;

        if (state == null) {
            ctx.drawCenteredTextWithShadow(mc.textRenderer, label.get(), x + w / 2, y + (h - 8) / 2, Style.TEXT);
            return;
        }
        boolean on = state.getAsBoolean();
        slide = on ? Math.min(1f, slide + step) : Math.max(0f, slide - step);
        ctx.drawTextWithShadow(mc.textRenderer, label.get(), x + 8, y + (h - 8) / 2, on ? Style.TEXT : Style.DIM);
        int sx = x + w - 26, sy = y + (h - 10) / 2;
        Style.round(ctx, sx, sy, 20, 10, on ? Style.accent() : Style.OFF);
        int knob = sx + 1 + Math.round(slide * 10);
        Style.round(ctx, knob, sy + 1, 8, 8, 0xFFFFF6E8);
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        action.run();
        ChaiVisuals.config.save();
        setMessage(Text.literal(label.get()));
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}
