#version 300 es
precision highp float;


in vec2 v_uv;
layout(location = 0) out vec4 output4f;

uniform sampler2D u_image;
uniform vec2 u_soft;
uniform float u_alpha;
uniform float u_dark;

void main() {
    vec3 total = texture(u_image, v_uv).rgb * 4.0;

    total += texture(u_image, v_uv + vec2(u_soft.x, 0.0)).rgb * 2.0;
    total += texture(u_image, v_uv - vec2(u_soft.x, 0.0)).rgb * 2.0;
    total += texture(u_image, v_uv + vec2(0.0, u_soft.y)).rgb * 2.0;
    total += texture(u_image, v_uv - vec2(0.0, u_soft.y)).rgb * 2.0;
    total += texture(u_image, v_uv + u_soft).rgb;
    total += texture(u_image, v_uv - u_soft).rgb;
    total += texture(u_image, v_uv + vec2(u_soft.x, -u_soft.y)).rgb;
    total += texture(u_image, v_uv + vec2(-u_soft.x, u_soft.y)).rgb;

    float dark = u_dark * mix(0.8157, 0.7529, v_uv.y);
    output4f = vec4(mix(total / 16.0, vec3(0.0627), dark), u_alpha);
}
