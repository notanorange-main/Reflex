/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.settings;

import velour.v2.ui.Spot;

public abstract class SettingRow {
    protected final Spot spot = new Spot();

    public abstract double height();

    public abstract void draw(int x, int y, int width, int mouseX, int mouseY);

    public abstract void click(int mouseX, int mouseY);

    //true if it used the click
    public boolean grab(int mouseX, int mouseY) {
        return false;
    }

    public void release() {
    }

    public boolean key(char letter, int code) {
        return false;
    }

    public void stop() {
    }
}
