/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.toggle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.Setting;
import reflex.client.feature.module.setting.SwitchSetting;

public abstract class ToggleModule extends Module {
    private final Setting mode = new Setting("Mode", "Toggle", "Always on");
    private final SwitchSetting start = new SwitchSetting("On when you join", false);
    private final SwitchSetting stop;

    private Object server;
    private boolean on;
    private boolean typing;
    private boolean wasStopped;

    public ToggleModule(String name, String stopName) {
        super(name);
        stop = new SwitchSetting(stopName, false);
        start.onlyWhen(mode, 0);
        stop.onlyWhen(mode, 0);
        addSetting(mode);
        addSetting(start);
        addSetting(stop);
    }

    protected void tick(KeyBinding key, boolean canPress, boolean stopped) {
        Minecraft mc = Minecraft.getMinecraft();
        if (server != mc.getNetHandler()) {
            server = mc.getNetHandler();
            on = start.isOn();
        }
        if (stop.isOn() && stopped && !wasStopped) {
            on = false;
        }
        wasStopped = stopped;

        boolean skip = typing || mc.currentScreen != null || !canPress || !enabled || always();
        typing = mc.currentScreen != null;
        while (key.isPressed()) {
            if (!skip) {
                on = !on;
            }
        }
    }

    public boolean always() {
        return mode.index == 1;
    }

    public boolean active() {
        return enabled && (always() || on);
    }
}
