// Mors: ters yönlere kayan kısa ve uzun işaretler.
float lit(float x, float row) { return step(0.42, hash(vec2(mod(x, 24.0), row))); }

void main() {
    vec2 p = point();
    float row = floor(p.y * 18.0);
    float way = mod(row, 2.0) * 2.0 - 1.0;
    float shift = hash(vec2(row, 5.0)) > 0.5 ? 12.0 : 24.0;
    // Her satır 24 hücrede bir tekrarlar; 12 kayan satırlarda ikinci yarı ilkinin aynısıdır.
    float x = p.x * 20.0 + way * shift * uPhase / TAU;
    float id = floor(x);
    float span = shift;
    float here = lit(mod(id, span), row);
    float before = lit(mod(id - 1.0, span), row);
    float after = lit(mod(id + 1.0, span), row);
    vec2 local = vec2(fract(x) - 0.5, (fract(p.y * 18.0) - 0.5) * 20.0 / 18.0);
    float half_ = 0.17;
    local.x -= clamp(local.x, before > 0.5 ? -1.0 : -0.5 + half_ + 0.08, after > 0.5 ? 1.0 : 0.5 - half_ - 0.08);
    float seed = hash(vec2(row, 9.0));
    vec3 tint = seed > 0.80 ? uAccent : vec3(0.22 + 0.66 * seed);
    color = vec4(tint * here * fill((length(local) - half_) / 20.0) * calm(), 1.0);
}
