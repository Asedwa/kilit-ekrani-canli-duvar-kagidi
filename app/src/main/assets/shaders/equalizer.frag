// Ekolayzır: noktalardan ses çubukları.
void main() {
    float cell = uSize.x / 21.0;
    vec2 id = floor(gl_FragCoord.xy / cell);
    vec2 local = fract(gl_FragCoord.xy / cell) - 0.5;
    float bottom = floor(uSize.y * 0.10 / cell);
    float n = id.x;
    float wave = 0.42 + 0.24 * sin(n * 0.62 + uPhase) + 0.18 * sin(n * 1.31 - 2.0 * uPhase) + 0.13 * sin(n * 2.17 + 3.0 * uPhase);
    float top = floor(clamp(wave, 0.04, 1.0) * uSize.y * 0.46 / cell);
    float row = id.y - bottom;
    float side = step(1.0, n) * step(n, 19.0) * step(0.0, row);
    vec3 tint = row == top ? uAccent : vec3(row < top ? 0.35 + 0.5 * row / max(top, 1.0) : 0.10 * calm());
    float size = row <= top ? 0.34 : 0.12;
    color = vec4(tint * side * fill((length(local) - size) * cell / uSize.x), 1.0);
}
