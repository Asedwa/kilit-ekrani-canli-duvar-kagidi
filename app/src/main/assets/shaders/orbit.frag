// Yörünge: eğik halkalarda dolaşan gezegenler.
void main() {
    vec2 p = turn(0.42) * (point() - vec2(0.5, 0.34 * tall()));
    float squash = 0.40;
    vec2 q = vec2(p.x, p.y / squash);
    float r = length(q);
    float scale = length(vec2(q.x, q.y / squash)) / max(r, 1e-4);
    vec3 c = uAccent * (fill(length(p) - 0.045) + 0.35 * exp(-length(p) * 14.0));
    for (int i = 0; i < 5; i++) {
        float n = float(i);
        float radius = 0.13 + 0.085 * n;
        c = max(c, vec3(0.26) * fill(abs(r - radius) / scale - 0.0012));
        float speed = i < 2 ? 2.0 : 1.0;
        float a = speed * uPhase + n * 2.1 + 0.6;
        vec2 at = radius * vec2(cos(a), squash * sin(a));
        c = mix(c, i == 3 ? uAccent : vec3(0.92), fill(length(p - at) - (0.010 + 0.0045 * mod(n * 2.0, 5.0))));
    }
    color = vec4(grain(c), 1.0);
}
