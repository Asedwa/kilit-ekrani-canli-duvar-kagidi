// Yükselti: harita çizgileri.
void main() {
    vec2 p = point() * 1.15;
    float f = sin(p.x * 3.1 + 0.8 * sin(p.y * 2.3 + uPhase)) + sin(p.y * 2.7 - 0.9 * sin(p.x * 2.9 - uPhase));
    f += 0.55 * sin((p.x + p.y) * 4.3 + uPhase) + 0.35 * sin((p.x - p.y) * 6.1 - uPhase);
    float v = f * 4.0;
    float level = floor(v + 0.5);
    float width = fwidth(v);
    float major = mod(level, 4.0) == 0.0 ? 1.0 : 0.0;
    float line = 1.0 - smoothstep(width * (0.7 + major), width * (1.7 + major), abs(v - level));
    vec3 tint = level == 4.0 ? uAccent : vec3(mix(0.30, 0.72, major));
    color = vec4(tint * line * mix(0.45, 1.0, calm()), 1.0);
}
