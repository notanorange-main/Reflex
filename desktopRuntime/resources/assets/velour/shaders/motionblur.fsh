#version 300 es
precision highp float;


in vec2 v_uv;
layout(location = 0) out vec4 output4f;

uniform sampler2D u_world;
uniform vec3 u_spin;
uniform vec2 u_lens;
uniform float u_samples;

vec2 spot(vec3 ray) {
    return ray.xy / -ray.z / u_lens * 0.5 + 0.5;
}

void main() {
    vec3 ray = vec3((v_uv * 2.0 - 1.0) * u_lens, -1.0);
    vec3 turn = cross(u_spin, ray) * 0.5;

    vec2 from = spot(ray - turn);
    vec2 to = spot(ray + turn);

    vec3 total = vec3(0.0);
    float count = 0.0;

    for (float i = 0.5; i < u_samples; i += 1.0) {
        vec2 p = mix(from, to, i / u_samples);

        if (p.x >= 0.0 && p.x <= 1.0 && p.y >= 0.0 && p.y <= 1.0) {
            vec3 color = texture(u_world, p).rgb;
            total += color * color;
            count += 1.0;
        }
    }

    output4f = vec4(count > 0.0 ? sqrt(total / count) : texture(u_world, v_uv).rgb, 1.0);
}
