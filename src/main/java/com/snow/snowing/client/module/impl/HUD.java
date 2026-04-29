package com.snow.snowing.client.module.impl;

import com.snow.snowing.client.module.api.Category;
import com.snow.snowing.client.module.api.Module;
import com.snow.snowing.client.module.setting.SettingManager;
import com.snow.snowing.client.module.setting.impl.BooleanSetting;
import com.snow.snowing.client.module.setting.impl.ModeSetting;
import com.snow.snowing.client.ui.hud.HudManager;

public class HUD extends Module {
    public ModeSetting mode;
    public ModeSetting style;
    public BooleanSetting showWatermark;
    public BooleanSetting showKeyBind;
    public BooleanSetting showInfo;
    public BooleanSetting showPotion;
    public BooleanSetting showTargetHUD;
    public BooleanSetting showStaffList;
    public BooleanSetting showDesktop;
    
    public HUD() {
        super("HUD", "Displays HUD elements on screen", Category.VISUALS, 0);
    }
    
    public void initSettings(SettingManager settingManager) {
        mode = new ModeSetting("Mode", "All", this, "All", "Custom", "None");
        style = new ModeSetting("Style", "Style 1", this, "Style 1", "Style 2");
        showWatermark = new BooleanSetting("Show Watermark", true, this);
        showKeyBind = new BooleanSetting("Show KeyBinds", true, this);
        showInfo = new BooleanSetting("Show Info", true, this);
        showPotion = new BooleanSetting("Show Potions", true, this);
        showTargetHUD = new BooleanSetting("Show TargetHUD", true, this);
        showStaffList = new BooleanSetting("Show StaffList", true, this);
        showDesktop = new BooleanSetting("Show Desktop", true, this);
        
        settingManager.addSetting(mode);
        settingManager.addSetting(style);
        settingManager.addSetting(showWatermark);
        settingManager.addSetting(showKeyBind);
        settingManager.addSetting(showInfo);
        settingManager.addSetting(showPotion);
        settingManager.addSetting(showTargetHUD);
        settingManager.addSetting(showStaffList);
        settingManager.addSetting(showDesktop);
    }
    
    @Override
    public void onEnable() { HudManager.getInstance().setVisible(true); }
    @Override
    public void onDisable() { HudManager.getInstance().setVisible(false); }
    
    @Override
    public void onTick() {
        if (!toggled) return;
        
        String currentMode = mode.getMode();
        String currentStyle = style.getMode();
        boolean all = currentMode.equals("All");
        boolean none = currentMode.equals("None");
        boolean custom = currentMode.equals("Custom");
        boolean isStyle2 = currentStyle.equals("Style 2");
        
        HudManager m = HudManager.getInstance();
        m.setStyle2(isStyle2);
        
        if (isStyle2) {
            // Style 2: Desktop, StaffList, KeyBind, Potion (в стиле файлов)
            m.setElementVisible("Desktop", all || (custom && showDesktop.isToggled()));
            m.setElementVisible("StaffList", all || (custom && showStaffList.isToggled()));
            m.setElementVisible("KeyBind", all || (custom && showKeyBind.isToggled()));
            m.setElementVisible("Potion", all || (custom && showPotion.isToggled()));
            // Скрываем Style 1 элементы
            m.setElementVisible("Watermark", false);
            m.setElementVisible("Info", false);
            m.setElementVisible("TargetHUD", false);
            m.setElementVisible("Notification", false);
        } else {
            // Style 1: основной стиль
            m.setElementVisible("Watermark", all || (custom && showWatermark.isToggled()));
            m.setElementVisible("KeyBind", all || (custom && showKeyBind.isToggled()));
            m.setElementVisible("Info", all || (custom && showInfo.isToggled()));
            m.setElementVisible("Potion", all || (custom && showPotion.isToggled()));
            m.setElementVisible("TargetHUD", all || (custom && showTargetHUD.isToggled()));
            m.setElementVisible("Notification", true);
            // Скрываем Style 2 элементы
            m.setElementVisible("Desktop", false);
            m.setElementVisible("StaffList", false);
        }
        
        if (none) m.setAllVisible(false);
    }
}
