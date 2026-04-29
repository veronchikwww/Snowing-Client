package com.snow.snowing.client.module.setting.api;

import com.snow.snowing.client.module.api.Module;

public abstract class Setting {
    protected final String name;
    protected Module parent;

    public Setting(String name, Module parent) {
        this.name = name;
        this.parent = parent;
    }

    public String getName() { return name; }
    public Module getParent() { return parent; }
    public void setParent(Module parent) { this.parent = parent; }
}
