package com.snow.snowing.client.module.impl;

import com.snow.snowing.client.module.api.Category;
import com.snow.snowing.client.module.api.Module;

public class Flight extends Module {
    public Flight() {
        super("Flight", "Allows you to fly", Category.MOVEMENT, 0);
    }
    
    @Override
    public void onTick() {
        if (toggled && mc.player != null) {
            mc.player.getAbilities().flying = true;
            mc.player.getAbilities().allowFlying = true;
        }
    }
    
    @Override
    public void onDisable() {
        if (mc.player != null && !mc.player.isCreative()) {
            mc.player.getAbilities().flying = false;
            mc.player.getAbilities().allowFlying = false;
        }
    }
}
