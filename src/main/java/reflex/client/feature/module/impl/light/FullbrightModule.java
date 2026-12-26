/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.light;

import reflex.client.feature.module.Module;
import reflex.client.feature.module.setting.SliderSetting;

public class FullbrightModule extends Module {
    private static FullbrightModule instance;

    private final SliderSetting strength = new SliderSetting("Strength", 100, 10, 100, "%");

    public FullbrightModule() {
        super("Fullbright");
        addSetting(strength);
        instance = this;
    }

    public static float light(float light) {
        if (instance == null || !instance.enabled) {
            return light;
        }
        return light + (1 - light) * instance.strength.value / 100f;
    }
}
