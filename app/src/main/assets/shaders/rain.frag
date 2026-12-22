// Yağmur: noktalardan süzülen izler.
void main() {
    float cell = uSize.x / 30.0;
    vec2 id = floor(gl_FragCoord.xy / cell);
    vec2 local = fract(gl_FragCoord.xy / cell) - 0.5;
    float rows = uSize.y / cell;
    float seed = hash(vec2(id.x, 7.0));
    float speed = 1.0 + floor(hash(vec2(id.x, 3.0)) * 2.0);
    float behind = fract(id.y / rows + speed * uPhase / TAU + seed);
    float light = exp(-behind * 7.0);
    float head = step(behind, 1.5 / rows);
    vec3 tint = hash(vec2(id.x, 11.0)) > 0.8 ? uAccent : vec3(0.92);
    float d = (length(local) - mix(0.10, 0.34, light)) * cell / uSize.x;
    color = vec4(mix(vec3(0.10), tint, max(light, head)) * fill(d) * mix(0.35, 1.0, calm()), 1.0);
}
