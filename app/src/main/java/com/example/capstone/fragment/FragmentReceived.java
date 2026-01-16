package com.example.capstone.fragment;

import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.example.capstone.R;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;


public class FragmentReceived extends Fragment {
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
   private ViewPager view_pager;
    private SectionsPagerAdapter viewPagerAdapter;
    private TabLayout tab_layout;
    public FragmentReceived() {
        // Required empty public constructor
    }

    public static FragmentReceived newInstance() {
        FragmentReceived fragment = new FragmentReceived();
        return fragment;
    }
    private class SectionsPagerAdapter extends FragmentPagerAdapter {

        private final List<Fragment> mFragmentList = new ArrayList<>();
        private final List<String> mFragmentTitleList = new ArrayList<>();

        public SectionsPagerAdapter(FragmentManager manager) {
            super(manager);
        }

        @Override
        public Fragment getItem(int position) {
            return mFragmentList.get(position);
        }

        @Override
        public int getCount() {
            return mFragmentList.size();
        }

        public void addFragment(Fragment fragment, String title) {
            mFragmentList.add(fragment);
            mFragmentTitleList.add(title);
        }

        @Override
        public CharSequence getPageTitle(int position) {
            return mFragmentTitleList.get(position);
        }
    }

    private void getNotif(String id,int pos,String type){
        Query root= FirebaseDatabase.getInstance().getReference().child("notif_borr_pending").child(id);

        if(type.equals("pending")) root = FirebaseDatabase.getInstance().getReference().child("notif_borr_pending").child(id);
        if(type.equals("confirmed")) root = FirebaseDatabase.getInstance().getReference().child("notif_borr_confirmed").child(id);
        if(type.equals("paid")) root = FirebaseDatabase.getInstance().getReference().child("notif_borr_paid").child(id);

        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int count = parseInt(dataSnapshot.getChildrenCount());
                if(count>0)  setBadge(pos,count);

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }

    public int parseInt(Number number){
        int val =0;
        if(number!=null) val= number.intValue();
        return val;

    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        final View root = inflater.inflate(R.layout.fragment_received, container, false);

        view_pager = (ViewPager) root.findViewById(R.id.view_pager);
        tab_layout = (TabLayout) root.findViewById(R.id.tab_layout);
        setupViewPager(view_pager);
        tab_layout.setupWithViewPager(view_pager);

        tab_layout.getTabAt(0).setIcon(R.drawable.ic_pending1);
        tab_layout.getTabAt(1).setIcon(R.drawable.ic_approved1);
        tab_layout.getTabAt(2).setIcon(R.drawable.ic_peso_);

        // set icon color pre-selected
        /*
        tab_layout.getTabAt(0).getIcon().setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN);
        tab_layout.getTabAt(1).getIcon().setColorFilter(getResources().getColor(R.color.grey_20), PorterDuff.Mode.SRC_IN);
        tab_layout.getTabAt(2).getIcon().setColorFilter(getResources().getColor(R.color.grey_20), PorterDuff.Mode.SRC_IN);
        */
        getNotif(currentid,0,"pending");
        getNotif(currentid,1,"confirmed");
        getNotif(currentid,2,"paid");
        /*
        setBadge(0,3);
        setBadge(1,1);
        setBadge(2,10);
        */
        tab_layout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                clearBadgeTab(tab);
                deleteNotif(currentid,tab.getPosition());
               // tab.getIcon().setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
              //  tab.getIcon().setColorFilter(getResources().getColor(R.color.grey_20), PorterDuff.Mode.SRC_IN);
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });


        return root;
    }
    private void deleteNotif(String id, int type){
        DatabaseReference root= FirebaseDatabase.getInstance().getReference().child("notif_borr_pending").child(id);
        if(type==0 ) root= FirebaseDatabase.getInstance().getReference().child("notif_borr_pending").child(id);
        if(type==1 ) root= FirebaseDatabase.getInstance().getReference().child("notif_borr_confirmed").child(id);
        if(type==2 ) root= FirebaseDatabase.getInstance().getReference().child("notif_borr_paid").child(id);
        root.removeValue();
        DatabaseReference root1= FirebaseDatabase.getInstance().getReference().child("notif_borr").child(id);
        root1.removeValue();
        DatabaseReference root2= FirebaseDatabase.getInstance().getReference().child("notif").child(id);
        root2.removeValue();
    }
    private void setBadge(int pos,int count){
        BadgeDrawable badgeDrawable =tab_layout.getTabAt(pos).getOrCreateBadge();
        if(badgeDrawable!=null){
            badgeDrawable.setBackgroundColor(ContextCompat.getColor(getActivity(),R.color.colorAccent));
            badgeDrawable.setVisible(true);
            badgeDrawable.setNumber(count);
            badgeDrawable.setMaxCharacterCount(3);
        }


    }
    private void clearBadgeTab(TabLayout.Tab tab){
        BadgeDrawable badgeDrawable =tab.getBadge();
        if(badgeDrawable!=null){
            badgeDrawable.clearNumber();
            badgeDrawable.setVisible(false);
        }

    }
    private void setupViewPager(ViewPager viewPager) {
        viewPagerAdapter = new SectionsPagerAdapter(getChildFragmentManager());
        viewPagerAdapter.addFragment(FragmentReceivedPending.newInstance(), "Pending");    // index 0
        viewPagerAdapter.addFragment(FragmentReceivedConfirmed.newInstance(), "Approved");   // index 1
        viewPagerAdapter.addFragment(FragmentReceivedPaid.newInstance(), "Returned");    // index 2
        viewPager.setAdapter(viewPagerAdapter);
    }
}