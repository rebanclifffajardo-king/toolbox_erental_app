package com.example.capstone;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.fragment.app.FragmentTransaction;
import androidx.viewpager.widget.ViewPager;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.capstone.fragment.FragmentMaps;
import com.example.capstone.fragment.FragmentToolList;
import com.example.capstone.myaccount.Profile;
import com.example.capstone.myaccount.Wallet;
import com.example.capstone.receiver.MyReceiver;
import com.example.capstone.service.MyQuery;
import com.example.capstone.service.OnClearFromRecentService;
import com.example.capstone.utils.Tools;

import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.badge.BadgeUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.mikhaellopez.circularimageview.CircularImageView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity  {
    private Button map_button,list_button;
    BadgeDrawable badgeDrawable;
    private ImageButton bt_menu;
    private MyQuery myQuery;
    private String currentfragment="map";

    private ViewPager view_pager;

    private enum State {
        MAP,
        LIST
    }
    private static final int LOCATION_REQUEST = 500;
    private AppCompatEditText search_text;
    private ImageButton btnSearch;
    private CircularImageView header_avatar;
    private TextView header_name,header_email;
   // private TextView mTextMessage;
    private BottomNavigationView navigation;
    private View search_bar;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();

    public MainActivity(){

        getNotif(currentid);
        myQuery = new MyQuery();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Tools.setSystemBarColor(this, R.color.colorPrimary);
        startService(new Intent(getBaseContext(), OnClearFromRecentService.class));
        initComponent();

        initNavigationMenu();
        // displayFragment(State.MAP);
        view_pager = (ViewPager) findViewById(R.id.view_pager);
        setupViewPager(view_pager);

        if (ActivityCompat.checkSelfPermission(MainActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(MainActivity.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(MainActivity.this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_REQUEST);
            return;
        }
        if (ActivityCompat.checkSelfPermission(MainActivity.this,
                Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            return;
        }


    }



    private void setBadge(int count){
        badgeDrawable = BadgeDrawable.create(MainActivity.this);
        badgeDrawable.setBackgroundColor(ContextCompat.getColor(getApplicationContext(),R.color.colorAccent));
        badgeDrawable.setVisible(true);
        badgeDrawable.setNumber(count);
        badgeDrawable.setMaxCharacterCount(3);
        badgeDrawable.setVerticalOffset(20);
        badgeDrawable.setHorizontalOffset(15);

        BadgeUtils.attachBadgeDrawable(badgeDrawable,  findViewById(R.id.add_button), findViewById(R.id.framelyt));
/*
        findViewById(R.id.add_button).getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {

            public void onGlobalLayout() {
                badgeDrawable = BadgeDrawable.create(MainActivity.this);
                badgeDrawable.setBackgroundColor(ContextCompat.getColor(getApplicationContext(),R.color.colorAccent));
                badgeDrawable.setVisible(true);
                badgeDrawable.setNumber(count);
                badgeDrawable.setMaxCharacterCount(3);
                badgeDrawable.setVerticalOffset(20);
                badgeDrawable.setHorizontalOffset(15);

                 BadgeUtils.attachBadgeDrawable(badgeDrawable,  findViewById(R.id.add_button), findViewById(R.id.framelyt));

                findViewById(R.id.add_button).getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });

*/

    }
    private void clearBadge(){
        if(badgeDrawable!=null) {
            badgeDrawable.clearNumber();
            badgeDrawable.setVisible(false);
        }
    }

    private void deleteNotif(String id){
        DatabaseReference root= FirebaseDatabase.getInstance().getReference().child("notif").child(id);
        root.removeValue();

    }
    private void getNotif(String id){
        Query root= FirebaseDatabase.getInstance().getReference().child("notif").child(id);

        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int count = parseInt(dataSnapshot.getChildrenCount());

                if(count>0)  setBadge(count);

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
    private void getMyPersonalInfo(String id){

        DatabaseReference rootmembers = FirebaseDatabase.getInstance().getReference().child("Users").child(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                String name= (String) dataSnapshot.child("name").getValue();
                String email= (String) dataSnapshot.child("email").getValue();
                Log.d("Users_val", "name: "+name);
                Log.d("Users_val", "email: "+email);
                header_name.setText(name);
                header_email.setText(email);

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }

    private void initNavigationMenu() {
        NavigationView nav_view = (NavigationView) findViewById(R.id.nav_view);
        final DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);

        View headerView =nav_view.getHeaderView(0);
        header_avatar=(CircularImageView)  headerView.findViewById(R.id.header_avatar);
        header_name=(TextView)  headerView.findViewById(R.id.header_name);
        header_email=(TextView)  headerView.findViewById(R.id.header_email);
        getMyPersonalInfo(currentid);
        getShopInfo(currentid);
        nav_view.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(final MenuItem item) {
              //  Toast.makeText(getApplicationContext(), item.getTitle() + " Selected", Toast.LENGTH_SHORT).show();
                int id = item.getItemId();
                if (id == R.id.nav_shop) {
                    Intent intent = new Intent(MainActivity.this, MyAccount.class);
                    startActivity(intent);
                } else if (id == R.id.nav_profile) {
                    Intent intent = new Intent(MainActivity.this, Profile.class);
                    startActivity(intent);
                } else if (id == R.id.nav_wallet) {
                    Intent intent = new Intent(MainActivity.this, Wallet.class);
                    startActivity(intent);
                } else if (id == R.id.nav_terms_serv) {
                    Intent intent = new Intent(MainActivity.this, TermsServices.class);
                    startActivity(intent);
                } else if (id == R.id.nav_about) {
                    Intent intent = new Intent(MainActivity.this, About.class);
                    startActivity(intent);
                }else if (id == R.id.nav_help) {
                    Intent mailIntent = new Intent(Intent.ACTION_VIEW);
                    Uri data = Uri.parse("mailto:?subject=" + "subject text"+ "&body=" + "body text " + "&to=" + "rc.fajardo@smctagum.edu.ph");
                    mailIntent.setData(data);
                    startActivity(Intent.createChooser(mailIntent, "Send mail..."));
                }else if (id == R.id.nav_logout) {
                    showQuestionDialog("Question","Are you sure you want to logout?","logout");
                }else if (id == R.id.nav_exit) {
                    showQuestionDialog("Question","Are you sure you want to exit?","exit");
                }
                drawer.closeDrawers();
                return true;
            }
        });


        bt_menu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(!drawer.isDrawerOpen(GravityCompat.START)) drawer.openDrawer(GravityCompat.START);
                else drawer.closeDrawer(GravityCompat.END);
            }
        });

    }

    private void setupViewPager(ViewPager viewPager) {
        SectionsPagerAdapter adapter = new SectionsPagerAdapter(getSupportFragmentManager());
        adapter.addFragment(FragmentMaps.newInstance(), "SHOPS");
        adapter.addFragment(FragmentToolList.newInstance(), "TOOLS");
        viewPager.setAdapter(adapter);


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



    private void initComponent() {

        search_bar = (View) findViewById(R.id.search_bar);

        bt_menu = (ImageButton) findViewById(R.id.bt_menu);
        btnSearch = (ImageButton) findViewById(R.id.btnSearch);
        search_text = (AppCompatEditText) findViewById(R.id.search_text);
        map_button = (Button) findViewById(R.id.map_button);
        list_button = (Button) findViewById(R.id.list_button);

         //setBottomNav();
         setButtonClicks();




    }

    public void setButtonClicks(){


        map_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               // displayFragment(State.MAP);
                view_pager.setCurrentItem(0);
                currentfragment = "map";
                search_text.setText("Search for Shops Nearby");
            }
        });

        list_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               // displayFragment(State.LIST);
                view_pager.setCurrentItem(1);
                currentfragment = "list";
                search_text.setText("Search for Tools Nearby");
            }
        });
        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String keyword = search_text.getText().toString();
                gotoSearchActivity();


            }
        });
        search_text.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                gotoSearchActivity();
            }
        });


        search_text.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    Log.d("focus", "focus lost");
                    // Do whatever you want here
                } else {
                    Log.d("focus", "focused");
                }
            }
        });

    }
        private void gotoSearchActivity(){
            //  if(!(TextUtils.isEmpty(keyword))){
            Intent intent = new Intent(getApplicationContext(), SearchActivity.class);
            if(currentfragment.equals("list")) intent = new Intent(getApplicationContext(), SearchActivity.class);
            if(currentfragment.equals("map")) intent = new Intent(getApplicationContext(), SearchMapActivity.class);
            //  intent.putExtra("searchkeyword",keyword);
            startActivity(intent);
            //  }
        }
    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            View v = getCurrentFocus();
            if ( v instanceof EditText) {
                Rect outRect = new Rect();
                v.getGlobalVisibleRect(outRect);
                if (!outRect.contains((int)event.getRawX(), (int)event.getRawY())) {
                    Log.d("focus", "touchevent");
                    v.clearFocus();
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                }
            }
        }
        return super.dispatchTouchEvent(event);
    }

/*
    public void setBottomNav(){

        navigation = (BottomNavigationView) findViewById(R.id.navigation);
        navigation.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                switch (item.getItemId()) {
                    case R.id.navigation_movie:
                        mTextMessage.setText(item.getTitle());
                        navigation.setBackgroundColor(getResources().getColor(R.color.blue_grey_700));
                        return true;
                    case R.id.navigation_music:
                        mTextMessage.setText(item.getTitle());
                        navigation.setBackgroundColor(getResources().getColor(R.color.pink_800));
                        return true;
                    case R.id.navigation_books:
                        mTextMessage.setText(item.getTitle());
                        navigation.setBackgroundColor(getResources().getColor(R.color.grey_700));
                        return true;
                    case R.id.navigation_newsstand:
                        mTextMessage.setText(item.getTitle());
                        navigation.setBackgroundColor(getResources().getColor(R.color.teal_800));
                        return true;
                }
                return false;
            }
        });

    }

*/
private void getShopInfo(String currentid){

    Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("userid").equalTo(currentid);
    rootmembers.addValueEventListener(new ValueEventListener() {
        @Override
        public void onDataChange(DataSnapshot dataSnapshot) {
            if(dataSnapshot.getChildrenCount()==0){
                Intent intent = new Intent(getApplicationContext(), WizardTutorial.class);
                startActivity(intent);
                finish();
            }else{
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String img  = (String) childSnapShot.child("img").getValue();
                    displayImage(getApplicationContext(), header_avatar, img);
                }



            }


        }

        @Override
        public void onCancelled(DatabaseError databaseError) {

        }

    });
}
    private   void displayImage(Context ctx, ImageView img, String url) {
        try {
            Glide.with(ctx).load(url)
                    .crossFade()
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    //  .diskCacheStrategy(DiskCacheStrategy.NONE)
                    //  .placeholder(R.drawable.ic_placeholder)
                    .into(img);
        } catch (Exception e) {
            Log.d("IMAGEEXCEPTION:",String.valueOf(e));
        }
    }
    public void clickAction(View view) {
        int id = view.getId();
        switch (id) {
            case R.id.map_button:
                Toast.makeText(getApplicationContext(), "Map Clicked", Toast.LENGTH_SHORT).show();
                break;
            case R.id.list_button:
                Toast.makeText(getApplicationContext(), "List Clicked", Toast.LENGTH_SHORT).show();
                break;
            case R.id.add_button:
                deleteNotif(currentid);
                clearBadge();

                Intent intent = new Intent(getApplicationContext(), MyAccount.class);
                startActivity(intent);

                break;
        }
    }


    private void showQuestionDialog(String title,String msg,String type) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.dialog_question);
        dialog.setCancelable(true);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

        ((TextView) dialog.findViewById(R.id.txtTitle)).setText(title);
        ((TextView) dialog.findViewById(R.id.txtContent)).setText(msg);

        ((Button) dialog.findViewById(R.id.btnYes)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(type.equals("logout")){
                    dialog.dismiss();
                    logoutUserDb();
                    mAuth.signOut();
                    Intent intent = new Intent(MainActivity.this, Login.class);
                    startActivity(intent);
                    finish();
                }
                else if(type.equals("exit")){
                    dialog.dismiss();
                    logoutUserDb();
                    mAuth.signOut();

                    Intent homeIntent = new Intent(Intent.ACTION_MAIN);
                    homeIntent.addCategory( Intent.CATEGORY_HOME );
                    homeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(homeIntent);
                    finish();
                }

            }
        });

        ((Button) dialog.findViewById(R.id.btnNo)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();

            }
        });


        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }
    public void logoutUserDb(){
        myQuery.updateStatus(currentid,"offline");
        myQuery.updateLog(currentid,"offline");
    }

    @Override
    public void onBackPressed() {
      //  finish();
        this.moveTaskToBack(true);
    }
}