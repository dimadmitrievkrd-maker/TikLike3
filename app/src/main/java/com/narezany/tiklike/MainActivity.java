package com.narezany.tiklike;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {

    private static final String PREFS = "tiklike";
    private static final String K_LIKES = "likes";
    private static final String K_TAP = "tapLevel";
    private static final String K_AUTO = "autoLevel";
    private static final String K_VIRAL = "viralLevel";

    private long likes;
    private int tapLevel;
    private int autoLevel;
    private int viralLevel;

    private TextView likesView;
    private TextView statView;
    private TextView up1;
    private TextView up2;
    private TextView up3;
    private ImageView heart;
    private FrameLayout heartArea;

    private SharedPreferences prefs;
    private Vibrator vibrator;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random rnd = new Random();
    private double autoAcc;

    private final Runnable autoTick = new Runnable() {
        @Override
        public void run() {
            int perSec = autoPerSec();
            if (perSec > 0) {
                autoAcc += perSec / 10.0;
                long add = (long) autoAcc;
                if (add > 0) {
                    autoAcc -= add;
                    likes += add;
                    refresh();
                }
            }
            handler.postDelayed(this, 100);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        likesView = findViewById(R.id.likes);
        statView = findViewById(R.id.stat);
        up1 = findViewById(R.id.up1);
        up2 = findViewById(R.id.up2);
        up3 = findViewById(R.id.up3);
        heart = findViewById(R.id.heart);
        heartArea = findViewById(R.id.heartArea);

        load();

        heart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tapHeart();
            }
        });

        up1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                buy(0);
            }
        });
        up2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                buy(1);
            }
        });
        up3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                buy(2);
            }
        });

        // долгое нажатие по заголовку — сброс прогресса
        findViewById(R.id.title).setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                likes = 0;
                tapLevel = 0;
                autoLevel = 0;
                viralLevel = 0;
                save();
                refresh();
                buzz(30);
                return true;
            }
        });

        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.removeCallbacks(autoTick);
        handler.postDelayed(autoTick, 100);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(autoTick);
        save();
    }

    // ---------- экономика ----------

    private int tapPower() {
        return (1 + tapLevel) * (1 << Math.min(viralLevel, 20));
    }

    private int autoPerSec() {
        return autoLevel * (1 << Math.min(viralLevel, 20));
    }

    private long costTap() {
        return (long) (50 * Math.pow(2.2, tapLevel));
    }

    private long costAuto() {
        return (long) (200 * Math.pow(2.4, autoLevel));
    }

    private long costViral() {
        return (long) (1000 * Math.pow(6, viralLevel));
    }

    private void tapHeart() {
        likes += tapPower();
        refresh();
        buzz(12);

        heart.animate().cancel();
        heart.setScaleX(0.88f);
        heart.setScaleY(0.88f);
        heart.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(160)
                .setInterpolator(new OvershootInterpolator())
                .start();

        spawnFloatingHeart();
    }

    private void buy(int which) {
        long cost;
        if (which == 0) {
            cost = costTap();
        } else if (which == 1) {
            cost = costAuto();
        } else {
            cost = costViral();
        }
        if (likes < cost) {
            buzz(25);
            return;
        }
        likes -= cost;
        if (which == 0) {
            tapLevel++;
        } else if (which == 1) {
            autoLevel++;
        } else {
            viralLevel++;
        }
        save();
        refresh();
        buzz(18);
    }

    // ---------- отрисовка ----------

    private void refresh() {
        likesView.setText(fmt(likes));
        statView.setText(getString(R.string.stat, autoPerSec(), tapPower()));

        bindUpgrade(up1, R.string.up_tap, tapLevel, costTap());
        bindUpgrade(up2, R.string.up_auto, autoLevel, costAuto());
        bindUpgrade(up3, R.string.up_viral, viralLevel, costViral());
    }

    private void bindUpgrade(TextView view, int resId, int level, long cost) {
        view.setText(getString(resId, level, fmt(cost)));
        view.setAlpha(likes >= cost ? 1f : 0.45f);
    }

    private void spawnFloatingHeart() {
        TextView h = new TextView(this);
        h.setText("❤");
        h.setTextColor(Color.parseColor("#FE2C55"));
        h.setTextSize(18 + rnd.nextInt(16));

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.CENTER;
        lp.leftMargin = rnd.nextInt(180) - 90;
        lp.topMargin = rnd.nextInt(60) - 30;
        heartArea.addView(h, lp);

        h.animate()
                .translationY(-dp(180 + rnd.nextInt(160)))
                .translationX(rnd.nextInt(80) - 40)
                .alpha(0f)
                .setDuration(700 + rnd.nextInt(400))
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        heartArea.removeView(h);
                    }
                })
                .start();
    }

    private void buzz(int ms) {
        if (vibrator == null || !vibrator.hasVibrator()) {
            return;
        }
        try {
            vibrator.vibrate(ms);
        } catch (SecurityException ignored) {
            // вибрация запрещена — не критично
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static String fmt(double v) {
        if (v < 1000) {
            return String.valueOf((long) v);
        }
        if (v < 1_000_000) {
            return trim(String.format(Locale.US, "%.1f", v / 1_000)) + "K";
        }
        if (v < 1_000_000_000) {
            return trim(String.format(Locale.US, "%.1f", v / 1_000_000)) + "M";
        }
        return trim(String.format(Locale.US, "%.1f", v / 1_000_000_000)) + "B";
    }

    private static String trim(String s) {
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }

    // ---------- сохранение ----------

    private void load() {
        likes = prefs.getLong(K_LIKES, 0L);
        tapLevel = prefs.getInt(K_TAP, 0);
        autoLevel = prefs.getInt(K_AUTO, 0);
        viralLevel = prefs.getInt(K_VIRAL, 0);
    }

    private void save() {
        prefs.edit()
                .putLong(K_LIKES, likes)
                .putInt(K_TAP, tapLevel)
                .putInt(K_AUTO, autoLevel)
                .putInt(K_VIRAL, viralLevel)
                .apply();
    }
}
