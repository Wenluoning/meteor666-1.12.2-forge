package com.meteorlegacy.module.modules;

import com.meteorlegacy.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.client.CPacketPlayer;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

public class SixSixSix extends Module {

    public double range = 128.0;
    public double behindDistance = 2.0;
    public boolean antiKick = true;
    public boolean whitelistEnabled = true;
    public final List<String> whitelist = new ArrayList<>();

    private boolean hasTarget;
    private boolean arrived;

    public SixSixSix() {
        super("666", "追踪线开启时，检测到玩家后以服务端允许的最高速度贴到其身后（每 tick 最多 18 格，真实同步位置），带防踢选项。", Keyboard.KEY_NONE);
    }

    @Override
    public void onDeactivate() {
        hasTarget = false;
        arrived = false;
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        if (mc.world == null || mc.player == null) return;

        EntityPlayer target = findTarget();
        if (target == null) {
            hasTarget = false;
            arrived = false;
            return;
        }
        hasTarget = true;

        EntityPlayerSP self = mc.player;

        double yaw = Math.toRadians(target.rotationYaw);
        double behind = Math.min(behindDistance, 2.0);

        double tx = target.posX + Math.sin(yaw) * behind;
        double ty = target.posY;
        double tz = target.posZ - Math.cos(yaw) * behind;

        double dx = tx - self.posX;
        double dy = ty - self.posY;
        double dz = tz - self.posZ;
        double dist2 = dx * dx + dy * dy + dz * dz;

        if (dist2 > 0.25) {
            arrived = false;

            double dist = Math.sqrt(dist2);
            double step = Math.min(dist, 18.0);
            double k = step / dist / 4.0;

            double px = self.posX;
            double py = self.posY;
            double pz = self.posZ;

            for (int i = 0; i < 4; i++) {
                px += dx * k;
                py += dy * k;
                pz += dz * k;

                self.setPosition(px, py, pz);
                self.connection.sendPacket(new CPacketPlayer.Position(px, py, pz, false));
            }

            self.motionX = 0.0;
            self.motionY = 0.0;
            self.motionZ = 0.0;
        } else {
            arrived = true;

            self.setPosition(tx, ty, tz);

            if (antiKick && !self.onGround) {
                self.connection.sendPacket(new CPacketPlayer.Position(tx, ty - 0.03125, tz, self.onGround));
            }

            self.motionX = 0.0;
            self.motionY = 0.0;
            self.motionZ = 0.0;
        }
    }

    public boolean isWhitelisted(EntityPlayer player) {
        return whitelistEnabled && whitelist.contains(player.getName());
    }

    private EntityPlayer findTarget() {
        Minecraft mc = mc();
        double best = range * range;
        EntityPlayer result = null;

        for (EntityPlayer player : mc.world.playerEntities) {
            if (player == mc.player) continue;
            if (player.isDead) continue;
            if (!player.isEntityAlive()) continue;
            if (player.isSpectator()) continue;
            if (whitelistEnabled && whitelist.contains(player.getName())) continue;

            double dx = player.posX - mc.player.posX;
            double dy = player.posY - mc.player.posY;
            double dz = player.posZ - mc.player.posZ;
            double d2 = dx * dx + dy * dy + dz * dz;

            if (d2 < best) {
                best = d2;
                result = player;
            }
        }
        return result;
    }
}
