package com.example.capstone;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.capstone.adapter.AdapterGridShopProductCard;
import com.example.capstone.adapter.AdapterListItem;
import com.example.capstone.adapter.AdapterReviewNameList;
import com.example.capstone.model.ReviewListName;
import com.example.capstone.model.ShopCategory;
import com.example.capstone.model.ShopProduct;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import pl.droidsonroids.gif.GifImageView;

public class ReviewList extends AppCompatActivity {
    private ImageView imgEmpty;
    private GifImageView gificon;
    private RecyclerView recyclerItems;
      private AdapterReviewNameList mAdapter;
      private String shopid;
    private DataSnapshot itemDbReview;
    private View lyt_rating5,lyt_rating4,lyt_rating3,lyt_rating2,lyt_rating1,lyt_progress;
      private TextView txtRateCount5,txtRateCount4,txtRateCount3,txtRateCount2,txtRateCount1,txtRevAll;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review_list);
        initToolbar();
        initComponent();
        getIntentData();

    }
    private void getIntentData() {
        //shopid = "-MMJiLdkTR38XUIqfRSr";
        shopid =getIntent().getExtras().getString("shopid");
        getReviewDB(getApplicationContext(),shopid);

        lyt_rating5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                displayReviewFilter(5);
            }
        });

        lyt_rating4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                displayReviewFilter(4);
            }
        });
        lyt_rating3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                displayReviewFilter(3);
            }
        });
        lyt_rating2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                displayReviewFilter(2);
            }
        });
        lyt_rating1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                displayReviewFilter(1);
            }
        });
        txtRevAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getReviewDB(getApplicationContext(),shopid);
            }
        });


    }
    private void displayReviewFilter(float rateCount){
        lyt_progress.setVisibility(View.VISIBLE);
        gificon.setVisibility(View.VISIBLE);
        mAdapter = new AdapterReviewNameList(getApplicationContext(), fetchDatabaseFilter( itemDbReview, rateCount));
        recyclerItems.setAdapter(mAdapter);
        mAdapter.notifyDataSetChanged();
        ViewAnimation.fadeOut(gificon);
        lyt_progress.setVisibility(View.GONE);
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
    private void setCountRating(DataSnapshot dataSnapshot){
        int count1 =0,count2=0,count3=0,count4=0,count5=0;
        for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
            float rating = parseFloat((Number) childSnapShot.child("rating").getValue());
            if(rating==5) count5++;
            if(rating==4) count4++;
            if(rating==3) count3++;
            if(rating==2) count2++;
            if(rating==1) count1++;
        }

        txtRateCount5.setText("( "+String.valueOf(count5)+" )");
        txtRateCount4.setText("( "+String.valueOf(count4)+" )");
        txtRateCount3.setText("( "+String.valueOf(count3)+" )");
        txtRateCount2.setText("( "+String.valueOf(count2)+" )");
        txtRateCount1.setText("( "+String.valueOf(count1)+" )");

    }
    private List<ReviewListName> fetchDatabaseFilter(DataSnapshot dataSnapshot,float rateCount){

        List<ReviewListName> items = new ArrayList<ReviewListName>();
        for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

            String key = (String) childSnapShot.getKey();
            String date = (String) childSnapShot.child("date").getValue();
            String description = (String) childSnapShot.child("description").getValue();
            String img = (String) childSnapShot.child("img").getValue();
            String name = (String) childSnapShot.child("name").getValue();
            float rating = parseFloat((Number) childSnapShot.child("rating").getValue());
            if(rateCount==rating){
                ReviewListName obj = new ReviewListName();
                obj.key = key;
                obj.img = img;
                obj.name = name;
                obj.rating = rating;
                obj.description = description;
                obj.date = changeDateFormat(date);

                items.add(obj);
            }
        }
        return items;
    }
    public float parseFloat(Number number){
        float val =0;
        if(number!=null) val= number.floatValue();
        return val;

    }
    private void getReviewDB(Context ctx, String shopid) {
        lyt_progress.setVisibility(View.VISIBLE);
     gificon.setVisibility(View.VISIBLE);
        List<ReviewListName> items = new ArrayList<ReviewListName>();
        mAdapter = new AdapterReviewNameList(ctx, items);
        recyclerItems.setAdapter(mAdapter);
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").child(shopid).child("review");
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter = new AdapterReviewNameList(ctx, items);
                recyclerItems.setAdapter(mAdapter);
                itemDbReview = dataSnapshot; //for counting review items

                if(dataSnapshot.getChildrenCount()>0)setCountRating(dataSnapshot);
                if(dataSnapshot.getChildrenCount()==0) imgEmpty.setVisibility(View.VISIBLE);
                if(dataSnapshot.getChildrenCount()>0) imgEmpty.setVisibility(View.GONE);

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

                    String key = (String) childSnapShot.getKey();
                    String date = (String) childSnapShot.child("date").getValue();
                    String description = (String) childSnapShot.child("description").getValue();
                    String img = (String) childSnapShot.child("img").getValue();
                    String name = (String) childSnapShot.child("name").getValue();
                    float rating = parseFloat((Number) childSnapShot.child("rating").getValue());

                    ReviewListName obj = new ReviewListName();
                    obj.key = key;
                    obj.img = img;
                    obj.name = name;
                    obj.rating = rating;
                    obj.description = description;
                    obj.date = changeDateFormat(date);

                    items.add(obj);


                }

                mAdapter= new AdapterReviewNameList(ctx, items);
                recyclerItems.setAdapter(mAdapter);
                mAdapter.notifyDataSetChanged();
              ViewAnimation.fadeOut(gificon);
              lyt_progress.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });




    }

    private void initComponent() {
        imgEmpty = (ImageView) findViewById(R.id.imgEmpty);
        recyclerItems = (RecyclerView) findViewById(R.id.recyclerItems);
        gificon=(GifImageView) findViewById(R.id.gificon);
        txtRateCount5=(TextView) findViewById(R.id.txtRateCount5);
        txtRateCount4=(TextView) findViewById(R.id.txtRateCount4);
        txtRateCount3=(TextView) findViewById(R.id.txtRateCount3);
        txtRateCount2=(TextView) findViewById(R.id.txtRateCount2);
        txtRateCount1=(TextView) findViewById(R.id.txtRateCount1);
        lyt_rating5=  findViewById(R.id.lyt_rating5);
        lyt_rating4=  findViewById(R.id.lyt_rating4);
        lyt_rating3=  findViewById(R.id.lyt_rating3);
        lyt_rating2=  findViewById(R.id.lyt_rating2);
        lyt_rating1=  findViewById(R.id.lyt_rating1);
        txtRevAll=  findViewById(R.id.txtRevAll);
        lyt_progress=  findViewById(R.id.lyt_progress);

        recyclerItems.setLayoutManager(new LinearLayoutManager(this));
        recyclerItems.setHasFixedSize(true);
        recyclerItems.setNestedScrollingEnabled(false);



    }
    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Ratings");
        Tools.setSystemBarColor(this);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        } else {
            Toast.makeText(getApplicationContext(), item.getTitle(), Toast.LENGTH_SHORT).show();
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    public void onBackPressed() {
        finish();
    }
}