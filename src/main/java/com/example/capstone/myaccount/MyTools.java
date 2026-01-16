package com.example.capstone.myaccount;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.content.res.TypedArray;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import com.example.capstone.R;
import com.example.capstone.ShoppingCart;
import com.example.capstone.adapter.AdapterGridShopCategoryNo;
import com.example.capstone.adapter.AdapterGridShopProductCard;
import com.example.capstone.data.DataGenerator;
import com.example.capstone.model.ShopCategory;
import com.example.capstone.model.ShopProduct;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
import com.example.capstone.widget.SpacingItemDecoration;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MyTools extends AppCompatActivity {
        private View parent_view;

    private RecyclerView recyclerView;
    private AdapterGridShopCategoryNo mAdapter;
    private DataSnapshot itemDbCat;
    private String sellerid;
    private BottomNavigationView navigation;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_tools);
        initToolbar();

        getIntentData();
        setBottomNavigation();
    }
    private void getIntentData() {
        sellerid = getIntent().getExtras().getString("sellerid");
      //  sellerid = "-MMJiLdkTR38XUIqfRSr";
        getAllShopProducts(sellerid);
    }
    private void getAllShopProducts(String id) {
      Query rootmembers = FirebaseDatabase.getInstance().getReference().child("items").orderByChild("ownerid").equalTo(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                itemDbCat = dataSnapshot; //for counting category items
                initComponent();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });




    }
    private void setBottomNavigation(){
        navigation = (BottomNavigationView) findViewById(R.id.navigation);


        navigation.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {

            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Intent intent;

                switch (item.getItemId()) {
                    case R.id.navigation_mytrans:
                        finish();
                        return false;
                    case R.id.navigation_rented_item:
                        intent = new Intent(getApplicationContext(), ItemHistory.class);
                        startActivity(intent);
                        return false;
                    case R.id.navigation_bar:
                        intent = new Intent(getApplicationContext(), SalesActivity.class);
                        startActivity(intent);
                        return false;
                    case R.id.navigation_chart:
                        intent = new Intent(getApplicationContext(), ItemPieActivity.class);
                        startActivity(intent);
                        return false;

                }
                return false;
            }
        });


    }
    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("My Tools");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Tools.setSystemBarColor(this);
        toolbar.getChildAt(0).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                finish();
            }
        });
    }
     private void initComponent() {
        recyclerView = (RecyclerView) findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerView.addItemDecoration(new SpacingItemDecoration(2, Tools.dpToPx(this, 8), true));
        recyclerView.setHasFixedSize(true);
        recyclerView.setNestedScrollingEnabled(false);

        //List<ShopCategory> items = DataGenerator.getShoppingCategory(this);
    //  List<ShopCategory> items = DataGenerator.getToolCategoryTotal(this);
        List<ShopCategory> items = changeCatItems(this);

        //set data and list adapter
        mAdapter = new AdapterGridShopCategoryNo(this, items);
        recyclerView.setAdapter(mAdapter);

        // on item list clicked
        mAdapter.setOnItemClickListener(new AdapterGridShopCategoryNo.OnItemClickListener() {
            @Override
            public void onItemClick(View view, ShopCategory obj, int position) {
                Snackbar.make(parent_view, "Item " + obj.title + " clicked", Snackbar.LENGTH_SHORT).show();
            }
        });

    }

    private int countCategoryfromDb(String subcategory){
        DataSnapshot dataSnapshot =itemDbCat;
        int count =0;
        for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
            String category = (String) childSnapShot.child("category").getValue();
            if(subcategory.equals(category)) count++;
        }
        return count;

    }
    public  List<ShopCategory> changeCatItems(Context ctx) {
        List<ShopCategory> items = new ArrayList<>();
        TypedArray drw_arr = ctx.getResources().obtainTypedArray(R.array.tools_category_icon);
         String title_arr[] = ctx.getResources().getStringArray(R.array.tools_category_title);
        Random r = new Random();

        for (int i = 0; i < title_arr.length; i++) {
            ShopCategory obj = new ShopCategory();
            obj.image = drw_arr.getResourceId(i, -1);
            obj.title = title_arr[i];
            //     int randomNumber = r.nextInt(100);
        //    obj.total = total_arr[i];
            obj.brief =countCategoryfromDb(title_arr[i])+ " items" ;
            obj.total =countCategoryfromDb(title_arr[i])+ " items" ;
            items.add(obj);
        }
        return items;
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
            startActivity(new Intent(MyTools.this, Wallet.class));
            return true;
        }if (item.getItemId() == R.id.action_cart) {
            startActivity(new Intent(MyTools.this, ShoppingCart.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    public void onBackPressed() {
        finish();
    }
}