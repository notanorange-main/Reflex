/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.settings;

import java.util.ArrayList;
import java.util.List;

import reflex.client.feature.module.Setting;
import reflex.client.feature.module.setting.ButtonSetting;
import reflex.client.feature.module.setting.ChipsSetting;
import reflex.client.feature.module.setting.ColorSetting;
import reflex.client.feature.module.setting.KeySetting;
import reflex.client.feature.module.setting.SliderSetting;
import reflex.client.feature.module.setting.SwitchSetting;
import reflex.client.feature.module.setting.TextSetting;
import velour.base.draw.Rects;
import velour.base.motion.Animation;
import velour.v2.theme.Fade;
import velour.v2.theme.Palette;
import velour.v2.theme.Style;

public class SettingList {
    private static final int GAP = 6;

    private final List<SettingRow> rows = new ArrayList<SettingRow>();
    private final List<Setting> settings;
    private final List<Animation> shown = new ArrayList<Animation>();

    public SettingList(List<Setting> settings) {
        this.settings = new ArrayList<Setting>(settings);
        for (Setting setting : settings) {
            rows.add(row(setting));
            Animation show = Style.slide();
            show.set(setting.shows() ? 1 : 0);
            shown.add(show);
        }
    }

    private static SettingRow row(Setting setting) {
        if (setting instanceof SwitchSetting) {
            return new SwitchRow((SwitchSetting) setting);
        }
        if (setting instanceof SliderSetting) {
            return new SliderRow((SliderSetting) setting);
        }
        if (setting instanceof ColorSetting) {
            return new ColorRow((ColorSetting) setting);
        }
        if (setting instanceof TextSetting) {
            return new TextRow((TextSetting) setting);
        }
        if (setting instanceof ChipsSetting) {
            return new ChipsRow((ChipsSetting) setting);
        }
        if (setting instanceof KeySetting) {
            return new KeyRow((KeySetting) setting);
        }
        if (setting instanceof ButtonSetting) {
            return new ButtonRow((ButtonSetting) setting);
        }
        return new PickRow(setting);
    }

    public boolean isEmpty() {
        return rows.isEmpty();
    }

    private double shown(int index) {
        Animation show = shown.get(index);
        show.to(settings.get(index).shows() ? 1 : 0);
        return show.get();
    }

    public double height() {
        double tall = 0;
        for (int i = 0; i < rows.size(); i++) {
            tall += (rows.get(i).height() + GAP) * shown(i);
        }
        return tall;
    }

    public void draw(int x, double y, int width, int mouseX, int mouseY) {
        double before = Fade.get();
        for (int i = 0; i < rows.size(); i++) {
            double t = shown(i);
            if (t <= 0) {
                continue;
            }
            SettingRow row = rows.get(i);
            Fade.set(before * t * t);
            row.draw(x, (int) Math.round(y), width, mouseX, mouseY);
            y += (row.height() + GAP) * t;
        }
        Fade.set(before);
    }

    public double boxedHeight() {
        double tall = 0;
        for (int i = 0; i < rows.size(); i++) {
            tall += (rows.get(i).height() + GAP + 2) * shown(i);
        }
        return tall - 2;
    }

    public void drawBoxed(int x, double y, int width, int mouseX, int mouseY) {
        double before = Fade.get();
        for (int i = 0; i < rows.size(); i++) {
            double t = shown(i);
            if (t <= 0) {
                continue;
            }
            SettingRow row = rows.get(i);
            Fade.set(before * t * t);
            int top = (int) Math.round(y);
            double tall = row.height() + GAP;
            boolean over = mouseX >= x && mouseX < x + width && mouseY >= top && mouseY < top + tall;
            Rects.rounded(x, top, width, tall, Style.ROUND, Fade.color(over ? 0x33FFFFFF : Palette.PANEL));
            row.draw(x + 8, top + GAP / 2, width - 16, mouseX, mouseY);
            y += (tall + 2) * t;
        }
        Fade.set(before);
    }

    public boolean grab(int mouseX, int mouseY) {
        for (int i = 0; i < rows.size(); i++) {
            if (settings.get(i).shows() && rows.get(i).grab(mouseX, mouseY)) {
                return true;
            }
        }
        return false;
    }

    public void release() {
        for (SettingRow row : rows) {
            row.release();
        }
    }

    public void click(int mouseX, int mouseY) {
        boolean[] open = new boolean[rows.size()];
        for (int i = 0; i < open.length; i++) {
            open[i] = settings.get(i).shows();
        }
        for (int i = 0; i < open.length; i++) {
            if (open[i]) {
                rows.get(i).click(mouseX, mouseY);
            }
        }
    }

    public boolean key(char letter, int code) {
        for (SettingRow row : rows) {
            if (row.key(letter, code)) {
                return true;
            }
        }
        return false;
    }

    public void stop() {
        for (SettingRow row : rows) {
            row.stop();
        }
    }
}
