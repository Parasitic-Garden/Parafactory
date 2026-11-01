#version 150

in vec4 vertexColor;
in vec2 vuv;

out vec4 fragColor;

void main() {
    if (distance(vuv, vec2(0.5, 0.5)) < 0.3) {
        fragColor = vec4(0.5);
    }
    else {
        fragColor = vec4(1, 1, 1, 1);
    }
}