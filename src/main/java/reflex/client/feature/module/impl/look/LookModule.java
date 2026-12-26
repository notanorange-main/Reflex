/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.look;

import net.lax1dude.eaglercraft.v1_8.Keyboard;
import net.minecraft.client.Minecraft;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.Setting;
import reflex.client.feature.module.setting.KeySetting;

public abstract class LookModule extends Module {
    private static LookModule looking;
    private static int before;

    private final KeySetting key;
    private final Setting mode = new Setting("Mode", "Hold", "Toggle");
    private boolean wasDown;

    public LookModule(String name, int defaultKey) {
        super(name);
        key = new KeySetting("Key", defaultKey);
        addSetting(key);
        addSetting(mode);
    }

    protected abstract int view();

    protected void start() {
    }

    protected boolean looking() {
        return looking == this;
    }

    protected void update() {
        Minecraft mc = Minecraft.getMinecraft();
        boolean down = mc.currentScreen == null && key.key != 0 && Keyboard.isKeyDown(key.key);
        boolean pressed = down && !wasDown;
        wasDown = down;

        if (looking()) {
            boolean done = mode.index == 0 ? !down : pressed;
            if (done || !enabled || mc.thePlayer == null) {
                looking = null;
                show(before);
            }
        } else if (looking == null && pressed && enabled && mc.thePlayer != null) {
            looking = this;
            before = mc.gameSettings.thirdPersonView;
            start();
            show(view());
        }
    }

    private static void show(int view) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.gameSettings.thirdPersonView = view;
        mc.renderGlobal.setDisplayListEntitiesDirty();
    }
}
