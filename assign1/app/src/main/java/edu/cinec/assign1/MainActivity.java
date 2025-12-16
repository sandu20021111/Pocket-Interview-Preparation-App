package edu.cinec.assign1;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Button btnGetStarted;
    private ProgressBar loadingProgressBar;
    private TextView loadingTextView;
    private LinearLayout loadingOverlay;
    private Handler handler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Views
        btnGetStarted = findViewById(R.id.btnGetStarted);
        loadingProgressBar = findViewById(R.id.loadingProgressBar);
        loadingTextView = findViewById(R.id.loadingTextView);
        loadingOverlay = findViewById(R.id.loadingOverlay);

        handler = new Handler();

        // Fade-in animation for Get Started button
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        fadeIn.setStartOffset(500);
        btnGetStarted.startAnimation(fadeIn);

        btnGetStarted.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Button click animation
                Animation clickAnim = AnimationUtils.loadAnimation(MainActivity.this, R.anim.button_click);
                btnGetStarted.startAnimation(clickAnim);

                // Hide main button & show loading overlay
                btnGetStarted.setVisibility(View.GONE);
                loadingOverlay.setVisibility(View.VISIBLE);

                startLoadingAnimation();
            }
        });
    }

    private void startLoadingAnimation() {
        loadingProgressBar.setProgress(0);
        loadingTextView.setText("0%");

        handler.postDelayed(new Runnable() {
            int progress = 0;

            @Override
            public void run() {
                if (progress <= 100) {
                    loadingProgressBar.setProgress(progress);
                    loadingTextView.setText(progress + "%");

                    progress += 10; // Increase loading
                    handler.postDelayed(this, 120);
                } else {
                    // When loading finishes, go to next activity
                    Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                    startActivity(intent);
                    finish();
                }
            }
        }, 200);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (handler != null) handler.removeCallbacksAndMessages(null);
    }
}
