#version 300 es
precision highp float;

in vec2 v_pos;
layout(location = 0) out vec4 output4f;

uniform vec4 u_points;
uniform vec2 u_point3;
uniform float u_scale;
uniform vec4 u_colorA;

float edge(vec2 p, vec2 a, vec2 b) {
    vec2 ab = b - a;
    float t = clamp(dot(p - a, ab) / max(dot(ab, ab), 0.0001), 0.0, 1.0);
    return length(p - a - ab * t);
}

float side(vec2 p, vec2 a, vec2 b) {
    return (b.x - a.x) * (p.y - a.y) - (b.y - a.y) * (p.x - a.x);
}

void main() {
    vec2 a = u_points.xy;
    vec2 b = u_points.zw;
    vec2 c = u_point3;

    float d = min(edge(v_pos, a, b), min(edge(v_pos, b, c), edge(v_pos, c, a)));
    float s1 = side(v_pos, a, b);
    float s2 = side(v_pos, b, c);
    float s3 = side(v_pos, c, a);

    if ((s1 >= 0.0 && s2 >= 0.0 && s3 >= 0.0) || (s1 <= 0.0 && s2 <= 0.0 && s3 <= 0.0)) {
        d = -d;
    }

    output4f = vec4(u_colorA.rgb, u_colorA.a * clamp(0.5 - d * u_scale, 0.0, 1.0));
}
