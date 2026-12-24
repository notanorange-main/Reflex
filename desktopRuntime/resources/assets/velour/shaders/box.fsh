#version 300 es
precision highp float;

in vec2 v_pos;
layout(location = 0) out vec4 output4f;

uniform vec4 u_box;
uniform float u_radius;
uniform float u_thick;
uniform float u_sideways;
uniform float u_scale;
uniform vec4 u_colorA;
uniform vec4 u_colorB;

void main() {
    vec2 size = u_box.zw * 0.5;
    vec2 q = abs(v_pos - u_box.xy - size) - size + u_radius;
    float d = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - u_radius;

    if (u_thick > 0.0) {
        d = abs(d + u_thick * 0.5) - u_thick * 0.5;
    }

    vec2 t = clamp((v_pos - u_box.xy) / max(u_box.zw, 0.0001), 0.0, 1.0);
    vec4 color = mix(u_colorA, u_colorB, u_sideways > 0.5 ? t.x : t.y);
    output4f = vec4(color.rgb, color.a * clamp(0.5 - d * u_scale, 0.0, 1.0));
}
