#version 150

in vec3 Position;
in vec4 Color;
in vec2 UV;

out vec2 vuv;
out vec4 vertexColor;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

void main() {
    vertexColor = Color;
    vuv = UV;
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
}