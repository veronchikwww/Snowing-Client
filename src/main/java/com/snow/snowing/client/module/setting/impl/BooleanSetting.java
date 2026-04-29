package com.snow.snowing.client.module.setting.impl;

import com.snow.snowing.client.module.api.Module;
import com.snow.snowing.client.module.setting.api.Setting;

public class BooleanSetting extends Setting {
    private boolean value;

    public BooleanSetting(String name, boolean defaultValue, Module parent) {
        super(name, parent);
        this.value = defaultValue;
    }

    public boolean isToggled() { return value; }
    public void toggle() { value = !value; }
    public void setValue(boolean value) { this.value = value; }
}
