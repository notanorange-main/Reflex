#version 300 es
precision highp float;

layout(location = 0) in vec2 a_position2f;

uniform vec4 u_area;
uniform vec4 u_right;
uniform vec4 u_down;
uniform vec4 u_start;

out vec2 v_pos;

void main() {
    vec2 corner = vec2(a_position2f.x * 0.5 + 0.5, 0.5 - a_position2f.y * 0.5);
    v_pos = u_area.xy + corner * u_area.zw;
    gl_Position = u_start + u_right * v_pos.x + u_down * v_pos.y;
}
