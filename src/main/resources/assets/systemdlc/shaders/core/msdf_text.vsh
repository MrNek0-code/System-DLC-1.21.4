#version 330

in vec3 Position;
in vec2 UV0;
// Цвет в вершине, а не в uniform: иначе каждая строка своего цвета — отдельный draw call.
in vec4 Color;

out vec2 texCoord;
out vec4 textColor;

void main() {
    // 1.21.11: координаты уже преобразованы на CPU (в 1.21.4 матрицы здесь были identity).
    gl_Position = vec4(Position, 1.0);
    texCoord = UV0;
    textColor = Color;
}
