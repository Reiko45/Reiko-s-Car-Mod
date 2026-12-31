package com.reiko.cars.sound;

/** Takes a sound apart into the notes that are in it, and puts notes together into a sound. (Nothing of the game's in here.) */
final class Waves {
    private Waves() {
    }

    /** Turns {@code re} and {@code im}, whose length is some power of two, from a sound into its notes; or {@code back} again. */
    static void turn(double[] re, double[] im, boolean back) {
        int n = re.length;
        for (int i = 1, j = 0; i < n; i++) {
            int bit = n >> 1;
            for (; (j & bit) != 0; bit >>= 1) {
                j ^= bit;
            }
            j ^= bit;
            if (i < j) {
                double t = re[i];
                re[i] = re[j];
                re[j] = t;
                t = im[i];
                im[i] = im[j];
                im[j] = t;
            }
        }
        double[] cos = new double[n / 2];
        double[] sin = new double[n / 2];
        for (int i = 0; i < n / 2; i++) {
            double turn = (back ? 2.0 : -2.0) * Math.PI * i / n;
            cos[i] = Math.cos(turn);
            sin[i] = Math.sin(turn);
        }
        for (int size = 2; size <= n; size <<= 1) {
            int half = size / 2;
            int step = n / size;
            for (int from = 0; from < n; from += size) {
                for (int k = 0; k < half; k++) {
                    int a = from + k;
                    int b = a + half;
                    double wr = cos[k * step];
                    double wi = sin[k * step];
                    double xr = re[b] * wr - im[b] * wi;
                    double xi = re[b] * wi + im[b] * wr;
                    re[b] = re[a] - xr;
                    im[b] = im[a] - xi;
                    re[a] += xr;
                    im[a] += xi;
                }
            }
        }
        if (back) {
            for (int i = 0; i < n; i++) {
                re[i] /= n;
                im[i] /= n;
            }
        }
    }
}
