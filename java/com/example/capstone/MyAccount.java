package com.example.capstone;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;
import androidx.viewpager2.widget.ViewPager2;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;

import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.capstone.adapter.OrdersPagerAdapter;
import com.example.capstone.fragment.FragmentReceived;
import com.example.capstone.fragment.FragmentSent;
import com.example.capstone.myaccount.Messages;
import com.example.capstone.myaccount.MessagesList;
import com.example.capstone.myaccount.MyTools;
import com.example.capstone.myaccount.Notification;
import com.example.capstone.myaccount.Profile;
import com.example.capstone.myaccount.ValidVerify;
import com.example.capstone.myaccount.Wallet;
import com.example.capstone.receiver.MyReceiver;
import com.example.capstone.utils.Tools;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MyAccount extends AppCompatActivity {
    private Dialog dialogprogress;
    private TextView dialogpmsg;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private SectionsPagerAdapter viewPagerAdapter;
    private BottomNavigationView navigation;
    private String sellerid;
    IntentFilter intentFilter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_account);
        initComponent();
         initToolbar();
        setBottomNavigation();
        getMyPersonalInfo(currentid);
        getShopInfo(currentid);

        fetchAllOrderRequest();
        checkDateChanged();
        registerReceiver(receiver, intentFilter);
    }
    public void sendEmailVerification(String key,Dialog dialog){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("Users").orderByKey().equalTo(currentid);
        rootmembers.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
               for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                   String name= (String) childSnapShot.child("name").getValue();
                   String email= (String) childSnapShot.child("email").getValue();
                   new BackgroundTask(MyAccount.this).execute("create", email, generateHTML(name, email, key), "Confirm your email for Toolbox E-Rental App", name, key );
                   dialogprogress.dismiss();
                   dialog.dismiss();

               }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });

    }
    public String generateHTML(String name, String email, String userid) {
        StringBuilder html = new StringBuilder();
        html.append("<html><head><title></title></head><body>");
        StringBuilder content = new StringBuilder();
        content.append("<span style='font-family:Google Sans,Roboto,RobotoDraft,Helvetica,Arial,sans-serif;'>Hello <b>");
        content.append(name);
        content.append("</b>,<br/><br/>Good day!<br/><br/>Thank you for using Toolbox E-Rental App.<br/>We are requesting that you complete this step in order to improve the credibility of your profile. Please confirm your email address by clicking the big blue button below.<br/><br/>All the best, <br/><br/><b>Reban Cliff A. Fajardo</b><br/>Owner, Toolbox E-Rental App</span>");
        html.append(content.toString());
        content = new StringBuilder();
        content.append("<br/><br/><a href='http://microlendingbuddy.online/confirmemail.php?email=");
        content.append(email);
        content.append("&name=");
        content.append(name);
        content.append("&userid=");
        content.append(userid);
        content.append("' style='background-color: #3498DB;border-color:#3498DB;border-radius:6px;border-width:1px;color:#ffffff;display:inline-block;font-family:Google Sans,Roboto,RobotoDraft,Helvetica,Arial,sans-serif;font-size:16px;font-weight: bold;letter-spacing:0px;line-height:16px;padding:12px 18px 12px 18px;text-align:center;text-decoration:none;'>CONFIRM EMAIL</a></body></html>");
        html.append(content.toString());
        return String.valueOf(html);
    }
    private void setDialogProgress() {
        dialogprogress= new Dialog(this);
        dialogprogress.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialogprogress.setContentView(R.layout.dialog_progress);
        dialogprogress.setCancelable(false);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialogprogress.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        dialogprogress.getWindow().setAttributes(lp);
        dialogpmsg= (TextView) dialogprogress.findViewById(R.id.content);

    }
    private void checkDateChanged(){

        intentFilter = new IntentFilter();
        intentFilter.addAction(Intent.ACTION_DATE_CHANGED);
        intentFilter.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        intentFilter.addAction(Intent.ACTION_TIME_CHANGED);
        intentFilter.addAction(Intent.ACTION_TIME_TICK);
    }
    @Override
    protected void onResume() {
        super.onResume();
        registerReceiver(receiver, intentFilter);

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(receiver);
    }
    private final MyReceiver receiver = new MyReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if(intent.getAction().equals("android.intent.action.TIME_SET")){
             //   Log.d("MyAction_", intent.getAction().toString());
                fetchAllOrderRequest();
            }


        }
    };

    private void calculateLate(String requestkey,String payment_date,String sellerName,String sellerimg,String buyerid){
        Query database = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(requestkey).child("items").orderByChild("isreturn").equalTo("no");
        database.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key = (String) childSnapShot.getKey();
                    int days = (int) childSnapShot.child("days").getValue(Integer.class).intValue();
                    double total = parseDouble((Number)  childSnapShot.child("total").getValue());
                    String payment_time =payment_date;


                    checkLateDiff(payment_time,days,total, requestkey, key, sellerName, sellerimg, buyerid);


                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) { }
        });
    }
    private void checkLateDiff(String payment_date,int days,double total,String requestkey,String key,String sellerName,String sellerimg,String buyerid){
        try{

            String startdate =payment_date;
            String enddate = setCurrentDate();
          Log.d("calculateLate_", "payment_date: "+startdate);
           Log.d("calculateLate_", "current_date: "+enddate);

            SimpleDateFormat dates = new SimpleDateFormat("MM/dd/yyyy");

            Date date1 =dates.parse(startdate);
            Date date2=dates.parse(enddate);

            long difference = Math.abs(date1.getTime() - date2.getTime());
            long differenceDates = difference / (24 * 60 * 60 * 1000);

            /*
            //Convert long to String
            String dayDifference = Long.toString(differenceDates);
            Log.d("MyDate_", "dayDifference: "+dayDifference);
            */

            int datediff = (int) differenceDates;
            int dayslate = datediff - days;

            if(dayslate >=0){
                double late_amt = dayslate * total;

              Log.d("calculateLate_", "requestkey: "+requestkey);
                Log.d("calculateLate_", "key: "+key);

                 Log.d("calculateLate_", "dayslate: "+dayslate);
                Log.d("calculateLate_", "late_amt: "+late_amt);

                updateLateAmount(late_amt,dayslate,requestkey,key);
                sendNotification(
                        "The item you rented from "+sellerName+" is already "+dayslate+ " days late."
                        ,"Rental Overdue"
                        ,sellerimg
                        ,buyerid,
                        requestkey
                        );
            }


        }catch (Exception exception) {
            Log.e("DIDN'T WORK", "exception " + exception);
        }



    }
    private void updateLateAmount(double late_amt,int dayslate,String requestkey,String key){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(requestkey).child("items");
        root = root.child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("days_late",dayslate);
        map.put("late_amt",late_amt);
        map.put("late_total",late_amt);
        root.updateChildren(map);


    }
    private void sendNotification(String description,String title_,String img,String id,String requestkey_) {
        Query database = FirebaseDatabase.getInstance().getReference().child("notification").child(id).orderByChild("date").equalTo(setCurrentDate());
        database.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                        if(dataSnapshot.getChildrenCount()>0) {
                            Log.d("LATEDATA", "FOUND NOTIF FOR "+id);
                            for (DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                                String title = (String) childSnapShot.child("title").getValue();
                                String requestkey = (String) childSnapShot.child("requestkey").getValue();
                                String date = (String) childSnapShot.child("date").getValue();
                                if (title.equals("Rental Overdue") && requestkey.equals(requestkey_)){
                                    Log.d("LATEDATA", "NOTIF EXIST.. DONT ADD ");
                                    return;

                                }
                            }
                            sendNotifDb(description,title_,img,id,requestkey_);
                        }else{
                            Log.d("LATEDATA", "NO NOTIF YET. ADDING NEW");
                            sendNotifDb(description,title_,img,id,requestkey_);
                        }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) { }
        });



    }
    private void sendNotifDb(String description,String title_,String img,String id,String requestkey_) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("notification").child(id);
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("date", setCurrentDate());
        map.put("description", description);
        map.put("img", img);
        map.put("time", setCurrentTime());
        map.put("title", title_);
        map.put("requestkey", requestkey_);
        root.updateChildren(map);
        sendNotifAccBadge(id);
    }
    private void sendNotifAccBadge(String id) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("notif_acc").child(id);
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("date", setCurrentDate());
        root.updateChildren(map);
    }
    private String setCurrentDate() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);
        String toDay = (new StringBuilder().append(pad(month + 1)).append("/").append(pad(day)).append("/").append(year)).toString();
        return toDay;
    }
    public int convert12hr(int hour) {
        return (hour > 12) ? (hour - 12) : ((hour == 0) ? 12 : hour);
    }
    private String setCurrentTime() {
        final Calendar c = Calendar.getInstance();
        int hour =  c.get(Calendar.HOUR_OF_DAY);
        int minute =  c.get(Calendar.MINUTE);
        String time=(new StringBuilder().append(convert2digits(convert12hr(hour))).append(":").append(convert2digits(minute))).append(" ").append(checkAMPM(hour)).toString();
        return time;
    }
    private static String pad(int date) {
        if (date >= 10)
            return String.valueOf(date);
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("0").append(String.valueOf(date));
        return stringBuilder.toString();
    }
    private String convert2digits(int date) {
        if (date < 10) {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("0").append(date);
            return stringBuilder.toString();
        }
        return String.valueOf(date);
    }
    private String checkAMPM(int time) {
        return (time < 12) ? "AM" : "PM";
    }
    public double parseDouble(Number number){
        double val =0;
        if(number!=null) val= number.doubleValue();
        return val;

    }

    private void fetchAllOrderRequest(){

        Query database = FirebaseDatabase.getInstance().getReference().child("orderrequest").orderByChild("status").equalTo("confirmed");
        database.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key = (String) childSnapShot.getKey();
                    String status1 = (String) childSnapShot.child("status1").getValue();
                    String payment_time = (String) childSnapShot.child("payment_time").getValue();

                    String buyerid = (String) childSnapShot.child("buyerid").getValue();
                    String sellerimg = (String) childSnapShot.child("sellerimg").getValue();
                    String sellertitle = (String) childSnapShot.child("sellertitle").getValue();

                    Log.d("calculateLate_", "key: "+key+ "->status1: "+status1+ "->payment_time: "+payment_time);

                    if(status1.equals("Item Delivered") || status1.equals("Item Received")){
                        calculateLate(key,payment_time, sellertitle, sellerimg, buyerid);

                    }




                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) { }
        });
    }








    private void getShopInfo(String id){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("userid").equalTo(id);
        rootmembers.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key = (String) childSnapShot.getKey();
                    sellerid =key;
                    String email_verification= (String) childSnapShot.child("email_verification").getValue();
                      if(email_verification.equals("unverified")) {

                          showDialogVerify(key);

                        return;

                    }

                }
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });
    }
    private void showDialogVerify(String key) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.dialog_header_polygon);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setCancelable(false);
        ((TextView) dialog.findViewById(R.id.txtTitle)).setText("Verify Your Email");
        ((TextView) dialog.findViewById(R.id.txtContent)).setText("In order to boost the validity of your profile, We will be sending a verification link directly to your email address. Please confirm.");
        ((Button) dialog.findViewById(R.id.bt_join)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setDialogProgress();
                dialogpmsg.setText("Sending verification link to your email...");
                dialogprogress.show();
                sendEmailVerification(key,dialog);

                // Toast.makeText(getApplicationContext(), "Button Join Clicked", Toast.LENGTH_SHORT).show();
            }
        });

        ((Button) dialog.findViewById(R.id.bt_decline)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                // Toast.makeText(getApplicationContext(), "Button Decline Clicked", Toast.LENGTH_SHORT).show();
            }
        });


        dialog.show();
    }
    private void getMyPersonalInfo(String id){

        DatabaseReference rootmembers = FirebaseDatabase.getInstance().getReference().child("Users").child(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                String name= (String) dataSnapshot.child("name").getValue();
                getSupportActionBar().setSubtitle(name);

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }




    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Dashboard");

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
       // Tools.setSystemBarColor(this);
    }
    private void initComponent() {

        ViewPager2 viewPager2 = findViewById(R.id.viewPager);
        viewPager2.setAdapter(new OrdersPagerAdapter(this));
        TabLayout tab_layoutmain = (TabLayout) findViewById(R.id.tab_layoutmain);
        TabLayoutMediator  tabLayoutMediator = new TabLayoutMediator(
                tab_layoutmain, viewPager2, new TabLayoutMediator.TabConfigurationStrategy() {
            @Override
            public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                switch (position){
                    case 0:{
                        tab.setText("My Request");
                        tab.setIcon(R.drawable.ic_sent);
                        //getNotif(currentid,tab,"request");
                    //   setBadge(tab, 100,4);

                        break;
                    }
                    case 1:{
                        tab.setText("Borrower");
                        tab.setIcon(R.drawable.ic_receive);
                       // getNotif(currentid,tab,"borrower");
                      //  setBadge(tab, 4,3);
                        break;
                    }
                }
            }
        }
        );
        tabLayoutMediator.attach();

        setTabSelected(tab_layoutmain);
    }
    private void deleteNotif(String id, String type){
        DatabaseReference root= FirebaseDatabase.getInstance().getReference().child("notif_req").child(id);
        if(type.equals("request")) root= FirebaseDatabase.getInstance().getReference().child("notif_req").child(id);
        if(type.equals("borrower")) root= FirebaseDatabase.getInstance().getReference().child("notif_borr").child(id);
        if(type.equals("notification")) root= FirebaseDatabase.getInstance().getReference().child("notif_acc").child(id);
        if(type.equals("message")) root= FirebaseDatabase.getInstance().getReference().child("notif_msg").child(id);
        root.removeValue();

    }
    private void setTabSelected(TabLayout tab_layoutmain){
        tab_layoutmain.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()){
                    case 0:{
                        deleteNotif(currentid,"request");
                          clearBadgeTab(tab);
                        break;
                    }
                    case 1:{
                        deleteNotif(currentid,"borrower");
                        clearBadgeTab(tab);
                        break;
                    }
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                   }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });
    }
    public int parseInt(Number number){
        int val =0;
        if(number!=null) val= number.intValue();
        return val;

    }

    private void getNotifNav(String id,BottomNavigationView navigation,int pos,String type){

        Query root = FirebaseDatabase.getInstance().getReference().child("notif_acc").child(id);
        if(type.equals("notif"))  root = FirebaseDatabase.getInstance().getReference().child("notif_acc").child(id);
        if(type.equals("msg"))  root = FirebaseDatabase.getInstance().getReference().child("notif_msg").child(id);

        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int count = parseInt(dataSnapshot.getChildrenCount());
                if(count>0) setBadgeBottom(navigation,pos, count, 3);

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }

    private void getNotif(String id,TabLayout.Tab tab,String type){

        Query root = FirebaseDatabase.getInstance().getReference().child("notif_req").child(id);
        if(type.equals("request")) root= FirebaseDatabase.getInstance().getReference().child("notif_req").child(id);
        if(type.equals("borrower")) root= FirebaseDatabase.getInstance().getReference().child("notif_borr").child(id);

        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int count = parseInt(dataSnapshot.getChildrenCount());
                if(count>0)  setBadge(tab,count,3);

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }

    private void setBadge(TabLayout.Tab tab,int count,int max){
        BadgeDrawable badgeDrawable =tab.getOrCreateBadge();
        badgeDrawable.setBackgroundColor(ContextCompat.getColor(getApplicationContext(),R.color.colorAccent));
        badgeDrawable.setVisible(true);
        badgeDrawable.setNumber(count);
        badgeDrawable.setMaxCharacterCount(max);

    }
    private void setBadgeBottom(BottomNavigationView navigation,int pos,int count,int max){
        BadgeDrawable badgeDrawable =navigation.getOrCreateBadge(pos);
        if(badgeDrawable!=null) {
            badgeDrawable.setBackgroundColor(ContextCompat.getColor(getApplicationContext(), R.color.colorAccent));
            badgeDrawable.setVisible(true);
            badgeDrawable.setNumber(count);
            badgeDrawable.setMaxCharacterCount(max);
        }

    }
    private void clearBadgeBottom(BottomNavigationView navigation,int pos){
        BadgeDrawable badgeDrawable =navigation.getBadge(pos);
        if(badgeDrawable!=null){
            badgeDrawable.clearNumber();
            badgeDrawable.setVisible(false);
        }

    }
    private void clearBadgeTab(TabLayout.Tab tab){
        BadgeDrawable badgeDrawable =tab.getBadge();
        if(badgeDrawable!=null){
            badgeDrawable.clearNumber();
            badgeDrawable.setVisible(false);
        }

    }
    private void setBottomNavigation(){
        navigation = (BottomNavigationView) findViewById(R.id.navigation);

     //   setBadgeBottom(navigation,R.id.navigation_home, 2000, 4);
      //  setBadgeBottom(navigation,R.id.navigation_tools, 10, 3);
     //   setBadgeBottom(navigation,R.id.navigation_notification, 100, 3);
      //  setBadgeBottom(navigation,R.id.navigation_messages, 1000, 3);
        //setBadgeBottom(navigation,R.id.navigation_profile, 1, 3);

        getNotifNav(currentid ,navigation,R.id.navigation_notification,"notif");
        getNotifNav(currentid ,navigation,R.id.navigation_messages,"msg");



        navigation.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {

            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Intent intent;

                switch (item.getItemId()) {
                    case R.id.navigation_home:
                        //clearBadgeBottom(navigation,R.id.navigation_home);
                        /*
                        intent = new Intent(getApplicationContext(), MainActivity.class);
                        startActivity(intent);

                        */
                          finish();
                        return false;
                    case R.id.navigation_tools:
                       //  clearBadgeBottom(navigation,R.id.navigation_tools);
                         intent = new Intent(getApplicationContext(), MyTools.class);
                         intent.putExtra("sellerid", sellerid);

                        startActivity(intent);
                        return false;
                    case R.id.navigation_notification:
                        deleteNotif(currentid,"notification");
                          clearBadgeBottom(navigation,R.id.navigation_notification);
                         intent = new Intent(getApplicationContext(), Notification.class);
                        startActivity(intent);
                        return false;
                    case R.id.navigation_messages:
                        deleteNotif(currentid,"message");
                         clearBadgeBottom(navigation,R.id.navigation_messages);
                        intent = new Intent(getApplicationContext(), Messages.class);
                        startActivity(intent);
                        return false;
                    case R.id.navigation_profile:
                     //   clearBadgeBottom(navigation,R.id.navigation_profile);
                        intent = new Intent(getApplicationContext(), Profile.class);
                        startActivity(intent);
                        return false;
                }
                return false;
            }
        });


    }
    private void setupViewPagerMain(ViewPager viewPager) {
        viewPagerAdapter = new SectionsPagerAdapter(getSupportFragmentManager());
        viewPagerAdapter.addFragment(FragmentSent.newInstance(), "SENT");    // index 0
        viewPagerAdapter.addFragment(FragmentReceived.newInstance(), "RECEIVED");   // index 1
        viewPager.setAdapter(viewPagerAdapter);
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


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_cart_setting, menu);
        return true;
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        }   if (item.getItemId() == R.id.action_card) {
            startActivity(new Intent(MyAccount.this, Wallet.class));
            return true;
        }if (item.getItemId() == R.id.action_cart) {
            startActivity(new Intent(MyAccount.this, ShoppingCart.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    public void onBackPressed() {
        finish();
    }
}