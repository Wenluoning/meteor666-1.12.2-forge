package com.meteorlegacy.module;

import net.minecraft.client.Minecraft;

public abstract class Module {

    public final String name;
    public final String description;
    public final int defaultKey;
    protected boolean active;

    protected Module(String name, String description, int defaultKey) {
        this.name = name;
        this.description = description;
        this.defaultKey = defaultKey;
    }

    public static Minecraft mc() {
        return Minecraft.getMinecraft();
    }

    public boolean isActive() {
        return active;
    }

    public void toggle() {
        setActive(!active);
    }

    public void setActive(boolean value) {
        if (active == value) return;
        active = value;
        if (active) onActivate();
        else onDeactivate();
    }

    public void onTick() {
    }

    public void onActivate() {
    }

    public void onDeactivate() {
    }
}
