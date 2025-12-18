#version 420 core

layout(std140, binding = 0) uniform RenderUniform {
    vec2 cam_pos;
    vec2 tile_dims;
    vec2 player_pos;
};

layout (location = 0) in vec4 pos_uv;
out vec2 texcoord;

void main() {
    vec2 pos = pos_uv.xy;
    gl_Position = vec4(tile_dims * (pos + player_pos - cam_pos), 0.0, 1.0);
    texcoord = pos_uv.zw;
}
