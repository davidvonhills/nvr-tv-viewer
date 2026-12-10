package sk.nvrtv.viewer;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.videolan.libvlc.LibVLC;
import org.videolan.libvlc.util.VLCVideoLayout;

import java.util.ArrayList;

public class MainActivity extends Activity {

    private LibVLC vlc;
    private Grid16x9Layout grid;
    private final FrameLayout[] cells = new FrameLayout[Config.CHANNELS];
    private final CamPlayer[] gridPlayers = new CamPlayer[Config.CHANNELS];

    private FrameLayout fullView;
    private TextView fullLabel;
    private CamPlayer fullPlayer;

    /** -1 = mriežka, inak index kanála na celej obrazovke. */
    private int fullChannel = -1;
    private int lastFocused = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        ArrayList<String> opts = new ArrayList<>();
        opts.add("--rtsp-tcp");
        opts.add("--network-caching=400");
        opts.add("--drop-late-frames");
        opts.add("--skip-frames");
        vlc = new LibVLC(this, opts);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        // --- Mriežka 2x2 ---
        grid = new Grid16x9Layout(this, dp(6));
        for (int i = 0; i < Config.CHANNELS; i++) {
            final int ch = i;
            FrameLayout cell = new FrameLayout(this);
            cell.setBackgroundColor(Color.BLACK);
            cell.setFocusable(true);
            cell.setFocusableInTouchMode(true);
            cell.setForeground(focusBorder());

            VLCVideoLayout video = new VLCVideoLayout(this);
            cell.addView(video, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            TextView name = label(getString(R.string.camera_n, i + 1), 14);
            FrameLayout.LayoutParams nlp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.START);
            nlp.setMargins(dp(10), dp(8), 0, 0);
            cell.addView(name, nlp);

            TextView status = label("", 16);
            cell.addView(status, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER));

            cell.setOnClickListener(v -> openFull(ch));
            cell.setOnLongClickListener(v -> {
                openSettings();
                return true;
            });
            cell.setOnFocusChangeListener((v, has) -> {
                if (has) lastFocused = ch;
            });

            gridPlayers[i] = new CamPlayer(vlc, video, status);
            cells[i] = cell;
            grid.addView(cell);
        }
        root.addView(grid, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // --- Celá obrazovka ---
        fullView = new FrameLayout(this);
        fullView.setBackgroundColor(Color.BLACK);
        fullView.setVisibility(View.GONE);
        VLCVideoLayout fullVideo = new VLCVideoLayout(this);
        fullView.addView(fullVideo, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        fullLabel = label("", 18);
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.START);
        flp.setMargins(dp(20), dp(16), 0, 0);
        fullView.addView(fullLabel, flp);
        TextView fullStatus = label("", 20);
        fullView.addView(fullStatus, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER));
        fullPlayer = new CamPlayer(vlc, fullVideo, fullStatus);
        root.addView(fullView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        setContentView(root);

        if (savedInstanceState == null) {
            if (Config.isEmpty(this)) {
                openSettings();
            } else {
                Toast.makeText(this, getString(R.string.hint_hold_ok), Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (fullChannel >= 0) {
            startFull();
        } else {
            startGrid();
        }
    }

    @Override
    protected void onStop() {
        stopAll();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        stopAll();
        vlc.release();
        super.onDestroy();
    }

    // ---------- režimy ----------

    private void startGrid() {
        grid.setVisibility(View.VISIBLE);
        fullView.setVisibility(View.GONE);
        cells[lastFocused].requestFocus();
        // počkáme na rozloženie, aby mali video plochy správnu veľkosť
        grid.post(() -> {
            if (fullChannel >= 0) return;
            for (int i = 0; i < Config.CHANNELS; i++) {
                gridPlayers[i].start(Config.gridUrl(this, i), false);
            }
        });
    }

    private void stopGrid() {
        for (CamPlayer p : gridPlayers) p.stop();
    }

    private void startFull() {
        // mriežku zastavíme, aby TV nedekódovala 5 streamov naraz
        stopGrid();
        grid.setVisibility(View.GONE);
        fullView.setVisibility(View.VISIBLE);
        fullLabel.setText(getString(R.string.camera_n, fullChannel + 1));
        final int ch = fullChannel;
        fullView.post(() -> {
            if (fullChannel != ch) return;
            fullPlayer.start(Config.fullUrl(this, ch), true);
        });
    }

    private void openFull(int ch) {
        if (Config.fullUrl(this, ch).isEmpty()) {
            Toast.makeText(this, getString(R.string.camera_no_stream, ch + 1), Toast.LENGTH_SHORT).show();
            return;
        }
        fullChannel = ch;
        startFull();
    }

    private void closeFull() {
        fullPlayer.stop();
        fullChannel = -1;
        startGrid();
    }

    private void stopAll() {
        stopGrid();
        fullPlayer.stop();
    }

    private void openSettings() {
        startActivity(new Intent(this, SettingsActivity.class));
    }

    // ---------- ovládač ----------

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (fullChannel >= 0) {
            switch (keyCode) {
                case KeyEvent.KEYCODE_DPAD_CENTER:
                case KeyEvent.KEYCODE_ENTER:
                case KeyEvent.KEYCODE_NUMPAD_ENTER:
                case KeyEvent.KEYCODE_BACK:
                    event.startTracking();
                    return true;
                case KeyEvent.KEYCODE_DPAD_UP:
                case KeyEvent.KEYCODE_DPAD_DOWN:
                case KeyEvent.KEYCODE_DPAD_LEFT:
                case KeyEvent.KEYCODE_DPAD_RIGHT:
                    return true; // na celej obrazovke šípky nič nerobia
                default:
                    break;
            }
        } else if (keyCode == KeyEvent.KEYCODE_MENU || keyCode == KeyEvent.KEYCODE_SETTINGS) {
            openSettings();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (fullChannel >= 0) {
            switch (keyCode) {
                case KeyEvent.KEYCODE_DPAD_CENTER:
                case KeyEvent.KEYCODE_ENTER:
                case KeyEvent.KEYCODE_NUMPAD_ENTER:
                case KeyEvent.KEYCODE_BACK:
                    if (!event.isCanceled()) closeFull();
                    return true;
                default:
                    break;
            }
        }
        return super.onKeyUp(keyCode, event);
    }

    // ---------- pomocné ----------

    private StateListDrawable focusBorder() {
        GradientDrawable border = new GradientDrawable();
        border.setColor(Color.TRANSPARENT);
        border.setStroke(dp(6), Color.parseColor("#0055FF"));
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_focused}, border);
        s.addState(new int[]{}, new ColorDrawable(Color.TRANSPARENT));
        return s;
    }

    private TextView label(String text, int sp) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(Color.WHITE);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setShadowLayer(4f, 0f, 0f, Color.BLACK);
        t.setPadding(dp(6), dp(2), dp(6), dp(2));
        t.setBackgroundColor(0x66000000);
        return t;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
