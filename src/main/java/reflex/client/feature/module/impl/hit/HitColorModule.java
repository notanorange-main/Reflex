/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.hit;

import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.setting.ColorSetting;
import reflex.client.feature.module.setting.SliderSetting;
import reflex.client.feature.module.setting.SwitchSetting;

public class HitColorModule extends Module {
    private static HitColorModule instance;

    private final ColorSetting color = new ColorSetting("Color", 0xFFFF0000);
    private final SliderSetting strength = new SliderSetting("Strength", 40, 0, 100, "%");
    private final SwitchSetting armor = new SwitchSetting("Color armor", false);

    public HitColorModule() {
        super("Hit Color");
        addSetting(color);
        addSetting(strength);
        addSetting(armor);
        instance = this;
    }

    public static boolean on() {
        return instance != null && instance.enabled;
    }

    public static boolean armor() {
        return on() && instance.armor.isOn();
    }

    public static void apply() {
        int color = instance.color.color();
        float much = instance.strength.value / 100f;
        float left = 1 - much;
        GlStateManager.setShaderBlendSrc(left, left, left, 1.0F);
        GlStateManager.setShaderBlendAdd((color >> 16 & 255) / 255f * much, (color >> 8 & 255) / 255f * much,
                (color & 255) / 255f * much, 0.0F);
    }
}
