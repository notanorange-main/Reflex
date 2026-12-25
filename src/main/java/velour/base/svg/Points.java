/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.svg;

/**
 * jst a list of points
 */
public class Points {
    public double[] x = new double[32];
    public double[] y = new double[32];
    public int count = 0;
    public boolean closed = false;

    public void add(double px, double py) {
        // same spot twice breaks the outline stuff
        if (count > 0 && Math.abs(px - x[count - 1]) < 1.0E-6 && Math.abs(py - y[count - 1]) < 1.0E-6) {
            return;
        }

        if (count == x.length) {
            double[] biggerX = new double[count * 2];
            double[] biggerY = new double[count * 2];
            System.arraycopy(x, 0, biggerX, 0, count);
            System.arraycopy(y, 0, biggerY, 0, count);
            x = biggerX;
            y = biggerY;
        }
        x[count] = px;
        y[count++] = py;
    }

    public Points backwards() {
        Points out = new Points();
        out.closed = closed;
        for (int i = count - 1; i >= 0; i--) {
            out.add(x[i], y[i]);
        }
        return out;
    }
}
