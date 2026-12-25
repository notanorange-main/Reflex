/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.setting;

import velour.base.color.Tint;
import reflex.client.feature.module.Setting;

public class ColorSetting extends Setting {
    public final Tint tint;

    public ColorSetting(String name, int color) {
        super(name);
        tint = new Tint(color);
    }

    public int color() {
        return tint.get() | 0xFF000000;
    }

    public String get() {
        return tint.plain() + "," + tint.isChroma() + "," + tint.getSpeed();
    }

    public void set(String text) {
        String[] parts = text.split(",");
        if (parts.length != 3) {
            return;
        }
        try {
            tint.set(Integer.parseInt(parts[0]));
            tint.setSpeed(Double.parseDouble(parts[2]));
            tint.setChroma(Boolean.parseBoolean(parts[1]));
        } catch (NumberFormatException e) {
            tint.reset();
        }
    }
}
