package com.snow.snowing.client.module.impl;

import com.snow.snowing.client.module.api.Category;
import com.snow.snowing.client.module.api.Module;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class NoFall extends Module {
    public NoFall() {
        super("NoFall", "Prevents fall damage", Category.PLAYER, 0);
    }

    @Override
    public void onTick() {
        if (!toggled || mc.player == null) return;
        if (mc.player.fallDistance > 2.5f) {
            mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, true));
            mc.player.fallDistance = 0;
        }
    }
}
