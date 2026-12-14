package __PKG__;

import android.media.audiofx.DynamicsProcessing;
import android.media.audiofx.Visualizer;
import android.os.Build;
import java.util.HashMap;
import java.util.Map;

public class EqEngine {
    static final float[] F = {16,20,25,31.5f,40,50,63,80,100,125,160,200,250,315,400,500,630,800,1000,1250,1600,2000,2500,3150,4000,5000,6300,8000,10000,12500,16000,20000};
    static float[] gains = new float[32];
    static final Map<Integer, DynamicsProcessing> fx = new HashMap<>();
    static String status = "off";
    static String vizStatus = "off";
    interface Sink { void emit(float peak, float rms, float[] bands); }
    static Sink sink;
    static Visualizer viz;
    static float vPeak = -90f, vRms = -90f;

    static synchronized void startViz() {
        if (viz != null) return;
        try {
            Visualizer v = new Visualizer(0);
            v.setEnabled(false);
            v.setCaptureSize(Visualizer.getCaptureSizeRange()[1]);
            v.setDataCaptureListener(new Visualizer.OnDataCaptureListener() {
                public void onWaveFormDataCapture(Visualizer vz, byte[] w, int sr) {
                    int pk = 0; double s = 0;
                    for (byte b : w) { int x = (b & 0xff) - 128; int a = Math.abs(x); if (a > pk) pk = a; s += x * x; }
                    vPeak = pk <= 0 ? -90f : (float) (20 * Math.log10(pk / 128.0));
                    vRms = (float) (10 * Math.log10(s / w.length / 16384.0 + 1e-12));
                }
                public void onFftDataCapture(Visualizer vz, byte[] f, int sr) {
                    float[] out = new float[64];
                    java.util.Arrays.fill(out, -100f);
                    double hz = (sr / 1000.0) / f.length;
                    for (int k = 1; k < f.length / 2; k++) {
                        double fr = k * hz;
                        if (fr < 20 || fr > 20000) continue;
                        int bi = (int) (Math.log(fr / 20) / Math.log(1000) * 64);
                        if (bi > 63) bi = 63;
                        double re = f[2 * k], im = f[2 * k + 1];
                        float db = (float) (20 * Math.log10(Math.hypot(re, im) / 128.0 + 1e-6));
                        if (db > out[bi]) out[bi] = db;
                    }
                    float last = -100f;
                    for (int i = 0; i < 64; i++) { if (out[i] > -99f) last = out[i]; else out[i] = last; }
                    for (int i = 62; i >= 0; i--) { if (out[i] <= -99f) out[i] = out[i + 1]; }
                    Sink s = sink;
                    if (s != null) s.emit(vPeak, vRms, out);
                }
            }, Visualizer.getMaxCaptureRate() / 2, true, true);
            v.setEnabled(true);
            viz = v;
            vizStatus = "ok";
        } catch (Throwable t) {
            viz = null;
            vizStatus = t.getClass().getSimpleName();
        }
    }

    static synchronized void stopViz() {
        if (viz != null) { try { viz.setEnabled(false); viz.release(); } catch (Throwable t) { } viz = null; }
        vizStatus = "off";
    }

    static float cut(int i) {
        return i < 31 ? (float) Math.sqrt(F[i] * F[i + 1]) : 22000f;
    }

    static DynamicsProcessing.Eq makeEq() {
        DynamicsProcessing.Eq eq = new DynamicsProcessing.Eq(true, true, 32);
        for (int i = 0; i < 32; i++) {
            DynamicsProcessing.EqBand b = eq.getBand(i);
            b.setEnabled(true);
            b.setCutoffFrequency(cut(i));
            b.setGain(gains[i]);
        }
        return eq;
    }

    static synchronized void ensure(int session) {
        if (Build.VERSION.SDK_INT < 28) { status = "needs Android 9+"; return; }
        if (fx.containsKey(session)) return;
        try {
            DynamicsProcessing.Config cfg = new DynamicsProcessing.Config.Builder(
                DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION, 2, true, 32, false, 0, false, 0, false).build();
            DynamicsProcessing dp = new DynamicsProcessing(0, session, cfg);
            dp.setPreEqAllChannelsTo(makeEq());
            dp.setEnabled(true);
            fx.put(session, dp);
            status = "ok";
        } catch (Throwable t) {
            status = (session == 0 ? "global " : "session " + session + " ") + t.getClass().getSimpleName();
        }
    }

    static synchronized void release(int session) {
        DynamicsProcessing dp = fx.remove(session);
        if (dp != null) { try { dp.release(); } catch (Throwable t) { } }
    }

    static synchronized void releaseAll() {
        for (DynamicsProcessing dp : fx.values()) { try { dp.release(); } catch (Throwable t) { } }
        fx.clear();
        status = "off";
        stopViz();
    }

    static synchronized void setGains(float[] g) {
        gains = g;
        for (DynamicsProcessing dp : fx.values()) {
            try { dp.setPreEqAllChannelsTo(makeEq()); } catch (Throwable t) { }
        }
    }
}
