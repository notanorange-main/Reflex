/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.hud.impl.custom;

import reflex.client.feature.module.Module;
import reflex.client.feature.module.setting.ColorSetting;
import reflex.client.feature.module.setting.SliderSetting;
import velour.base.color.Colors;
import velour.base.draw.Rects;

public class CustomBox extends Module {
    private final SliderSetting width = new SliderSetting("Width", 80, 8, 300, "");
    private final SliderSetting height = new SliderSetting("Height", 40, 2, 200, "");
    private final SliderSetting round = new SliderSetting("Round", 3, 0, 20, "");
    private final SliderSetting strength = new SliderSetting("Strength", 25, 5, 100, "%");
    private final ColorSetting color = new ColorSetting("Color", 0xFFFFFFFF);

    public CustomBox(String name) {
        super(name);
        addSetting(width);
        addSetting(height);
        addSetting(round);
        addSetting(strength);
        addSetting(color);
    }

    public void draw() {
        Rects.rounded(x, y, width.value, height.value, round.value, Colors.fade(color.color(), strength.value / 100.0));
    }

    public int getWidth() {
        return width.value;
    }

    public int getHeight() {
        return height.value;
    }
}
