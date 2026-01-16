package com.example.capstone;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.SearchManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.capstone.adapter.AdapterGridShopProductCard;
import com.example.capstone.adapter.AdapterOrderList;
import com.example.capstone.adapter.AdapterReviewNameList;
import com.example.capstone.adapter.AdapterShoppingCartList;
import com.example.capstone.model.Cart;
import com.example.capstone.model.OrderList;
import com.example.capstone.model.ReviewListName;
import com.example.capstone.model.ShopCategory;
import com.example.capstone.model.ShopProduct;
import com.example.capstone.myaccount.Wallet;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import pl.droidsonroids.gif.GifImageView;

public class ShoppingCart extends AppCompatActivity {
    private View parent_view;
    private GifImageView gificon;
    private RecyclerView recyclerItems;
    private AdapterShoppingCartList mAdapter;
    private View lyt_progress;
    private ImageView imgEmpty;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shopping_cart);
        parent_view = findViewById(R.id.parent_view);
        initToolbar();
        initComponent();
        getIntentData();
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


    private void getShoppingCart(Context ctx) {
        lyt_progress.setVisibility(View.VISIBLE);
        gificon.setVisibility(View.VISIBLE);
        List<Cart> items = new ArrayList<Cart>();
        mAdapter = new AdapterShoppingCartList(ctx, items);
        recyclerItems.setAdapter(mAdapter);

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("cart").child(currentid);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter = new AdapterShoppingCartList(ctx, items);
                recyclerItems.setAdapter(mAdapter);
                if(dataSnapshot.getChildrenCount()==0) imgEmpty.setVisibility(View.VISIBLE);
                if(dataSnapshot.getChildrenCount()>0) imgEmpty.setVisibility(View.GONE);
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                     String key = (String) childSnapShot.getKey();
                    String img = (String) childSnapShot.child("img").getValue();
                    String name = (String) childSnapShot.child("name").getValue();
                    String date = (String) childSnapShot.child("date").getValue();
                    String time = (String) childSnapShot.child("time").getValue();
                    double total =parseDouble((Number) childSnapShot.child("total").getValue());



                    Cart obj = new Cart();
                    obj.currentid = currentid;
                    obj.key = key;
                    obj.sellername = name;
                    obj.date = changeDateFormat(date);
                    obj.time = time;
                    obj.imgUrl = img;
                    obj.total = total;


                    items.add(obj);

                }

                mAdapter = new AdapterShoppingCartList(ctx, items);
                recyclerItems.setAdapter(mAdapter);
                mAdapter.notifyDataSetChanged();


                ViewAnimation.fadeOut(gificon);
                lyt_progress.setVisibility(View.GONE);
                mAdapter.setOnItemClickListener(new AdapterShoppingCartList.OnItemClickListener() {
                    @Override
                    public void onItemClick(View view, Cart obj, int position) {
                        Intent intent = new Intent(getApplicationContext(), ToolItemCheckout.class);
                        intent.putExtra("owner_id", obj.key);
                        startActivity(intent);

                    }
                });


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });

    }
    private void getIntentData() {
        getShoppingCart(getApplicationContext());
    }
    private void initComponent() {
        recyclerItems = (RecyclerView) findViewById(R.id.recyclerItems);
        gificon=(GifImageView) findViewById(R.id.gificon);
        imgEmpty=(ImageView) findViewById(R.id.imgEmpty);
         lyt_progress=  findViewById(R.id.lyt_progress);
        recyclerItems.setLayoutManager(new LinearLayoutManager(this));
        recyclerItems.setHasFixedSize(true);
        recyclerItems.setNestedScrollingEnabled(false);



    }
    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Rental Cart");
        Tools.setSystemBarColor(this);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        /*
        getMenuInflater().inflate(R.menu.menu_wallet, menu);
        return true;

         */
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_search_wallet,menu);


        SearchManager searchManager = (SearchManager) getSystemService(Context.SEARCH_SERVICE);
        SearchView searchView = (SearchView) menu.findItem(R.id.action_search)
                .getActionView();
        searchView.setSearchableInfo(searchManager
                .getSearchableInfo(getComponentName()));
        searchView.setMaxWidth(Integer.MAX_VALUE);


        // listening to search query text change
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // filter recycler view when query submitted
                //    Toast.makeText(AllStudentActivity.this,"query: "+query , Toast.LENGTH_SHORT).show();
                mAdapter.getFilter().filter(query);

                return false;
            }

            @Override
            public boolean onQueryTextChange(String query) {
                // filter recycler view when text is changed
                // Toast.makeText(AllStudentActivity.this,"query: "+query , Toast.LENGTH_SHORT).show();
                mAdapter.getFilter().filter(query);

                return false;
            }
        });



        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        }   if (item.getItemId() == R.id.action_card) {
            startActivity(new Intent(ShoppingCart.this, Wallet.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    public void onBackPressed() {
        finish();
    }
}