#version 300 es
precision highp float;

in vec2 v_pos;
layout(location = 0) out vec4 output4f;

uniform vec4 u_box;
uniform float u_radius;
uniform float u_blur;
uniform vec4 u_colorA;

void main() {
    vec2 size = u_box.zw * 0.5;
    vec2 q = abs(v_pos - u_box.xy - size) - size + u_radius;
    float d = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - u_radius;

    output4f = vec4(u_colorA.rgb, u_colorA.a * (1.0 - smoothstep(-u_blur, u_blur, d)));
}
