package chai.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class ChaiVisuals implements ClientModInitializer {
    public static Config config;
    private KeyBinding menuKey, hudKey, zoomKey, markKey;
    private Integer oldFov;
    private boolean gaveNightVision;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        menuKey = key("menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        hudKey = key("hud", GLFW.GLFW_KEY_R);
        zoomKey = key("zoom", GLFW.GLFW_KEY_C);
        markKey = key("mark", GLFW.GLFW_KEY_B);
        HudElementRegistry.addLast(Identifier.of("chaivisuals", "hud"), (context, tick) -> Hud.render(context));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.chaivisuals." + name, InputUtil.Type.KEYSYM, code, KeyBinding.Category.MISC));
    }

    private void tick(MinecraftClient client) {
        // zoom: temporarily lower FOV while the key is held
        if (zoomKey.isPressed() && oldFov == null) {
            oldFov = client.options.getFov().getValue();
            client.options.getFov().setValue(30);
        } else if (!zoomKey.isPressed() && oldFov != null) {
            client.options.getFov().setValue(oldFov);
            oldFov = null;
        }

        if (client.player == null || client.world == null) return;

        while (menuKey.wasPressed()) client.setScreen(new MenuScreen());
        while (hudKey.wasPressed()) {
            config.hud = !config.hud;
            config.save();
        }
        while (markKey.wasPressed()) addMark(client);

        // fullbright: client-side night vision, never removes a real potion effect
        if (config.fullbright) {
            StatusEffectInstance current = client.player.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (current == null || (gaveNightVision && current.getDuration() < 300)) {
                client.player.addStatusEffect(new StatusEffectInstance(
                        StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
                gaveNightVision = true;
            }
        } else if (gaveNightVision) {
            client.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            gaveNightVision = false;
        }
    }

    public static String worldId(MinecraftClient client) {
        String place = "local";
        if (client.getCurrentServerEntry() != null) place = client.getCurrentServerEntry().address;
        else if (client.getServer() != null) place = client.getServer().getSaveProperties().getLevelName();
        return place + "|" + client.world.getRegistryKey().getValue();
    }

    public static void addMark(MinecraftClient client) {
        Config.Mark m = new Config.Mark();
        m.world = worldId(client);
        m.x = client.player.getBlockX();
        m.y = client.player.getBlockY();
        m.z = client.player.getBlockZ();
        config.marks.add(m);
        config.save();
        client.player.sendMessage(Text.literal("Метка: " + m.x + " " + m.y + " " + m.z), true);
    }
}
