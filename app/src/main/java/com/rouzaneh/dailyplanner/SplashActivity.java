package com.rouzaneh.dailyplanner;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1900L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean openedMainActivity = false;

    private final Runnable openMainActivityRunnable = () -> {
        if (isFinishing() || isDestroyed() || openedMainActivity) {
            return;
        }

        openedMainActivity = true;

        Intent intent = new Intent(SplashActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        View content = findViewById(R.id.splashContent);

        content.setAlpha(0f);
        content.setScaleX(0.94f);
        content.setScaleY(0.94f);

        content.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(650L)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();

        handler.postDelayed(openMainActivityRunnable, SPLASH_DELAY_MS);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(openMainActivityRunnable);
        super.onDestroy();
    }
}