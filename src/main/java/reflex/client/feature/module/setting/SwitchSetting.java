/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.setting;

import reflex.client.feature.module.Setting;

public class SwitchSetting extends Setting {
    public SwitchSetting(String name, boolean on) {
        super(name, "OFF", "ON");
        index = on ? 1 : 0;
    }

    public boolean isOn() {
        return index == 1;
    }
}
