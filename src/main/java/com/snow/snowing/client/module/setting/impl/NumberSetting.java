package com.snow.snowing.client.module.setting.impl;

import com.snow.snowing.client.module.api.Module;
import com.snow.snowing.client.module.setting.api.Setting;

public class NumberSetting extends Setting {
    private float value;
    private final float min, max, increment;

    public NumberSetting(String name, float defaultValue, float min, float max, float increment, Module parent) {
        super(name, parent);
        this.value = defaultValue;
        this.min = min;
        this.max = max;
        this.increment = increment;
    }

    public float getValue() { return value; }
    public void setValue(float value) { this.value = Math.max(min, Math.min(max, value)); }
    public float getMin() { return min; }
    public float getMax() { return max; }
    public float getIncrement() { return increment; }
}
