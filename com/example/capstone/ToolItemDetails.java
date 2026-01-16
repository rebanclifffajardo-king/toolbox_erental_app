package com.example.capstone;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatRatingBar;
import androidx.appcompat.widget.Toolbar;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.capstone.adapter.AdapterGridShopProductCard;
import com.example.capstone.adapter.AdapterOrderList;
import com.example.capstone.adapter.AdapterReviewList;
import com.example.capstone.model.OrderList;
import com.example.capstone.model.ReviewList;
import com.example.capstone.model.ShopProduct;
import com.example.capstone.myaccount.Wallet;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
import com.example.capstone.widget.SpacingItemDecoration;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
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

public class ToolItemDetails extends AppCompatActivity {
    private View parent_view;

    private ImageButton bt_toggle_reviews, bt_toggle_delivery, bt_toggle_description;
    private View lyt_expand_reviews, lyt_expand_delivery, lyt_expand_description;
    private NestedScrollView nested_scroll_view;
    private ImageView imgHeader;
    private TextView txtName,txtType,txtreview,txtprice; //,txtdescription
    private TextView txtCategory_,txtCondition_,txtType_,txtBrand_,txtdelivery;
    private RatingBar itemrating;
    private FloatingActionButton fab;

    private RecyclerView recyclerReviews;
    private AdapterReviewList mAdapter;


    String key,id,ownerid,ownername,ownerimg,name,modeofdelivery,imgUrl,price,type,brand,condition,delivery, category,classification;
    float ave_rate;
    int tot_rev,maxqty;
    String owner_address;
    double totalamt;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tool_item_details);
        parent_view = findViewById(R.id.parent_view);
        recyclerReviews = (RecyclerView) findViewById(R.id.recyclerReviews);
        recyclerReviews.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager =new LinearLayoutManager(this);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        recyclerReviews.setLayoutManager(linearLayoutManager);




        initToolbar();
        initComponent();
        getIntentData();
        setValues();
        initRatingComponent(this,key);
    }


    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar2);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Details");
        Tools.setSystemBarColor(this);
       getSupportActionBar().setDisplayHomeAsUpEnabled(true);

    }
    public float parseFloat(Number number){
        float val =0;
        if(number!=null) val= number.floatValue();
        return val;

    }
    private void initRatingComponent(Context ctx,String id) {
        final LinearLayout lyt_progress = (LinearLayout) findViewById(R.id.lyt_progress);
        lyt_progress.setVisibility(View.VISIBLE);
        lyt_progress.setAlpha(1.0f);

        List<ReviewList> items = new ArrayList<ReviewList>();
        mAdapter = new AdapterReviewList(ctx, items);
         recyclerReviews.setAdapter(mAdapter);


        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("items").child(id).child("review");
        // Query rootmembers = FirebaseDatabase.getInstance().getReference().child("items");
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter = new AdapterReviewList(ctx, items);
                recyclerReviews.setAdapter(mAdapter);
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

                    String key = (String) childSnapShot.getKey();
                    String name = (String) childSnapShot.child("name").getValue();
                    float rating = parseFloat((Number) childSnapShot.child("rating").getValue());

                    ReviewList obj = new ReviewList();
                    obj.reviewname = name;
                    obj.rating = rating;
                    items.add(obj);
                //    items.add(obj);


                      Log.e("reviewItem",name+" -"+rating);

                }
                ViewAnimation.fadeOut(lyt_progress);
                mAdapter = new AdapterReviewList(ctx, items);
                recyclerReviews.setAdapter(mAdapter);
                mAdapter.notifyDataSetChanged();

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });



    }


    private void initComponent() {
        imgHeader = (ImageView) findViewById(R.id.imgHeader);
        txtName = (TextView) findViewById(R.id.txtName);
        txtType = (TextView) findViewById(R.id.txtType);
        txtreview = (TextView) findViewById(R.id.txtreview);
        txtprice = (TextView) findViewById(R.id.txtprice);
      //  txtdescription = (TextView) findViewById(R.id.txtdescription);
        itemrating = (RatingBar) findViewById(R.id.itemrating);
        txtCategory_ = (TextView) findViewById(R.id.txtCategory_);
        txtCondition_ = (TextView) findViewById(R.id.txtCondition_);

        txtType_ = (TextView) findViewById(R.id.txtType_);
        txtBrand_ = (TextView) findViewById(R.id.txtBrand_);
        txtdelivery = (TextView) findViewById(R.id.txtdelivery);
        fab = (FloatingActionButton) findViewById(R.id.fab);



        // nested scrollview
        nested_scroll_view = (NestedScrollView) findViewById(R.id.nested_scroll_view);

        // section reviews
        bt_toggle_reviews = (ImageButton) findViewById(R.id.bt_toggle_reviews);
        lyt_expand_reviews = (View) findViewById(R.id.lyt_expand_reviews);



        bt_toggle_reviews.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                toggleSection(view, lyt_expand_reviews);
            }
        });

        // section warranty
        bt_toggle_delivery = (ImageButton) findViewById(R.id.bt_toggle_delivery);
        lyt_expand_delivery = (View) findViewById(R.id.lyt_expand_delivery);
        bt_toggle_delivery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                toggleSection(view, lyt_expand_delivery);
            }
        });

        // section description
        bt_toggle_description = (ImageButton) findViewById(R.id.bt_toggle_description);
        lyt_expand_description = (View) findViewById(R.id.lyt_expand_description);
        bt_toggle_description.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                toggleSection(view, lyt_expand_description);
            }
        });

        // expand first description
        toggleArrow(bt_toggle_description);
        lyt_expand_description.setVisibility(View.VISIBLE);

        ((FloatingActionButton) findViewById(R.id.fab)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveOrder();

                goToCheckOut();
            }
        });


    }
    public double parseDouble(Number number){
        double val =0;
        if(number!=null) val= number.doubleValue();
        return val;

    }
    public int parseInt(Number number){
        int val =0;
        if(number!=null) val= number.intValue();
        return val;

    }
    private void calculateItemTotal() {

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("order").child(currentid).child(ownerid);
        rootmembers.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                totalamt =0;
            for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

                double price =parseDouble((Number) childSnapShot.child("price").getValue());
                totalamt=totalamt+price;

                }
                saveCart();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });

    }
    private void saveCart() {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("cart").child(currentid);
        root = root.child(ownerid);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("img", ownerimg);
        map.put("name", ownername);
        map.put("total", totalamt);
        map.put("date", setCurrentDate());
        map.put("time", setCurrentTime());
        root.updateChildren(map);
    }
    private void saveOrder() {


        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("order").child(currentid).child(ownerid);
        root = root.child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("days", 1);
        map.put("img", imgUrl);
        map.put("name", name);
        map.put("ownerid", ownerid);
        map.put("modeofdelivery", modeofdelivery);
        map.put("maxqty", maxqty);
        map.put("price", Double.parseDouble(price));
        map.put("qty", 1);
        map.put("total",Double.parseDouble(price));
        map.put("type", type);
        root.updateChildren(map);


        calculateItemTotal();

    }
    private void goToCheckOut(){
        Intent intent = new Intent(getApplicationContext(), ShoppingCart.class);
        intent.putExtra("owner_address", owner_address);
        startActivity(intent);
        finish();
        //  Snackbar.make(parent_view, "Add to Cart", Snackbar.LENGTH_SHORT).show();
    }
    private void getItemQty(String itemkey) {
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("items").orderByKey().equalTo(itemkey);

        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                for (DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

                    maxqty = parseInt((Number) childSnapShot.child("maxqty").getValue());





                }
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });

    }
    private void getIntentData() {
        try {


            key = getIntent().getExtras().getString("key");
            id = getIntent().getExtras().getString("id");
            ownerid = getIntent().getExtras().getString("ownerid");
            ownername = getIntent().getExtras().getString("ownername");
            ownerimg = getIntent().getExtras().getString("ownerimg");
            owner_address = getIntent().getExtras().getString("owner_address");
            name = getIntent().getExtras().getString("name");
            modeofdelivery = getIntent().getExtras().getString("modeofdelivery");
            imgUrl = getIntent().getExtras().getString("imgUrl");
            price = getIntent().getExtras().getString("price");
            ave_rate = getIntent().getFloatExtra("ave_rate",0);
            type = getIntent().getExtras().getString("type");
            brand = getIntent().getExtras().getString("brand");
            condition = getIntent().getExtras().getString("condition");
            delivery = getIntent().getExtras().getString("delivery");
            category = getIntent().getExtras().getString("category");
            classification = getIntent().getExtras().getString("classification");
             tot_rev = getIntent().getIntExtra("tot_rev",0);
             maxqty = getIntent().getIntExtra("maxqty",0);

             if(maxqty<=0) getItemQty(key);




            if(getIntent().getExtras().getString("sellermode") != null) fab.setVisibility(View.GONE);



                Log.d("Tool_Item_Details:","modeofdelivery:"+modeofdelivery);


        }catch(Exception e){
            Snackbar.make(parent_view, "Invalid intent:"+e, Snackbar.LENGTH_SHORT).show();
        }


    }
    private String setRateRevDisplay(float ave_rate,int tot_rev){
        String display = ave_rate + "/" +"5 (" + tot_rev+ " Reviews)";
        return display;
    }
    private void setValues() {
        txtName.setText(name);
        txtprice.setText("₱ "+price);
        txtType.setText(type);
        txtreview.setText(setRateRevDisplay( ave_rate, tot_rev));
        itemrating.setRating(ave_rate);

        txtCondition_.setText(condition);
        txtType_.setText(classification);
        txtBrand_.setText(brand);
        txtdelivery.setText(delivery);
        txtCategory_.setText(category);



        displayImage(this, imgHeader, imgUrl);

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
    private void toggleSection(View bt, final View lyt) {
        boolean show = toggleArrow(bt);
        if (show) {
            ViewAnimation.expand(lyt, new ViewAnimation.AnimListener() {
                @Override
                public void onFinish() {
                    Tools.nestedScrollTo(nested_scroll_view, lyt);
                }
            });
        } else {
            ViewAnimation.collapse(lyt);
        }
    }

    public boolean toggleArrow(View view) {
        if (view.getRotation() == 0) {
            view.animate().setDuration(200).rotation(180);
            return true;
        } else {
            view.animate().setDuration(200).rotation(0);
            return false;
        }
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

    @Override
    public void onBackPressed() {
        finish();
    //    super.onBackPressed();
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
            startActivity(new Intent(ToolItemDetails.this, Wallet.class));
            return true;
        }if (item.getItemId() == R.id.action_cart) {
            startActivity(new Intent(ToolItemDetails.this, ShoppingCart.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

}