/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.hud.impl.toggle;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import reflex.client.feature.gui.hudeditor.HudEditor;
import reflex.client.feature.hud.TextHud;
import reflex.client.feature.module.Setting;
import reflex.client.feature.module.impl.toggle.ToggleModule;
import reflex.client.feature.module.impl.toggle.ToggleSneakModule;
import reflex.client.feature.module.impl.toggle.ToggleSprintModule;
import reflex.client.feature.module.setting.SwitchSetting;

public class ToggleHudModule extends TextHud {
    private final Setting show = new Setting("Show", "Both", "Sprint", "Sneak");
    private final SwitchSetting brackets = new SwitchSetting("Brackets", true);
    private final SwitchSetting off = new SwitchSetting("Show when off", false);

    public ToggleHudModule() {
        super("Toggle HUD");
        addSetting(color);
        addSetting(show);
        addSetting(brackets);
        addSetting(off);
        addLook();
        x = 2;
        y = 68;
    }

    protected String[] lines() {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.thePlayer;
        List<String> lines = new ArrayList<String>();
        if (show.index != 2) {
            add(lines, "Sprinting", ToggleSprintModule.get(), player != null && player.isSprinting());
        }
        if (show.index != 1) {
            add(lines, "Sneaking", ToggleSneakModule.get(), player != null && player.isSneaking());
        }
        if (lines.isEmpty() && (mini || mc.currentScreen instanceof HudEditor)) {
            lines.add(wrap(show.index == 2 ? "Sneaking" : "Sprinting", "Toggled"));
        }
        return lines.toArray(new String[0]);
    }

    private void add(List<String> lines, String name, ToggleModule module, boolean doing) {
        if (module.active()) {
            lines.add(wrap(name, module.always() ? "Always on" : "Toggled"));
        } else if (doing) {
            lines.add(wrap(name, "Held"));
        } else if (off.isOn()) {
            lines.add(wrap(name, "Off"));
        }
    }

    private String wrap(String name, String how) {
        String text = name + " (" + how + ")";
        return brackets.isOn() ? "[" + text + "]" : text;
    }

    public void draw() {
        if (lines().length > 0) {
            super.draw();
        }
    }
}
