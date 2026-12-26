/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.look;

import net.lax1dude.eaglercraft.v1_8.internal.KeyboardConstants;
import reflex.client.feature.module.Setting;

public class SnaplookModule extends LookModule {
    private static SnaplookModule instance;

    private final Setting view = new Setting("View", "Back", "Front");

    public SnaplookModule() {
        super("Snaplook", KeyboardConstants.KEY_G);
        addSetting(view);
        instance = this;
    }

    protected int view() {
        return view.index + 1;
    }

    public static void tick() {
        if (instance != null) {
            instance.update();
        }
    }
}
