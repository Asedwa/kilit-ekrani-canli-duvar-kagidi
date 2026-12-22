// İpek: ışık alan kumaş kıvrımları.
void main() {
    vec2 p = turn(0.5) * point();
    float v = p.y * 2.4 + 0.55 * sin(p.x * 3.0 + uPhase) + 0.28 * sin(p.x * 6.0 - p.y * 3.0 - uPhase);
    v += 0.12 * sin(p.x * 11.0 + p.y * 7.0 + uPhase);
    float fold = 0.5 + 0.5 * sin(v * 5.0);
    vec3 c = uAccent * (0.03 + 0.62 * fold * fold * fold);
    c += vec3(0.75) * pow(fold, 22.0) * (0.55 + 0.45 * sin(p.x * 4.0 + uPhase));
    color = vec4(grain(c * mix(0.35, 1.0, calm())), 1.0);
}
