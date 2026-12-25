/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.hud;

import reflex.client.feature.module.Module;
import reflex.client.feature.module.Setting;
import reflex.client.feature.module.setting.ColorSetting;
import reflex.client.feature.module.setting.SliderSetting;
import velour.base.color.Colors;

public class Background {
    private final ColorSetting color;
    private final SliderSetting strength;

    public Background(Module module, int color, int percent) {
        this.color = new ColorSetting("Background color", color);
        strength = new SliderSetting("Background strength", percent, 0, 100, "%");
        module.settings.add(this.color);
        module.settings.add(strength);
    }

    public void onlyWhen(Setting setting, int picked) {
        color.onlyWhen(setting, picked);
        strength.onlyWhen(setting, picked);
    }

    public int get() {
        return Colors.fade(color.color(), strength.value / 100.0);
    }
}
