#version 300 es
precision highp float;

in vec2 v_uv;
layout(location = 0) out vec4 output4f;

uniform sampler2D u_image;
uniform vec2 u_step;

void main() {
    vec3 total = texture(u_image, v_uv).rgb * 0.2270;

    total += texture(u_image, v_uv + u_step * 1.3846).rgb * 0.3162;
    total += texture(u_image, v_uv - u_step * 1.3846).rgb * 0.3162;
    total += texture(u_image, v_uv + u_step * 3.2308).rgb * 0.0703;
    total += texture(u_image, v_uv - u_step * 3.2308).rgb * 0.0703;

    output4f = vec4(total, 1.0);
}
