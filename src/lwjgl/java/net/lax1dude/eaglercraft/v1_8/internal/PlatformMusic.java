/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package net.lax1dude.eaglercraft.v1_8.internal;

/**
 * the desktop version cant play mp3s so this does nothing
 */
public class PlatformMusic {
    public static boolean supported() {
        return false;
    }

    public static void load() {
    }

    public static void add() {
    }

    public static void remove(int index) {
    }

    public static int count() {
        return 0;
    }

    public static int index() {
        return 0;
    }

    public static String name(int index) {
        return "";
    }

    public static void play(int index) {
    }

    public static boolean playing() {
        return false;
    }

    public static void pause(boolean paused) {
    }

    public static void seek(double seconds) {
    }

    public static double time() {
        return 0;
    }

    public static double length() {
        return 0;
    }

    public static void volume(double volume) {
    }

    public static boolean broken() {
        return false;
    }
}
