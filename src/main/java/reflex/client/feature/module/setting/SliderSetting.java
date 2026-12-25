/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.setting;

import reflex.client.feature.module.Setting;

public class SliderSetting extends Setting {
    public final int min;
    public final int max;
    public final String end;
    public int value;

    public SliderSetting(String name, int value, int min, int max, String end) {
        super(name);
        this.value = value;
        this.min = min;
        this.max = max;
        this.end = end;
    }

    public String get() {
        return String.valueOf(value);
    }

    public void set(String text) {
        try {
            value = Math.max(min, Math.min(max, Integer.parseInt(text.replace("%", ""))));
        } catch (NumberFormatException e) {
            return;
        }
    }
}
