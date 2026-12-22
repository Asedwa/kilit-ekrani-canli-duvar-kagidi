// Ağ: birbirine bağlı, yavaşça salınan düğümler.
vec2 node(float n) {
    vec2 at = vec2(fract(n * 0.618 + 0.12), (n + 0.5) / 12.0);
    vec2 sway = vec2(sin(uPhase + n * 1.9), cos(uPhase + n * 2.7));
    return vec2(0.10 + 0.80 * at.x, tall() * (0.06 + 0.56 * at.y)) + 0.045 * sway;
}

float segment(vec2 p, vec2 a, vec2 b) {
    vec2 d = b - a;
    return length(p - a - d * clamp(dot(p - a, d) / dot(d, d), 0.0, 1.0));
}

// Yalnızca var olan düğümler arasında çizgi vardır.
float edge(vec2 p, vec2 a, vec2 b, float last) { return last > 11.0 ? 1.0 : segment(p, a, b); }

void main() {
    vec2 p = point();
    vec3 c = vec3(0.0);
    // Düğümler aşağıdan yukarı sıralıdır; bu piksele yalnızca yakın sıradakiler ulaşabilir.
    float here = (p.y / tall() - 0.06) / 0.56 * 12.0 - 0.5;
    if (here > -1.0 && here < 12.0) {
        float first = max(ceil(here - 3.5), 0.0);
        float last = min(floor(here + 0.6), 11.0);
        vec2 n0 = node(first), n1 = node(first + 1.0), n2 = node(first + 2.0);
        float near = 1.0;
        float dots = 1.0;
        for (float i = first; i <= last; i++) {
            vec2 n3 = node(i + 3.0);
            near = min(near, edge(p, n0, n1, i + 1.0));
            near = min(near, edge(p, n0, n2, i + 2.0));
            near = min(near, edge(p, n0, n3, i + 3.0));
            dots = min(dots, length(p - n0));
            n0 = n1;
            n1 = n2;
            n2 = n3;
        }
        c = mix(vec3(0.30) * fill(near - 0.0010), vec3(0.92), fill(dots - 0.0095));
    }
    float hot = min(length(p - node(4.0)), length(p - node(9.0)));
    c = mix(c, uAccent, fill(hot - 0.017)) + uAccent * 0.30 * exp(-hot * 24.0);
    color = vec4(grain(c), 1.0);
}
