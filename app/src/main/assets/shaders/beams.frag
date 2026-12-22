// Işın: alttan yükselen ışık huzmeleri.
void main() {
    vec2 p = point() - vec2(0.5, -0.12);
    float a = atan(p.x, p.y);
    float r = length(p);
    float wide = pow(0.5 + 0.5 * sin(a * 9.0 + uPhase), 3.0);
    float thin = pow(0.5 + 0.5 * sin(a * 23.0 - uPhase + 0.8), 6.0);
    float fade = exp(-r * 1.25);
    vec3 c = uAccent * wide * fade * 1.25 + vec3(0.85) * thin * wide * fade * 0.85;
    c += uAccent * 0.55 * exp(-r * 4.5);
    color = vec4(grain(c), 1.0);
}
