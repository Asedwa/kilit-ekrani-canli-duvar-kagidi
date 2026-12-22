// Nokta: dalgalanan yarım ton noktalar.
void main() {
    float cell = uSize.x / 36.0;
    vec2 id = floor(gl_FragCoord.xy / cell);
    vec2 local = fract(gl_FragCoord.xy / cell) - 0.5;
    vec2 p = (id + 0.5) * cell / uSize.x;
    float height = p.y * uSize.x / uSize.y;
    float wave = sin(p.x * 5.0 + uPhase) + sin(p.y * 4.0 - uPhase) + sin((p.x + p.y) * 3.5 + 2.0 * uPhase);
    float level = smoothstep(-1.2, 2.6, wave);
    // Saatin durduğu üst bölge sade kalsın.
    level *= 1.0 - 0.75 * smoothstep(0.52, 0.70, height);
    float radius = mix(0.05, 0.40, level);
    float edge = 1.0 / cell;
    float dot = 1.0 - smoothstep(radius - edge, radius + edge, length(local));
    vec3 tint = level > 0.93 ? uAccent : vec3(mix(0.16, 0.92, level));
    color = vec4(tint * dot, 1.0);
}
