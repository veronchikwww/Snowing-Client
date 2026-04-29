package com.snow.snowing.client.module;

import com.snow.snowing.client.module.api.Category;
import com.snow.snowing.client.module.api.Module;
import com.snow.snowing.client.module.impl.*;
import com.snow.snowing.client.module.setting.SettingManager;
import com.snow.snowing.client.module.setting.impl.BooleanSetting;
import com.snow.snowing.client.module.setting.impl.ModeSetting;
import com.snow.snowing.client.module.setting.impl.NumberSetting;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();
    private final SettingManager settingManager;

    public ModuleManager(SettingManager settingManager) {
        this.settingManager = settingManager;
    }

    public void init() {
        // Combat
        modules.add(new KillAura());
        
        // Movement
        modules.add(new Flight());
        
        // Visuals
        modules.add(new ESP());
        modules.add(new HUD());
        modules.add(new TargetESP());
        
        // Player
        modules.add(new NoFall());
        
        // Misc
        modules.add(new ChestStealer());
        
        // Настройки для Flight
        for (Module m : modules) {
            if (m instanceof Flight) {
                settingManager.addSetting(new ModeSetting("Mode", "Vanilla", m, "Vanilla", "Jetpack", "Creative"));
                settingManager.addSetting(new NumberSetting("Speed", 1.0f, 0.1f, 5.0f, 0.1f, m));
            }
            if (m instanceof ESP) {
                settingManager.addSetting(new ModeSetting("Mode", "Box", m, "Box", "Outline", "Both"));
            }
            if (m instanceof NoFall) {
                settingManager.addSetting(new ModeSetting("Mode", "Packet", m, "Packet", "GroundSpoof", "NoDamage"));
            }
            if (m instanceof ChestStealer) {
                settingManager.addSetting(new NumberSetting("Delay", 100.0f, 0.0f, 500.0f, 10.0f, m));
            }
        }
    }
    
    public void initHudSettings() {
        for (Module m : modules) {
            if (m instanceof HUD hud) {
                hud.initSettings(settingManager);
                break;
            }
        }
    }

    public List<Module> getModules() { return modules; }
    public List<Module> getModulesByCategory(Category category) {
        return modules.stream().filter(m -> m.getCategory() == category).collect(Collectors.toList());
    }
    public void onTick() { for (Module m : modules) if (m.isToggled()) m.onTick(); }
}
