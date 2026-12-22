// Nabız: merkezden yayılan halkalar.
void main() {
    vec2 p = point() - vec2(0.5, 0.33 * tall());
    float r = length(p);
    float v = r / 0.13 - 2.0 * uPhase / TAU;
    float d = abs(fract(v) - 0.5) * 0.13;
    float fade = exp(-r * 2.6);
    vec3 tint = mix(uAccent, vec3(0.92), smoothstep(0.10, 0.34, r));
    vec3 c = tint * fill(d - 0.010 * fade - 0.0008) * fade * 1.25 * smoothstep(0.05, 0.09, r);
    c += uAccent * fill(r - 0.032);
    color = vec4(c, 1.0);
}
