/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.clickgui;

import reflex.client.feature.gui.settings.SettingList;
import reflex.client.feature.module.Module;
import velour.base.motion.Animation;
import velour.v2.theme.Style;
import velour.v2.ui.ModCard;

/**
 * 1 module in the clickgui, its row + all its settings
 */
public class ModEntry {
    public final Module module;
    public final ModCard card;
    public final SettingList settings;
    public boolean open;

    public int toX;
    public int toY;
    public double pushed;

    private final Animation x = Style.slide();
    private final Animation y = Style.slide();
    private final Animation show = Style.slide();
    private boolean here;

    public ModEntry(Module module) {
        this.module = module;
        settings = new SettingList(module.settings);
        card = new ModCard(module.icon, module.name, !settings.isEmpty(), module.enabled, module.starred);
    }

    public void place(int x, int y) {
        toX = x;
        toY = y;
        if (!here && show.get() <= 0.01) {
            this.x.set(x);
            this.y.set(y);
        }
        here = true;
        this.x.to(x);
        this.y.to(y);
        show.to(1);
    }

    public void leave() {
        here = false;
        open = false;
        show.to(0);
    }

    public void forget() {
        here = false;
        show.set(0);
    }

    public double x() {
        return x.get();
    }

    public double y() {
        return y.get() + pushed;
    }

    public double shown() {
        return show.get();
    }

    public boolean moving() {
        return here && (x.moving() || y.moving());
    }

    public double extra() {
        double t = card.unfolded();
        return t <= 0 ? 0 : t * (settings.height() + 2);
    }
}
