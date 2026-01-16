package com.example.capstone.myaccount;


import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.capstone.R;
import com.example.capstone.adapter.OrdersPagerAdapter;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class Account extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);
        ViewPager2 viewPager2 = findViewById(R.id.viewPager);
        viewPager2.setAdapter(new OrdersPagerAdapter(this));
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        TabLayoutMediator tabLayoutMediator = new TabLayoutMediator(
                tabLayout, viewPager2, new TabLayoutMediator.TabConfigurationStrategy() {
            @Override
            public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {


                switch (position){
                    case 0:{
                        tab.setText("SENT");
                        tab.setIcon(R.drawable.ic_sent);

                        BadgeDrawable badgeDrawable = tab.getOrCreateBadge();
                        badgeDrawable.setBackgroundColor(Color.RED);
                        badgeDrawable.setVisible(true);
                        badgeDrawable.setNumber(100);


                        break;
                    }
                    case 1:{
                        tab.setText("RECEIVED");
                        tab.setIcon(R.drawable.ic_receive);


                        break;
                    }
                }

            }
        }
        );
        tabLayoutMediator.attach();


    }
    @Override
    public void onBackPressed() {
        finish();
    }
}