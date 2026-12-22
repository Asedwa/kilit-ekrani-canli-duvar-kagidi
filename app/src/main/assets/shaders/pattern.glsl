#version 300 es
// Tüm desenlerin başına eklenir.
// uPhase 0'dan 2pi'ye gider; ilk ve son karenin aynı olması için yalnızca tam sayı katları kullanılmalı.
precision highp float;
uniform float uPhase;
uniform vec2 uSize;
uniform vec3 uAccent;
out vec4 color;
const float TAU = 6.2831853;

// x 0..1, y 0..tall(); sol alt köşe (0, 0).
vec2 point() { return gl_FragCoord.xy / uSize.x; }
float tall() { return uSize.y / uSize.x; }

// Saatin durduğu üst bölgeyi karartır; y, point() ölçüsündedir.
float calmAt(float y) { return 1.0 - 0.75 * smoothstep(0.52, 0.70, y / tall()); }
float calm() { return calmAt(point().y); }

float hash(vec2 p) {
    vec3 q = fract(vec3(p.xyx) * 0.1031);
    q += dot(q, q.yzx + 33.33);
    return fract((q.x + q.y) * q.z);
}

// Koyu geçişlerde renk bantlarını gizleyen ince gren.
vec3 grain(vec3 c) { return max(c + (hash(gl_FragCoord.xy) - 0.5) * 0.022, 0.0); }

// Kenarı bir piksel yumuşatılmış doluluk; d < 0 içerisidir.
float fill(float d) { return clamp(0.5 - d * uSize.x, 0.0, 1.0); }

mat2 turn(float a) { return mat2(cos(a), sin(a), -sin(a), cos(a)); }
