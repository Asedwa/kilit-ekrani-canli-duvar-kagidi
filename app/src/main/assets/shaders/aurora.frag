// Kutup ışığı: dalgalanan ışık perdeleri.
float curtain(vec2 p, float base, float shift) {
    float x = p.x + 0.06 * sin(p.y * 5.0 + uPhase + shift);
    float edge = base + 0.10 * sin(x * 5.0 + shift + uPhase) + 0.05 * sin(x * 11.0 - shift - uPhase);
    float up = p.y - edge;
    float rays = 0.62 + 0.38 * sin(x * 46.0 + 4.0 * sin(x * 9.0 + shift + uPhase));
    return smoothstep(-0.03, 0.05, up) * exp(-max(up, 0.0) * 3.4) * rays;
}

void main() {
    vec2 p = point();
    float h = tall();
    vec3 c = uAccent * 0.95 * curtain(p, 0.20 * h, 0.0);
    c += mix(uAccent, vec3(1.0), 0.65) * 0.55 * curtain(p, 0.32 * h, 2.4);
    c += uAccent * 0.10 * exp(-p.y * 3.0);
    color = vec4(grain(c * mix(0.5, 1.0, calm())), 1.0);
}
