package com.alan.wintersoldier;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.AlarmClock;
import android.util.Base64;
import android.widget.TextView;
import org.json.JSONArray;
import java.util.ArrayList;

// Receives wintersoldier://alarms?d=<base64url JSON [[hour, minute, label], ...]>
// and creates one Clock alarm for each entry, one after another.
public class MainActivity extends Activity {
    private final ArrayList<int[]> times = new ArrayList<>();
    private final ArrayList<String> labels = new ArrayList<>();
    private int next = 0, made = 0;
    private TextView view;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        view = new TextView(this);
        view.setPadding(48, 96, 48, 48);
        view.setTextSize(18);
        setContentView(view);
        Uri u = getIntent().getData();
        if (u == null || u.getQueryParameter("d") == null) {
            view.setText("Winter Alarms is installed.\n\nOpen Winter Soldier and tap \"Set phone alarms\".");
            return;
        }
        try {
            String raw = new String(Base64.decode(u.getQueryParameter("d"), Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING), "UTF-8");
            JSONArray a = new JSONArray(raw);
            for (int i = 0; i < a.length() && i < 12; i++) {
                JSONArray r = a.getJSONArray(i);
                times.add(new int[] { r.getInt(0), r.getInt(1) });
                labels.add(r.getString(2));
            }
        } catch (Exception e) {
            view.setText("Could not read the alarm list.");
            return;
        }
        view.setText("Setting " + times.size() + " alarms...");
        step();
    }

    private void step() {
        if (next >= times.size()) {
            view.setText("Done. " + made + " alarms added to your Clock app.");
            view.postDelayed(new Runnable() { public void run() { finish(); } }, 1200);
            return;
        }
        Intent i = new Intent(AlarmClock.ACTION_SET_ALARM)
            .putExtra(AlarmClock.EXTRA_HOUR, times.get(next)[0])
            .putExtra(AlarmClock.EXTRA_MINUTES, times.get(next)[1])
            .putExtra(AlarmClock.EXTRA_MESSAGE, labels.get(next))
            .putExtra(AlarmClock.EXTRA_SKIP_UI, true);
        next++;
        try { startActivityForResult(i, 1); } catch (Exception e) { step(); }
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 1) { made++; step(); }
    }
}
