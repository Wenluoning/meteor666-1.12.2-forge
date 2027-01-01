package com.meteorlegacy.module;

import com.meteorlegacy.module.modules.FlightSpeedBypass;
import com.meteorlegacy.module.modules.PacketSpam;
import com.meteorlegacy.module.modules.SixSixSix;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

public final class Modules {

    public static final SixSixSix SIX_SIX_SIX = new SixSixSix();
    public static final PacketSpam PACKET_SPAM = new PacketSpam();
    public static final FlightSpeedBypass FLIGHT_SPEED_BYPASS = new FlightSpeedBypass();

    public static final List<Module> ALL = new ArrayList<>();

    private static final boolean[] lastKeyState = new boolean[256];

    private Modules() {
    }

    public static void init() {
        ALL.clear();
        ALL.add(SIX_SIX_SIX);
        ALL.add(PACKET_SPAM);
        ALL.add(FLIGHT_SPEED_BYPASS);
    }

    public static void onTick() {
        if (!Keyboard.isCreated()) return;

        for (Module module : ALL) {
            int key = module.defaultKey;
            if (key <= 0 || key >= lastKeyState.length) continue;

            boolean down = Keyboard.isKeyDown(key);
            if (down && !lastKeyState[key]) {
                module.toggle();
            }
            lastKeyState[key] = down;
        }

        for (Module module : ALL) {
            if (module.isActive()) module.onTick();
        }
    }
}
