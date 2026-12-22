#version 300 es
// Fotoğraf: uMotion 0 = yakınlaşma, 1 = noktalardan belirme. uProgress 1 iken fotoğrafın kendisi.
precision highp float;
uniform sampler2D uPhoto;
uniform float uProgress;
uniform int uMotion;
uniform vec2 uSize;
out vec4 color;

// Bitmap'in ilk satırı üsttedir.
vec3 photo(vec2 uv) {
    return texture(uPhoto, vec2(uv.x, 1.0 - uv.y)).rgb;
}

void main() {
    vec2 uv = gl_FragCoord.xy / uSize;
    if (uProgress >= 1.0) {
        color = vec4(photo(uv), 1.0);
        return;
    }
    if (uMotion == 0) {
        float zoom = mix(1.12, 1.0, uProgress);
        color = vec4(photo((uv - 0.5) / zoom + 0.5) * mix(0.45, 1.0, uProgress), 1.0);
        return;
    }
    float cell = uSize.x / 40.0;
    vec2 local = fract(gl_FragCoord.xy / cell) - 0.5;
    vec2 center = (floor(gl_FragCoord.xy / cell) + 0.5) * cell / uSize;
    vec3 tone = photo(center);
    float light = dot(tone, vec3(0.299, 0.587, 0.114));
    // Dalga alttan yukarı ilerler; her nokta büyüyüp yerini fotoğrafa bırakır.
    float local01 = clamp(uProgress * 1.6 - center.y * 0.6, 0.0, 1.0);
    float radius = mix(0.05 + 0.16 * light, 0.78, local01);
    float edge = 1.0 / cell;
    float dot = 1.0 - smoothstep(radius - edge, radius + edge, length(local));
    color = vec4(mix(tone, photo(uv), smoothstep(0.35, 1.0, local01)) * dot, 1.0);
}
