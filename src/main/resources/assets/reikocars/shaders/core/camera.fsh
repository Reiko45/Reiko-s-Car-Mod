#version 150

// What a backup camera sees, as its screen shows it: mirrored, bent by a wide lens, and as good as the camera is.
// The bend is the same as in CameraView.bend, which puts the parking lines over it.

uniform sampler2D Sampler0;
uniform float Mode;  // 1 an old security camera's tube, 2 a color one, 3 one that sees in the dark
uniform float Clock; // seconds
uniform float Warm;  // how far a tube's warmed up
uniform vec2 Size;

in vec2 texCoord0;

out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233)) + fract(Clock * 7.13) * 91.7) * 43758.5453);
}

vec3 seen(vec2 p) {
    vec2 q = p * (0.72 + 0.14 * dot(p, p));
    return texture(Sampler0, vec2(-q.x, q.y) * 0.5 + 0.5).rgb;
}

void main() {
    vec2 p = texCoord0 * 2.0 - 1.0;
    vec2 pixel = floor(texCoord0 * Size);
    float edge = smoothstep(2.3, 0.7, dot(p, p));
    vec3 c;
    if (Mode < 1.5) {
        // It comes on as a line that opens out.
        float open = clamp(Warm * 1.4 - 0.1, 0.015, 1.0);
        p.y /= open;
        if (abs(p.y) > 1.0) {
            fragColor = vec4(0.012, 0.016, 0.015, 1.0);
            return;
        }
        float jitter = (hash(vec2(pixel.y, 3.0)) - 0.5) * 0.006;
        vec3 soft = seen(p + vec2(jitter - 0.012, 0.0)) * 0.3 + seen(p + vec2(jitter, 0.0)) * 0.4 + seen(p + vec2(jitter + 0.012, 0.0)) * 0.3;
        float l = dot(soft, vec3(0.30, 0.59, 0.11));
        l = pow(l, 0.85) * 1.15 + 0.03;
        l *= 0.80 + 0.20 * step(1.0, mod(pixel.y, 3.0));
        float band = fract(texCoord0.y - Clock * 0.17);
        l += 0.07 * smoothstep(0.12, 0.0, abs(band - 0.5));
        l += (hash(pixel) - 0.5) * 0.13;
        l = mix(l, 1.0, clamp(1.0 - Warm * 1.2, 0.0, 1.0));
        c = l * vec3(0.84, 0.98, 0.93);
    } else if (Mode < 2.5) {
        c = seen(p);
        float l = dot(c, vec3(0.30, 0.59, 0.11));
        c = mix(vec3(l), c, 1.12);
        c = (c - 0.5) * 1.06 + 0.52;
        c += (hash(pixel) - 0.5) * 0.02;
    } else {
        c = seen(p);
        float l = dot(c, vec3(0.34, 0.52, 0.14));
        l = pow(clamp(l, 0.0, 1.0), 0.9) * 1.15;
        l += (hash(pixel) - 0.5) * 0.09;
        l *= 0.93 + 0.07 * step(1.0, mod(pixel.y, 2.0));
        c = vec3(l * l * 0.55, l * 1.05 + 0.02, l * l * 0.42);
    }
    fragColor = vec4(clamp(c, 0.0, 1.0) * (0.35 + 0.65 * edge), 1.0);
}
