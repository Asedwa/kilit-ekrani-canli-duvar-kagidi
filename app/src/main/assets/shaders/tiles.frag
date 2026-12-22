// Karo: sırayla dönen kareler.
void main() {
    float count = 11.0;
    vec2 q = point() * count;
    vec2 id = floor(q);
    float wave = 0.5 + 0.5 * sin(id.x * 0.55 + id.y * 0.38 - uPhase);
    vec2 local = abs(turn(wave * TAU / 4.0) * (fract(q) - 0.5));
    float size = mix(0.12, 0.31, wave);
    float d = max(local.x, local.y) - size;
    float seed = hash(id);
    vec3 tint = seed > 0.93 ? uAccent : vec3(mix(0.20, 0.88, wave));
    float shape = seed > 0.55 || seed > 0.93 ? fill(d / count) : fill((abs(d + 0.03) - 0.03) / count);
    color = vec4(tint * shape * calmAt((id.y + 0.5) / count), 1.0);
}
