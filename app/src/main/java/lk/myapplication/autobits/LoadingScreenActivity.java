package lk.myapplication.autobits;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;

import androidx.core.splashscreen.SplashScreen;

import androidx.appcompat.app.AppCompatActivity;
import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.FlingAnimation;

import lk.myapplication.autobits.navdrawer.MainDrawerActivity;

public class LoadingScreenActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_loading_screen);

        ImageView logo = findViewById(R.id.image_animation1);

        // Apply Fling Animation
        FlingAnimation flingAnimation = new FlingAnimation(logo, DynamicAnimation.Y);
        flingAnimation.setStartVelocity(350f) // Move up quickly
                .setFriction(0.2f) // Control smooth stopping
                .start();

        // Redirect to MainActivity after animation completes
        new Handler().postDelayed(() -> {
            Intent intent = new Intent(LoadingScreenActivity.this, MainDrawerActivity.class);
            startActivity(intent);
            finish();
        }, 3000); // Adjust delay to match animation timing
    }
}
