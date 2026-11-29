package be.ourmeteo.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.SizeF;
import android.widget.RemoteViews;

import java.text.DateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Widget redimensionnable : compact (température + icône) quand il est petit,
 * complet (lieu, ciel, max/min, pluie) quand il a de la place.
 */
public class WeatherWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        render(c, m, ids, WidgetData.cached(c));
        if (!WidgetData.hasPlace(c)) return;
        final PendingResult pr = goAsync();
        new Thread(() -> {
            try {
                render(c, m, ids, WidgetData.fetch(c));
            } catch (Exception ignored) {
            } finally { pr.finish(); }
        }).start();
    }

    @Override
    public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle o) {
        render(c, m, new int[]{id}, WidgetData.cached(c));
    }

    static void refreshAll(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, WeatherWidget.class));
        if (ids.length == 0) return;
        Intent i = new Intent(c, WeatherWidget.class)
                .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
        c.sendBroadcast(i);
    }

    private static void render(Context c, AppWidgetManager m, int[] ids, WidgetData.Weather w) {
        PendingIntent open = PendingIntent.getActivity(c, 0,
                new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        RemoteViews small = build(c, R.layout.widget_small, w, open);
        RemoteViews large = build(c, R.layout.widget_large, w, open);

        for (int id : ids) {
            if (Build.VERSION.SDK_INT >= 31) {
                Map<SizeF, RemoteViews> map = new HashMap<>();
                map.put(new SizeF(50f, 40f), small);
                map.put(new SizeF(180f, 90f), large);
                m.updateAppWidget(id, new RemoteViews(map));
            } else {
                Bundle o = m.getAppWidgetOptions(id);
                int wd = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250);
                int ht = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110);
                m.updateAppWidget(id, (wd >= 180 && ht >= 90) ? large : small);
            }
        }
    }

    private static RemoteViews build(Context c, int layout, WidgetData.Weather w, PendingIntent open) {
        RemoteViews v = new RemoteViews(c.getPackageName(), layout);
        v.setOnClickPendingIntent(R.id.root, open);
        boolean large = layout == R.layout.widget_large;

        if (w == null) {
            v.setTextViewText(R.id.temp, "--°");
            v.setImageViewResource(R.id.icon, R.drawable.wx_part);
            if (large) {
                v.setTextViewText(R.id.place, WidgetData.hasPlace(c) ? WidgetData.placeName(c) : "Our Météo");
                v.setTextViewText(R.id.cond, WidgetData.hasPlace(c) ? "Chargement…" : "Ouvre l'app pour choisir un lieu");
                v.setTextViewText(R.id.minmax, "");
                v.setTextViewText(R.id.updated, "");
            }
            return v;
        }
        v.setTextViewText(R.id.temp, w.temp + "°");
        v.setImageViewResource(R.id.icon, WidgetData.icon(w.code, w.day));
        if (large) {
            v.setTextViewText(R.id.place, WidgetData.placeName(c));
            v.setTextViewText(R.id.cond, WidgetData.label(w.code));
            v.setTextViewText(R.id.minmax, "↑ " + w.max + "°   ↓ " + w.min + "°   ☂ " + w.rain + " %");
            v.setTextViewText(R.id.updated, DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date(w.time)));
        }
        return v;
    }
}
