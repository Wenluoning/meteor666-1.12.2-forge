package com.meteorlegacy.module.modules;

import com.meteorlegacy.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.CPacketPlayer;
import org.lwjgl.input.Keyboard;

public class PacketSpam extends Module {

    public int packets = 100;
    public double spread = 0.5;
    public boolean vertical = false;

    public PacketSpam() {
        super("PacketSpam", "疯狂向服务器发送移动包：每 tick 连发大量位置包并可带随机坐标偏移，制造位置不同步/抖动现象。", Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        if (mc.player == null || mc.player.connection == null) return;

        double px = mc.player.posX;
        double py = mc.player.posY;
        double pz = mc.player.posZ;
        boolean onGround = mc.player.onGround;

        for (int i = 0; i < packets; i++) {
            double ox = (Math.random() * 2.0 - 1.0) * spread;
            double oz = (Math.random() * 2.0 - 1.0) * spread;
            double oy = vertical ? (Math.random() * 2.0 - 1.0) * spread : 0.0;

            mc.player.connection.sendPacket(new CPacketPlayer.Position(px + ox, py + oy, pz + oz, onGround));
        }
    }
}
