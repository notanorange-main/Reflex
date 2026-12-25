/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.hud.impl.cps;

import reflex.client.feature.hud.TextHud;
import reflex.client.feature.module.Setting;

public class CpsModule extends TextHud {
    private final Setting count = new Setting("Count", "Left", "Both");

    public CpsModule() {
        super("CPS");
        addSetting(color);
        addSetting(count);
        addLook();
        x = 2;
        y = 22;
    }

    protected String[] lines() {
        String both = count.index == 1 && !mini ? " | " + Clicks.right() : "";
        return new String[] { "CPS: " + Clicks.left() + both };
    }
}
