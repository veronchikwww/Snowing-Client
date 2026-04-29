package com.snow.snowing.client.module.api;

import com.snow.snowing.client.Heiligtum;
import com.snow.snowing.client.module.setting.api.Setting;
import com.snow.snowing.client.ui.hud.HudManager;
import net.minecraft.client.MinecraftClient;

import java.util.List;

public abstract class Module {
    protected final MinecraftClient mc = MinecraftClient.getInstance();
    private final String name;
    private final String description;
    private final Category category;
    protected boolean toggled;
    private int bind;

    public Module(String name, String description, Category category, int bind) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.bind = bind;
        this.toggled = false;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public boolean isToggled() { return toggled; }
    
    public void setToggled(boolean toggled) { 
        if (this.toggled != toggled) {
            this.toggled = toggled;
            if (toggled) onEnable(); else onDisable();
            HudManager.showNotification(name, toggled);
        }
    }
    
    public void toggle() { 
        toggled = !toggled;
        if (toggled) onEnable(); else onDisable();
        HudManager.showNotification(name, toggled);
    }
    
    public int getBind() { return bind; }
    public void setBind(int bind) { this.bind = bind; }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}

    public List<Setting> getSettings() {
        return Heiligtum.getInstance().getSettingManager().getSettingsByModule(this);
    }
}
