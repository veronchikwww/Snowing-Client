package com.snow.snowing.client.module.setting.impl;

import com.snow.snowing.client.module.api.Module;
import com.snow.snowing.client.module.setting.api.Setting;

import java.util.*;

public class ModeListSetting extends Setting {
    private final List<String> allModes;
    private final Set<String> selectedModes = new HashSet<>();

    public ModeListSetting(String name, Module parent, String... modes) {
        super(name, parent);
        this.allModes = Arrays.asList(modes);
    }

    public List<String> getAllModes() { return allModes; }
    public Set<String> getSelectedModes() { return selectedModes; }
    public boolean isModeSelected(String mode) { return selectedModes.contains(mode); }
    public void toggleMode(String mode) {
        if (selectedModes.contains(mode)) selectedModes.remove(mode);
        else selectedModes.add(mode);
    }
}
