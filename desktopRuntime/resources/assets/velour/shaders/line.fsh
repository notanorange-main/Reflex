#version 300 es
precision highp float;

in vec2 v_pos;
layout(location = 0) out vec4 output4f;

uniform vec4 u_points;
uniform float u_thick;
uniform float u_scale;
uniform vec4 u_colorA;

void main() {
    vec2 a = u_points.xy;
    vec2 ab = u_points.zw - a;

    float t = clamp(dot(v_pos - a, ab) / max(dot(ab, ab), 0.0001), 0.0, 1.0);
    float d = length(v_pos - a - ab * t) - u_thick * 0.5;

    output4f = vec4(u_colorA.rgb, u_colorA.a * clamp(0.5 - d * u_scale, 0.0, 1.0));
}
