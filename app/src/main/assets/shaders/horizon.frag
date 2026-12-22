// Ufuk: ilerleyen zemin çizgileri ve batan güneş.
void main() {
    vec2 p = point();
    float ground = 0.36 * tall();
    vec3 c;
    if (p.y < ground) {
        float depth = 0.16 / (ground - p.y);
        vec2 q = vec2((p.x - 0.5) * depth * 7.0, depth * 3.0 + 3.0 * uPhase / TAU);
        vec2 width = fwidth(vec2(q.x, depth * 3.0));
        vec2 line = 1.0 - smoothstep(width * 0.8, width * 1.8, abs(fract(q + 0.5) - 0.5));
        line *= 1.0 - smoothstep(0.15, 0.6, width);
        c = vec3(0.62) * max(line.x, line.y) * smoothstep(9.0, 0.6, depth);
        c += uAccent * 0.30 * exp(-(ground - p.y) * 16.0);
    } else {
        vec2 q = p - vec2(0.5, ground + 0.04);
        float gap = smoothstep(-0.02, 0.22, q.y);
        float stripe = smoothstep(gap - 0.04, gap + 0.04, 1.0 - abs(fract(q.y * 26.0 - uPhase / TAU) * 2.0 - 1.0) + gap * 0.9);
        c = uAccent * fill(length(q) - 0.25) * mix(stripe, 1.0, step(0.16, q.y));
        c += uAccent * 0.22 * exp(-(p.y - ground) * 6.0);
    }
    color = vec4(grain(c), 1.0);
}
