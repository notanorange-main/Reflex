/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.svg;

import java.util.ArrayList;
import java.util.List;

/**
 * reads the the svg stuff and turns it into points
 */
public class SvgPath {
    private final String text;
    private final double scale;
    private final List<Points> out = new ArrayList<>();

    private int at = 0;
    private Points line;
    private double x;
    private double y;

    // scale is how many pixels 1 is, bigger = more points so its still smooth
    private SvgPath(String text, double scale) {
        this.text = text;
        this.scale = scale;
    }

    public static List<Points> read(String text, double scale) {
        SvgPath path = new SvgPath(text, scale);
        path.run();
        return path.out;
    }

    private void run() {
        char last = ' ';
        double startX = 0;
        double startY = 0;

        // where the last curve was bending to, S and T keep going from it
        double bendX = 0;
        double bendY = 0;

        while (true) {
            skip();
            if (at >= text.length()) {
                return;
            }

            char type = text.charAt(at);
            if (Character.isLetter(type)) {
                at++;
            } else if (last == ' ' || last == 'Z' || last == 'z') {
                return;
            } else {
                // no letter means do the last one again, but after an M its lines
                type = last == 'M' ? 'L' : last == 'm' ? 'l' : last;
            }

            char big = Character.toUpperCase(type);
            // little letters go from where u are, big ones dont
            double fromX = type == big ? 0 : x;
            double fromY = type == big ? 0 : y;
            char before = Character.toUpperCase(last);
            last = type;

            if (big == 'Z') {
                if (line != null) {
                    line.closed = true;
                }
                line = null;
                x = startX;
                y = startY;
                continue;
            }

            if (big == 'M') {
                x = fromX + number();
                y = fromY + number();
                startX = x;
                startY = y;
                line = null;
                begin();
                continue;
            }

            begin();
            if (big == 'L') {
                x = fromX + number();
                y = fromY + number();
                line.add(x, y);
            } else if (big == 'H') {
                x = fromX + number();
                line.add(x, y);
            } else if (big == 'V') {
                y = fromY + number();
                line.add(x, y);
            } else if (big == 'C' || big == 'S') {
                boolean smooth = before == 'C' || before == 'S';
                double ax = big == 'C' ? fromX + number() : smooth ? 2 * x - bendX : x;
                double ay = big == 'C' ? fromY + number() : smooth ? 2 * y - bendY : y;
                bendX = fromX + number();
                bendY = fromY + number();
                curve(ax, ay, bendX, bendY, fromX + number(), fromY + number());
            } else if (big == 'Q' || big == 'T') {
                boolean smooth = before == 'Q' || before == 'T';
                bendX = big == 'Q' ? fromX + number() : smooth ? 2 * x - bendX : x;
                bendY = big == 'Q' ? fromY + number() : smooth ? 2 * y - bendY : y;
                double toX = fromX + number();
                double toY = fromY + number();

                // same curve jst written the C way
                curve(x + (bendX - x) * 2 / 3, y + (bendY - y) * 2 / 3, toX + (bendX - toX) * 2 / 3,
                        toY + (bendY - toY) * 2 / 3, toX, toY);
            } else if (big == 'A') {
                double rx = Math.abs(number());
                double ry = Math.abs(number());
                double turn = Math.toRadians(number());
                boolean large = flag();
                boolean sweep = flag();
                arc(rx, ry, turn, large, sweep, fromX + number(), fromY + number());
            } else {
                return;
            }
        }
    }

    private void begin() {
        if (line == null) {
            line = new Points();
            line.add(x, y);
            out.add(line);
        }
    }

    private void curve(double ax, double ay, double bx, double by, double toX, double toY) {
        double fromX = x;
        double fromY = y;
        double bend = Math.abs(fromX - 2 * ax + bx) + Math.abs(fromY - 2 * ay + by) + Math.abs(ax - 2 * bx + toX)
                + Math.abs(ay - 2 * by + toY);
        int steps = 1 + (int) Math.min(100, Math.sqrt(bend * scale * 20));

        for (int i = 1; i <= steps; i++) {
            double t = (double) i / steps;
            double n = 1 - t;
            line.add(n * n * n * fromX + 3 * n * n * t * ax + 3 * n * t * t * bx + t * t * t * toX,
                    n * n * n * fromY + 3 * n * n * t * ay + 3 * n * t * t * by + t * t * t * toY);
        }
        x = toX;
        y = toY;
    }

    // svg only gives u both ends so u gotta find the middle first
    private void arc(double rx, double ry, double turn, boolean large, boolean sweep, double toX, double toY) {
        double cos = Math.cos(turn);
        double sin = Math.sin(turn);
        double halfX = (x - toX) / 2;
        double halfY = (y - toY) / 2;
        double px = cos * halfX + sin * halfY;
        double py = cos * halfY - sin * halfX;

        if (rx == 0 || ry == 0 || px == 0 && py == 0) {
            x = toX;
            y = toY;
            line.add(x, y);
            return;
        }

        // too small to reach? make it bigger
        double reach = px * px / (rx * rx) + py * py / (ry * ry);
        if (reach > 1) {
            rx *= Math.sqrt(reach);
            ry *= Math.sqrt(reach);
        }

        double under = rx * rx * py * py + ry * ry * px * px;
        double much = Math.sqrt(Math.max(0, rx * rx * ry * ry / under - 1));
        if (large == sweep) {
            much = -much;
        }
        double cx = much * rx * py / ry;
        double cy = -much * ry * px / rx;
        double middleX = cos * cx - sin * cy + (x + toX) / 2;
        double middleY = sin * cx + cos * cy + (y + toY) / 2;

        double start = Math.atan2((py - cy) / ry, (px - cx) / rx);
        double around = Math.atan2((-py - cy) / ry, (-px - cx) / rx) - start;
        if (sweep && around < 0) {
            around += Math.PI * 2;
        } else if (!sweep && around > 0) {
            around -= Math.PI * 2;
        }

        int steps = 1 + (int) Math.min(200, Math.abs(around) * Math.sqrt(Math.max(rx, ry) * scale * 6));
        for (int i = 1; i < steps; i++) {
            double angle = start + around * i / steps;
            double ex = rx * Math.cos(angle);
            double ey = ry * Math.sin(angle);
            line.add(middleX + cos * ex - sin * ey, middleY + sin * ex + cos * ey);
        }
        x = toX;
        y = toY;
        line.add(x, y);
    }

    private void skip() {
        while (at < text.length() && (text.charAt(at) <= ' ' || text.charAt(at) == ',')) {
            at++;
        }
    }

    // always 1 letter, some icons smush them together like 01
    private boolean flag() {
        skip();
        return at < text.length() && text.charAt(at++) == '1';
    }

    private double number() {
        skip();
        int start = at;
        boolean dot = false;
        while (at < text.length()) {
            char c = text.charAt(at);
            boolean sign = c == '-' || c == '+';
            boolean power = at > start && (text.charAt(at - 1) == 'e' || text.charAt(at - 1) == 'E');

            if (sign && at > start && !power || c == '.' && dot
                    || !sign && c != '.' && c != 'e' && c != 'E' && (c < '0' || c > '9')) {
                break;
            }
            dot |= c == '.';
            at++;
        }

        if (at == start) {
            // broken file so stoop
            at = text.length();
            return 0;
        }
        return Double.parseDouble(text.substring(start, at));
    }
}
