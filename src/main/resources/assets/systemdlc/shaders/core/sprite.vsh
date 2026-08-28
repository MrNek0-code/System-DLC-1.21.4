#version 330

// Shared sprite vertex shader (1.21.11 port): positions arrive already transformed to
// clip space on the CPU (view * projection), so no matrices here. Former uniforms ride
// as per-vertex attributes P0..P5, constant across each quad => exact interpolation.
// Unused ins/varyings are stripped by the linker for pipelines that feed fewer params.

in vec3 Position;
in vec2 UV0;
in vec4 Color;
in vec4 P0;
in vec4 P1;
in vec4 P2;
in vec4 P3;
in vec4 P4;
in vec4 P5;

out vec2 vUv;
out vec4 vColor;
out vec4 vP0;
out vec4 vP1;
out vec4 vP2;
out vec4 vP3;
out vec4 vP4;
out vec4 vP5;

void main() {
    gl_Position = vec4(Position, 1.0);
    vUv = UV0;
    vColor = Color;
    vP0 = P0; vP1 = P1; vP2 = P2; vP3 = P3; vP4 = P4; vP5 = P5;
}
