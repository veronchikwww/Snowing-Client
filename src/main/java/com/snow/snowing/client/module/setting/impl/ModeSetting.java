package com.snow.snowing.client.module.setting.impl;

import com.snow.snowing.client.module.api.Module;
import com.snow.snowing.client.module.setting.api.Setting;

import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting {
    private final List<String> modes;
    private int index;

    public ModeSetting(String name, String defaultMode, Module parent, String... modes) {
        super(name, parent);
        this.modes = Arrays.asList(modes);
        this.index = this.modes.indexOf(defaultMode);
        if (index == -1) index = 0;
    }

    public List<String> getModes() { return modes; }
    public String getMode() { return modes.get(index); }
    public void setMode(String mode) {
        int i = modes.indexOf(mode);
        if (i != -1) index = i;
    }
    public void cycle() { index = (index + 1) % modes.size(); }
}
