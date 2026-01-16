package com.example.capstone;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;
import android.widget.TextView;

public class Splash extends AppCompatActivity {
    private ImageView imgLogo,imgTitle;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.activity_splash);

        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        imgLogo = (ImageView) findViewById(R.id.imgLogo);
        imgTitle = (ImageView) findViewById(R.id.imgTitle);
        Animation animate = AnimationUtils.loadAnimation(this,R.anim.mytransition);
        imgLogo.startAnimation(animate);
        imgTitle.startAnimation(animate);
        final Intent i =new Intent(this,Login.class);

        Thread timer =new Thread() {
            public void run () {
                try {
                    sleep(5000 );
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                finally {
                    startActivity(i);
                    finish();

                }
            }

        };
        timer.start();
    }
    @Override
    public void onBackPressed() {
        finish();
    }
}