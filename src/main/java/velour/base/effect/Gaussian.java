/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.effect;

import net.lax1dude.eaglercraft.v1_8.opengl.DrawUtils;
import velour.base.gl.ScreenCopy;
import velour.base.gl.Shader;

/**
 * guassion blurrer
 */
public class Gaussian {
    private static final Shader GAUSSIAN = new Shader("screen", "gaussian");

    public static void blur(ScreenCopy copy, int w, int h, double spread) {
        for (int i = 1; i <= 3; i++) {
            pass(spread * i / 2 / w, 0);
            copy.take(w, h);
            pass(0, spread * i / 2 / h);
            copy.take(w, h);
        }
    }

    private static void pass(double stepX, double stepY) {
        GAUSSIAN.use();
        GAUSSIAN.set("u_step", stepX, stepY);
        DrawUtils.drawStandardQuad2D();
    }
}
