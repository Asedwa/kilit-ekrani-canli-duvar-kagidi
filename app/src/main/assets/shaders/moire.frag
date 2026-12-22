// Hare: üst üste binen iki halka takımı.
void main() {
    vec2 p = point() - vec2(0.5, 0.36 * tall());
    vec2 sway = vec2(cos(uPhase + 0.5), sin(uPhase + 0.5)) * 0.055;
    float a = length(p - sway);
    float b = length(p + sway);
    float first = smoothstep(-0.12, 0.12, cos(a * 200.0));
    float second = smoothstep(-0.12, 0.12, cos(b * 200.0));
    float mixed = first * second;
    float r = length(p);
    float fade = smoothstep(0.60, 0.20, r);
    vec3 tint = mix(uAccent, vec3(0.88), smoothstep(0.05, 0.30, r));
    color = vec4(tint * mixed * fade, 1.0);
}
