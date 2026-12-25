/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.draw;

import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;

/**
 * Everything between push and pop get move then it retursn to it
 */
public class Transform {
    public static void push() {
        GlStateManager.pushMatrix();
    }

    public static void pop() {
        GlStateManager.popMatrix();
    }

    public static void move(double x, double y) {
        GlStateManager.translate((float) x, (float) y, 0.0f);
    }

    //Hrows or shrinks arount a point
    public static void scale(double x, double y, double amount) {
        move(x, y);
        GlStateManager.scale((float) amount, (float) amount, 1.0f);
        move(-x, -y);
    }

    public static void rotate(double x, double y, double degrees) {
        move(x, y);
        GlStateManager.rotate((float) degrees, 0.0f, 0.0f, 1.0f);
        move(-x, -y);
    }
}
