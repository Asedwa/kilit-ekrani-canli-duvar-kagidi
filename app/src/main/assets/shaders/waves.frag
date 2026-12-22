// Dalga: birbirinin önünden geçen çizgiler.
float ridge(float x, float i) {
    float middle = (x - 0.5) * 3.0;
    float a = 0.5 + 0.5 * sin(x * 13.0 + i * 1.7 + uPhase);
    float b = 0.5 + 0.5 * sin(x * 21.0 - i * 2.3 - uPhase);
    float c = 0.5 + 0.5 * sin(x * 37.0 + i * 4.1 + 2.0 * uPhase);
    return i * 0.045 + 0.16 * exp(-middle * middle) * (0.55 * a * b + 0.35 * b * c + 0.08);
}

void main() {
    vec2 p = point();
    float nearest = floor(p.y / 0.045);
    vec3 c = vec3(0.0);
    // Alttaki çizgi öndedir; arkasında kalanı gizler.
    for (float j = 4.0; j >= 0.0; j--) {
        float i = nearest - j;
        if (i < 4.0 || i > 28.0) continue;
        float y = ridge(p.x, i);
        float slope = (ridge(p.x + 0.002, i) - y) / 0.002;
        float d = (p.y - y) / sqrt(1.0 + slope * slope);
        float line = fill(abs(d) - 0.0022);
        vec3 tint = i == 12.0 ? uAccent : vec3(0.30 + 0.55 * (1.0 - i / 28.0));
        c = mix(d < 0.0 ? vec3(0.0) : c, tint, line);
        if (d < 0.0) break;
    }
    color = vec4(c, 1.0);
}
