package com.meteorlegacy.module.modules;

import com.meteorlegacy.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.network.play.client.CPacketPlayer;
import org.lwjgl.input.Keyboard;

public class FlightSpeedBypass extends Module {

    public static final double SPLIT_THRESHOLD = 9.0;
    public static final double MAX_TOTAL = 109.5;
    public static final int MAX_PACKETS = 10;

    public float speed = 0.05F;

    private static boolean sending;
    private static double lastX;
    private static double lastY;
    private static double lastZ;
    private static float lastYaw;
    private static float lastPitch;
    private static boolean init;

    public FlightSpeedBypass() {
        super("FlightSpeedBypass", "飞行加速 + 移动包拆包绕过（对应用户魔改版里的 FlightSpeedBypass）。", Keyboard.KEY_NONE);
    }

    public static void limitFlySpeed(PlayerCapabilities abilities, float value) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null && mc.player.isSprinting()) {
            value *= 0.5F;
        }
        abilities.setFlySpeed(value);
    }

    @Override
    public void onActivate() {
        init = false;
    }

    @Override
    public void onDeactivate() {
        init = false;
        Minecraft mc = mc();
        if (mc.player != null && !mc.player.capabilities.isCreativeMode) {
            mc.player.capabilities.isFlying = false;
            mc.player.capabilities.allowFlying = false;
        }
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        if (mc.player == null || mc.world == null) return;

        PlayerCapabilities capabilities = mc.player.capabilities;
        capabilities.allowFlying = true;
        capabilities.isFlying = true;
        limitFlySpeed(capabilities, speed);

        splitMove(mc);
    }

    private void splitMove(Minecraft mc) {
        EntityPlayerSP player = mc.player;
        if (player.connection == null) return;

        double px = player.posX;
        double py = player.posY;
        double pz = player.posZ;
        float yaw = player.rotationYaw;
        float pitch = player.rotationPitch;
        boolean onGround = player.onGround;

        if (sending) return;

        if (!init) {
            init = true;
            lastX = px;
            lastY = py;
            lastZ = pz;
            lastYaw = yaw;
            lastPitch = pitch;
            return;
        }

        double dx = px - lastX;
        double dy = py - lastY;
        double dz = pz - lastZ;
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);

        if (dist <= SPLIT_THRESHOLD || dist > MAX_TOTAL) {
            lastX = px;
            lastY = py;
            lastZ = pz;
            lastYaw = yaw;
            lastPitch = pitch;
            return;
        }

        try {
            sending = true;

            int n = 1;
            while (10.0 * (n + 1) - 0.2 < dist) n++;

            for (int i = 1; i <= n; i++) {
                double cap = 10.0 * (i + 1) - 0.2;
                double t = (i == n) ? dist : Math.min(dist, cap);
                double k = t / dist;

                double x = lastX + dx * k;
                double y = lastY + dy * k;
                double z = lastZ + dz * k;

                if (i == n) {
                    x = px;
                    y = py;
                    z = pz;
                }

                player.connection.sendPacket(
                        new CPacketPlayer.PositionRotation(x, y, z, lastYaw, lastPitch, onGround));
            }
        } finally {
            sending = false;
            lastX = px;
            lastY = py;
            lastZ = pz;
            lastYaw = yaw;
            lastPitch = pitch;
        }
    }
}
