// Halka: farklı yönlere dönen kesikli çizgiler.

// Uçları yuvarlak yay; açı merkezi 'at', yarı genişliği 'span'.
float arc(vec2 p, float radius, float at, float span, float width, float edge) {
    float angle = mod(atan(p.y, p.x) - at + TAU * 0.5, TAU) - TAU * 0.5;
    float inside = clamp(angle, -span, span) + at;
    float d = length(p - radius * vec2(cos(inside), sin(inside)));
    return 1.0 - smoothstep(width - edge, width + edge, d);
}

void main() {
    vec2 p = (gl_FragCoord.xy - vec2(0.5 * uSize.x, 0.30 * uSize.y)) / uSize.x;
    float edge = 0.75 / uSize.x;
    vec3 c = vec3(0.0);
    c += vec3(0.92) * arc(p, 0.40, 0.6 + uPhase, 0.95, 0.0085, edge);
    c += vec3(0.38) * arc(p, 0.40, 3.4 + uPhase, 1.10, 0.0085, edge);
    c += vec3(0.60) * arc(p, 0.31, 2.2 - uPhase, 1.50, 0.0085, edge);
    c += vec3(0.24) * arc(p, 0.31, 5.2 - uPhase, 0.70, 0.0085, edge);
    c += uAccent * arc(p, 0.22, 1.2 + 2.0 * uPhase, 0.55, 0.0085, edge);
    c += vec3(0.80) * arc(p, 0.22, 4.0 + 2.0 * uPhase, 1.35, 0.0085, edge);
    c += vec3(0.45) * arc(p, 0.13, 3.0 - 2.0 * uPhase, 2.10, 0.0085, edge);
    c += uAccent * (1.0 - smoothstep(0.018 - edge, 0.018 + edge, length(p)));
    color = vec4(c, 1.0);
}
