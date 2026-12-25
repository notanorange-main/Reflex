/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.hud.impl.custom;

import reflex.client.feature.module.Module;
import reflex.client.feature.module.ModuleManager;
import reflex.client.feature.module.setting.ButtonSetting;

public class Customs {
    public static final String[] KINDS = { "Text", "Button", "Box" };
    private static final String[] ICONS = { "type", "mouse-pointer", "square" };

    public static Module make(String kind, String name) {
        if (kind.equals("Text")) {
            return new CustomText(name);
        }
        return kind.equals("Button") ? new CustomButton(name) : new CustomBox(name);
    }

    public static String kind(String name) {
        for (String kind : KINDS) {
            if (name.startsWith(kind + " ")) {
                return kind;
            }
        }
        return null;
    }

    public static Module add(final ModuleManager manager, String name) {
        String kind = kind(name);
        final Module module = make(kind, name);
        module.custom = true;
        module.enabled = true;
        module.anchor = 4;
        module.settings.add(new ButtonSetting("Delete", "Click again to delete", new Runnable() {
            public void run() {
                manager.modules.remove(module);
            }
        }));
        for (int i = 0; i < KINDS.length; i++) {
            if (KINDS[i].equals(kind)) {
                manager.register(module, "HUD", ICONS[i]);
            }
        }
        return module;
    }

    public static Module addNew(ModuleManager manager, String kind) {
        int number = 1;
        while (manager.find(kind + " " + number) != null) {
            number++;
        }
        return add(manager, kind + " " + number);
    }
}
