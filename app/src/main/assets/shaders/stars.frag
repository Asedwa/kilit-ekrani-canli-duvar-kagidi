// Yıldız: göz kırpan gökyüzü ve geçen bir kuyruklu yıldız.
void main() {
    vec2 p = point();
    float across = dot(p - vec2(0.5, 0.45 * tall()), vec2(0.55, 0.83));
    vec3 c = (vec3(0.07) + uAccent * 0.10) * exp(-across * across * 14.0);
    for (int i = 0; i < 3; i++) {
        float count = 8.0 + 9.0 * float(i);
        vec2 q = p * count;
        vec2 id = floor(q) + float(i) * 37.0;
        float seed = hash(id);
        if (seed < 0.45) continue;
        vec2 at = 0.2 + 0.6 * vec2(hash(id + 1.7), hash(id + 5.3));
        float blink = 0.55 + 0.45 * sin((1.0 + floor(seed * 3.0)) * uPhase + seed * 90.0);
        float d = length(fract(q) - at) / count;
        float size = (0.0042 - 0.0011 * float(i)) * (0.6 + seed * 0.6);
        vec3 tint = seed > 0.94 ? uAccent : vec3(0.95);
        c += tint * blink * (fill(d - size) + 0.22 * exp(-d * 190.0));
    }
    float t = uPhase / TAU * 3.0 - 0.6;
    vec2 direction = normalize(vec2(-0.8, -0.6));
    vec2 q = p - (vec2(1.05, 0.62 * tall()) + direction * t * 1.3);
    float along = dot(q, -direction);
    float side = length(q + direction * along);
    float inside = step(0.0, t) * step(t, 1.0) * sin(clamp(t, 0.0, 1.0) * 3.14159);
    c += vec3(0.95) * inside * step(0.0, along) * exp(-along * 9.0) * fill(side - 0.0022 * exp(-along * 5.0));
    color = vec4(grain(c), 1.0);
}
