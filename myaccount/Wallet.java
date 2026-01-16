package com.example.capstone.myaccount;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.widget.TextViewCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.capstone.R;
import com.example.capstone.TransferMoney;
import com.example.capstone.adapter.AdapterWallet;
import com.example.capstone.model.OrderList;
import com.example.capstone.model.WalletInfo;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import pl.droidsonroids.gif.GifImageView;

public class Wallet extends AppCompatActivity {
    private RecyclerView recyclertrans;
     private AdapterWallet mAdapter;
    private TextView txtAmountBal,txtStatus,txtAccountName;
    private ImageButton btnTopup;
    private View lyt_transfer,lyt_top_up;
    private LinearLayout lyt_progress;
    private GifImageView gificon;
    private ImageView imgEmpty;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallet);
        initToolbar();

        gificon= findViewById(R.id.gificon);
        lyt_progress= findViewById(R.id.lyt_progress);
        imgEmpty= findViewById(R.id.imgEmpty);
        gificon.setVisibility(View.VISIBLE);
        recyclertrans = (RecyclerView) findViewById(R.id.recyclertrans);
        recyclertrans.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager =new LinearLayoutManager(this);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        recyclertrans.setLayoutManager(linearLayoutManager);

        txtAccountName = findViewById(R.id.txtAccountName);
        txtStatus = findViewById(R.id.txtStatus);
        txtAmountBal = findViewById(R.id.txtAmountBal);
        btnTopup = findViewById(R.id.btnTopup);
        lyt_transfer = findViewById(R.id.lyt_transfer);
        lyt_top_up = findViewById(R.id.lyt_top_up);

        getWallet(currentid);
        getWalletTrans(getApplicationContext(),currentid);

        lyt_top_up.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                topupAcc();
            }
        });

        btnTopup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                topupAcc();
            }
        });


    }
    private void transferAmt(double balance, String accnum, String accname, String accimg, String phone){
        Intent intent= new Intent(getApplicationContext(), TransferMoney.class);
        intent.putExtra("balance", balance);
        intent.putExtra("accnum", accnum);
        intent.putExtra("accname", accname);
        intent.putExtra("accimg", accimg);
        intent.putExtra("phonenumber", phone);
        startActivity(intent);
    }
    private void topupAcc(){

        Intent intent= new Intent(getApplicationContext(), CheckWallet.class);
        intent.putExtra("accname", txtAccountName.getText().toString());
        startActivity(intent);
    }

    public double parseDouble(Number number){
        double val =0;
        if(number!=null) val= number.doubleValue();
        return val;

    }

    private String changeDateFormat(String dateString){
        SimpleDateFormat form = new SimpleDateFormat("MM/dd/yyyy");
        java.util.Date date = null;
        try
        {
            date = form.parse(dateString);
        }
        catch (ParseException e)
        {

            e.printStackTrace();
        }
        SimpleDateFormat postFormater = new SimpleDateFormat("MMM dd, yyyy");
        String newDateStr = postFormater.format(date);
        return newDateStr;
    }
    private void getWalletTrans(Context ctx, String id){
         List<WalletInfo> items = new ArrayList<WalletInfo>();
        mAdapter = new AdapterWallet(ctx, items);
        recyclertrans.setAdapter(mAdapter);
        DatabaseReference rootmembers = FirebaseDatabase.getInstance().getReference().child("wallet_trans").child(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter = new AdapterWallet(ctx, items);
                recyclertrans.setAdapter(mAdapter);
                if(dataSnapshot.getChildrenCount()==0) imgEmpty.setVisibility(View.VISIBLE);
                if(dataSnapshot.getChildrenCount()>0) imgEmpty.setVisibility(View.GONE);
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

                    String key = (String) childSnapShot.getKey();
                    String time = (String) childSnapShot.child("time").getValue();
                    String date = (String) childSnapShot.child("date").getValue();
                    double amount = parseDouble((Number) childSnapShot.child("amount").getValue());
                    String type = (String) childSnapShot.child("type").getValue();


                    WalletInfo obj = new WalletInfo();
                    obj.key = key;
                    obj.time = time;
                    obj.date = changeDateFormat(date);
                    obj.amount = amount;
                    obj.type = type;
                    items.add(obj);
                }
                 mAdapter = new AdapterWallet(ctx, items);
                 recyclertrans.setAdapter(mAdapter);
                 mAdapter.notifyDataSetChanged();

                 ViewAnimation.fadeOut(gificon);
                 lyt_progress.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void getWallet(String id){

        DatabaseReference rootmembers = FirebaseDatabase.getInstance().getReference().child("wallet").child(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                double balance = parseDouble((Number) dataSnapshot.child("balance").getValue());
                String date= (String) dataSnapshot.child("date").getValue();
                String accnum= (String) dataSnapshot.child("accnum").getValue();
                String accname= (String) dataSnapshot.child("name").getValue();
                String accimg= (String) dataSnapshot.child("img").getValue();
                String phone= String.valueOf(dataSnapshot.child("phone").getValue());

                txtAmountBal.setText("₱ "+String.valueOf(String.format("%.2f", balance)));
               // txtStatus.setText("My Balance as of "+changeDateFormat(date));
                txtStatus.setText(accnum);
                txtAccountName.setText(accname);

                lyt_transfer.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        transferAmt(balance, accnum,accname,accimg,phone);
                    }
                });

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
        getSupportActionBar().setTitle("My Wallet");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        //   Tools.setSystemBarColor(this);
        toolbar.getChildAt(0).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                finish();
            }
        });
    }
    @Override
    public void onBackPressed() {
        finish();
    }
}