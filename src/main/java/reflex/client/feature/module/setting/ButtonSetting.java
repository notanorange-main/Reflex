/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.setting;

import reflex.client.feature.module.Setting;

public class ButtonSetting extends Setting {
    public final String sure;
    private final Runnable run;

    public ButtonSetting(String name, String sure, Runnable run) {
        super(name);
        this.sure = sure;
        this.run = run;
    }

    public void press() {
        run.run();
    }

    public boolean saves() {
        return false;
    }
}
