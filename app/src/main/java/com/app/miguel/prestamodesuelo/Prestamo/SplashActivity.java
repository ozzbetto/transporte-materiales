package com.app.miguel.prestamodesuelo.Prestamo;

import android.content.Intent;
import android.os.Handler;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import com.app.miguel.prestamodesuelo.LoginActivity;
import com.app.miguel.prestamodesuelo.R;

public class SplashActivity extends AppCompatActivity {

    private static long SPLASH_TIME_OUT = 1500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(new AppStarter(), SPLASH_TIME_OUT);
    }

    private class AppStarter implements Runnable {

        @Override
        public void run() {
            Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
            startActivity(intent);
            finish();
        }
    }
}
