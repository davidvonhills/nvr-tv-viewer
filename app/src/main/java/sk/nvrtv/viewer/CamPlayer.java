package sk.nvrtv.viewer;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import org.videolan.libvlc.LibVLC;
import org.videolan.libvlc.Media;
import org.videolan.libvlc.MediaPlayer;
import org.videolan.libvlc.util.VLCVideoLayout;

/**
 * Prehrávač jedného RTSP streamu do jedného VLCVideoLayout.
 * Pri chybe alebo výpadku sa sám znovu pripojí.
 */
public class CamPlayer {
    private static final long RETRY_MS = 3000;
    private static final long WATCHDOG_MS = 15000;

    private final LibVLC vlc;
    private final VLCVideoLayout layout;
    private final TextView status;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private MediaPlayer player;
    private String url;
    private boolean audio;
    private boolean running;
    private boolean playing;

    private final Runnable restart = () -> {
        if (running) {
            release();
            open();
        }
    };

    private final Runnable watchdog = () -> {
        if (running && !playing) {
            setStatus(R.string.status_connect_failed);
            restart.run();
        }
    };

    public CamPlayer(LibVLC vlc, VLCVideoLayout layout, TextView status) {
        this.vlc = vlc;
        this.layout = layout;
        this.status = status;
    }

    public void start(String url, boolean audio) {
        stop();
        if (url == null || url.isEmpty()) {
            setStatus(R.string.status_not_set);
            return;
        }
        this.url = url;
        this.audio = audio;
        this.running = true;
        open();
    }

    public void stop() {
        running = false;
        handler.removeCallbacksAndMessages(null);
        release();
    }

    private void open() {
        playing = false;
        setStatus(R.string.status_connecting);

        player = new MediaPlayer(vlc);
        player.attachViews(layout, null, false, false);
        player.setVideoScale(MediaPlayer.ScaleType.SURFACE_BEST_FIT);
        player.setEventListener(event -> {
            switch (event.type) {
                case MediaPlayer.Event.Playing:
                case MediaPlayer.Event.Vout:
                    playing = true;
                    hideStatus();
                    break;
                case MediaPlayer.Event.EncounteredError:
                case MediaPlayer.Event.EndReached:
                    playing = false;
                    if (running) {
                        setStatus(R.string.status_reconnecting);
                        handler.removeCallbacks(restart);
                        handler.postDelayed(restart, RETRY_MS);
                    }
                    break;
                default:
                    break;
            }
        });

        Media media = new Media(vlc, Uri.parse(url));
        media.setHWDecoderEnabled(true, false);
        media.addOption(":network-caching=400");
        media.addOption(":rtsp-tcp");
        if (!audio) media.addOption(":no-audio");
        player.setMedia(media);
        media.release();
        player.play();

        handler.removeCallbacks(watchdog);
        handler.postDelayed(watchdog, WATCHDOG_MS);
    }

    private void release() {
        if (player != null) {
            MediaPlayer p = player;
            player = null;
            p.setEventListener(null);
            try {
                p.stop();
            } catch (Exception ignored) {
            }
            p.detachViews();
            p.release();
        }
        playing = false;
    }

    private void setStatus(int textRes) {
        if (status == null) return;
        status.setText(textRes);
        status.setVisibility(View.VISIBLE);
    }

    private void hideStatus() {
        if (status != null) status.setVisibility(View.GONE);
    }
}
