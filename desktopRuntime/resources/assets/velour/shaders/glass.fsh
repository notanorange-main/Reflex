#version 300 es
precision highp float;


in vec2 v_pos;
layout(location = 0) out vec4 output4f;

uniform sampler2D u_image;
uniform vec2 u_screen;
uniform vec4 u_box;
uniform float u_radius;
uniform float u_scale;
uniform float u_dark;
uniform float u_alpha;

void main() {
    vec2 size = u_box.zw * 0.5;
    vec2 q = abs(v_pos - u_box.xy - size) - size + u_radius;
    float d = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - u_radius;

    vec3 behind = texture(u_image, gl_FragCoord.xy / u_screen).rgb;
    output4f = vec4(behind * (1.0 - u_dark), u_alpha * clamp(0.5 - d * u_scale, 0.0, 1.0));
}
