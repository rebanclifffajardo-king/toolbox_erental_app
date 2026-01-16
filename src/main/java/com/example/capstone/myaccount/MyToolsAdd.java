package com.example.capstone.myaccount;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.capstone.R;
import com.example.capstone.ShoppingCart;
import com.example.capstone.ToolItemDetails;
import com.example.capstone.adapter.AdapterGridShopMyTools;
import com.example.capstone.adapter.AdapterGridShopProductCard;
import com.example.capstone.adapter.AdapterListItem;
import com.example.capstone.adapter.AdapterListShopCategory;
import com.example.capstone.fragment.FragmentAddItem;
import com.example.capstone.fragment.FragmentEditItem;
import com.example.capstone.fragment.FragmentProfile;
import com.example.capstone.model.ShopCategory;
import com.example.capstone.model.ShopProduct;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
import com.example.capstone.widget.SpacingItemDecoration;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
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
import java.util.HashMap;
import java.util.List;
import java.util.Random;

import pl.droidsonroids.gif.GifImageView;

public class MyToolsAdd extends AppCompatActivity {
 private View parent_view;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private NestedScrollView nested_scroll_view;
    private RecyclerView recyclerCategories,recyclerItems;
    private AdapterListItem mAdapter_filter;
    private AdapterGridShopMyTools mAdapter1;
    private ImageView toolImg;
    private TextView txCategory,txtBadge;
    private ImageButton bt_toggle_text;
    private View lyt_expand_text;
    private LinearLayout titlelayout;
    private GifImageView gificon;
    private FloatingActionButton fabAdd;
    private  String title_arr[];
    private String category;
    private DataSnapshot itemDbCat;
    private ImageView imgEmpty;
    public static final int DIALOG_QUEST_CODE = 300;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_tools_add);
        parent_view = findViewById(R.id.parent_view);

        getIntentData();
        initToolbar();

        initComponentFilter();
        initComponent();
    }
    private void initComponentFilter() {
        titlelayout = (LinearLayout) findViewById(R.id.titlelayout);
        toolImg = (ImageView) findViewById(R.id.toolImg);
        fabAdd = (FloatingActionButton) findViewById(R.id.fabAdd);
        lyt_expand_text = (View) findViewById(R.id.lyt_expand_text);
        lyt_expand_text.setVisibility(View.GONE);
        gificon=(GifImageView) findViewById(R.id.gificon);
        nested_scroll_view = (NestedScrollView) findViewById(R.id.nested_scroll_view);
        txCategory = (TextView) findViewById(R.id.txCategory);
        txtBadge = (TextView) findViewById(R.id.txtBadge);
        bt_toggle_text = (ImageButton) findViewById(R.id.bt_toggle_text);
        imgEmpty=(ImageView) findViewById(R.id.imgEmpty);
        recyclerItems = (RecyclerView) findViewById(R.id.recyclerItems);
        recyclerCategories = (RecyclerView) findViewById(R.id.recyclerCategories);

        checkImageIcon(category);
        txCategory.setText(category);


        getProducts();

        fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
             showDialogFullscreen();
            }
        });

        bt_toggle_text.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                toggleSectionText(bt_toggle_text);
            }
        });
        /*
        titlelayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                toggleSectionText(bt_toggle_text);
            }
        });

         */


    }

    private void checkImageIcon(String category) {
        if(category.equals("Automotive")){
            toolImg.setImageResource(R.drawable.icon_automotive);

        }else if(category.equals("Power Tools")){
            toolImg.setImageResource(R.drawable.icon_powertool);


        }else if(category.equals("Hand Tools")){
            toolImg.setImageResource(R.drawable.icon_handtool);

        }else if(category.equals("Tools Storage")){
            toolImg.setImageResource(R.drawable.icon_toolstorage);


        }else if(category.equals("Power Tool Accessories")){
            toolImg.setImageResource(R.drawable.icon_accessories);


        }else if(category.equals("Air Compressors")){
            toolImg.setImageResource(R.drawable.icon_compressor);


        }else if(category.equals("Wood Working")){
            toolImg.setImageResource(R.drawable.icon_woodworking);


        }else if(category.equals("Wet/Dry Vaccuums")){
            toolImg.setImageResource(R.drawable.icon_vacuum);


        }else if(category.equals("Welding and Soldering")){
            toolImg.setImageResource(R.drawable.icon_welding);


        }else if(category.equals("Electrical Tools")){
            toolImg.setImageResource(R.drawable.icon_electric);


        }else if(category.equals("Workwear and Safety Gear")){
            toolImg.setImageResource(R.drawable.icon_gear);


        }else if(category.equals("Others")){
            toolImg.setImageResource(R.drawable.icon_others);


        }else{
            toolImg.setImageResource(R.drawable.icon_all1);


        }

    }
    private String[] getTitleArr(String category) {
        String[] title_arr= getResources().getStringArray(R.array.cat_list_automotive);
        if(category.equals("Automotive")){
            title_arr = getResources().getStringArray(R.array.cat_list_automotive);

        }else if(category.equals("Power Tools")){
            title_arr = getResources().getStringArray(R.array.cat_list_power_tools);

        }else if(category.equals("Hand Tools")){
            title_arr = getResources().getStringArray(R.array.cat_list_handtools);

        }else if(category.equals("Tools Storage")){
            title_arr = getResources().getStringArray(R.array.cat_list_tool_storage);

        }else if(category.equals("Power Tool Accessories")){
            title_arr = getResources().getStringArray(R.array.cat_list_pt_accessories);

        }else if(category.equals("Air Compressors")){
            title_arr = getResources().getStringArray(R.array.cat_list_compressors);

        }else if(category.equals("Wood Working")){
            title_arr = getResources().getStringArray(R.array.cat_list_woodworking);

        }else if(category.equals("Wet/Dry Vaccuums")){
            title_arr = getResources().getStringArray(R.array.cat_list_vacuum);

        }else if(category.equals("Welding and Soldering")){
            title_arr = getResources().getStringArray(R.array.cat_list_weldering);

        }else if(category.equals("Electrical Tools")){
            title_arr = getResources().getStringArray(R.array.cat_list_electrical);

        }else if(category.equals("Workwear and Safety Gear")){
            title_arr = getResources().getStringArray(R.array.cat_list_gear);

        }else if(category.equals("Others")){
            title_arr = getResources().getStringArray(R.array.cat_list_others);

        }else{
            title_arr = getResources().getStringArray(R.array.cat_list_handtools);

        }
        return title_arr;
    }
    public  List<ShopCategory> getCatItems(Context ctx) {


        List<ShopCategory> items = new ArrayList<>();

        title_arr = getTitleArr(category);
        Random r = new Random();

        for (int i = 0; i < title_arr.length; i++) {
            ShopCategory obj = new ShopCategory();
            obj.title = title_arr[i];
            int randomNumber = r.nextInt(100);
          //  obj.brief = String.valueOf(randomNumber) + " items" ;
            if(itemDbCat==null)addDatatoCat(category);
            obj.brief =countCategoryfromDb(title_arr[i])+ " items" ;
            items.add(obj);
        }


        return items;
    }
    private void addDatatoCat(String subcategory){
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("items").orderByChild("category").equalTo(subcategory);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                itemDbCat = dataSnapshot; //for counting category items
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void getProducts() {

        recyclerItems.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerItems.addItemDecoration(new SpacingItemDecoration(2, Tools.dpToPx(this, 8), true));
        recyclerItems.setHasFixedSize(true);
        recyclerItems.setNestedScrollingEnabled(false);
        //Get Database
        getMyShopInfo();




    }
    private void getCategories(String key) {


        recyclerCategories.setLayoutManager(new LinearLayoutManager(this));
        recyclerCategories.setHasFixedSize(true);
        recyclerCategories.setNestedScrollingEnabled(false);


        if(category.equals("All Items")){
            recyclerCategories.setAdapter(null);
            return;
        }

        List<ShopCategory> items = getCatItems(this);

        //set data and list adapter
        mAdapter_filter = new AdapterListItem(this, items);
        recyclerCategories.setAdapter(mAdapter_filter);

        setClickCategory(key);


    }
    private void setClickCategory(String key){
    mAdapter_filter.setOnItemClickListener(new AdapterListItem.OnItemClickListener() {
        @Override
        public void onItemClick(View view, ShopCategory obj, int position) {
         //   Toast.makeText(getApplicationContext(), obj.title+ " clicked"+" category:"+category, Toast.LENGTH_SHORT).show();
           // Snackbar.make(parent_view, "Item " + obj.title + " clicked", Snackbar.LENGTH_SHORT).show();
           String subcategory =obj.title;
            if(subcategory.equals("All Items"))
                reloadItemsSubCat(category,true,key);
            else
                reloadItemsSubCat(subcategory,false,key);
            toggleSectionText(bt_toggle_text);
        }
    });
}
    private void changeCategories(String newcategory,String key) {


        if(newcategory.equals("All Items")) {
            getProductsDB(this,category,key);
            recyclerCategories.setAdapter(null);
            return;
        }

        getProductsDBFilterCategory(getApplicationContext() ,newcategory,key);

    }
    private void changeCategoryAdapter(String newcategory,String key){
        List<ShopCategory> items = changeCatItems(this,newcategory);
        //set data and list adapter
        mAdapter_filter = new AdapterListItem(this, items);
        recyclerCategories.setAdapter(mAdapter_filter);
        setClickCategory(key);
    }
    public  List<ShopCategory> changeCatItems(Context ctx,String newcategory) {
        List<ShopCategory> items = new ArrayList<>();

        title_arr = getTitleArr(newcategory);
        Random r = new Random();

        items.add(addAllCatOpt(newcategory));// add All items option

        for (int i = 0; i < title_arr.length; i++) {
            ShopCategory obj = new ShopCategory();
            obj.title = title_arr[i];
       //     int randomNumber = r.nextInt(100);
           // obj.brief = String.valueOf(randomNumber) + " items" ;
            obj.brief =countCategoryfromDb(title_arr[i])+ " items" ;
            items.add(obj);
        }
        return items;
    }
    private ShopCategory addAllCatOpt(String newcategory){
        DataSnapshot dataSnapshot =itemDbCat;
        ShopCategory obj = new ShopCategory();
        obj.title = "All Items";
        int count =0;
        for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
            String category = (String) childSnapShot.child("category").getValue();
            if(newcategory.equals(category)) count++;
        }

        obj.brief =count+ " items" ;

        if(count>0){
            txtBadge.setText(String.valueOf(count));
            txtBadge.setVisibility(View.VISIBLE);
        }else{
            txtBadge.setText("0");
            txtBadge.setVisibility(View.GONE);
        }
         return obj;
    }
    private void reloadItemsSubCat(String subcategory,boolean filtertype,String key){
        gificon.setVisibility(View.VISIBLE);
        List<ShopProduct> items = new ArrayList<ShopProduct>();
        mAdapter1 = new AdapterGridShopMyTools(getApplicationContext(), items);
        recyclerItems.setAdapter(mAdapter1);
            DataSnapshot dataSnapshot =itemDbCat;

        mAdapter1 = new AdapterGridShopMyTools(getApplicationContext(), fetchDatabasePerSubCat(dataSnapshot,subcategory,filtertype,key));
        recyclerItems.setAdapter(mAdapter1);
        mAdapter1.notifyDataSetChanged();
        itemClickAdapter();

        ViewAnimation.fadeOut(gificon);



    }
    public double parseDouble(Number number){
        double val =0;
        if(number!=null) val= number.doubleValue();
        return val;

    }
    public float parseFloat(Number number){
        float val =0;
        if(number!=null) val= number.floatValue();
        return val;

    }
    private List<ShopProduct> fetchDatabasePerSubCat(DataSnapshot dataSnapshot,String subcategory,boolean filtertype,String myownerid){
        List<ShopProduct> items = new ArrayList<ShopProduct>();

        for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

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
            String category1_ = (String) childSnapShot.child("category1").getValue();
            String modeofdelivery = (String) childSnapShot.child("modeofdelivery").getValue();
            double price =parseDouble((Number) childSnapShot.child("price").getValue());
            float rating = parseFloat((Number) childSnapShot.child("rating").getValue());
            int maxqty = (int) childSnapShot.child("maxqty").getValue(Integer.class).intValue();

            if(filtertype)category1 = category; // if true then Main Category, if false then SubCategory

            if(subcategory.equals(category1) && myownerid.equals(ownerid)){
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
                obj.category1 = category1_;
                obj.ownerid = ownerid;
                obj.modeofdelivery = modeofdelivery;
                items.add(obj);
            }


        }
        return items;
    }
    private void sendIntent(ShopProduct obj){
        Intent intent = new Intent(getApplicationContext(), ToolItemDetails.class);
        intent.putExtra("key", obj.key);
        intent.putExtra("id", obj.ownerid);
        intent.putExtra("ownerid", obj.ownerid);
        intent.putExtra("name", obj.title);
        intent.putExtra("modeofdelivery", obj.modeofdelivery);
        intent.putExtra("imgUrl", obj.img);
        intent.putExtra("price", obj.price);
        intent.putExtra("ave_rate", obj.rating);
        intent.putExtra("type", obj.type);
        intent.putExtra("condition", obj.condition);
        intent.putExtra("brand", obj.brand);
        intent.putExtra("delivery", obj.delivery);
        intent.putExtra("category", obj.category);
        intent.putExtra("classification", obj.category1);
        intent.putExtra("maxqty", obj.maxqty);
        intent.putExtra("sellermode", "yes");
        //   intent.putExtra("owner_address", owner_address);
        startActivity(intent);
        //   Snackbar.make(parent_view, "Item " + obj.title + " clicked", Snackbar.LENGTH_SHORT).show();
    }
    private void itemClickAdapter(){
        mAdapter1.setOnItemClickListener(new AdapterGridShopMyTools.OnItemClickListener() {
            @Override
            public void onItemClick(View view, ShopProduct obj, int position) {
                sendIntent(obj);
            }
        });

        mAdapter1.setOnMoreButtonClickListener(new AdapterGridShopMyTools.OnMoreButtonClickListener() {
            @Override
            public void onItemClick(View view, ShopProduct obj, MenuItem item) {
                Log.e("MyToolsAdd:","modeofdelivery:"+String.valueOf(obj.modeofdelivery));
                //  Snackbar.make(parent_view, obj.category1 + " clicked", Snackbar.LENGTH_SHORT).show();
                switch (item.getItemId()) {
                    case R.id.action_details:
                        sendIntent(obj);
                        return;
                    case R.id.action_update:
                        updateItem(obj);
                        return;
                    case R.id.action_delete:
                        showQuestionDialog("Question"
                                ,"Are you sure you want to delete this item?"
                                ,obj.key
                                ,view);
                        return;
                    default:  return;

                }


            }
        });
    }


    private int countCategoryfromDb(String subcategory){
        DataSnapshot dataSnapshot =itemDbCat;
       int count =0;
        if(dataSnapshot!=null) {
            for (DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                String category1 = (String) childSnapShot.child("category1").getValue();
                if (subcategory.equals(category1)) count++;
            }
        }
        return count;

    }
    public void getMyShopInfo(){
        Query shops = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("userid").equalTo(currentid);

        shops.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key = (String) childSnapShot.getKey();
                    getProductsDB(getApplicationContext(),category,key);
                    changeCategories(category,key);
                    getCategories(key);
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });

    }


    private void getProductsDBFilterCategory(Context ctx,String newcategory,String myownerid) {
        gificon.setVisibility(View.VISIBLE);
        List<ShopProduct> items = new ArrayList<ShopProduct>();
        mAdapter1 = new AdapterGridShopMyTools(ctx, items);
        recyclerItems.setAdapter(mAdapter1);
        // Query rootmembers = FirebaseDatabase.getInstance().getReference().child("items").orderByChild("ownerid").equalTo(id);
     //   Query rootmembers = FirebaseDatabase.getInstance().getReference().child("items").orderByChild("category").equalTo(newcategory);
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("items").orderByChild("ownerid").equalTo(myownerid);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter1 = new AdapterGridShopMyTools(ctx, items);
                recyclerItems.setAdapter(mAdapter1);
                itemDbCat = dataSnapshot; //for counting category items
                  if(dataSnapshot.getChildrenCount()>0)changeCategoryAdapter(newcategory,myownerid);
                if(dataSnapshot.getChildrenCount()==0) imgEmpty.setVisibility(View.VISIBLE);
                if(dataSnapshot.getChildrenCount()>0) imgEmpty.setVisibility(View.GONE);
                mAdapter1 = new AdapterGridShopMyTools(ctx, fetchDatabasePerSubCat(dataSnapshot,newcategory,true,myownerid));

                recyclerItems.setAdapter(mAdapter1);
                mAdapter1.notifyDataSetChanged();
                itemClickAdapter();
                ViewAnimation.fadeOut(gificon);

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });




    }
    private void countAllItems(long count){
        if(count>0){
            txtBadge.setText(String.valueOf(count));
            txtBadge.setVisibility(View.VISIBLE);
        }else{
            txtBadge.setText("0");
            txtBadge.setVisibility(View.GONE);
        }
    }
    private void getProductsDB(Context ctx, String mycategory,String myownerid) {
        gificon.setVisibility(View.VISIBLE);
        List<ShopProduct> items = new ArrayList<ShopProduct>();
        mAdapter1 = new AdapterGridShopMyTools(ctx, items);
        recyclerItems.setAdapter(mAdapter1);

       Query rootmembers = FirebaseDatabase.getInstance().getReference().child("items").orderByChild("ownerid").equalTo(myownerid);

        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter1 = new AdapterGridShopMyTools(ctx, items);
                recyclerItems.setAdapter(mAdapter1);
                countAllItems(dataSnapshot.getChildrenCount());
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

                    String key = (String) childSnapShot.getKey();
                    String condition = (String) childSnapShot.child("condition").getValue();
                    String brand = (String) childSnapShot.child("brand").getValue();
                    String img = (String) childSnapShot.child("img").getValue();
                    String name = (String) childSnapShot.child("name").getValue();
                    String ownerid = (String) childSnapShot.child("ownerid").getValue();
                    String modeofdelivery = (String) childSnapShot.child("modeofdelivery").getValue();
                    String type = (String) childSnapShot.child("type").getValue();
                    String delivery = (String) childSnapShot.child("delivery").getValue();
                    String category = (String) childSnapShot.child("category").getValue();
                    String category1_ = (String) childSnapShot.child("category1").getValue();
                    String category1 = (String) childSnapShot.child("category1").getValue();
                    double price = parseDouble((Number) childSnapShot.child("price").getValue());
                    float rating = parseFloat((Number) childSnapShot.child("rating").getValue());


                    ShopProduct obj = new ShopProduct();
                    obj.key = key;
                    obj.img = img;
                    obj.title = name;
                    obj.modeofdelivery = modeofdelivery;
                    obj.rating = rating;
                    obj.price = String.format("%.2f", price);
                    obj.type = type;
                    obj.condition = condition;
                    obj.brand = brand;
                    obj.delivery = delivery;
                    obj.category = category;
                    obj.category1 = category1_;
                    obj.ownerid = ownerid;
                    //  obj.imageDrw = ctx.getResources().getDrawable(obj.image);

                    if(category.equals(mycategory)) items.add(obj);

                    //  Log.e("databaseItem:",name);




                }
                //  ViewAnimation.fadeOut(lyt_progress);
                mAdapter1 = new AdapterGridShopMyTools(ctx, items);
                recyclerItems.setAdapter(mAdapter1);
                mAdapter1.notifyDataSetChanged();
                mAdapter1.setOnItemClickListener(new AdapterGridShopMyTools.OnItemClickListener() {
                    @Override
                    public void onItemClick(View view, ShopProduct obj, int position) {
                        sendIntent(obj);
                    }
                });

                mAdapter1.setOnMoreButtonClickListener(new AdapterGridShopMyTools.OnMoreButtonClickListener() {
                    @Override
                    public void onItemClick(View view, ShopProduct obj, MenuItem item) {
                     //   Snackbar.make(parent_view, obj.title + " (" + item.getTitle() + ") clicked", Snackbar.LENGTH_SHORT).show();
                        switch (item.getItemId()) {
                            case R.id.action_details:
                                sendIntent(obj);
                                return;
                            case R.id.action_update:
                                updateItem(obj);
                                return;
                            case R.id.action_delete:
                                showQuestionDialog("Question"
                                        ,"Are you sure you want to save this information?"
                                        ,obj.key
                                        ,view);
                                return;
                            default:  return;

                        }


                    }
                });



                //    gificon.setVisibility(View.INVISIBLE);
                ViewAnimation.fadeOut(gificon);

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });




    }
    private void deleteItem(String key){
        DatabaseReference root= FirebaseDatabase.getInstance().getReference().child("items").child(key);
        root.removeValue();
    }

    private void showQuestionDialog(String title,String msg,String key,View v) {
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
                deleteItem(key);
                dialog.dismiss();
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
    private void updateItem(ShopProduct p){
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentEditItem newFragment = new FragmentEditItem(p);
        newFragment.setRequestCode(DIALOG_QUEST_CODE);
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        transaction.add(android.R.id.content, newFragment).addToBackStack(null).commit();
        newFragment.setOnCallbackResult(new FragmentEditItem.CallbackResult() {
            @Override
            public void sendResult(int requestCode, Object obj) {
                if (requestCode == DIALOG_QUEST_CODE) {
                    // displayDataResult((Event) obj);
                }
            }
        });
    }
    private void toggleSectionText(View view) {
        boolean show = toggleArrow(view);
        if (show) {
            ViewAnimation.expand(lyt_expand_text, new ViewAnimation.AnimListener() {
                @Override
                public void onFinish() {
                       Tools.nestedScrollTo(nested_scroll_view, lyt_expand_text);
                }
            });
        } else {
            ViewAnimation.collapse(lyt_expand_text);
        }
    }
    public boolean toggleArrow(View view) {
        if (view.getRotation() == 0) {
            view.animate().setDuration(100).rotation(180);
            return true;
        } else {
            view.animate().setDuration(100).rotation(0);
            return false;
        }
    }
    private void getIntentData() {

       // category = "All Items";
        category =getIntent().getExtras().getString("category");


    }
    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(category);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Tools.setSystemBarColor(this);
    }
    private void initComponent() {


    }

    private void showDialogAddItem(String category) {

    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_add, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        }   if (item.getItemId() == R.id.action_add) {
            showDialogFullscreen();
           return true;
        }
        return super.onOptionsItemSelected(item);
    }



    private void showDialogFullscreen() {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentAddItem newFragment = new FragmentAddItem(category);
        newFragment.setRequestCode(DIALOG_QUEST_CODE);
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        transaction.add(android.R.id.content, newFragment).addToBackStack(null).commit();
        newFragment.setOnCallbackResult(new FragmentAddItem.CallbackResult() {
            @Override
            public void sendResult(int requestCode, Object obj) {
                if (requestCode == DIALOG_QUEST_CODE) {
                    // displayDataResult((Event) obj);
                }
            }
        });
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}