package com.snow.snowing.mixin;

import com.snow.snowing.client.ui.hud.HudManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    
    private boolean isDraggingHud = false;
    
    @Inject(method = "onMouseButton", at = @At("HEAD"), cancellable = true)
    private void onMouseButton(long window, int button, int action, int mods, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.currentScreen instanceof ChatScreen) {
            double x = mc.mouse.getX();
            double y = mc.mouse.getY();
            
            if (button == 0) {
                if (action == 1) {
                    boolean handled = HudManager.getInstance().handleMouseClick(x, y, button);
                    if (handled) {
                        isDraggingHud = true;
                        ci.cancel();
                    }
                } else if (action == 0) {
                    HudManager.getInstance().handleMouseRelease(button);
                    isDraggingHud = false;
                }
            }
        }
    }
    
    @Inject(method = "onCursorPos", at = @At("HEAD"))
    private void onCursorPos(long window, double x, double y, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.currentScreen instanceof ChatScreen && isDraggingHud) {
            HudManager.getInstance().handleMouseDrag(x, y);
        }
    }
}
