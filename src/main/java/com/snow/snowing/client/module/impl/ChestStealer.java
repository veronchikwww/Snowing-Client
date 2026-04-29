package com.snow.snowing.client.module.impl;

import com.snow.snowing.client.module.api.Category;
import com.snow.snowing.client.module.api.Module;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

public class ChestStealer extends Module {
    private int tickCounter = 0;
    
    public ChestStealer() {
        super("ChestStealer", "Automatically steals items from chests", Category.MISCELLANEOUS, 0);
    }

    @Override
    public void onTick() {
        if (!toggled || mc.player == null) return;
        if (mc.currentScreen instanceof GenericContainerScreen) {
            tickCounter++;
            if (tickCounter >= 5) {
                tickCounter = 0;
                stealItems();
            }
        }
    }
    
    private void stealItems() {
        for (int i = 0; i < 27; i++) {
            ItemStack stack = mc.player.currentScreenHandler.getSlot(i).getStack();
            if (!stack.isEmpty()) {
                mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
                return;
            }
        }
        mc.player.closeScreen();
    }
}
