package chai.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class FreeCam {
    private static boolean active = false;
    private static double x, y, z;
    private static float yaw, pitch;

    private FreeCam() {
    }

    public static boolean isActive() {
        return active && ChaiVisuals.config != null && ChaiVisuals.config.freecam;
    }

    public static void setEnabled(MinecraftClient client, boolean enabled) {
        if (ChaiVisuals.config != null) {
            ChaiVisuals.config.freecam = enabled;
            ChaiVisuals.config.save();
        }
        if (enabled && client.player != null) {
            x = client.player.getX();
            y = client.player.getEyeY();
            z = client.player.getZ();
            yaw = client.player.getYaw();
            pitch = client.player.getPitch();
            active = true;
        } else {
            active = false;
        }
    }

    public static void toggle(MinecraftClient client) {
        boolean next = !(ChaiVisuals.config != null && ChaiVisuals.config.freecam);
        setEnabled(client, next);
    }

    public static void tick(MinecraftClient client) {
        if (ChaiVisuals.config == null) return;
        if (!ChaiVisuals.config.freecam) {
            active = false;
            return;
        }
        if (client.player == null || client.world == null) {
            active = false;
            ChaiVisuals.config.freecam = false;
            return;
        }
        if (!active) {
            x = client.player.getX();
            y = client.player.getEyeY();
            z = client.player.getZ();
            active = true;
        }

        yaw = client.player.getYaw();
        pitch = client.player.getPitch();

        if (client.currentScreen != null) {
            return;
        }

        float speed = client.options.sprintKey.isPressed() ? 1.15f : 0.55f;
        float yawRad = yaw * MathHelper.RADIANS_PER_DEGREE;

        double forward = 0.0;
        double strafe = 0.0;
        double vertical = 0.0;

        if (client.options.forwardKey.isPressed()) forward += 1.0;
        if (client.options.backKey.isPressed()) forward -= 1.0;
        if (client.options.rightKey.isPressed()) strafe += 1.0;
        if (client.options.leftKey.isPressed()) strafe -= 1.0;
        if (client.options.jumpKey.isPressed()) vertical += 0.7;
        if (client.options.sneakKey.isPressed()) vertical -= 0.7;

        float sin = MathHelper.sin(yawRad);
        float cos = MathHelper.cos(yawRad);

        x += (-sin * forward + cos * strafe) * speed;
        y += vertical * speed;
        z += (cos * forward + sin * strafe) * speed;
    }

    public static Vec3d getPos() {
        return new Vec3d(x, y, z);
    }

    public static float getYaw() {
        return yaw;
    }

    public static float getPitch() {
        return pitch;
    }
}
