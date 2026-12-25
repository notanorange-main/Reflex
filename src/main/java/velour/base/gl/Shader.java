/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.gl;

import static net.lax1dude.eaglercraft.v1_8.internal.PlatformOpenGL.*;
import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.*;

import java.util.HashMap;
import java.util.Map;

import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.lax1dude.eaglercraft.v1_8.internal.IProgramGL;
import net.lax1dude.eaglercraft.v1_8.internal.IShaderGL;
import net.lax1dude.eaglercraft.v1_8.internal.IUniformGL;
import net.lax1dude.eaglercraft.v1_8.opengl.EaglercraftGPU;

/**
 * loads shader file
 */
public class Shader {
    private static final String FOLDER = "/assets/velour/shaders/";

    private final String vertexFile;
    private final String name;
    private final Map<String, IUniformGL> uniforms = new HashMap<String, IUniformGL>();
    private IProgramGL program;

    public Shader(String name) {
        this("shape", name);
    }

    public Shader(String vertexFile, String name) {
        this.vertexFile = vertexFile;
        this.name = name;
    }

    //call b4 set()
    public void use() {
        if (program == null) {
            load();
        }
        EaglercraftGPU.bindGLShaderProgram(program);
    }

    public void set(String uniform, double x) {
        _wglUniform1f(find(uniform), (float) x);
    }

    public void set(String uniform, double x, double y) {
        _wglUniform2f(find(uniform), (float) x, (float) y);
    }

    public void set(String uniform, double x, double y, double z) {
        _wglUniform3f(find(uniform), (float) x, (float) y, (float) z);
    }

    public void set(String uniform, double x, double y, double z, double w) {
        _wglUniform4f(find(uniform), (float) x, (float) y, (float) z, (float) w);
    }

    private IUniformGL find(String uniform) {
        if (!uniforms.containsKey(uniform)) {
            uniforms.put(uniform, _wglGetUniformLocation(program, uniform));
        }
        return uniforms.get(uniform);
    }

    private void load() {
        IShaderGL vertex = compile(GL_VERTEX_SHADER, vertexFile + ".vsh");
        IShaderGL fragment = compile(GL_FRAGMENT_SHADER, name + ".fsh");

        program = _wglCreateProgram();
        _wglAttachShader(program, vertex);
        _wglAttachShader(program, fragment);
        _wglLinkProgram(program);
        _wglDetachShader(program, vertex);
        _wglDetachShader(program, fragment);
        _wglDeleteShader(vertex);
        _wglDeleteShader(fragment);

        if (_wglGetProgrami(program, GL_LINK_STATUS) != GL_TRUE) {
            throw new IllegalStateException(name + " link: " + _wglGetProgramInfoLog(program));
        }
    }

    private static IShaderGL compile(int type, String file) {
        String code = EagRuntime.getResourceString(FOLDER + file);
        if (code == null) {
            throw new IllegalStateException("cant find " + FOLDER + file + ", is it in the epk?");
        }

        IShaderGL shader = _wglCreateShader(type);
        _wglShaderSource(shader, code);
        _wglCompileShader(shader);

        if (_wglGetShaderi(shader, GL_COMPILE_STATUS) != GL_TRUE) {
            throw new IllegalStateException(file + ": " + _wglGetShaderInfoLog(shader));
        }
        return shader;
    }
}
