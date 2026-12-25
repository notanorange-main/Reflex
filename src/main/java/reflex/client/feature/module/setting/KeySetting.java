/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.setting;

import net.minecraft.client.settings.GameSettings;
import reflex.client.feature.module.Setting;

public class KeySetting extends Setting {
    public int key;

    public KeySetting(String name, int key) {
        super(name);
        this.key = key;
    }

    public String label() {
        return key == 0 ? "None" : GameSettings.getKeyDisplayString(key);
    }

    public String get() {
        return String.valueOf(key);
    }

    public void set(String text) {
        try {
            key = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            key = 0;
        }
    }
}
