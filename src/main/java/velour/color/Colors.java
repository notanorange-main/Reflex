/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.color;

import velour.color.type.Blues;
import velour.color.type.Browns;
import velour.color.type.Grays;
import velour.color.type.Greens;
import velour.color.type.Oranges;
import velour.color.type.Pinks;
import velour.color.type.Purples;
import velour.color.type.Reds;
import velour.color.type.Teals;
import velour.color.type.Yellows;
import velour.motion.Numbers;

/**
 *Fading and stuff yk
 */
public class Colors {
    //Everyy color by name ex. Color.type.TURQUOIST
    public interface type extends Reds, Pinks, Oranges, Browns, Yellows, Greens, Teals, Blues, Purples, Grays {}

    //makes a color more transparent
    public static int fade(int color, double amount) {
        int alpha = (int) Math.round((color >>> 24) * Numbers.clamp(amount));
        return alpha << 24 | color & 0xFFFFFF;
    }

    public static int mix(int from, int to, double amount) {
        double t = Numbers.clamp(amount);
        int a = Numbers.between(from >>> 24, to >>> 24, t);
        int r = Numbers.between(from >> 16 & 255, to >> 16 & 255, t);
        int g = Numbers.between(from >> 8 & 255, to >> 8 & 255, t);
        int b = Numbers.between(from & 255, to & 255, t);
        return a << 24 | r << 16 | g << 8 | b;
    }
}
