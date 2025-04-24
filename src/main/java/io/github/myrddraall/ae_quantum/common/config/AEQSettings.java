package io.github.myrddraall.ae_quantum.common.config;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

import com.google.common.base.Preconditions;

import appeng.api.config.RedstoneMode;
import appeng.api.config.Setting;

public final class AEQSettings {
    private static final Map<String, Setting<?>> SETTINGS = new HashMap();

    public static final Setting<RedstoneMode> TELEPORTER_SEND_MODE;
    public static final Setting<RedstoneMode> TELEPORTER_RECIEVE_MODE;

    private AEQSettings() {
    }

    private static synchronized <T extends Enum<T>> Setting<T> register(String name, Class<T> enumClass) {
        Preconditions.checkState(!SETTINGS.containsKey(name));
        Setting<T> setting = new Setting(name, enumClass);
        SETTINGS.put(name, setting);
        return setting;
    }

    @SafeVarargs
    private static synchronized <T extends Enum<T>> Setting<T> register(String name, T firstOption, T... moreOptions) {
        Preconditions.checkState(!SETTINGS.containsKey(name));
        Setting<T> setting = new Setting<>(name, firstOption.getDeclaringClass(), EnumSet.of(firstOption, moreOptions));
        SETTINGS.put(name, setting);
        return setting;
    }

    public static Setting<?> getOrThrow(String name) {
        Setting<? extends Enum<?>> setting = (Setting<?>) SETTINGS.get(name);
        if (setting == null) {
            throw new IllegalArgumentException("Unknown setting '" + name + "'");
        } else {
            return setting;
        }
    }

    static {
        TELEPORTER_SEND_MODE = register("teleporter_send_mode", RedstoneMode.class);
        TELEPORTER_RECIEVE_MODE = register("teleporter_recieve_mode", RedstoneMode.class);
    }
}
