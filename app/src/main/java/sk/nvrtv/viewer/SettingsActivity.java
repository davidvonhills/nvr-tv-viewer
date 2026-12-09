package sk.nvrtv.viewer;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/**
 * Zadanie adries streamov. Pre každý kanál sú 2 polia (main, sub).
 * Keď píšeš do jedného, druhé sa samo predvyplní tou istou adresou
 * (s koncovkou main/sub prehodenou), kým ho neupravíš ručne.
 */
public class SettingsActivity extends Activity {

    private final EditText[] mains = new EditText[Config.CHANNELS];
    private final EditText[] subs = new EditText[Config.CHANNELS];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(48), dp(24), dp(48), dp(24));
        scroll.addView(col);

        col.addView(text("Nastavenie streamov", 24, true));
        col.addView(text("Príklad Reolink NVR:  rtsp://admin:heslo@192.168.1.50:554/Preview_01_main  "
                + "(pre kameru 2 Preview_02_…). Sub = menšie rozlíšenie pre mriežku, "
                + "main = plné rozlíšenie po stlačení OK.", 14, false));

        for (int i = 0; i < Config.CHANNELS; i++) {
            TextView title = text("Kamera " + (i + 1), 18, true);
            title.setPadding(0, dp(18), 0, dp(4));
            col.addView(title);

            mains[i] = field("Main stream (plné rozlíšenie)", Config.main(this, i));
            subs[i] = field("Sub stream (mriežka)", Config.sub(this, i));
            col.addView(row("Main", mains[i]));
            col.addView(row("Sub", subs[i]));
            link(mains[i], subs[i]);
        }

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setPadding(0, dp(24), 0, dp(24));
        Button save = new Button(this);
        save.setText("Uložiť");
        save.setOnClickListener(v -> save());
        Button cancel = new Button(this);
        cancel.setText("Zrušiť");
        cancel.setOnClickListener(v -> finish());
        buttons.addView(save);
        buttons.addView(cancel);
        col.addView(buttons);

        TextView about = text("NVR Viewer " + appVersion() + "  ·  © 2026 David Martinko  ·  licencia GPL-3.0\n"
                + "Zdrojový kód: github.com/davidvonhills/nvr-tv-viewer\n"
                + "Používa LibVLC © VideoLAN (licencia LGPL 2.1, zdrojový kód: code.videolan.org/videolan/vlc) "
                + "a knižnice AndroidX (Apache 2.0).", 12, false);
        about.setPadding(0, dp(8), 0, dp(24));
        col.addView(about);

        setContentView(scroll);
        mains[0].requestFocus();
    }

    private void save() {
        String[] m = new String[Config.CHANNELS];
        String[] s = new String[Config.CHANNELS];
        for (int i = 0; i < Config.CHANNELS; i++) {
            m[i] = mains[i].getText().toString();
            s[i] = subs[i].getText().toString();
        }
        Config.save(this, m, s);
        Toast.makeText(this, "Uložené", Toast.LENGTH_SHORT).show();
        finish();
    }

    // ---------- automatické predvypĺňanie main <-> sub ----------

    private void link(EditText main, EditText sub) {
        // pole je "ručné", ak už má obsah z uloženého nastavenia
        final boolean[] mainManual = {!main.getText().toString().isEmpty()};
        final boolean[] subManual = {!sub.getText().toString().isEmpty()};
        final boolean[] updating = {false};

        main.addTextChangedListener(new SimpleWatcher(s -> {
            if (updating[0]) return;
            mainManual[0] = !s.isEmpty();
            if (!subManual[0]) {
                updating[0] = true;
                sub.setText(swap(s, "main", "sub"));
                updating[0] = false;
            }
        }));
        sub.addTextChangedListener(new SimpleWatcher(s -> {
            if (updating[0]) return;
            subManual[0] = !s.isEmpty();
            if (!mainManual[0]) {
                updating[0] = true;
                main.setText(swap(s, "sub", "main"));
                updating[0] = false;
            }
        }));
    }

    /** Nahradí posledný výskyt "from" (bez ohľadu na veľkosť písmen) za "to". */
    static String swap(String url, String from, String to) {
        int idx = url.toLowerCase(Locale.ROOT).lastIndexOf(from);
        if (idx < 0) return url;
        return url.substring(0, idx) + to + url.substring(idx + from.length());
    }

    private interface OnText {
        void changed(String s);
    }

    private static class SimpleWatcher implements TextWatcher {
        private final OnText cb;

        SimpleWatcher(OnText cb) {
            this.cb = cb;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int a, int b, int c) {}

        @Override
        public void onTextChanged(CharSequence s, int a, int b, int c) {}

        @Override
        public void afterTextChanged(Editable e) {
            cb.changed(e.toString());
        }
    }

    // ---------- UI pomocníci ----------

    private LinearLayout row(String name, EditText field) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        TextView l = text(name, 16, false);
        l.setWidth(dp(70));
        r.addView(l);
        r.addView(field, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return r;
    }

    private EditText field(String hint, String value) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        e.setImeOptions(EditorInfo.IME_ACTION_NEXT | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        e.setHint(hint);
        e.setHintTextColor(0xFF7A838C);
        e.setTextColor(Color.WHITE);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        e.setText(value);
        return e;
    }

    private TextView text(String s, int sp, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(bold ? Color.WHITE : 0xFFB8C0C8);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        if (bold) t.setTypeface(t.getTypeface(), android.graphics.Typeface.BOLD);
        return t;
    }

    private String appVersion() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "";
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
