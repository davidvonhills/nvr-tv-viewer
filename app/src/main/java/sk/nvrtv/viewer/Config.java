package sk.nvrtv.viewer;

import android.content.Context;
import android.content.SharedPreferences;

/** Uložené adresy streamov: pre každý zo 4 kanálov "main" a "sub". */
public final class Config {
    public static final int CHANNELS = 4;
    private static final String PREFS = "streams";

    private Config() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static String main(Context c, int ch) {
        return prefs(c).getString("main_" + ch, "").trim();
    }

    public static String sub(Context c, int ch) {
        return prefs(c).getString("sub_" + ch, "").trim();
    }

    public static void save(Context c, String[] mains, String[] subs) {
        SharedPreferences.Editor e = prefs(c).edit();
        for (int i = 0; i < CHANNELS; i++) {
            e.putString("main_" + i, mains[i].trim());
            e.putString("sub_" + i, subs[i].trim());
        }
        e.apply();
    }

    public static boolean isEmpty(Context c) {
        for (int i = 0; i < CHANNELS; i++) {
            if (!main(c, i).isEmpty() || !sub(c, i).isEmpty()) return false;
        }
        return true;
    }

    /** Adresa pre mriežku: sub, ak chýba tak main. */
    public static String gridUrl(Context c, int ch) {
        String s = sub(c, ch);
        return s.isEmpty() ? main(c, ch) : s;
    }

    /** Adresa pre celú obrazovku: main, ak chýba tak sub. */
    public static String fullUrl(Context c, int ch) {
        String m = main(c, ch);
        return m.isEmpty() ? sub(c, ch) : m;
    }
}
