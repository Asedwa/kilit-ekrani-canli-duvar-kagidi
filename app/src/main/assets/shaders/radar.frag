// Radar: dönen tarama ve yakaladığı noktalar.
void main() {
    vec2 p = point() - vec2(0.5, 0.34 * tall());
    float r = length(p);
    float inside = fill(r - 0.42);
    // Tarama saat yönünde döner; geride kalan açı büyüdükçe söner.
    float behind = mod(atan(p.y, p.x) + uPhase - 1.1, TAU);
    vec3 c = uAccent * 0.60 * exp(-behind * 1.7) * inside;
    float line = 0.0;
    for (int i = 1; i <= 3; i++) line = max(line, fill(abs(r - 0.14 * float(i)) - 0.0012));
    line = max(line, fill(min(abs(p.x), abs(p.y)) - 0.0008) * inside * 0.6);
    c = max(c, vec3(0.34) * line);
    for (int i = 0; i < 6; i++) {
        float n = float(i);
        float a = n * 2.4 + 0.5;
        vec2 at = (0.09 + 0.055 * n) * vec2(cos(a), sin(a));
        float glow = exp(-mod(a + uPhase - 1.1, TAU) * 0.75);
        c = max(c, vec3(0.95) * glow * fill(length(p - at) - 0.0095));
    }
    c = max(c, vec3(0.95) * fill(r - 0.008));
    color = vec4(grain(c), 1.0);
}
