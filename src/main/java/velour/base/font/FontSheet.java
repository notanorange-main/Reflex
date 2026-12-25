/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.font;

import static net.lax1dude.eaglercraft.v1_8.internal.PlatformOpenGL.*;
import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.*;

import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.lax1dude.eaglercraft.v1_8.internal.buffer.IntBuffer;
import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;

/**
 * every letter on 1 picture
 */
public class FontSheet {
    public static final int WIDTH = 512;

    // each letter is drawnn 4 times a lil bit over so the spacing looks right
    public static final int SHIFTS = 4;

    private static final int LETTERS = 256;

    private final FontFile file;
    private final double size;

    // where each one is on the picture + where it goes
    private final int[] x = new int[LETTERS * SHIFTS];
    private final int[] y = new int[LETTERS * SHIFTS];
    private final int[] width = new int[LETTERS];
    private final int[] height = new int[LETTERS];
    private final int[] left = new int[LETTERS];
    private final int[] top = new int[LETTERS];

    private int[] picture;
    private int pictureHeight;
    private int texture = -1;

    //pixels is how tall in real pixels
    public FontSheet(FontFile file, double pixels) {
        this.file = file;
        size = pixels / file.unitsPerEm();

        place();
        for (int letter = 32; letter < LETTERS; letter++) {
            if (width[letter] > 0) {
                draw(letter);
            }
        }
    }

    // finds a spot for every letter, rows like a page
    private void place() {
        int nextX = 0;
        int nextY = 0;
        int tallest = 0;

        for (int letter = 32; letter < LETTERS; letter++) {
            int glyph = file.glyph(letter);
            int[] box = glyph == 0 ? null : file.box(glyph);
            if (box == null) {
                continue;
            }

            // 1 extra pixel around so they dont bleed into each other
            left[letter] = (int) Math.floor(box[0] * size) - 1;
            top[letter] = (int) Math.floor(-box[3] * size) - 1;
            width[letter] = (int) Math.ceil(box[2] * size) + 2 - left[letter];
            height[letter] = (int) Math.ceil(-box[1] * size) + 1 - top[letter];

            for (int shift = 0; shift < SHIFTS; shift++) {
                if (nextX + width[letter] > WIDTH) {
                    nextX = 0;
                    nextY += tallest;
                    tallest = 0;
                }
                x[letter * SHIFTS + shift] = nextX;
                y[letter * SHIFTS + shift] = nextY;
                nextX += width[letter];
                tallest = Math.max(tallest, height[letter]);
            }
        }

        pictureHeight = nextY + tallest;
        picture = new int[WIDTH * pictureHeight];
    }

    private void draw(int letter) {
        for (int shift = 0; shift < SHIFTS; shift++) {
            Raster raster = new Raster(width[letter], height[letter]);
            double over = (double) shift / SHIFTS;
            file.draw(file.glyph(letter), raster, over - left[letter], -top[letter], size);

            int spot = letter * SHIFTS + shift;
            raster.copy(picture, WIDTH, x[spot], y[spot]);
        }
    }

    // sends it to the gpu the 1st time, after that its jst picking it
    public void bind() {
        if (texture != -1) {
            GlStateManager.bindTexture(texture);
            return;
        }

        texture = GlStateManager.generateTexture();
        GlStateManager.bindTexture(texture);

        IntBuffer pixels = EagRuntime.allocateIntBuffer(picture.length);
        pixels.put(picture);
        pixels.flip();
        _wglTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, WIDTH, pictureHeight, 0, GL_RGBA, GL_UNSIGNED_BYTE, pixels);
        EagRuntime.freeIntBuffer(pixels);
        picture = null;

        _wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        _wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        _wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        _wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
    }

    public void delete() {
        if (texture != -1) {
            GlStateManager.deleteTexture(texture);
            texture = -1;
        }
    }

    public int pictureHeight() {
        return pictureHeight;
    }

    //spot is letter * SHIFTS + shift
    public int x(int spot) {
        return x[spot];
    }

    public int y(int spot) {
        return y[spot];
    }

    public int width(int letter) {
        return width[letter];
    }

    public int height(int letter) {
        return height[letter];
    }

    public int left(int letter) {
        return left[letter];
    }

    public int top(int letter) {
        return top[letter];
    }
}
