/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.hud.impl.cps;

import java.util.ArrayDeque;
import java.util.Deque;

import velour.base.motion.Clock;

public class Clicks {
    private static final Deque<Double> left = new ArrayDeque<Double>();
    private static final Deque<Double> right = new ArrayDeque<Double>();

    public static void add(int button) {
        if (button == 0) {
            left.add(Clock.now());
        } else if (button == 1) {
            right.add(Clock.now());
        }
    }

    public static int left() {
        return count(left);
    }

    public static int right() {
        return count(right);
    }

    private static int count(Deque<Double> clicks) {
        while (!clicks.isEmpty() && Clock.now() - clicks.peek() > 1000) {
            clicks.poll();
        }
        return clicks.size();
    }
}
