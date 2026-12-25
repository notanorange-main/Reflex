/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.svg;

import java.util.List;

/**
 * makes a line thickKKKKKKKKY
 */
public class Stroke {
    private final double half;
    private final double scale;
    private final String cap;
    private final String join;

    //cap is the ends and join is the corners
    public Stroke(double width, String cap, String join, double scale) {
        this.half = width / 2;
        this.cap = cap;
        this.join = join;
        this.scale = scale;
    }

    public void add(Points line, List<Points> out) {
        boolean closed = line.closed;
        if (closed && line.count > 1 && Math.abs(line.x[0] - line.x[line.count - 1]) < 1.0E-6
                && Math.abs(line.y[0] - line.y[line.count - 1]) < 1.0E-6) {
            line.count--;
        }

        if (line.count < 2) {
            dot(line, out);
            return;
        }

        Points back = line.backwards();
        Points first = new Points();
        side(line, first, closed);

        if (closed) {
            Points second = new Points();
            side(back, second, true);
            out.add(second);
        } else {
            end(line, first);
            side(back, first, false);
            end(back, first);
        }
        out.add(first);
    }

    private void side(Points line, Points out, boolean closed) {
        int count = line.count;
        int lines = closed ? count : count - 1;

        for (int i = 0; i < lines; i++) {
            int next = (i + 1) % count;
            double dx = line.x[next] - line.x[i];
            double dy = line.y[next] - line.y[i];
            double far = Math.sqrt(dx * dx + dy * dy);
            double nx = dy / far * half;
            double ny = -dx / far * half;

            out.add(line.x[i] + nx, line.y[i] + ny);
            out.add(line.x[next] + nx, line.y[next] + ny);

            if (closed || i < lines - 1) {
                int after = (next + 1) % count;
                double dx2 = line.x[after] - line.x[next];
                double dy2 = line.y[after] - line.y[next];
                double far2 = Math.sqrt(dx2 * dx2 + dy2 * dy2);
                corner(line.x[next], line.y[next], nx, ny, dy2 / far2 * half, -dx2 / far2 * half, out);
            }
        }
    }

    // n is where the side was and m is where its going
    private void corner(double x, double y, double nx, double ny, double mx, double my, Points out) {
        double cross = nx * my - ny * mx;
        double dot = (nx * mx + ny * my) / (half * half);

        // inside of the turn, only sharp ones need to go threww the middle
        if (cross <= 0) {
            if (dot < 0.8) {
                out.add(x, y);
            }
            return;
        }

        if (join.equals("round")) {
            round(x, y, nx, ny, Math.atan2(cross, dot * half * half), out);
        } else if (join.equals("miter") && 2 / (1 + dot) <= 16) {
            out.add(x + (nx + mx) / (1 + dot), y + (ny + my) / (1 + dot));
        }
    }

    private void end(Points line, Points out) {
        int last = line.count - 1;
        double dx = line.x[last] - line.x[last - 1];
        double dy = line.y[last] - line.y[last - 1];
        double far = Math.sqrt(dx * dx + dy * dy);
        dx *= half / far;
        dy *= half / far;

        if (cap.equals("round")) {
            round(line.x[last], line.y[last], dy, -dx, Math.PI, out);
        } else if (cap.equals("square")) {
            out.add(line.x[last] + dy + dx, line.y[last] - dx + dy);
            out.add(line.x[last] - dy + dx, line.y[last] + dx + dy);
        }
    }

    private void round(double x, double y, double nx, double ny, double angle, Points out) {
        int steps = 1 + (int) Math.min(100, angle * Math.sqrt(half * scale * 6));
        for (int i = 1; i <= steps; i++) {
            double cos = Math.cos(angle * i / steps);
            double sin = Math.sin(angle * i / steps);
            out.add(x + nx * cos - ny * sin, y + nx * sin + ny * cos);
        }
    }

    // a line that goes nowhere is a dot, icons do this for like the i thing
    private void dot(Points line, List<Points> out) {
        if (line.count == 0 || cap.equals("butt")) {
            return;
        }

        Points dot = new Points();
        double x = line.x[0];
        double y = line.y[0];
        if (cap.equals("round")) {
            round(x, y, half, 0, Math.PI * 2, dot);
        } else {
            dot.add(x - half, y - half);
            dot.add(x + half, y - half);
            dot.add(x + half, y + half);
            dot.add(x - half, y + half);
        }
        out.add(dot);
    }
}
