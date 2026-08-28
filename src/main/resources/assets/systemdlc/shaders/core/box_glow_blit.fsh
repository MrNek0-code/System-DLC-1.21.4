#version 330

uniform sampler2D InSampler;

in vec2 vUv;

out vec4 fragColor;

// Additive blit: цвет blurred линии в mask * intensity.
// Итоговый alpha — исходный alpha blurred семпла (для правильного blendFuncSeparate).
#define Intensity (vP0.x)

void main() {
    vec4 c = texture(InSampler, texCoord);
    fragColor = vec4(c.rgb * Intensity, c.a * Intensity);
}
