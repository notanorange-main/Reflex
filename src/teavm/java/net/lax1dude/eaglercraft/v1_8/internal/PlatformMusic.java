/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package net.lax1dude.eaglercraft.v1_8.internal;

import org.teavm.jso.JSBody;

/**
 * plays songs off ur pc, they get saved in the browser
 */
public class PlatformMusic {
    public static boolean supported() {
        return true;
    }

    @JSBody(script = """
            var music = { list: [], at: 0, audio: new Audio(), db: null, url: null, broken: false, failed: 0 };
            window.reflexMusic = music;

            music.store = function() {
                return music.db.transaction("songs", "readwrite").objectStore("songs");
            };

            // jst puts it in, doesnt start it
            music.ready = function(index) {
                music.audio.pause();
                if (music.url) {
                    URL.revokeObjectURL(music.url);
                    music.url = null;
                }
                music.broken = false;
                if (music.list.length === 0) {
                    music.at = 0;
                    music.audio.removeAttribute("src");
                    music.audio.load();
                    return;
                }
                music.at = (index + music.list.length) % music.list.length;
                music.url = URL.createObjectURL(music.list[music.at].file);
                music.audio.src = music.url;
            };

            music.start = function() {
                var going = music.audio.play();
                if (going) {
                    going["catch"](function() {});
                }
            };

            music.audio.onplaying = function() {
                music.failed = 0;
            };
            music.audio.onended = function() {
                music.ready(music.at + 1);
                music.start();
            };
            music.audio.onerror = function() {
                if (!music.url) {
                    return;
                }
                music.broken = true;
                music.failed++;
                if (music.failed < music.list.length) {
                    music.ready(music.at + 1);
                    music.start();
                }
            };

            var open;
            try {
                open = indexedDB.open("reflex_music", 1);
            } catch (e) {
                return;
            }
            open.onupgradeneeded = function() {
                open.result.createObjectStore("songs", { keyPath: "id", autoIncrement: true });
            };
            open.onsuccess = function() {
                music.db = open.result;
                var all = music.store().getAll();
                all.onsuccess = function() {
                    var first = music.list.length === 0;
                    music.list = all.result.concat(music.list);
                    if (first) {
                        music.ready(0);
                    } else {
                        music.at += all.result.length;
                    }
                };
            };
            """)
    public static native void load();

    @JSBody(script = """
            var music = window.reflexMusic;
            var input = document.createElement("input");
            input.type = "file";
            input.multiple = true;
            input.accept = "audio/*,.mp3,.ogg,.wav,.m4a,.flac";
            input.style.display = "none";
            music.input = input;
            input.onchange = function() {
                var first = music.list.length;
                for (var i = 0; i < input.files.length; i++) {
                    (function(file) {
                        var song = { name: file.name.replace(/\\.[^.]*$/, ""), file: file };
                        music.list.push(song);
                        try {
                            music.store().add({ name: song.name, file: file }).onsuccess = function(e) {
                                song.id = e.target.result;
                                if (music.list.indexOf(song) < 0) {
                                    music.store()["delete"](song.id);
                                }
                            };
                        } catch (e) {
                        }
                    })(input.files[i]);
                }
                input.remove();
                if (first === 0 && music.list.length > 0) {
                    music.ready(0);
                    music.start();
                }
            };
            document.body.appendChild(input);
            input.click();
            """)
    public static native void add();

    @JSBody(params = { "index" }, script = """
            var music = window.reflexMusic;
            var song = music.list[index];
            var on = !music.audio.paused;
            music.list.splice(index, 1);
            if (song.id !== undefined) {
                try {
                    music.store()["delete"](song.id);
                } catch (e) {
                }
            }
            if (index < music.at) {
                music.at--;
            } else if (index === music.at) {
                music.ready(index);
                if (on && music.list.length > 0) {
                    music.start();
                }
            }
            """)
    public static native void remove(int index);

    @JSBody(script = "return window.reflexMusic.list.length;")
    public static native int count();

    @JSBody(script = "return window.reflexMusic.at;")
    public static native int index();

    @JSBody(params = { "index" }, script = """
            var song = window.reflexMusic.list[index];
            return song ? song.name : "";
            """)
    public static native String name(int index);

    @JSBody(params = { "index" }, script = """
            var music = window.reflexMusic;
            music.failed = 0;
            music.ready(index);
            if (music.list.length > 0) {
                music.start();
            }
            """)
    public static native void play(int index);

    @JSBody(script = "return !window.reflexMusic.audio.paused;")
    public static native boolean playing();

    @JSBody(params = { "paused" }, script = """
            var music = window.reflexMusic;
            if (paused) {
                music.audio.pause();
            } else if (music.list.length > 0) {
                music.start();
            }
            """)
    public static native void pause(boolean paused);

    @JSBody(params = { "seconds" }, script = "window.reflexMusic.audio.currentTime = seconds;")
    public static native void seek(double seconds);

    @JSBody(script = "return window.reflexMusic.audio.currentTime || 0;")
    public static native double time();

    @JSBody(script = """
            var length = window.reflexMusic.audio.duration;
            return length && isFinite(length) ? length : 0;
            """)
    public static native double length();

    @JSBody(params = { "volume" }, script = "window.reflexMusic.audio.volume = volume;")
    public static native void volume(double volume);

    @JSBody(script = "return window.reflexMusic.broken;")
    public static native boolean broken();
}
