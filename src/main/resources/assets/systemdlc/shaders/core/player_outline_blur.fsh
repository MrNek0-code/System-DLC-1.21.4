#version 330

// 1.21.11 port: uniforms ride as per-vertex params (sprite convention).
// P0 = (dirX, dirY, radius, 0), P1 = (maskSizeX, maskSizeY, 0, 0).

in vec2 vUv;
in vec4 vP0;
in vec4 vP1;

uniform sampler2D MaskSampler;

out vec4 fragColor;

#define Direction (vP0.xy)
#define Radius    (vP0.z)
#define MaskSize  (vP1.xy)

void main() {
    float sigma = max(Radius * 0.3333, 0.5);
    float twoSigmaSq = 2.0 * sigma * sigma;
    float stepSize = Radius * 0.14285714;
    vec2 texel = Direction / MaskSize;

    float sum = texture(MaskSampler, vUv).a;
    float wSum = 1.0;

    for (int i = 1; i <= 7; i++) {
        float d = float(i) * stepSize;
        float w = exp(-(d * d) / twoSigmaSq);
        vec2 off = texel * d;
        sum += (texture(MaskSampler, vUv + off).a + texture(MaskSampler, vUv - off).a) * w;
        wSum += w * 2.0;
    }

    float result = sum / wSum;
    fragColor = vec4(result, result, result, result);
}
