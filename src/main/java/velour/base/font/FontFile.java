/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.font;

/**
 * reads a .ttf, tables say what they lookklike
 */
public class FontFile {
    private final byte[] data;

    private final int cmap;
    private final int glyf;
    private final int loca;
    private final int hmtx;
    private final int kern;

    // everything in the file is measured in these
    private final int unitsPerEm;
    private final boolean bigLoca;
    private final int wideCount;

    public FontFile(byte[] data) {
        this.data = data;

        int head = table("head");
        unitsPerEm = u16(head + 18);
        bigLoca = u16(head + 50) == 1;
        wideCount = u16(table("hhea") + 34);

        glyf = table("glyf");
        loca = table("loca");
        hmtx = table("hmtx");
        kern = findKern();
        cmap = findCmap();
    }

    public int unitsPerEm() {
        return unitsPerEm;
    }

    // every font numbers letters different
    public int glyph(int letter) {
        int segments = u16(cmap + 6) / 2;
        int ends = cmap + 14;
        int starts = ends + segments * 2 + 2;
        int moves = starts + segments * 2;
        int offsets = moves + segments * 2;

        for (int i = 0; i < segments; i++) {
            if (letter > u16(ends + i * 2)) {
                continue;
            }

            int start = u16(starts + i * 2);
            if (letter < start) {
                return 0;
            }

            int move = u16(moves + i * 2);
            int offset = u16(offsets + i * 2);
            if (offset == 0) {
                return letter + move & 0xFFFF;
            }
            int glyph = u16(offsets + i * 2 + offset + (letter - start) * 2);
            return glyph == 0 ? 0 : glyph + move & 0xFFFF;
        }
        return 0;
    }

    //how far to move after drawing it
    public int advance(int glyph) {
        return u16(hmtx + Math.min(glyph, wideCount - 1) * 4);
    }

    // some letters sit closer like AV
    public int kern(int left, int right) {
        if (kern == -1) {
            return 0;
        }

        long wanted = (long) left << 16 | right;
        int low = 0;
        int high = u16(kern + 6) - 1;
        while (low <= high) {
            int middle = (low + high) / 2;
            int at = kern + 14 + middle * 6;
            long pair = (long) u16(at) << 16 | u16(at + 2);

            if (pair == wanted) {
                return s16(at + 4);
            } else if (pair < wanted) {
                low = middle + 1;
            } else {
                high = middle - 1;
            }
        }
        return 0;
    }

    // left bottom right top, null if theres nothing like a space
    public int[] box(int glyph) {
        int at = outline(glyph);
        return at == -1 ? null : new int[] { s16(at + 2), s16(at + 4), s16(at + 6), s16(at + 8) };
    }

    // y is the line it sits on
    public void draw(int glyph, Raster raster, double x, double y, double size) {
        draw(glyph, raster, size, 0, 0, size, x, y, 0);
    }

    private void draw(int glyph, Raster raster, double a, double b, double c, double d, double x, double y, int deep) {
        int at = outline(glyph);
        if (at == -1 || deep > 5) {
            return;
        }

        int contours = s16(at);
        if (contours >= 0) {
            drawLetter(at + 10, contours, raster, a, b, c, d, x, y);
            return;
        }

        // its made of other letters like e + an accent
        int part = at + 10;
        int flags;
        do {
            flags = u16(part);
            int other = u16(part + 2);
            part += 4;

            double moveX = 0;
            double moveY = 0;
            boolean words = (flags & 1) != 0;
            if ((flags & 2) != 0) {
                moveX = words ? s16(part) : data[part];
                moveY = words ? s16(part + 2) : data[part + 1];
            }
            part += words ? 4 : 2;

            double xx = 1;
            double xy = 0;
            double yx = 0;
            double yy = 1;
            if ((flags & 8) != 0) {
                xx = yy = s16(part) / 16384.0;
                part += 2;
            } else if ((flags & 64) != 0) {
                xx = s16(part) / 16384.0;
                yy = s16(part + 2) / 16384.0;
                part += 4;
            } else if ((flags & 128) != 0) {
                xx = s16(part) / 16384.0;
                xy = s16(part + 2) / 16384.0;
                yx = s16(part + 4) / 16384.0;
                yy = s16(part + 6) / 16384.0;
                part += 8;
            }

            draw(other, raster, xx * a + xy * c, xx * b + xy * d, yx * a + yy * c, yx * b + yy * d,
                    x + moveX * a + moveY * c, y - moveX * b - moveY * d, deep + 1);
        } while ((flags & 32) != 0);
    }

    private void drawLetter(int at, int contours, Raster raster, double a, double b, double c, double d, double x,
            double y) {
        if (contours == 0) {
            return;
        }

        int count = u16(at + contours * 2 - 2) + 1;
        int next = at + contours * 2;
        next += 2 + u16(next);

        //flags 1st, some repeat
        int[] flags = new int[count];
        for (int i = 0; i < count; i++) {
            int flag = data[next++] & 255;
            flags[i] = flag;
            if ((flag & 8) != 0) {
                int repeat = data[next++] & 255;
                while (repeat-- > 0) {
                    flags[++i] = flag;
                }
            }
        }

        // then every x then every y, each is how far from the last 1
        int[] xs = new int[count];
        int[] ys = new int[count];
        next = readSpots(xs, flags, next, 2, 16);
        readSpots(ys, flags, next, 4, 32);

        double[] px = new double[count];
        double[] py = new double[count];
        for (int i = 0; i < count; i++) {
            px[i] = x + xs[i] * a + ys[i] * c;
            py[i] = y - xs[i] * b - ys[i] * d;
        }

        int first = 0;
        for (int i = 0; i < contours; i++) {
            int last = u16(at + i * 2);
            drawLoop(px, py, flags, first, last, raster);
            first = last + 1;
        }
    }

    private int readSpots(int[] out, int[] flags, int next, int small, int same) {
        int value = 0;
        for (int i = 0; i < out.length; i++) {
            if ((flags[i] & small) != 0) {
                int move = data[next++] & 255;
                value += (flags[i] & same) != 0 ? move : -move;
            } else if ((flags[i] & same) == 0) {
                value += s16(next);
                next += 2;
            }
            out[i] = value;
        }
        return next;
    }

    // points are on the line or they bend it, 2 bends in a row have a hidden point in the middle
    private void drawLoop(double[] px, double[] py, int[] flags, int first, int last, Raster raster) {
        int count = last - first + 1;
        if (count < 2) {
            return;
        }

        boolean firstOn = (flags[first] & 1) != 0;
        boolean lastOn = (flags[last] & 1) != 0;
        double startX = firstOn ? px[first] : lastOn ? px[last] : (px[first] + px[last]) / 2;
        double startY = firstOn ? py[first] : lastOn ? py[last] : (py[first] + py[last]) / 2;
        raster.start(startX, startY);

        boolean bent = false;
        double bendX = 0;
        double bendY = 0;
        for (int i = firstOn ? 1 : 0; i < count; i++) {
            double x = px[first + i];
            double y = py[first + i];

            if ((flags[first + i] & 1) != 0) {
                if (bent) {
                    raster.curve(bendX, bendY, x, y);
                } else {
                    raster.line(x, y);
                }
                bent = false;
            } else {
                if (bent) {
                    raster.curve(bendX, bendY, (bendX + x) / 2, (bendY + y) / 2);
                }
                bent = true;
                bendX = x;
                bendY = y;
            }
        }

        //back to the start
        if (bent) {
            raster.curve(bendX, bendY, startX, startY);
        } else {
            raster.line(startX, startY);
        }
    }

    // where the shape is in the file, -1 = none
    private int outline(int glyph) {
        int from = bigLoca ? i32(loca + glyph * 4) : u16(loca + glyph * 2) * 2;
        int to = bigLoca ? i32(loca + glyph * 4 + 4) : u16(loca + glyph * 2 + 2) * 2;
        return from == to ? -1 : glyf + from;
    }

    private int findCmap() {
        int at = table("cmap");
        int count = u16(at + 2);
        for (int i = 0; i < count; i++) {
            int spot = at + i32(at + 8 + i * 8);
            if (u16(spot) == 4) {
                return spot;
            }
        }
        throw new IllegalStateException("This font doesnt say which letter is which");
    }

    private int findKern() {
        int at = find("kern");
        //only the normal kind
        return at != -1 && u16(at) == 0 && u16(at + 2) > 0 && u16(at + 8) == 1 ? at + 4 : -1;
    }

    private int table(String name) {
        int at = find(name);
        if (at == -1) {
            throw new IllegalStateException("This isnt a normal ttf, it has no " + name);
        }
        return at;
    }

    private int find(String name) {
        int count = u16(4);
        for (int i = 0; i < count; i++) {
            int at = 12 + i * 16;
            boolean same = true;
            for (int j = 0; j < 4; j++) {
                same &= data[at + j] == name.charAt(j);
            }
            if (same) {
                return i32(at + 8);
            }
        }
        return -1;
    }

    private int u16(int at) {
        return (data[at] & 255) << 8 | data[at + 1] & 255;
    }

    private int s16(int at) {
        return (short) u16(at);
    }

    private int i32(int at) {
        return u16(at) << 16 | u16(at + 2);
    }
}
