/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package net.lax1dude.eaglercraft.v1_8.internal;

/**
 * plays songs off ur pc only the web version has it
 */
public class PlatformMusic {
    public static native boolean supported();

    // gets the songs u added b4, call it once
    public static native void load();

    // opens the file picker
    public static native void add();

    public static native void remove(int index);

    public static native int count();

    // which song its on
    public static native int index();

    // the file name without the .mp3
    public static native String name(int index);

    public static native void play(int index);

    public static native boolean playing();

    public static native void pause(boolean paused);

    public static native void seek(double seconds);

    public static native double time();

    public static native double length();

    // 0 to 1
    public static native void volume(double volume);

    // true if it cant play this file
    public static native boolean broken();
}
