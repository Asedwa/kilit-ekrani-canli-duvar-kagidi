// Ay: noktalardan bir küre ve üstünde gezen ışık.
void main() {
    float cell = uSize.x / 54.0;
    vec2 local = fract(gl_FragCoord.xy / cell) - 0.5;
    vec2 p = (floor(gl_FragCoord.xy / cell) + 0.5) * cell / uSize.x - vec2(0.5, 0.34 * tall());
    vec2 q = p / 0.38;
    float r2 = dot(q, q);
    vec3 c = vec3(0.0);
    if (r2 < 1.0) {
        vec3 normal = vec3(q, sqrt(1.0 - r2));
        float a = uPhase + 0.95;
        vec3 sun = normalize(vec3(sin(a), 0.35, cos(a)));
        float light = max(dot(normal, sun), 0.0);
        float crater = 0.86 + 0.14 * sin(q.x * 9.0 + 2.0 * sin(q.y * 7.0)) * sin(q.y * 11.0);
        float back = pow(1.0 - normal.z, 2.0) * max(dot(normal, -sun), 0.0);
        float size = 0.07 + 0.40 * sqrt(light) * crater + 0.26 * back;
        vec3 tint = mix(vec3(0.30 + 0.65 * light), uAccent, step(light, 0.02) * smoothstep(0.02, 0.2, back));
        c = tint * fill((length(local) - size) * cell / uSize.x);
    }
    color = vec4(c, 1.0);
}
