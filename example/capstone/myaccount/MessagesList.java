package com.example.capstone.myaccount;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.capstone.R;
import com.example.capstone.adapter.AdapterListInbox;
import com.example.capstone.adapter.MessageListAdapter;
import com.example.capstone.model.Inbox;
import com.example.capstone.service.MyQuery;
import com.example.capstone.utils.Tools;
import com.example.capstone.widget.LineItemDecoration;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.droidsonroids.gif.GifImageView;

public class MessagesList extends AppCompatActivity {
    private View parent_view;
    private RecyclerView recyclerView;

    private EditText txtmsg;
    private Button btnSendMsg;

    private MessageListAdapter mAdapter;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private String timeStatus="";
    private MyQuery myQuery= new MyQuery();
    private String key_sender,key_receiver,myname,from,status,img,new_msg_key;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages_list);
        mypersonaldetails();
        getIntentData();
        initToolbar();

        initComponent();
        getMessagesData(getApplicationContext());

        btnSendMsg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String message =  txtmsg.getText().toString();
                if(!TextUtils.isEmpty(message)){
                    sendMessage(message);
                    receiverMessage(message);
                    InboxSendtoTop();
                    updateInbox(message);
                    sendNotif(key_receiver);

                    txtmsg.setText("");
                }

            }
        });
    }
    private void InboxSendtoTop(){
        Query database = FirebaseDatabase.getInstance().getReference().child("messages").child(key_receiver).orderByChild("sender_id").equalTo(key_sender);
        database.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key = (String) childSnapShot.getKey();
                    Log.d("key_receiver", "key: "+key);
                    Log.d("key_receiver", "new_msg_key: "+new_msg_key);
                    if(new_msg_key!=key && new_msg_key!=null && new_msg_key!=""){
                        Log.d("key_receiver", "will delete: "+key);
                      removeInbox( key);
                    }



                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) { }
        });

    }
    private void removeInbox(String key){
         DatabaseReference root= FirebaseDatabase.getInstance().getReference().child("messages").child(key_receiver).child(key);
          root.removeValue();
    }

    private void updateInbox(String message){
        String date_today= setCurrentDate();
        String time_today= setCurrentTime();

        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("messages").child(key_receiver);
        Map<String,Object> map = new HashMap<String,Object>();
        String temp_key  = root.push().getKey();
        new_msg_key=temp_key;
        root.updateChildren(map);
        DatabaseReference message_root = root.child(temp_key);
        Map<String,Object> map2 = new HashMap<String,Object>();
        map2.put("sender_id", key_sender);
        map2.put("receiver_id", key_receiver);
        map2.put("date", date_today);
        map2.put("img",img);
        map2.put("message", message);
        map2.put("name",myname);
        map2.put("status","active");
        map2.put("time", time_today);
        message_root.updateChildren(map2);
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
        map2.put("receiver_id", key_receiver);
        map2.put("msg", message);
        map2.put("date", date_today);
        map2.put("time", time_today);
        message_root.updateChildren(map2);

    }

    private void sendNotif(String id) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("notif_msg").child(id);
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("date", setCurrentDate());
        root.updateChildren(map);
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
        map2.put("receiver_id", key_receiver);
        map2.put("msg", message);
        map2.put("date", date_today);
        map2.put("time", time_today);
        message_root.updateChildren(map2);

    }

    private void getTimeRecord(String id){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("online").orderByKey().equalTo(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.getChildrenCount()==0) {
                    timeStatus ="OFFLINE";
                    getSupportActionBar().setSubtitle(timeStatus);
                }
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String date= (String) childSnapShot.child("date").getValue();
                    String time1= (String) childSnapShot.child("time1").getValue();
                    timeStatus= myQuery.dateTimeDiff(date,time1);
                    getSupportActionBar().setSubtitle(timeStatus);
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });

    }
    private void getIntentData() {
        try {

            key_sender = currentid;


            key_receiver = getIntent().getExtras().getString("key_receiver");
            from = getIntent().getExtras().getString("from");
            status = getIntent().getExtras().getString("status");
            img = getIntent().getExtras().getString("img");
            Log.d("key_receiver", "key_sender: "+key_sender);
            Log.d("key_receiver", "key_receiver: "+key_receiver);
            getTimeRecord(key_receiver);
    /*

            Log.d("key_receiver", "status: "+status);
            Log.d("key_receiver", "img: "+img);


            key_sender= "DQvu1Zk7GrgGNTQnaLEzjKmyV073";
            key_receiver= "RhRbkZPTYJdS1U7Eefh6Ws9wZeO2";
            from= "Stawberry Jam";
            myname= "Reban Cliff Fajardo";
            status = "active";
            img = "https://firebasestorage.googleapis.com/v0/b/toolboxrentalapp.appspot.com/o/photo_male_7.jpg?alt=media&token=7bbe0ddd-65a7-4b99-a30a-9aaad4a75db9";
*/
        }catch(Exception e){
            Toast.makeText(MessagesList.this, "Invalid intent:"+e, Toast.LENGTH_SHORT).show();
        }
    }
     private void getMessagesData(Context ctx) {
        List<Inbox> items =new ArrayList<Inbox>();
          mAdapter = new MessageListAdapter(ctx, items);
        recyclerView.setAdapter(mAdapter);
         DatabaseReference database = FirebaseDatabase.getInstance().getReference().child("messages_specific").child(key_sender+"_"+key_receiver);
         database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter = new MessageListAdapter(ctx, items);
                recyclerView.setAdapter(mAdapter);

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

                    String key = (String) childSnapShot.getKey();
                    String date = (String) childSnapShot.child("date").getValue();
                    String from = (String) childSnapShot.child("from").getValue();
                    String msg = (String) childSnapShot.child("msg").getValue();
                    String sender_id = (String) childSnapShot.child("sender_id").getValue();
                    String time = (String) childSnapShot.child("time").getValue();

                    Inbox obj = new Inbox();

                    obj.from = from;
                    obj.message = msg;
                    obj.date = date;
                    obj.time = time;
                    obj.imgUrl = img;
                    obj.sender_id = sender_id;
                    obj.key = key;
                    if (sender_id.equals(currentid)){
                        obj.msg_pos ="owner";
                    }else{
                        obj.msg_pos ="other";
                    }


                    items.add(obj);


                }
                mAdapter = new MessageListAdapter(ctx, items);
                recyclerView.setAdapter(mAdapter);
                mAdapter.notifyDataSetChanged();


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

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
    private void initComponent() {

        recyclerView = (RecyclerView) findViewById(R.id.recycler_gchat);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getApplicationContext());
        linearLayoutManager.setStackFromEnd(true);
        recyclerView.setLayoutManager(linearLayoutManager);
    //    recyclerView.setLayoutManager(new LinearLayoutManager(this));
    //     recyclerView.setHasFixedSize(true);
       // recyclerView.scrollToPosition(mMessages.Count-1);

        txtmsg=(EditText) findViewById(R.id.txtmsg);
        btnSendMsg= (Button) findViewById(R.id.btnSendMsg);

    }
    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(from);


        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Tools.setSystemBarColor(this);
        toolbar.getChildAt(0).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                finish();
            }
        });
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
        String time=(new StringBuilder().append(convert2digits(convert12hr(hour))).append(":").append(convert2digits(minute))).append(" ").append(checkAMPM(hour)).toString();
        return time;
    }
    public int convert12hr(int hour) {
        return (hour > 12) ? (hour - 12) : ((hour == 0) ? 12 : hour);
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