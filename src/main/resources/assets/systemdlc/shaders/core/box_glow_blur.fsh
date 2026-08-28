#version 330

uniform sampler2D InSampler;

in vec2 vUv;

out vec4 fragColor;

// Separable RGBA gaussian, 15-tap. Сохраняем цвет линий, не только alpha.
#define Direction (vec2(vP0.x, vP0.y))
#define Radius (vP0.z)
#define InSize (vec2(vP1.x, vP1.y))

void main() {
    float sigma = max(Radius * 0.3333, 0.5);
    float twoSigmaSq = 2.0 * sigma * sigma;
    float stepSize = Radius * 0.14285714;
    vec2 texel = Direction / InSize;

    vec4 sum = texture(InSampler, texCoord);
    float wSum = 1.0;

    for (int i = 1; i <= 7; i++) {
        float d = float(i) * stepSize;
        float w = exp(-(d * d) / twoSigmaSq);
        vec2 off = texel * d;
        sum += (texture(InSampler, texCoord + off) + texture(InSampler, texCoord - off)) * w;
        wSum += w * 2.0;
    }

    fragColor = sum / wSum;
}
