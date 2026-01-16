package com.example.capstone;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.capstone.adapter.AdapterGridShopProductCard;
import com.example.capstone.data.DataGenerator;
import com.example.capstone.model.ShopProduct;
import com.example.capstone.myaccount.MessagesList;
import com.example.capstone.myaccount.Wallet;
import com.example.capstone.service.MyQuery;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
import com.example.capstone.widget.SpacingItemDecoration;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.mikhaellopez.circularimageview.CircularImageView;

import java.util.ArrayList;
import java.util.List;

import pl.droidsonroids.gif.GifImageView;


public class ToolProfile extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AdapterGridShopProductCard mAdapter;

    private View parent_view;
    private ImageView imgEmpty,imgValid,imgMail;
    private final static int LOADINNG_DURATION = 3500;
    private final static int REQUEST_CALL = 1;
    private CircularImageView image;
    private RatingBar ratingBar;
    private ImageButton btnChat,btnCall;
    private TextView txtName,txtStatus,txtTrans,txtRate,txtItems,txtRateRev,txtRevAll,txtItemAll;
    private LinearLayout lyt_progress;
    private GifImageView gificon;
    String id,userid,status,name,imgUrl;
    int tot_items,tot_trans,tot_rev;
    float ave_rate;
    String owner_address;
    String phone_number;
    private String timeStatus="";
    private MyQuery myQuery= new MyQuery();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tool_profile);
        parent_view = findViewById(R.id.parent_view);
        recyclerView = (RecyclerView) findViewById(R.id.recyclerView);
       /*
        lyt_progress = (LinearLayout) findViewById(R.id.lyt_progress);
        lyt_progress.setVisibility(View.VISIBLE);
        lyt_progress.setAlpha(1.0f);
*/
        initToolbar();
        initComponent();
        getIntentData();
        setValues();
       // getProducts();
    }
    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Profile");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);


    }
    private void getSellerInfo(String id){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").orderByKey().equalTo(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key= (String) childSnapShot.getKey();
                    String title= (String) childSnapShot.child("title").getValue();
                    String verification= (String) childSnapShot.child("verification").getValue();
                    String email_verification= (String) childSnapShot.child("email_verification").getValue();
                    String userid= (String) childSnapShot.child("userid").getValue();
                    String img= (String) childSnapShot.child("img").getValue();
                    String phone= (String) childSnapShot.child("phone").getValue();
                    phone_number = phone;

                    if(email_verification.equals("verified")) imgMail.setVisibility(View.VISIBLE);
                    if(email_verification.equals("unverified")) imgMail.setVisibility(View.GONE);
                    if(verification.equals("verified")) imgValid.setVisibility(View.VISIBLE);
                    if(verification.equals("unverified")) imgValid.setVisibility(View.GONE);

                    btnChat.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            Intent intent= new Intent(getApplicationContext(), MessagesList.class);
                            intent.putExtra("key_receiver", userid);
                            intent.putExtra("from", title);
                            intent.putExtra("status", status);
                            intent.putExtra("img", img);
                            startActivity(intent);
                        }
                    });
                    btnCall.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            callNumber(phone);
                        }
                    });

                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private boolean isTelephonyEnabled(){
        TelephonyManager tm = (TelephonyManager)getSystemService(TELEPHONY_SERVICE);
        return tm != null && tm.getSimState()==TelephonyManager.SIM_STATE_READY;
    }
    private void callNumber(String phone) {
        try{
            if(isTelephonyEnabled()){
                Intent call_intent = new Intent(Intent.ACTION_DIAL);
                call_intent.setData(Uri.parse("tel:"+phone));
                startActivity(call_intent);
            }else{
                Toast.makeText(ToolProfile.this,"Phone feature not available!", Toast.LENGTH_SHORT).show();
            }

        }catch(Exception e){
            Log.d("callerror:",e.getLocalizedMessage());
        }
     /*

        Intent callIntent = new Intent(Intent.ACTION_CALL);
        callIntent.setPackage("com.android.phone");
        callIntent.setData(Uri.parse("tel:"+phone));

        if (ContextCompat.checkSelfPermission(ToolProfile.this,
                Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(ToolProfile.this,new String[]{Manifest.permission.CALL_PHONE},REQUEST_CALL);

        }else{
            startActivity(callIntent);
        }


      */
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
       if(requestCode == REQUEST_CALL){
            if(grantResults.length>0 && grantResults[0]==PackageManager.PERMISSION_GRANTED){
              if(phone_number!=null || !TextUtils.isEmpty(phone_number)){
               //   callNumber(phone_number);
              }

            }else{
           Toast.makeText(ToolProfile.this,"Permission DENIED!", Toast.LENGTH_SHORT).show();

            }
       }
      //  super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }
    private void getTimeRecord(String id){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("online").orderByKey().equalTo(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.getChildrenCount()==0) {
                    timeStatus ="OFFLINE";
                    txtStatus.setText(timeStatus);
                }
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String date= (String) childSnapShot.child("date").getValue();
                    String time1= (String) childSnapShot.child("time1").getValue();
                    timeStatus= myQuery.dateTimeDiff(date,time1);
                    txtStatus.setText(timeStatus);
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });

    }
    private void getIntentData() {
        try {
              id = getIntent().getExtras().getString("id");
              userid = getIntent().getExtras().getString("userid");
              getTimeRecord(userid);
              status = getIntent().getExtras().getString("status");
              owner_address = getIntent().getExtras().getString("address");
              name = getIntent().getExtras().getString("name");
              imgUrl = getIntent().getExtras().getString("imgUrl");
              tot_items = getIntent().getIntExtra("tot_items",0);
              tot_trans = getIntent().getIntExtra("tot_trans",0);
              tot_rev = getIntent().getIntExtra("tot_rev",0);
              ave_rate = getIntent().getFloatExtra("ave_rate",0);

              getSellerInfo(id);

        }catch(Exception e){
            Snackbar.make(parent_view, "Invalid intent:"+e, Snackbar.LENGTH_SHORT).show();
        }


    }
    private void setValues() {
        txtName.setText(name);
     //   txtStatus.setText(status);
        txtTrans.setText(String.valueOf(tot_trans));
        txtItems.setText(String.valueOf(tot_items));
        txtRate.setText(String.valueOf(ave_rate));
        txtRateRev.setText(setRateRevDisplay( ave_rate, tot_rev));
        displayImage(this, image, imgUrl);

        loadingAndDisplayContent();
    }
    private String setRateRevDisplay(float ave_rate,int tot_rev){
        String display = ave_rate + "/" +"5 (" + tot_rev+ " Reviews)";
        return display;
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
    private void initComponent() {
        image = (CircularImageView) findViewById(R.id.profImgDp);
        imgEmpty = (ImageView) findViewById(R.id.imgEmpty);
        imgValid = (ImageView) findViewById(R.id.imgValid);
        imgMail = (ImageView) findViewById(R.id.imgMail);
        ratingBar = (RatingBar) findViewById(R.id.ratingBar3);
        btnChat = (ImageButton) findViewById(R.id.btnChat);
        btnCall = (ImageButton) findViewById(R.id.btnCall);
        txtName = (TextView) findViewById(R.id.txtName);
        txtStatus = (TextView) findViewById(R.id.txtStatus);
        txtTrans = (TextView) findViewById(R.id.txtTrans);
        txtRate = (TextView) findViewById(R.id.txtRate);
        txtItems = (TextView) findViewById(R.id.txtItems);
        txtRateRev = (TextView) findViewById(R.id.txtRateRev);
        txtRevAll = (TextView) findViewById(R.id.txtRevAll);
        txtItemAll = (TextView) findViewById(R.id.txtItemAll);
        gificon=(GifImageView) findViewById(R.id.gificon);

        final CollapsingToolbarLayout collapsing_toolbar = (CollapsingToolbarLayout) findViewById(R.id.collapsing_toolbar);
        ((AppBarLayout) findViewById(R.id.app_bar_layout)).addOnOffsetChangedListener(new AppBarLayout.OnOffsetChangedListener() {
            @Override
            public void onOffsetChanged(AppBarLayout appBarLayout, int verticalOffset) {
                int min_height = ViewCompat.getMinimumHeight(collapsing_toolbar) * 2;
                float scale = (float) (min_height + verticalOffset) / min_height;
                image.setScaleX(scale >= 0 ? scale : 0);
                image.setScaleY(scale >= 0 ? scale : 0);
            }
        });


        txtItemAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), ToolCategoryList.class);
                intent.putExtra("sellerid", id);
                intent.putExtra("category", "All Items");
                startActivity(intent);
            }
        });

        txtRevAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), ReviewList.class);
                intent.putExtra("shopid", id);
                startActivity(intent);
            }
        });


    }

    public double parseDouble(Number number){
        double val =0;
        if(number!=null) val= number.doubleValue();
        return val;

    }
    private void getProductsDB(Context ctx,String id) {
        gificon.setVisibility(View.VISIBLE);
        List<ShopProduct> items = new ArrayList<ShopProduct>();
        mAdapter = new AdapterGridShopProductCard(ctx, items);
        recyclerView.setAdapter(mAdapter);
      Query rootmembers = FirebaseDatabase.getInstance().getReference().child("items").orderByChild("ownerid").equalTo(id);

        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter = new AdapterGridShopProductCard(ctx, items);
                recyclerView.setAdapter(mAdapter);
                int limit = 0;
                if(dataSnapshot.getChildrenCount()==0) imgEmpty.setVisibility(View.VISIBLE);
                if(dataSnapshot.getChildrenCount()>0) imgEmpty.setVisibility(View.GONE);
                    for (DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        if(limit<8) {
                        String key = (String) childSnapShot.getKey();
                        String condition = (String) childSnapShot.child("condition").getValue();
                        String brand = (String) childSnapShot.child("brand").getValue();
                        String img = (String) childSnapShot.child("img").getValue();
                        String name = (String) childSnapShot.child("name").getValue();
                        String ownerid = (String) childSnapShot.child("ownerid").getValue();
                        String type = (String) childSnapShot.child("type").getValue();
                        String delivery = (String) childSnapShot.child("delivery").getValue();
                        String category = (String) childSnapShot.child("category").getValue();
                        String category1 = (String) childSnapShot.child("category1").getValue();
                        String modeofdelivery = (String) childSnapShot.child("modeofdelivery").getValue();
                        double price = parseDouble((Number)  childSnapShot.child("price").getValue());
                        float rating = (Float) childSnapShot.child("rating").getValue(Float.class).floatValue();
                        int maxqty = (int) childSnapShot.child("maxqty").getValue(Integer.class).intValue();
                            if( maxqty>0) {
                                ShopProduct obj = new ShopProduct();
                                obj.key = key;
                                obj.maxqty = maxqty;
                                obj.img = img;
                                obj.title = name;
                                obj.rating = rating;
                                obj.price = String.format("%.2f", price);
                                obj.type = type;
                                obj.condition = condition;
                                obj.brand = brand;
                                obj.delivery = delivery;
                                obj.category = category;
                                obj.category1 = category1;
                                obj.ownerid = ownerid;
                                obj.modeofdelivery = modeofdelivery;
                                items.add(obj);


                                limit++;
                            }

                    }
                }
              //  ViewAnimation.fadeOut(lyt_progress);
                mAdapter = new AdapterGridShopProductCard(ctx, items);
                recyclerView.setAdapter(mAdapter);
                mAdapter.notifyDataSetChanged();
                mAdapter.setOnItemClickListener(new AdapterGridShopProductCard.OnItemClickListener() {
                    @Override
                    public void onItemClick(View view, ShopProduct obj, int position) {
                        Log.d("Tool_Profile:","modeofdelivery:"+obj.modeofdelivery);
                        Intent intent = new Intent(getApplicationContext(), ToolItemDetails.class);
                        intent.putExtra("key", obj.key);
                        intent.putExtra("id", id);
                        intent.putExtra("ownerid", obj.ownerid);
                        intent.putExtra("name", obj.title);
                        intent.putExtra("modeofdelivery", obj.modeofdelivery);
                        intent.putExtra("ownername", name);
                        intent.putExtra("ownerimg", imgUrl);
                        intent.putExtra("imgUrl", obj.img);
                        intent.putExtra("price", obj.price);
                        intent.putExtra("ave_rate", obj.rating);
                        intent.putExtra("type", obj.type);
                        intent.putExtra("condition", obj.condition);
                        intent.putExtra("brand", obj.brand);
                        intent.putExtra("delivery", obj.delivery);
                        intent.putExtra("category", obj.category);
                        intent.putExtra("owner_address", owner_address);
                        intent.putExtra("maxqty", obj.maxqty);
                        intent.putExtra("classification", obj.category1);
                        startActivity(intent);
                        //   Snackbar.make(parent_view, "Item " + obj.title + " clicked", Snackbar.LENGTH_SHORT).show();
                    }
                });

                mAdapter.setOnMoreButtonClickListener(new AdapterGridShopProductCard.OnMoreButtonClickListener() {
                    @Override
                    public void onItemClick(View view, ShopProduct obj, MenuItem item) {
                        Snackbar.make(parent_view, obj.title + " (" + item.getTitle() + ") clicked", Snackbar.LENGTH_SHORT).show();
                    }
                });

                ViewAnimation.fadeOut(gificon);


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });




    }
    private void getProducts() {
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerView.addItemDecoration(new SpacingItemDecoration(2, Tools.dpToPx(this, 8), true));
        recyclerView.setHasFixedSize(true);
        recyclerView.setNestedScrollingEnabled(false);

        //Get Database
        getProductsDB(this,id);
        recyclerView.setVisibility(View.VISIBLE);


    }
    private void loadingAndDisplayContent() {

        getProducts();
        /*
        recyclerView.setVisibility(View.GONE);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                ViewAnimation.fadeOut(lyt_progress);
            }
        }, LOADING_DURATION);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
               // initComponent();
                getProducts();
            }
        }, LOADING_DURATION + 400);

        */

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
            startActivity(new Intent(ToolProfile.this, Wallet.class));
            return true;
        }if (item.getItemId() == R.id.action_cart) {
            startActivity(new Intent(ToolProfile.this, ShoppingCart.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}