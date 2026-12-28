// Fast inner loops for the model kit: a small software rasterizer (previews) and an ambient occlusion baker.
// Built on demand by kit.py: gcc -O3 -march=native -fopenmp -shared -fPIC native.c -o <cache>/native.so -lm
#include <math.h>
#include <stdint.h>
#include <stdlib.h>
#include <string.h>

// Draws triangles. p: n*3*(x, y, w-depth) in pixels; uv: n*3*2 in texels; col: n*3 (shade * tint, 0..1).
// pass 0 draws texels of alpha 255 (cutout) and writes depth; pass 1 blends the part-transparent ones, in order.
void raster(int n, const float *p, const float *uv, const float *col, const uint8_t *tex, int tw, int th,
            float *rgb, float *zbuf, int w, int h, int pass) {
    int bands = 16;
#pragma omp parallel for schedule(dynamic, 1)
    for (int band = 0; band < bands; band++) {
        int by0 = h * band / bands, by1 = h * (band + 1) / bands;
        for (int t = 0; t < n; t++) {
            const float *a = p + t * 9, *b = a + 3, *c = a + 6;
            if (a[2] < 1 || b[2] < 1 || c[2] < 1) continue;
            float minx = fminf(a[0], fminf(b[0], c[0])), maxx = fmaxf(a[0], fmaxf(b[0], c[0]));
            float miny = fminf(a[1], fminf(b[1], c[1])), maxy = fmaxf(a[1], fmaxf(b[1], c[1]));
            int x0 = (int)fmaxf(0, floorf(minx)), x1 = (int)fminf(w - 1, ceilf(maxx));
            int y0 = (int)fmaxf(by0, floorf(miny)), y1 = (int)fminf(by1 - 1, ceilf(maxy));
            if (x0 > x1 || y0 > y1) continue;
            float area = (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0]);
            if (fabsf(area) < 1e-9f) continue;
            float ia = 1.0f / area, ra = 1 / a[2], rb = 1 / b[2], rc = 1 / c[2];
            const float *q = uv + t * 6, *k = col + t * 3;
            for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) {
                float px = x + 0.5f, py = y + 0.5f;
                float wa = ((b[0] - px) * (c[1] - py) - (b[1] - py) * (c[0] - px)) * ia;
                float wb = ((c[0] - px) * (a[1] - py) - (c[1] - py) * (a[0] - px)) * ia;
                float wc = 1 - wa - wb;
                if (wa < -1e-5f || wb < -1e-5f || wc < -1e-5f) continue;
                float iw = wa * ra + wb * rb + wc * rc; // bigger is nearer
                float *z = zbuf + y * w + x;
                if (iw <= *z * (1 + 1e-7f)) continue;
                float u = (wa * q[0] * ra + wb * q[2] * rb + wc * q[4] * rc) / iw;
                float v = (wa * q[1] * ra + wb * q[3] * rb + wc * q[5] * rc) / iw;
                int tx = (int)floorf(u), ty = (int)floorf(v);
                if (tx < 0) tx = 0; if (ty < 0) ty = 0; if (tx >= tw) tx = tw - 1; if (ty >= th) ty = th - 1;
                const uint8_t *s = tex + (ty * tw + tx) * 4;
                if (s[3] < 26) continue;
                float *o = rgb + (y * w + x) * 3;
                if (pass == 0) {
                    if (s[3] < 255) continue;
                    *z = iw;
                    for (int i = 0; i < 3; i++) o[i] = s[i] * k[i];
                } else {
                    if (s[3] == 255) continue;
                    float al = s[3] / 255.0f;
                    for (int i = 0; i < 3; i++) o[i] = o[i] * (1 - al) + s[i] * k[i] * al;
                }
            }
        }
    }
}

// Ambient occlusion: for each of n points (with its normal), the share of rays over its hemisphere that get away.
// Boxes: inv = 3x4 world-to-local matrices, half-open boxes lo..hi in local space; soft falloff with distance.
// Boxes whose texture is cut out carry a mask: mo[b] >= 0 is the offset in mask of its six faces' cut-outs, each
// (ma x mb) texels at res per pixel, in the order -x +x -y +y -z +z with (a, b) the other two axes in order.
typedef struct { float inv[12], lo[3], hi[3]; int mo; int res; } Box;

static int solid(const Box *b, const uint8_t *mask, const float *pt, int face) {
    if (b->mo < 0) return 1;
    int off = b->mo;
    for (int f = 0; f < 6; f++) {
        int ax = f / 2, i = ax == 0 ? 1 : 0, j = ax == 2 ? 1 : 2;
        int ma = (int)ceilf((b->hi[i] - b->lo[i]) * b->res - 1e-3f), mb = (int)ceilf((b->hi[j] - b->lo[j]) * b->res - 1e-3f);
        if (ma < 1) ma = 1; if (mb < 1) mb = 1;
        if (f == face) {
            int a = (int)((pt[i] - b->lo[i]) * b->res), c = (int)((pt[j] - b->lo[j]) * b->res);
            if (a < 0) a = 0; if (c < 0) c = 0; if (a >= ma) a = ma - 1; if (c >= mb) c = mb - 1;
            return mask[off + a * mb + c];
        }
        off += ma * mb;
    }
    return 1;
}

void ao(int n, const float *pts, const float *nrm, int nb, const Box *boxes, const uint8_t *mask, int rays, float reach, float *out) {
    // coarse grid of box lists
    float lo[3] = {1e9f, 1e9f, 1e9f}, hi[3] = {-1e9f, -1e9f, -1e9f};
    float *bb = malloc(sizeof(float) * 6 * (nb + 1));
    for (int b = 0; b < nb; b++) {
        const Box *B = boxes + b;
        // world corners: x = R^T (l - t)
        for (int i = 0; i < 3; i++) { bb[b * 6 + i] = 1e9f; bb[b * 6 + 3 + i] = -1e9f; }
        for (int c = 0; c < 8; c++) {
            float l[3];
            for (int i = 0; i < 3; i++) l[i] = ((c >> i & 1) ? B->hi[i] : B->lo[i]) - B->inv[i * 4 + 3];
            for (int i = 0; i < 3; i++) {
                float x = B->inv[i] * l[0] + B->inv[4 + i] * l[1] + B->inv[8 + i] * l[2];
                if (x < bb[b * 6 + i]) bb[b * 6 + i] = x;
                if (x > bb[b * 6 + 3 + i]) bb[b * 6 + 3 + i] = x;
            }
        }
        for (int i = 0; i < 3; i++) { lo[i] = fminf(lo[i], bb[b * 6 + i]); hi[i] = fmaxf(hi[i], bb[b * 6 + 3 + i]); }
    }
    float cell = 6.0f;
    int g[3];
    for (int i = 0; i < 3; i++) { lo[i] -= reach + 1; hi[i] += reach + 1; g[i] = (int)ceilf((hi[i] - lo[i]) / cell); if (g[i] < 1) g[i] = 1; }
    int cells = g[0] * g[1] * g[2];
    int *start = calloc(cells + 1, sizeof(int)), *items = NULL;
    for (int round = 0; round < 2; round++) {
        int *fill = NULL;
        if (round) {
            for (int i = 0, s = 0; i <= cells; i++) { int k = i < cells ? start[i] : 0; start[i] = s; s += k; }
            items = malloc(sizeof(int) * (start[cells] + 1));
            fill = calloc(cells, sizeof(int));
        }
        for (int b = 0; b < nb; b++) {
            int a0[3], a1[3];
            for (int i = 0; i < 3; i++) {
                a0[i] = (int)((bb[b * 6 + i] - reach - lo[i]) / cell); a1[i] = (int)((bb[b * 6 + 3 + i] + reach - lo[i]) / cell);
                if (a0[i] < 0) a0[i] = 0; if (a1[i] >= g[i]) a1[i] = g[i] - 1;
            }
            for (int x = a0[0]; x <= a1[0]; x++) for (int y = a0[1]; y <= a1[1]; y++) for (int z = a0[2]; z <= a1[2]; z++) {
                int k = (x * g[1] + y) * g[2] + z;
                if (round) items[start[k] + fill[k]++] = b; else start[k]++;
            }
        }
        free(fill);
    }
#pragma omp parallel for schedule(dynamic, 256)
    for (int q = 0; q < n; q++) {
        const float *P = pts + q * 3, *N = nrm + q * 3;
        int k = 0, in = 1;
        for (int i = 0; i < 3; i++) { int c = (int)((P[i] - lo[i]) / cell); if (c < 0 || c >= g[i]) in = 0; k = k * g[i] + c; }
        if (!in) { out[q] = 1; continue; }
        // near boxes, in local space
        float T[3], U[3];
        if (fabsf(N[1]) < 0.9f) { T[0] = N[2]; T[1] = 0; T[2] = -N[0]; } else { T[0] = 0; T[1] = -N[2]; T[2] = N[1]; }
        float tl = sqrtf(T[0] * T[0] + T[1] * T[1] + T[2] * T[2]); for (int i = 0; i < 3; i++) T[i] /= tl;
        U[0] = N[1] * T[2] - N[2] * T[1]; U[1] = N[2] * T[0] - N[0] * T[2]; U[2] = N[0] * T[1] - N[1] * T[0];
        float sum = 0;
        for (int r = 0; r < rays; r++) {
            float u = (r + 0.5f) / rays, ph = r * 2.39996323f;
            float sr = sqrtf(u), cz = sqrtf(1 - u);
            float D[3];
            for (int i = 0; i < 3; i++) D[i] = T[i] * sr * cosf(ph) + U[i] * sr * sinf(ph) + N[i] * cz;
            float best = reach;
            for (int s = start[k]; s < start[k + 1]; s++) {
                const Box *B = boxes + items[s];
                float o[3], d[3];
                for (int i = 0; i < 3; i++) {
                    const float *m = B->inv + i * 4;
                    o[i] = m[0] * P[0] + m[1] * P[1] + m[2] * P[2] + m[3];
                    d[i] = m[0] * D[0] + m[1] * D[1] + m[2] * D[2];
                }
                float t0 = -1e9f, t1 = 1e9f; int f0 = 0, f1 = 0;
                for (int i = 0; i < 3; i++) {
                    if (fabsf(d[i]) < 1e-7f) { if (o[i] < B->lo[i] || o[i] > B->hi[i]) { t0 = 1; t1 = 0; } continue; }
                    float a = (B->lo[i] - o[i]) / d[i], b2 = (B->hi[i] - o[i]) / d[i]; int fa = i * 2, fb = i * 2 + 1;
                    if (a > b2) { float z = a; a = b2; b2 = z; int y = fa; fa = fb; fb = y; }
                    if (a > t0) { t0 = a; f0 = fa; } if (b2 < t1) { t1 = b2; f1 = fb; }
                }
                if (t0 > t1 || t1 < 0.02f) continue;
                float pt[3];
                if (t0 > 0.02f && t0 < best) {
                    for (int i = 0; i < 3; i++) pt[i] = o[i] + d[i] * t0;
                    if (solid(B, mask, pt, f0)) { best = t0; continue; }
                }
                if (t1 < best) {
                    for (int i = 0; i < 3; i++) pt[i] = o[i] + d[i] * t1;
                    if (solid(B, mask, pt, f1)) best = t1;
                }
            }
            sum += best / reach;
        }
        out[q] = sum / rays;
    }
    free(start); free(items); free(bb);
}

// For each point: 1 if any ray over its hemisphere gets clean away (or, with `len`, if the one ray along nrm runs that far).
void escapes(int n, const float *pts, const float *nrm, int nb, const Box *boxes, const uint8_t *mask, int rays, const float *len, uint8_t *out) {
#pragma omp parallel for schedule(dynamic, 32)
    for (int q = 0; q < n; q++) {
        const float *P = pts + q * 3, *N = nrm + q * 3;
        float T[3], U[3];
        if (fabsf(N[1]) < 0.9f) { T[0] = N[2]; T[1] = 0; T[2] = -N[0]; } else { T[0] = 0; T[1] = -N[2]; T[2] = N[1]; }
        float tl = sqrtf(T[0] * T[0] + T[1] * T[1] + T[2] * T[2]); for (int i = 0; i < 3; i++) T[i] /= tl;
        U[0] = N[1] * T[2] - N[2] * T[1]; U[1] = N[2] * T[0] - N[0] * T[2]; U[2] = N[0] * T[1] - N[1] * T[0];
        float far = len ? len[q] : 1e8f;
        out[q] = 0;
        int last = 0;
        for (int r = 0; r < rays && !out[q]; r++) {
            float D[3];
            if (len) { for (int i = 0; i < 3; i++) D[i] = N[i]; }
            else {
                float u = (r + 0.5f) / rays, ph = r * 2.39996323f, sr = sqrtf(u), cz = sqrtf(1 - u);
                for (int i = 0; i < 3; i++) D[i] = T[i] * sr * cosf(ph) + U[i] * sr * sinf(ph) + N[i] * cz;
            }
            int hit = 0;
            for (int s = 0; s < nb && !hit; s++) {
                int bi = (s + last) % nb;
                const Box *B = boxes + bi;
                float o[3], d[3];
                for (int i = 0; i < 3; i++) {
                    const float *m = B->inv + i * 4;
                    o[i] = m[0] * P[0] + m[1] * P[1] + m[2] * P[2] + m[3];
                    d[i] = m[0] * D[0] + m[1] * D[1] + m[2] * D[2];
                }
                float t0 = -1e9f, t1 = 1e9f; int f0 = 0, f1 = 0;
                for (int i = 0; i < 3; i++) {
                    if (fabsf(d[i]) < 1e-7f) { if (o[i] < B->lo[i] || o[i] > B->hi[i]) { t0 = 1; t1 = 0; } continue; }
                    float a = (B->lo[i] - o[i]) / d[i], b2 = (B->hi[i] - o[i]) / d[i]; int fa = i * 2, fb = i * 2 + 1;
                    if (a > b2) { float z = a; a = b2; b2 = z; int y = fa; fa = fb; fb = y; }
                    if (a > t0) { t0 = a; f0 = fa; } if (b2 < t1) { t1 = b2; f1 = fb; }
                }
                if (t0 > t1 || t1 < 0.01f) continue;
                float pt[3];
                if (t0 > 0.01f && t0 < far) {
                    for (int i = 0; i < 3; i++) pt[i] = o[i] + d[i] * t0;
                    if (solid(B, mask, pt, f0)) hit = 1;
                }
                if (!hit && t1 < far) {
                    for (int i = 0; i < 3; i++) pt[i] = o[i] + d[i] * t1;
                    if (solid(B, mask, pt, f1)) hit = 1;
                }
                if (hit) last = bi;
            }
            if (!hit) out[q] = 1;
        }
    }
}
