package rkr.simplekeyboard.inputmethod.latin;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public class KeyMappingStore {
    private static final String PREFS = "key_mapping_prefs";
    private static final String KEY_JSON = "mappings_json";
    private static final String KEY_SEEDED = "seeded";
    private final SharedPreferences prefs;

    public KeyMappingStore(Context ctx) {
        prefs = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        seedDefaultsIfNeeded();
    }

    private void seedDefaultsIfNeeded() {
        if (!prefs.getBoolean(KEY_SEEDED, false)) {
            Map<String, String> seed = new LinkedHashMap<>();
            seed.put("/s", "seriously 😬");
            seed.put("/j", "(joking 😄)");
            seed.put("/l", "❤️ love you");
            saveAll(seed);
            prefs.edit().putBoolean(KEY_SEEDED, true).apply();
        }
    }

    public synchronized Map<String, String> getAll() {
        String raw = prefs.getString(KEY_JSON, "{}");
        try {
            JSONObject obj = new JSONObject(raw);
            Map<String, String> map = new LinkedHashMap<>();
            Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                String k = it.next();
                map.put(k, obj.optString(k, ""));
            }
            return map;
        } catch (JSONException e) {
            return new LinkedHashMap<>();
        }
    }

    public synchronized String get(String shortcut) {
        if (shortcut == null) return null;
        return getAll().get(shortcut);
    }

    public synchronized void put(String shortcut, String value) {
        if (shortcut == null || value == null) return;
        Map<String, String> all = getAll();
        all.put(shortcut, value);
        saveAll(all);
    }

    public synchronized void remove(String shortcut) {
        Map<String, String> all = getAll();
        all.remove(shortcut);
        saveAll(all);
    }

    private void saveAll(Map<String, String> map) {
        JSONObject obj = new JSONObject();
        for (Map.Entry<String, String> e : map.entrySet()) {
            try {
                obj.put(e.getKey(), e.getValue());
            } catch (JSONException ignored) {}
        }
        prefs.edit().putString(KEY_JSON, obj.toString()).apply();
    }
}
