package com.snow.snowing.client;

import com.snow.snowing.client.module.ModuleManager;
import com.snow.snowing.client.module.impl.TargetESP;
import com.snow.snowing.client.module.setting.SettingManager;

public class Heiligtum {
    private static Heiligtum INSTANCE;
    private final ModuleManager moduleManager;
    private final SettingManager settingManager;

    private Heiligtum() {
        settingManager = new SettingManager();
        moduleManager = new ModuleManager(settingManager);
        moduleManager.init();
        registerVisualsSettings();
        moduleManager.initHudSettings();
    }

    private void registerVisualsSettings() {
        for (var m : moduleManager.getModules()) {
            if (m instanceof TargetESP te) {
                settingManager.addSetting(te.mode);
                settingManager.addSetting(te.showDistance);
            }
        }
    }

    public static Heiligtum getInstance() {
        if (INSTANCE == null) { INSTANCE = new Heiligtum(); }
        return INSTANCE;
    }

    public ModuleManager getModuleManager() { return moduleManager; }
    public SettingManager getSettingManager() { return settingManager; }
}
