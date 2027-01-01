package com.meteorlegacy;

import com.meteorlegacy.module.Modules;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod(
        modid = MeteorLegacy.MODID,
        name = "Meteor Legacy 1.12.2",
        version = "1.0.0",
        acceptedMinecraftVersions = "[1.12.2]",
        clientSideOnly = true
)
public class MeteorLegacy {

    public static final String MODID = "meteorlegacy";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        Modules.init();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Modules.onTick();
    }
}
