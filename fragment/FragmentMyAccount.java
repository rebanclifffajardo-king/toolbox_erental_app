package com.example.capstone.fragment;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.capstone.R;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link FragmentMyAccount#newInstance} factory method to
 * create an instance of this fragment.
 */
public class FragmentMyAccount extends Fragment {


    public FragmentMyAccount() {
        // Required empty public constructor
    }

    public static FragmentMyAccount newInstance() {
        FragmentMyAccount fragment = new FragmentMyAccount();
        return fragment;
    }



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_my_account, container, false);
    }
}