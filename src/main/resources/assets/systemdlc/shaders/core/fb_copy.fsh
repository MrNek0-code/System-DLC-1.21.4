#version 330

// 1.21.11 port: plain fullscreen texture copy (Framebuffer.draw replacement for MipmapCapture).

in vec2 vUv;

uniform sampler2D Sampler0;

out vec4 fragColor;

void main() {
    fragColor = texture(Sampler0, vUv);
}
