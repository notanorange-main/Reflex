/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.svg;

/**
 * the color and size stuff of a shape
 */
public class Look {
    public static final int NONE = -1;

    // the main ones, use # for anything else
    private static final String[] NAMES = { "white", "currentColor", "red", "green", "blue", "yellow", "gold", "orange",
            "purple", "gray", "silver" };
    private static final int[] VALUES = { 0xFFFFFF, 0xFFFFFF, 0xFF0000, 0x008000, 0x0000FF, 0xFFFF00, 0xFFD700, 0xFFA500,
            0x800080, 0x808080, 0xC0C0C0 };

    public int fill = 0;
    public int stroke = NONE;
    public double fillAlpha = 1;
    public double strokeAlpha = 1;
    public double alpha = 1;
    public double width = 1;
    public String cap = "butt";
    public String join = "miter";
    public boolean evenOdd = false;
    public boolean hidden = false;

    public double a = 1;
    public double b = 0;
    public double c = 0;
    public double d = 1;
    public double e = 0;
    public double f = 0;

    public Look copy() {
        Look out = new Look();
        out.fill = fill;
        out.stroke = stroke;
        out.fillAlpha = fillAlpha;
        out.strokeAlpha = strokeAlpha;
        out.alpha = alpha;
        out.width = width;
        out.cap = cap;
        out.join = join;
        out.evenOdd = evenOdd;
        out.hidden = hidden;
        out.move(a, b, c, d, e, f);
        return out;
    }

    public void set(String name, String value) {
        if (name.equals("fill")) {
            fill = color(value, fill);
        } else if (name.equals("stroke")) {
            stroke = color(value, stroke);
        } else if (name.equals("fill-opacity")) {
            fillAlpha = number(value);
        } else if (name.equals("stroke-opacity")) {
            strokeAlpha = number(value);
        } else if (name.equals("opacity")) {
            alpha *= number(value);
        } else if (name.equals("stroke-width")) {
            width = number(value);
        } else if (name.equals("stroke-linecap")) {
            cap = value;
        } else if (name.equals("stroke-linejoin")) {
            join = value;
        } else if (name.equals("fill-rule")) {
            evenOdd = value.equals("evenodd");
        } else if (name.equals("display")) {
            hidden |= value.equals("none");
        } else if (name.equals("transform")) {
            transform(value);
        } else if (name.equals("style")) {
            for (String part : value.split(";")) {
                int dots = part.indexOf(':');
                if (dots > 0) {
                    set(part.substring(0, dots).trim(), part.substring(dots + 1).trim());
                }
            }
        }
    }

    private void transform(String text) {
        int at = 0;
        while (true) {
            int open = text.indexOf('(', at);
            int close = text.indexOf(')', at);
            if (open < 0 || close < open) {
                return;
            }

            String type = text.substring(at, open).replace(',', ' ').trim();
            double[] n = numbers(text.substring(open + 1, close));
            at = close + 1;

            if (type.equals("translate")) {
                move(1, 0, 0, 1, get(n, 0, 0), get(n, 1, 0));
            } else if (type.equals("scale")) {
                move(get(n, 0, 1), 0, 0, get(n, 1, get(n, 0, 1)), 0, 0);
            } else if (type.equals("rotate")) {
                double angle = Math.toRadians(get(n, 0, 0));
                double cos = Math.cos(angle);
                double sin = Math.sin(angle);
                move(1, 0, 0, 1, get(n, 1, 0), get(n, 2, 0));
                move(cos, sin, -sin, cos, 0, 0);
                move(1, 0, 0, 1, -get(n, 1, 0), -get(n, 2, 0));
            } else if (type.equals("matrix") && n.length == 6) {
                move(n[0], n[1], n[2], n[3], n[4], n[5]);
            }
        }
    }

    public void move(double a2, double b2, double c2, double d2, double e2, double f2) {
        double oldA = a;
        double oldB = b;
        double oldC = c;
        double oldD = d;
        a = oldA * a2 + oldC * b2;
        b = oldB * a2 + oldD * b2;
        c = oldA * c2 + oldC * d2;
        d = oldB * c2 + oldD * d2;
        e = oldA * e2 + oldC * f2 + e;
        f = oldB * e2 + oldD * f2 + f;
    }

    // how much bigger stuff gets
    public double scale() {
        return Math.sqrt(Math.abs(a * d - b * c));
    }

    private static double get(double[] numbers, int index, double other) {
        return index < numbers.length ? numbers[index] : other;
    }

    public static double[] numbers(String text) {
        String[] parts = text.replace(',', ' ').trim().split("\\s+");
        double[] out = new double[parts.length];
        for (int i = 0; i < parts.length; i++) {
            out[i] = number(parts[i]);
        }
        return out;
    }

    public static double number(String text) {
        int end = text.length();
        while (end > 0 && (text.charAt(end - 1) < '0' || text.charAt(end - 1) > '9') && text.charAt(end - 1) != '.') {
            end--;
        }
        return end == 0 ? 0 : Double.parseDouble(text.substring(0, end).trim());
    }

    private static int color(String text, int now) {
        if (text.equals("none") || text.equals("transparent")) {
            return NONE;
        }
        if (text.equals("inherit")) {
            return now;
        }
        if (text.startsWith("#")) {
            // #abc is short for #aabbcc
            boolean small = text.length() < 7;
            int out = 0;
            for (int i = 0; i < 3; i++) {
                String part = small ? text.substring(i + 1, i + 2) : text.substring(i * 2 + 1, i * 2 + 3);
                out = out << 8 | Integer.parseInt(small ? part + part : part, 16);
            }
            return out;
        }
        if (text.startsWith("rgb") && text.indexOf('%') < 0) {
            double[] n = numbers(text.substring(text.indexOf('(') + 1, text.length() - 1));
            return (int) n[0] << 16 | (int) n[1] << 8 | (int) n[2];
        }
        for (int i = 0; i < NAMES.length; i++) {
            if (text.equals(NAMES[i])) {
                return VALUES[i];
            }
        }
        // idk that one so its black
        return 0;
    }
}
