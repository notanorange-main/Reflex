/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.setting;

import reflex.client.feature.module.Setting;

public class ChipsSetting extends Setting {
    public final TextSetting target;

    public ChipsSetting(String name, TextSetting target, String... options) {
        super(name, options);
        this.target = target;
    }

    public void add(int index) {
        String space = target.text.isEmpty() || target.text.endsWith(" ") ? "" : " ";
        String chip = options[index].equals("xyz") ? "{x} {y} {z}" : "{" + options[index] + "}";
        target.text += space + chip;
    }

    public boolean saves() {
        return false;
    }
}
