// Işıma: siyah zeminde yavaşça dolaşan iki ışık.

float blob(vec2 p, vec2 center, float size) {
    vec2 d = (p - center) / size;
    return exp(-dot(d, d));
}

void main() {
    vec2 p = gl_FragCoord.xy / uSize.x;
    float h = uSize.y / uSize.x;
    vec2 a = vec2(0.30 + 0.22 * sin(uPhase), h * 0.24 + 0.16 * cos(uPhase));
    vec2 b = vec2(0.78 - 0.18 * cos(uPhase), h * 0.42 + 0.20 * sin(uPhase));
    vec3 light = uAccent * blob(p, a, 0.52) + vec3(0.55) * blob(p, b, 0.34);
    light += uAccent * 0.25 * blob(p, vec2(0.5, 0.0), 0.7);
    color = vec4(grain(light), 1.0);
}
