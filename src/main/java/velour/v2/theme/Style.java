/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.v2.theme;

import velour.base.motion.Animation;
import velour.base.motion.Easing;
import velour.base.motion.Follow;

public class Style {
    public static double PANEL_ROUND = 6;
    public static double ROUND = 3;

    public static double SPEED = 300;

    public static double CHASE = 60;

    public static Animation slide() {
        return new Animation(SPEED, Easing.OUT);
    }

    public static Follow chase() {
        return new Follow(CHASE);
    }
}
