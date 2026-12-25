/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.hudeditor;

import velour.base.motion.Animation;
import velour.v2.theme.Style;

public class Snap {
    private static final int NEAR = 4;
    private static final int EDGE = 2;

    private final Animation show = Style.slide();
    private int wanted;
    private int size;
    private int room;

    private int best;
    private int closest;
    private int line;

    public void start(int wanted, int size, int room) {
        this.wanted = Math.max(0, Math.min(wanted, room - size));
        this.size = size;
        this.room = room;
        best = this.wanted;
        closest = NEAR + 1;

        check(EDGE, EDGE);
        check(room - EDGE - size, room - EDGE);
        check((room - size) / 2, room / 2);
    }

    public void add(int start, int length) {
        int end = start + length;
        check(start, start);
        check(end - size, end);
        check(start + (length - size) / 2, start + length / 2);
    }

    private void check(int spot, int at) {
        int away = Math.abs(spot - wanted);
        if (away < closest) {
            closest = away;
            best = spot;
            line = at;
        }
    }

    public int get() {
        return Math.max(0, Math.min(best, room - size));
    }

    public int line() {
        return line;
    }

    public double show(boolean dragging) {
        show.to(dragging && closest <= NEAR ? 1 : 0);
        return show.get();
    }
}
