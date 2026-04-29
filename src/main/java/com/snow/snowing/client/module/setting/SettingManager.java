package com.snow.snowing.client.module.setting;

import com.snow.snowing.client.module.api.Module;
import com.snow.snowing.client.module.setting.api.Setting;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SettingManager {
    private final List<Setting> settings = new ArrayList<>();

    public void addSetting(Setting setting) {
        settings.add(setting);
    }

    public List<Setting> getSettingsByModule(Module module) {
        return settings.stream().filter(s -> s.getParent() == module).collect(Collectors.toList());
    }
}
