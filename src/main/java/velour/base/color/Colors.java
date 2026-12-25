/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.color;

import velour.base.color.type.Blues;
import velour.base.color.type.Browns;
import velour.base.color.type.Grays;
import velour.base.color.type.Greens;
import velour.base.color.type.Oranges;
import velour.base.color.type.Pinks;
import velour.base.color.type.Purples;
import velour.base.color.type.Reds;
import velour.base.color.type.Teals;
import velour.base.color.type.Yellows;
import velour.base.motion.Numbers;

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

    public static int hsv(double hue, double saturation, double brightness) {
        int r = channel(hue * 6, saturation, brightness);
        int g = channel(hue * 6 + 4, saturation, brightness);
        int b = channel(hue * 6 + 2, saturation, brightness);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static int channel(double spot, double saturation, double brightness) {
        double pure = Numbers.clamp(Math.abs(spot % 6 - 3) - 1);
        return (int) Math.round(255 * brightness * (1 + saturation * (pure - 1)));
    }

    public static String hex(int color) {
        String text = "#";
        for (int shift = 20; shift >= 0; shift -= 4) {
            text += "0123456789ABCDEF".charAt(color >> shift & 15);
        }
        return text;
    }

    public static int parse(String digits) {
        int value = 0;
        for (int i = 0; i < digits.length(); i++) {
            value = value << 4 | digit(digits.charAt(i));
        }
        return digits.length() == 8 ? value >>> 8 | value << 24 : 0xFF000000 | value;
    }

    public static int digit(char letter) {
        int small = "0123456789abcdef".indexOf(letter);
        return small >= 0 ? small : "0123456789ABCDEF".indexOf(letter);
    }
}
