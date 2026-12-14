package __PKG__;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.ActivityCompat;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "EqNative")
public class EqNativePlugin extends Plugin {

    @Override
    public void load() {
        EqEngine.sink = (peak, rms, bands) -> {
            JSObject o = new JSObject();
            o.put("peak", peak);
            o.put("rms", rms);
            JSArray a = new JSArray();
            for (float b : bands) { try { a.put((double) b); } catch (Exception ex) { } }
            o.put("bands", a);
            notifyListeners("level", o);
        };
    }

    @PluginMethod
    public void enable(PluginCall call) {
        Context c = getContext();
        if (Build.VERSION.SDK_INT >= 23 && getActivity() != null) {
            ActivityCompat.requestPermissions(getActivity(), new String[]{"android.permission.POST_NOTIFICATIONS", "android.permission.RECORD_AUDIO"}, 77);
        }
        EqEngine.startViz();
        Intent i = new Intent(c, EqService.class);
        if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i); else c.startService(i);
        call.resolve();
    }

    @PluginMethod
    public void disable(PluginCall call) {
        getContext().stopService(new Intent(getContext(), EqService.class));
        call.resolve();
    }

    @PluginMethod
    public void setBands(PluginCall call) {
        try {
            JSArray a = call.getArray("gains");
            float[] g = new float[32];
            for (int i = 0; i < 32 && i < a.length(); i++) g[i] = (float) a.getDouble(i);
            EqEngine.setGains(g);
        } catch (Exception e) { }
        call.resolve();
    }

    @PluginMethod
    public void status(PluginCall call) {
        EqEngine.startViz();
        JSObject r = new JSObject();
        r.put("viz", EqEngine.vizStatus);
        r.put("status", EqEngine.status);
        r.put("sessions", EqEngine.fx.size());
        call.resolve(r);
    }
}
