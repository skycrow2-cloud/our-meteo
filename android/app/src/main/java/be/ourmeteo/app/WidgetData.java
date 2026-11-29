package be.ourmeteo.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

/** Lieu suivi par le widget + dernière météo connue (Open-Meteo). */
final class WidgetData {
    private static final String PREFS = "widget";

    static final class Weather {
        int temp, max, min, code, rain;
        boolean day;
        long time;
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** @return true si le lieu a changé. */
    static boolean savePlace(Context c, double lat, double lon, String name) {
        SharedPreferences p = prefs(c);
        boolean changed = Math.abs(p.getFloat("lat", 999f) - (float) lat) > 1e-4
                || Math.abs(p.getFloat("lon", 999f) - (float) lon) > 1e-4
                || !name.equals(p.getString("name", ""));
        if (changed) p.edit().putFloat("lat", (float) lat).putFloat("lon", (float) lon)
                .putString("name", name).remove("wx").apply();
        return changed;
    }

    static boolean hasPlace(Context c) { return prefs(c).contains("lat"); }

    static String placeName(Context c) { return prefs(c).getString("name", ""); }

    static Weather cached(Context c) {
        String s = prefs(c).getString("wx", null);
        if (s == null) return null;
        try {
            JSONObject o = new JSONObject(s);
            Weather w = new Weather();
            w.temp = o.getInt("t"); w.max = o.getInt("mx"); w.min = o.getInt("mn");
            w.code = o.getInt("c"); w.rain = o.getInt("r"); w.day = o.getBoolean("d");
            w.time = o.getLong("ts");
            return w;
        } catch (Exception e) { return null; }
    }

    /** Appel réseau : à lancer hors du thread principal. */
    static Weather fetch(Context c) throws Exception {
        SharedPreferences p = prefs(c);
        String u = String.format(Locale.US,
                "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f"
                        + "&current=temperature_2m,weather_code,is_day"
                        + "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max"
                        + "&timezone=auto&forecast_days=1",
                p.getFloat("lat", 0), p.getFloat("lon", 0));
        HttpURLConnection con = (HttpURLConnection) new URL(u).openConnection();
        con.setConnectTimeout(8000);
        con.setReadTimeout(8000);
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(con.getInputStream()))) {
            String l;
            while ((l = r.readLine()) != null) sb.append(l);
        } finally { con.disconnect(); }

        JSONObject j = new JSONObject(sb.toString());
        JSONObject cur = j.getJSONObject("current"), d = j.getJSONObject("daily");
        Weather w = new Weather();
        w.temp = (int) Math.round(cur.getDouble("temperature_2m"));
        w.code = cur.getInt("weather_code");
        w.day = cur.optInt("is_day", 1) == 1;
        w.max = (int) Math.round(d.getJSONArray("temperature_2m_max").getDouble(0));
        w.min = (int) Math.round(d.getJSONArray("temperature_2m_min").getDouble(0));
        w.rain = d.getJSONArray("precipitation_probability_max").optInt(0, 0);
        w.time = System.currentTimeMillis();

        JSONObject o = new JSONObject();
        o.put("t", w.temp).put("mx", w.max).put("mn", w.min).put("c", w.code)
                .put("r", w.rain).put("d", w.day).put("ts", w.time);
        p.edit().putString("wx", o.toString()).apply();
        return w;
    }

    static String label(int code) {
        switch (code) {
            case 0: return "Ciel dégagé";
            case 1: return "Plutôt dégagé";
            case 2: return "Partiellement nuageux";
            case 3: return "Couvert";
            case 45: case 48: return "Brouillard";
            case 51: case 53: case 55: return "Bruine";
            case 56: case 57: return "Bruine verglaçante";
            case 61: return "Pluie faible";
            case 63: return "Pluie";
            case 65: return "Pluie forte";
            case 66: case 67: return "Pluie verglaçante";
            case 71: return "Neige faible";
            case 73: return "Neige";
            case 75: return "Neige forte";
            case 77: return "Grains de neige";
            case 80: case 81: return "Averses";
            case 82: return "Fortes averses";
            case 85: case 86: return "Averses de neige";
            case 95: return "Orage";
            case 96: case 99: return "Orage avec grêle";
            default: return "";
        }
    }

    static int icon(int code, boolean day) {
        if (code <= 1) return day ? R.drawable.wx_sun : R.drawable.wx_moon;
        if (code == 2) return day ? R.drawable.wx_part : R.drawable.wx_part_night;
        if (code == 3) return R.drawable.wx_cloud;
        if (code == 45 || code == 48) return R.drawable.wx_fog;
        if ((code >= 71 && code <= 77) || code == 85 || code == 86) return R.drawable.wx_snow;
        if (code >= 95) return R.drawable.wx_storm;
        return R.drawable.wx_rain;
    }
}
