/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.svg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import velour.base.font.Raster;

/**
 * reads a .svg and draws it into a picture
 */
public class SvgFile {
    private final String text;
    private double[] view = { 0, 0, 24, 24 };

    private int width;
    private int height;
    private float[] picture;

    public SvgFile(String text) {
        this.text = text;

        int start = text.indexOf("<svg");
        if (start < 0) {
            throw new IllegalStateException("this isnt a svg");
        }

        Map<String, String> root = parts(text.substring(start + 4, text.indexOf('>', start)));
        if (root.containsKey("viewBox")) {
            view = Look.numbers(root.get("viewBox"));
        } else if (root.containsKey("width") && root.containsKey("height")) {
            view = new double[] { 0, 0, Look.number(root.get("width")), Look.number(root.get("height")) };
        }
    }

    // how wide it is for every 1 tall
    public double shape() {
        return view[2] / view[3];
    }

    // plain makes it all white so u can color it urself
    public int[] draw(int width, int height, boolean plain) {
        this.width = width;
        this.height = height;
        picture = new float[width * height * 4];

        double fit = Math.min(width / view[2], height / view[3]);
        Look look = new Look();
        look.move(fit, 0, 0, fit, (width - view[2] * fit) / 2 - view[0] * fit,
                (height - view[3] * fit) / 2 - view[1] * fit);
        read(look);
        return pixels(plain);
    }

    private void read(Look look) {
        List<Look> looks = new ArrayList<>();
        int at = 0;

        while (true) {
            int open = text.indexOf('<', at);
            if (open < 0) {
                return;
            }
            if (text.startsWith("<!--", open)) {
                at = text.indexOf("-->", open) + 3;
                continue;
            }

            int close = text.indexOf('>', open);
            at = close + 1;
            char first = text.charAt(open + 1);
            if (first == '?' || first == '!') {
                continue;
            }
            if (first == '/') {
                look = looks.remove(looks.size() - 1);
                continue;
            }

            boolean alone = text.charAt(close - 1) == '/';
            int space = open + 1;
            while (space < close && text.charAt(space) > ' ' && text.charAt(space) != '/') {
                space++;
            }
            String name = text.substring(open + 1, space);
            Map<String, String> parts = parts(text.substring(space, alone ? close - 1 : close));

            Look mine = look.copy();
            for (Map.Entry<String, String> part : parts.entrySet()) {
                mine.set(part.getKey(), part.getValue());
            }

            // stuff in these isnt meant to show
            mine.hidden |= name.equals("defs") || name.equals("clipPath") || name.equals("mask")
                    || name.equals("symbol") || name.equals("pattern");

            String path = mine.hidden ? null : path(name, parts);
            if (path != null) {
                paint(path, mine);
            }
            if (!alone) {
                looks.add(look);
                look = mine;
            }
        }
    }

    // every shape can jst be a path
    private static String path(String name, Map<String, String> parts) {
        if (name.equals("path")) {
            return parts.get("d");
        }
        if (name.equals("polyline") || name.equals("polygon")) {
            return "M" + parts.get("points") + (name.equals("polygon") ? "z" : "");
        }
        if (name.equals("line")) {
            return "M" + get(parts, "x1") + " " + get(parts, "y1") + "L" + get(parts, "x2") + " " + get(parts, "y2");
        }

        if (name.equals("circle") || name.equals("ellipse")) {
            double rx = get(parts, name.equals("circle") ? "r" : "rx");
            double ry = get(parts, name.equals("circle") ? "r" : "ry");
            return "M" + (get(parts, "cx") - rx) + " " + get(parts, "cy") + "a" + rx + " " + ry + " 0 1 1 " + rx * 2
                    + " 0a" + rx + " " + ry + " 0 1 1 " + -rx * 2 + " 0z";
        }

        if (name.equals("rect")) {
            double w = get(parts, "width");
            double h = get(parts, "height");
            double rx = Math.min(w / 2, get(parts, parts.containsKey("rx") ? "rx" : "ry"));
            double ry = Math.min(h / 2, get(parts, parts.containsKey("ry") ? "ry" : "rx"));
            String corner = "a" + rx + " " + ry + " 0 0 1 ";
            return "M" + (get(parts, "x") + rx) + " " + get(parts, "y") + "h" + (w - rx * 2) + corner + rx + " " + ry
                    + "v" + (h - ry * 2) + corner + -rx + " " + ry + "h" + (rx * 2 - w) + corner + -rx + " " + -ry
                    + "v" + (ry * 2 - h) + corner + rx + " " + -ry + "z";
        }
        return null;
    }

    private void paint(String path, Look look) {
        double scale = look.scale();
        List<Points> lines = SvgPath.read(path, scale);

        if (look.fill != Look.NONE) {
            fill(lines, look, look.evenOdd, look.fill, look.alpha * look.fillAlpha);
        }
        if (look.stroke != Look.NONE && look.width > 0) {
            Stroke stroke = new Stroke(look.width, look.cap, look.join, scale);
            List<Points> thick = new ArrayList<>();
            for (Points line : lines) {
                stroke.add(line, thick);
            }
            fill(thick, look, false, look.stroke, look.alpha * look.strokeAlpha);
        }
    }

    private void fill(List<Points> lines, Look look, boolean evenOdd, int color, double alpha) {
        Raster raster = new Raster(width, height);
        for (Points line : lines) {
            for (int i = 0; i <= line.count; i++) {
                double x = line.x[i % line.count];
                double y = line.y[i % line.count];
                double px = look.a * x + look.c * y + look.e;
                double py = look.b * x + look.d * y + look.f;
                if (i == 0) {
                    raster.start(px, py);
                } else {
                    raster.line(px, py);
                }
            }
        }

        // goes over whats already there
        float[] cover = raster.cover(evenOdd);
        for (int i = 0; i < cover.length; i++) {
            float a = (float) (cover[i] * alpha);
            if (a > 0) {
                for (int j = 0; j < 3; j++) {
                    float mine = (color >> (16 - j * 8) & 255) * a;
                    picture[i * 4 + j] = mine + picture[i * 4 + j] * (1 - a);
                }
                picture[i * 4 + 3] = a + picture[i * 4 + 3] * (1 - a);
            }
        }
    }

    private int[] pixels(boolean plain) {
        int[] out = new int[width * height];
        for (int i = 0; i < out.length; i++) {
            float a = picture[i * 4 + 3];
            int color = 0xFFFFFF;
            if (!plain && a > 0) {
                int r = Math.min(255, Math.round(picture[i * 4] / a));
                int g = Math.min(255, Math.round(picture[i * 4 + 1] / a));
                int b = Math.min(255, Math.round(picture[i * 4 + 2] / a));
                // backwards cuz thats how opengl reads it
                color = b << 16 | g << 8 | r;
            }
            out[i] = Math.round(a * 255) << 24 | color;
        }
        picture = null;
        return out;
    }

    private static double get(Map<String, String> parts, String name) {
        return parts.containsKey(name) ? Look.number(parts.get(name)) : 0;
    }

    private static Map<String, String> parts(String text) {
        Map<String, String> out = new HashMap<>();
        int at = 0;
        while (true) {
            int equals = text.indexOf('=', at);
            if (equals < 0) {
                return out;
            }

            int start = equals + 1;
            while (start < text.length() && text.charAt(start) <= ' ') {
                start++;
            }
            int end = start < text.length() ? text.indexOf(text.charAt(start), start + 1) : -1;
            if (end < 0) {
                return out;
            }
            out.put(text.substring(at, equals).trim(), text.substring(start + 1, end));
            at = end + 1;
        }
    }
}
