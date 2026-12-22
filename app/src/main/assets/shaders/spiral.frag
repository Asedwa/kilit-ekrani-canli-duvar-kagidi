// Sarmal: içten dışa açılan nokta kolları.
void main() {
    vec2 p = point() - vec2(0.5, 0.35 * tall());
    float r = length(p);
    float depth = log(max(r, 1e-3));
    vec2 q = vec2(atan(p.y, p.x) * 24.0 / TAU + depth * 3.4, depth * 3.9 - 2.0 * uPhase / TAU);
    vec2 local = fract(q) - 0.5;
    float arm = mod(floor(q.x), 6.0);
    // Bir hücrenin ekrandaki boyu merkezden uzaklaştıkça büyür.
    float cell = r * TAU / 24.0;
    float size = 0.13 + 0.17 * smoothstep(0.04, 0.42, r);
    vec3 tint = arm == 0.0 ? uAccent : vec3(0.88 - 0.13 * arm);
    float fade = smoothstep(0.03, 0.09, r) * smoothstep(0.62, 0.36, r);
    color = vec4(tint * fill((length(local) - size) * cell) * fade, 1.0);
}
