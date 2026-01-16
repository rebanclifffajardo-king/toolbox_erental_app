package com.example.capstone.myaccount;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.capstone.R;
import com.example.capstone.utils.Tools;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class MessagesDirect extends AppCompatActivity {
    //This is not been used yet. Refer to MessagesList

















    private EditText txtmsg;
    private Button btnSendMsg;
    private TextView chat_conversation;
    LinearLayout layout;
    RelativeLayout layout_2;
    ScrollView scrollView;

    private String key_sender,key_receiver,myname,from,status,img;

    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages_direct);
        layout = (LinearLayout) findViewById(R.id.layout1);
        scrollView = (ScrollView)findViewById(R.id.scrollView);
        layout_2 = (RelativeLayout)findViewById(R.id.layout2);

        txtmsg=(EditText) findViewById(R.id.txtmsg);
        btnSendMsg= (Button) findViewById(R.id.btnSendMsg);
        mypersonaldetails();
        getIntentData();

        DatabaseReference db = FirebaseDatabase.getInstance().getReference().child("messages_specific").child(key_sender+"_"+key_receiver);
        getMessages(db);


        btnSendMsg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String message =  txtmsg.getText().toString();
                sendMessage(message);
                receiverMessage(message);
            }
        });


    }
    public void mypersonaldetails() {
        DatabaseReference db = FirebaseDatabase.getInstance().getReference().child("Users").child(currentid);

        db.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                String nameVal = (String) dataSnapshot.child("name").getValue();
                myname =nameVal;
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });


    }
    private void getIntentData() {
        try {
            /*
            key_sender = currentid;
            key_receiver = getIntent().getExtras().getString("key_receiver");
            from = getIntent().getExtras().getString("from");
            status = getIntent().getExtras().getString("status");
            img = getIntent().getExtras().getString("img");

*/

            key_sender= "DQvu1Zk7GrgGNTQnaLEzjKmyV073";
            key_receiver= "RhRbkZPTYJdS1U7Eefh6Ws9wZeO2";
            from= "Stawberry Jam";
            myname= "Reban Cliff Fajardo";
            status = "active";
            img = "https://firebasestorage.googleapis.com/v0/b/toolboxrentalapp.appspot.com/o/photo_male_7.jpg?alt=media&token=7bbe0ddd-65a7-4b99-a30a-9aaad4a75db9";

        }catch(Exception e){
            Toast.makeText(MessagesDirect.this, "Invalid intent:"+e, Toast.LENGTH_SHORT).show();
        }
    }
    private void sendMessage(String message){
       String date_today= setCurrentDate();
       String time_today= setCurrentTime();

        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("messages_specific").child(key_sender+"_"+key_receiver);
        Map<String,Object> map = new HashMap<String,Object>();
        String temp_key  = root.push().getKey();
        root.updateChildren(map);
        DatabaseReference message_root = root.child(temp_key);
        Map<String,Object> map2 = new HashMap<String,Object>();
        map2.put("from",myname);
        map2.put("sender_id",currentid);
        map2.put("msg", message);
        map2.put("date", date_today);
        map2.put("time", time_today);
        message_root.updateChildren(map2);

    }
    private void receiverMessage(String message){
        String date_today= setCurrentDate();
        String time_today= setCurrentTime();

        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("messages_specific").child(key_receiver+"_"+key_sender);
        Map<String,Object> map = new HashMap<String,Object>();
        String temp_key  = root.push().getKey();
        root.updateChildren(map);
        DatabaseReference message_root = root.child(temp_key);
        Map<String,Object> map2 = new HashMap<String,Object>();
        map2.put("from",myname);
        map2.put("sender_id",currentid);
        map2.put("msg", message);
        map2.put("date", date_today);
        map2.put("time", time_today);
        message_root.updateChildren(map2);

    }
    private void getMessages(DatabaseReference root){
        root.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot dataSnapshot, String s) {
                Iterator i= dataSnapshot.getChildren().iterator();
                while (i.hasNext()){
                    String chat_msg, chat_user_name,chat_date,chat_sender_id,chat_time;
                    chat_date= (String) ((DataSnapshot)i.next()).getValue();
                    chat_user_name= (String) ((DataSnapshot)i.next()).getValue();
                    chat_msg = (String) ((DataSnapshot)i.next()).getValue();
                    chat_sender_id = (String) ((DataSnapshot)i.next()).getValue();
                    chat_time = (String) ((DataSnapshot)i.next()).getValue();

                    if(chat_sender_id.equals(currentid)){
                        addMessageBox("" + chat_msg, 1,chat_date,chat_time);
                    }
                    else{
                        addMessageBox(chat_user_name + ":\n" + chat_msg, 2,chat_date,chat_time);
                    }
                    // chat_conversation.append( chat_msg+  " : " + chat_user_name + "\n ");
                }
                //  Map map = dataSnapshot.getValue(Map.class);
                //  String message = map.get("msg").toString();
                //  String userName = map.get("from").toString();

                //  if(userName.equals(currentuser)){
                //   addMessageBox("You:\n" + message, 1);
                //  }
                //  else{
                //   addMessageBox(name + ":-\n" + message, 2);
                //  }
                // append_chat_conversation(dataSnapshot);
            }

            @Override
            public void onChildChanged(DataSnapshot dataSnapshot, String s) {
                //append_chat_conversation(dataSnapshot);
            }

            @Override
            public void onChildRemoved(DataSnapshot dataSnapshot) {

            }

            @Override
            public void onChildMoved(DataSnapshot dataSnapshot, String s) {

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
    public void addMessageBox(String message, int type,String date, String time){
        TextView textView = new TextView(MessagesDirect.this);


        textView.setText(message);
        textView.setTextColor(Color.parseColor("#ffffff"));
        textView.setPadding(20,20,20,20);
        TextView textView1 = new TextView(MessagesDirect.this);

        ImageView imgProf = new ImageView(MessagesDirect.this);
       // Tools.displayImageRoundUrl(getApplicationContext(), imgProf,img);
        displayImage(getApplicationContext(), imgProf, img);

        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(100, 100);
        imgProf.setLayoutParams(layoutParams);

        String date_today= setCurrentDate();





        if(date.equals(date_today)){

            textView1.setText(date+" "+time);
        }else{
            textView1.setText(date+" "+time);
        }


        textView1.setTextColor(Color.parseColor("#a4a1a1"));
        textView1.setPadding(20,5,20,5);
        textView1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp2.weight = 1.0f;
        lp2.setMargins(10,10,10,10);

        if(type == 1) {

            lp2.gravity = Gravity.RIGHT;
            textView.setBackground( getResources().getDrawable(R.drawable.rounded_rectangle_blue));
            //    textView.setBackgroundResource(R.drawable.bubble_in);

        }
        else{
            lp2.gravity = Gravity.LEFT;
            textView.setBackground( getResources().getDrawable(R.drawable.rounded_rectangle_orange));
            // textView.setBackgroundResource(R.drawable.bubble_out);
            layout.addView(imgProf);
        }

        textView.setLayoutParams(lp2);
        textView1.setLayoutParams(lp2);


        layout.addView(textView);
        layout.addView(textView1);

        scrollView.fullScroll(View.FOCUS_DOWN);
        txtmsg.setText("");
    }



    private String setCurrentDate() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);
        String toDay = (new StringBuilder().append(pad(month + 1)).append("/").append(pad(day)).append("/").append(year)).toString();
        return toDay;
    }
    private String setCurrentTime() {
        final Calendar c = Calendar.getInstance();
        int hour =  c.get(Calendar.HOUR_OF_DAY);
        int minute =  c.get(Calendar.MINUTE);
        String time=(new StringBuilder().append(convert2digits(hour)).append(":").append(convert2digits(minute))).append(" ").append(checkAMPM(hour)).toString();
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

    @Override
    public void onBackPressed() {
        finish();
    }
}