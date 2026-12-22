// Petek: dalgayla yanan altıgenler.
void main() {
    vec2 q = point() * 9.0;
    vec2 s = vec2(1.0, 1.7320508);
    vec2 a = mod(q, s) - s * 0.5;
    vec2 b = mod(q - s * 0.5, s) - s * 0.5;
    vec2 local = dot(a, a) < dot(b, b) ? a : b;
    vec2 id = q - local;
    vec2 m = abs(local);
    float edge = max(dot(m, s * 0.5), m.x) - 0.5;
    float wave = sin(id.x * 0.7 + uPhase) + sin(id.y * 0.55 - uPhase) + sin((id.x - id.y) * 0.45 + 2.0 * uPhase);
    float level = smoothstep(0.2, 2.5, wave) * calmAt(id.y / 9.0);
    vec3 tint = level > 0.72 ? uAccent : vec3(0.85 * level);
    vec3 c = tint * fill((edge + 0.09) / 9.0);
    c = max(c, vec3(0.17) * fill((abs(edge + 0.045) - 0.012) / 9.0));
    color = vec4(c, 1.0);
}
