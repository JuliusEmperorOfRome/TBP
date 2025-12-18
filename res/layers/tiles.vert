#version 420 core

layout(std140, binding = 0) uniform RenderUniform {
    vec2 cam_pos;
    vec2 tile_dims;
    vec2 player_pos;
};

layout (location = 0) in vec2 pos;
layout (location = 1) in vec2 uv;

out vec2 texcoord;

void main() {
    gl_Position = vec4(pos - tile_dims * mod(cam_pos, 1.0), 0.0, 1.0);
    texcoord = uv;
}
