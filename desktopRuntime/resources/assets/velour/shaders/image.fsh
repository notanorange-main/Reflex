#version 300 es
precision highp float;

in vec2 v_pos;
layout(location = 0) out vec4 output4f;

uniform sampler2D u_image;
uniform vec4 u_box;
uniform vec4 u_part;
uniform float u_radius;
uniform float u_scale;
uniform float u_alpha;

void main() {
    vec2 size = u_box.zw * 0.5;
    vec2 q = abs(v_pos - u_box.xy - size) - size + u_radius;
    float d = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - u_radius;

    vec2 t = clamp((v_pos - u_box.xy) / u_box.zw, 0.001, 0.999);
    vec4 color = texture(u_image, u_part.xy + t * u_part.zw);
    output4f = vec4(color.rgb, color.a * u_alpha * clamp(0.5 - d * u_scale, 0.0, 1.0));
}
