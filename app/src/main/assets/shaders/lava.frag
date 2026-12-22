// Lav: birleşip ayrılan damlalar.
void main() {
    vec2 p = point();
    float h = tall();
    float field = 0.0;
    for (int i = 0; i < 6; i++) {
        float n = float(i);
        float way = mod(n, 2.0) * 2.0 - 1.0;
        vec2 at = vec2(0.5 + 0.27 * sin(way * uPhase + n * 2.4), h * (0.30 + 0.21 * sin(uPhase + n * 1.3 + 0.4)));
        float size = 0.085 + 0.022 * mod(n * 3.0, 4.0);
        vec2 d = p - at;
        field += size * size / (dot(d, d) + 1e-4);
    }
    float d = 1.0 - field;
    float inside = smoothstep(fwidth(d), -fwidth(d), d);
    float rim = exp(-max(field - 1.0, 0.0) * 2.2);
    vec3 c = inside * mix(uAccent * 0.22, uAccent, rim);
    c += inside * vec3(0.55) * exp(-max(field - 1.0, 0.0) * 14.0);
    c += (1.0 - inside) * uAccent * 0.20 * field * field;
    color = vec4(grain(c * mix(0.4, 1.0, calm())), 1.0);
}
