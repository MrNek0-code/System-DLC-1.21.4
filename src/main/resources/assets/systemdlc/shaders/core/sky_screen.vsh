#version 330

// Sky screen-space vertex shader (1.21.11 port): matrix-free NDC quad; all former
// uniform parameters ride as per-vertex attributes P0..P6 (constant across the quad,
// so interpolation is exact).
// P0 = (uCamRight.xyz, uFov)      P1 = (uCamUp.xyz, uTime)     P2 = (uCamForward.xyz, uSpeed)
// P3 = (uColor.rgb / uColor1.rgb, uAlpha)                      P4 = (uResolution.xy, uScale, uIntensity)
// P5 = (uColor2.rgb, unused)      P6 = (uColor3.rgb, unused)

in vec3 Position;
in vec4 P0;
in vec4 P1;
in vec4 P2;
in vec4 P3;
in vec4 P4;
in vec4 P5;
in vec4 P6;

out vec2 vScreen;
out vec3 vCamRight;
out vec3 vCamUp;
out vec3 vCamForward;
out float vFov;
out float vTime;
out float vSpeed;
out vec3 vColor;
out float vAlpha;
out vec2 vResolution;
out float vScale;
out float vIntensity;
out vec3 vColor2;
out vec3 vColor3;

void main() {
    gl_Position = vec4(Position.xy, 1.0, 1.0);
    vScreen = Position.xy;
    vCamRight = P0.xyz;   vFov = P0.w;
    vCamUp = P1.xyz;      vTime = P1.w;
    vCamForward = P2.xyz; vSpeed = P2.w;
    vColor = P3.rgb;      vAlpha = P3.a;
    vResolution = P4.xy;  vScale = P4.z; vIntensity = P4.w;
    vColor2 = P5.rgb;
    vColor3 = P6.rgb;
}
