package com.snow.snowing;

import com.snow.snowing.client.Heiligtum;
import com.snow.snowing.client.module.impl.KillAura;
import com.snow.snowing.client.ui.clickgui.SnowingClickGuiScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class SnowingClient implements ClientModInitializer {
    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        Heiligtum.getInstance();
        KillAura.registerKillAuraSettings();
        
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.snowingclient.opengui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.snowingclient.general"
        ));
        
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Heiligtum.getInstance().getModuleManager().onTick();
            while (openGuiKey.wasPressed()) {
                MinecraftClient.getInstance().setScreen(new SnowingClickGuiScreen());
            }
        });
    }
}
