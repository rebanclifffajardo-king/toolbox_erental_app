package com.example.capstone.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.capstone.fragment.FragmentReceived;
import com.example.capstone.fragment.FragmentSent;

public class OrdersPagerAdapter extends FragmentStateAdapter {

    public OrdersPagerAdapter(@NonNull FragmentActivity fragmentActivity){
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position){
            case 0:
                return new FragmentSent();
            case 1:
                return new FragmentReceived();
            default:
                return new FragmentSent();
        }
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}
