/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.config;

import java.nio.charset.StandardCharsets;

import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import reflex.client.feature.gui.clickgui.ClickGui;
import reflex.client.feature.hud.impl.custom.Customs;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.ModuleManager;
import reflex.client.feature.module.Setting;

/**
 * saves and loads everything
 */
public class Config {
    private static final String KEY = "reflex_config";

    public static void save(ModuleManager moduleManager) {
        StringBuilder out = new StringBuilder();

        for (Module module : moduleManager.modules) {
            line(out, module, "enabled", String.valueOf(module.enabled));
            line(out, module, "starred", String.valueOf(module.starred));
            line(out, module, "x", String.valueOf(module.awayX));
            line(out, module, "y", String.valueOf(module.awayY));
            line(out, module, "anchor", String.valueOf(module.anchor));
            line(out, module, "size", String.valueOf(module.size));

            for (Setting setting : module.settings) {
                if (setting.saves()) {
                    line(out, module, setting.name, setting.get());
                }
            }
        }

        ClickGui.save(out);
        EagRuntime.setStorage(KEY, out.toString().getBytes(StandardCharsets.UTF_8));
    }

    public static void load(ModuleManager moduleManager) {
        byte[] data = EagRuntime.getStorage(KEY);

        // Nothing saved yet, keep the defaults
        if (data == null) {
            return;
        }

        for (String entry : new String(data, StandardCharsets.UTF_8).split("\n")) {
            int dot = entry.indexOf('.');
            int equals = entry.indexOf('=');

            // skip anything that looks broken
            if (dot < 0 || equals < dot) {
                continue;
            }

            String moduleName = entry.substring(0, dot);
            String key = entry.substring(dot + 1, equals);
            String value = entry.substring(equals + 1);

            if (moduleName.equals(ClickGui.CONFIG)) {
                ClickGui.load(key, value);
            }

            Module module = moduleManager.find(moduleName);
            if (module == null && Customs.kind(moduleName) != null) {
                module = Customs.add(moduleManager, moduleName);
            }
            if (module != null) {
                apply(module, key, value);
            }
        }
    }

    private static void line(StringBuilder out, Module module, String key, String value) {
        out.append(module.name).append('.').append(key).append('=').append(value).append('\n');
    }

    private static void apply(Module module, String key, String value) {
        if (key.equals("enabled")) {
            module.enabled = Boolean.parseBoolean(value);
        } else if (key.equals("starred")) {
            module.starred = Boolean.parseBoolean(value);
        } else if (key.equals("x")) {
            module.awayX = Integer.parseInt(value);
        } else if (key.equals("y")) {
            module.awayY = Integer.parseInt(value);
        } else if (key.equals("anchor")) {
            module.anchor = Integer.parseInt(value);
        } else if (key.equals("size")) {
            module.size = Double.parseDouble(value);
        } else {
            for (Setting setting : module.settings) {
                if (setting.name.equals(key)) {
                    setting.set(value);
                }
            }
        }
    }
}
