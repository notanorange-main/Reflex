/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.theme;

import velour.motion.Animation;
import velour.motion.Easing;
import velour.motion.Follow;

/**
 * hwo round and how fast everything is
 */
public class Style {
    public static double PANEL_ROUND = 3;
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
