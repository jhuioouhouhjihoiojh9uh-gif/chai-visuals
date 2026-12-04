package chai.visuals;

import net.minecraft.client.gui.DrawContext;

public final class Style {
    public static final int PANEL = 0xB4181210, BUTTON = 0xE02A1F1A, HOVER = 0xF03D2D25,
            TEXT = 0xFFF3DFC1, DIM = 0xFFA89580, OFF = 0xFF5A4A40;
    private static final int[] ACCENTS = {0xFFD89A4E, 0xFF8FBF6A, 0xFFE58FA8, 0xFFA98BE0, 0xFF6EC1E4};
    private static final String[] NAMES = {"Чай", "Матча", "Сакура", "Лаванда", "Лёд"};

    private Style() {
    }

    public static int accent() {
        return ACCENTS[Math.floorMod(ChaiVisuals.config.theme, ACCENTS.length)];
    }

    public static String themeName() {
        return NAMES[Math.floorMod(ChaiVisuals.config.theme, NAMES.length)];
    }

    public static void nextTheme() {
        ChaiVisuals.config.theme = Math.floorMod(ChaiVisuals.config.theme + 1, ACCENTS.length);
    }

    /** Rectangle with rounded corners; width and height must be at least 6. */
    public static void round(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x + 3, y, x + w - 3, y + 1, color);
        ctx.fill(x + 1, y + 1, x + w - 1, y + 3, color);
        ctx.fill(x, y + 3, x + w, y + h - 3, color);
        ctx.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
        ctx.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
    }
}
