package com.example.capstone;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.Toolbar;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.akexorcist.googledirection.DirectionCallback;
import com.akexorcist.googledirection.GoogleDirection;
import com.akexorcist.googledirection.constant.RequestResult;
import com.akexorcist.googledirection.constant.TransportMode;
import com.akexorcist.googledirection.model.Direction;
import com.akexorcist.googledirection.model.Info;
import com.akexorcist.googledirection.model.Leg;
import com.akexorcist.googledirection.model.Route;
import com.example.capstone.adapter.AdapterGridShopProductCard;
import com.example.capstone.adapter.AdapterGridShopProductCardFilter;
import com.example.capstone.adapter.AdapterListItem;
import com.example.capstone.adapter.AdapterListShopCategory;
import com.example.capstone.data.DataGenerator;
import com.example.capstone.fragment.FragmentFilterItem;
import com.example.capstone.model.FilterTool;
import com.example.capstone.model.ShopCategory;
import com.example.capstone.model.ShopProduct;
import com.example.capstone.myaccount.Wallet;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
import com.example.capstone.widget.SpacingItemDecoration;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.google.maps.android.SphericalUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import pl.droidsonroids.gif.GifImageView;

public class ListItem extends AppCompatActivity {
  private View parent_view;

    private List<String> distancelist = new ArrayList<>();
    private List<String> distDurList = new ArrayList<>();
    public static final int DIALOG_QUEST_CODE = 300;
    private RecyclerView recyclerView;

    private Button btnFilter;
    private RecyclerView recyclerCategories,recyclerItems;
    private AdapterListItem mAdapter_filter;
    private AdapterGridShopProductCard mAdapter1;
    private ImageView toolImg;
    private TextView txCategory,txtBadge;
    private ImageButton bt_toggle_text;
    private View lyt_expand_text;
    private NestedScrollView nested_scroll_view;
    private LinearLayout titlelayout;
    private GifImageView gificon;
    private ImageView imgEmpty;
    private  String title_arr[];
    private String category;
    private DataSnapshot itemDbCat;
    private DataSnapshot childSnapShotRaw;
    private double latitude, longitude;
    private LatLng mylocation;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    public ListItem(){

    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_item);
        parent_view = findViewById(R.id.parent_view);

        getIntentData();
        initToolbar();

        initComponentFilter();
        initComponent();
    }
    public void getMyLocation(){
        Query shops = FirebaseDatabase.getInstance().getReference().child("driversAvailable").orderByKey().equalTo(currentid);

        shops.addListenerForSingleValueEvent (new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    double latitude =  parseDouble((Number) childSnapShot.child("l/0").getValue());
                    double longitude = parseDouble((Number) childSnapShot.child("l/1").getValue());
                    mylocation = new LatLng(latitude, longitude);
                    getProducts();
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void initComponentFilter() {
        titlelayout = (LinearLayout) findViewById(R.id.titlelayout);
        toolImg = (ImageView) findViewById(R.id.toolImg);
        lyt_expand_text = (View) findViewById(R.id.lyt_expand_text);
        lyt_expand_text.setVisibility(View.GONE);
        gificon=(GifImageView) findViewById(R.id.gificon);
        imgEmpty=(ImageView) findViewById(R.id.imgEmpty);
        txCategory = (TextView) findViewById(R.id.txCategory);
        txtBadge = (TextView) findViewById(R.id.txtBadge);
        bt_toggle_text = (ImageButton) findViewById(R.id.bt_toggle_text);
        nested_scroll_view = (NestedScrollView) findViewById(R.id.nested_scroll_view);
        recyclerItems = (RecyclerView) findViewById(R.id.recyclerItems);
        recyclerCategories = (RecyclerView) findViewById(R.id.recyclerCategories);
        btnFilter = (Button) findViewById(R.id.btnFilter);
        checkImageIcon(category);
        txCategory.setText(category);


        getMyLocation();

        bt_toggle_text.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

              //  toggleSectionText(bt_toggle_text);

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

        btnFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateItemSearch();
            }
        });

    }
private void updateItemSearch(){
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentFilterItem newFragment = new FragmentFilterItem(true,category);
        newFragment.setRequestCode(DIALOG_QUEST_CODE);
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        transaction.add(android.R.id.content, newFragment).addToBackStack(null).commit();
        newFragment.setOnCallbackResult(new FragmentFilterItem.CallbackResult() {
            @Override
            public void sendResult(int requestCode, Object obj) {
                if (requestCode == DIALOG_QUEST_CODE) {
                   displayDataResult((FilterTool) obj);
                }
            }
        });
    }
       private void displayDataResult(FilterTool selectedValues) {


        fetchValues(selectedValues.brand,"brand");
        fetchValues(selectedValues.modeofdelivery,"modeofdelivery");
        fetchValues(selectedValues.condition,"condition");
        fetchValues(selectedValues.rating,"rating");
        fetchValues(selectedValues.category,"category");

        Log.i("SelectedValues", "price_min: "+ String.valueOf( selectedValues.price_min));
        Log.i("SelectedValues", "price_max: "+ String.valueOf( selectedValues.price_max));
        Log.i("SelectedValues", "distance_min: "+ String.valueOf( selectedValues.distance_min));
        Log.i("SelectedValues", "distance_max: "+ String.valueOf( selectedValues.distance_max));


        getFilterData(selectedValues,this);
    }
    private void fetchValues(String[] arrayvalues,String label){

        for (int i=0; i<arrayvalues.length;i++)
            Log.i("SelectedValues", label+": "+ String.valueOf( arrayvalues[i]));


    }
    private void getFilterData(FilterTool selectedValues,Context ctx){
        List<ShopProduct> items = new ArrayList<ShopProduct>();
        Log.i("SelectedValues","resetting adapter");
      gificon.setVisibility(View.VISIBLE);
        items.clear();
       mAdapter1 = new AdapterGridShopProductCard(ctx, items);
     recyclerItems.setAdapter(mAdapter1);
        int i=0;
        for(DataSnapshot childSnapShot : childSnapShotRaw.getChildren()) {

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
            String category1 = (String) childSnapShot.child("category1").getValue();
            double price = parseDouble((Number) childSnapShot.child("price").getValue());
            float rating = parseFloat((Number) childSnapShot.child("rating").getValue());
            int maxqty = (int) childSnapShot.child("maxqty").getValue(Integer.class).intValue();
        if(checkFilterBrand(brand,selectedValues.brand) &&
                    checkFilterCondition(condition,selectedValues.condition) &&
                    checkFilterRating(rating,selectedValues.rating) &&
                    checkFilterCategory(category1,selectedValues.category) &&
                    checkFilterPrice(price,selectedValues.price_min,selectedValues.price_max) &&
                    checkFilterDistance(distancelist.get(i),selectedValues.distance_min,selectedValues.distance_max) &&
                    checkFilterMOD(modeofdelivery,selectedValues.modeofdelivery)
            ){
            Log.i("SelectedValues", "category1: "+ category1);
            if( maxqty>0) {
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
                obj.category1 = category1;
                obj.ownerid = ownerid;
                obj.distance = distDurList.get(i);
                obj.searchtype = true;
                items.add(obj);

                i++;
            }
           }

        }
        mAdapter1 = new AdapterGridShopProductCard(ctx, items);
        recyclerItems.setAdapter(mAdapter1);
        ViewAnimation.fadeOut(gificon);
        mAdapter1.notifyDataSetChanged();
       itemClickAdapter();
        countItemsBadge(i);





    }

    private void countItemsBadge(int count){
        if(count>0){
            txtBadge.setText(String.valueOf(count));
            txtBadge.setVisibility(View.VISIBLE);
        }else{
            txtBadge.setText("0");
            txtBadge.setVisibility(View.GONE);
        }
    }
    private boolean checkFilterDistance(String distance,double distance_min,double distance_max){
        boolean status=false;
        double c_distance = convertdistanceLabel(distance);

        if(c_distance>= distance_min && c_distance<=distance_max){
            status = true;
            Log.i("SelectedValues","compared distance: "+distance+" is greater than "+ String.valueOf(distance_min)+" and less than " + String.valueOf(distance_max)+" ="+status);
        }
        return status;
    }
    private boolean checkFilterBrand(String brand,String[] array){
        boolean status=false;
        for (int i=0; i<array.length;i++) {
            if (array[i].equals("All") || brand.equals(array[i])){
                status= true;
             break;
            }


        }
        return status;
    }
    private boolean checkFilterCondition(String condition,String[] array){
        boolean status=false;
        for (int i=0; i<array.length;i++) {
            if (array[i].equals("All") || condition.equals(array[i])){
                status= true;
                //      Log.i("SelectedValues","compared conditions: "+condition+"->"+ String.valueOf(array[i])+" ="+status);
                break;
            }


        }
        return status;
    }
    private boolean checkFilterPrice(double price,double price_min,double price_max){
        boolean status=false;
        if (price>=price_min && price<=price_max){
            status= true;
            //    Log.i("SelectedValues","compared price: "+price+" is greater than "+ String.valueOf(price_min)+" and less than " + String.valueOf(price_max)+" ="+status);

        }
        return status;
    }
    private boolean checkFilterCategory(String category,String[] array){
        boolean status=false;
        for (int i=0; i<array.length;i++) {
            if (array[i].equals("All") || category.equals(array[i])){
                status= true;
                //  Log.i("SelectedValues","compared category: "+category+"->"+ String.valueOf(array[i])+" ="+status);
                break;
            }


        }
        return status;
    }
    private boolean checkFilterMOD(String modeofdelivery,String[] array){
        boolean status=false;
        for (int i=0; i<array.length;i++) {
            if (array[i].equals("All")){
                status= true;
                //  Log.i("SelectedValues","all modeofdelivery detected ="+ status);
                break;
            }
            if (modeofdelivery.equals("both")){
                status = true;
                //  Log.i("SelectedValues","all modeofdelivery is Both so autoshow ="+ status);
                break;
            }
            if (modeofdelivery.equals(convertMODLabel(array[i]))) {
                status = true;
                //   Log.i("SelectedValues", "compared modeofdelivery: " + modeofdelivery + "->" + String.valueOf(array[i]) + " =" + status);
            }



        }
        return status;
    }
    private boolean checkFilterRating(float rating,String[] array){
        boolean status=false;
        for (int i=0; i<array.length;i++) {
            if (array[i].equals("All")){
                status= true;
                //  Log.i("SelectedValues","all modeofdelivery detected ="+ status);
                break;
            }
            int selRate = convertRatingLabel(array[i]);
            int intrate = Math.round(rating);
            if (selRate == intrate) {
                status = true;
                // Log.i("SelectedValues", "compared rating: " + rating + "->" + String.valueOf(selRate) + " =" + status);
            }



        }
        return status;
    }
    private double convertdistanceLabel(String value){
        double distance = 0;
        value = value.replace("km", "");
        value = value.replace("m", "");
        value = value.replace(" ", "");
        distance = Double.parseDouble(value);
        return distance;

    }
    private String convertMODLabel(String value){
        String label = "pickup";
        if(value.equals("For Pickup")) label="pickup";
        if(value.equals("For Delivery")) label="deliver";
        return label;

    }
    private int convertRatingLabel(String value){
        int rating = 0;
        if(value.equals("5 stars")) rating=5;
        if(value.equals("4 stars")) rating=4;
        if(value.equals("3 stars")) rating=3;
        if(value.equals("2 stars")) rating=2;
        if(value.equals("1 star")) rating=1;
        if(value.equals("no rating")) rating=0;
        return rating;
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
   //     Random r = new Random();

        for (int i = 0; i < title_arr.length; i++) {
            ShopCategory obj = new ShopCategory();
            obj.title = title_arr[i];
        //    int randomNumber = r.nextInt(100);
           // obj.brief = String.valueOf(randomNumber) + " items" ;
            if(itemDbCat==null)addDatatoCat(category);
            obj.brief =countCategoryfromDb(title_arr[i])+ " items" ;
            items.add(obj);
        }


        return items;
    }
    private void getProducts() {

        recyclerItems.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerItems.addItemDecoration(new SpacingItemDecoration(2, Tools.dpToPx(this, 8), true));
        recyclerItems.setHasFixedSize(true);
        recyclerItems.setNestedScrollingEnabled(false);
        //Get Database

        getProductsDB(this,category);


       // getCategories();
    }
    private void getCategories() {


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

        setClickCategory();


    }
    private void setClickCategory(){
    mAdapter_filter.setOnItemClickListener(new AdapterListItem.OnItemClickListener() {
        @Override
        public void onItemClick(View view, ShopCategory obj, int position) {
         //   Toast.makeText(getApplicationContext(), obj.title+ " clicked"+" category:"+category, Toast.LENGTH_SHORT).show();
           // Snackbar.make(parent_view, "Item " + obj.title + " clicked", Snackbar.LENGTH_SHORT).show();
           String subcategory =obj.title;
            if(subcategory.equals("All Items"))
                reloadItemsSubCat(category,true);
            else
                reloadItemsSubCat(subcategory,false);
            toggleSectionText(bt_toggle_text);
        }
    });
}
    private void changeCategories(String newcategory) {


        if(newcategory.equals("All Items")) {
            getProductsDB(this,category);
            recyclerCategories.setAdapter(null);
            return;
        }

        getProductsDBFilterCategory(getApplicationContext() ,newcategory);

    }
    private void changeCategoryAdapter(String newcategory){
        List<ShopCategory> items = changeCatItems(this,newcategory);
        //set data and list adapter
        mAdapter_filter = new AdapterListItem(this, items);
        recyclerCategories.setAdapter(mAdapter_filter);
        setClickCategory();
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
    private void reloadItemsSubCat(String subcategory,boolean filtertype){
        gificon.setVisibility(View.VISIBLE);
        List<ShopProduct> items = new ArrayList<ShopProduct>();
        mAdapter1 = new AdapterGridShopProductCard(getApplicationContext(), items);
        recyclerItems.setAdapter(mAdapter1);
            DataSnapshot dataSnapshot =itemDbCat;

        mAdapter1 = new AdapterGridShopProductCard(getApplicationContext(), fetchDatabasePerSubCat(dataSnapshot,subcategory,filtertype));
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
    private List<ShopProduct> fetchDatabasePerSubCat(DataSnapshot dataSnapshot,String subcategory,boolean filtertype){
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
            String modeofdelivery = (String) childSnapShot.child("modeofdelivery").getValue();
            double price =parseDouble((Number) childSnapShot.child("price").getValue());
            float rating = parseFloat((Number) childSnapShot.child("rating").getValue());
            int maxqty = (int) childSnapShot.child("maxqty").getValue(Integer.class).intValue();

            if(filtertype)category1 = category; // if true then Main Category, if false then SubCategory

            if(subcategory.equals(category1) && maxqty>0){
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
            }


        }
        return items;
    }
    private void itemClickAdapter(){
        mAdapter1.setOnItemClickListener(new AdapterGridShopProductCard.OnItemClickListener() {
            @Override
            public void onItemClick(View view, ShopProduct obj, int position) {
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
                //   intent.putExtra("owner_address", owner_address);
                startActivity(intent);
                //   Snackbar.make(parent_view, "Item " + obj.title + " clicked", Snackbar.LENGTH_SHORT).show();
            }
        });

        mAdapter1.setOnMoreButtonClickListener(new AdapterGridShopProductCard.OnMoreButtonClickListener() {
            @Override
            public void onItemClick(View view, ShopProduct obj, MenuItem item) {
                switch (item.getItemId()) {
                    case R.id.action_details:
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
                        startActivity(intent);
                        return;
                    case R.id.action_cart:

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
    private void getProductsDBFilterCategory(Context ctx,String newcategory) {
        gificon.setVisibility(View.VISIBLE);
        List<ShopProduct> items = new ArrayList<ShopProduct>();
        mAdapter1 = new AdapterGridShopProductCard(ctx, items);
        recyclerItems.setAdapter(mAdapter1);
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("items").orderByChild("category").equalTo(newcategory);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter1 = new AdapterGridShopProductCard(ctx, items);
                recyclerItems.setAdapter(mAdapter1);
                itemDbCat = dataSnapshot; //for counting category items
                  if(dataSnapshot.getChildrenCount()>0)changeCategoryAdapter(newcategory);
                if(dataSnapshot.getChildrenCount()==0) imgEmpty.setVisibility(View.VISIBLE);
                if(dataSnapshot.getChildrenCount()>0) imgEmpty.setVisibility(View.GONE);
                mAdapter1 = new AdapterGridShopProductCard(ctx, fetchDatabasePerSubCat(dataSnapshot,newcategory,true));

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
    private void getProductsDB(Context ctx,String category) {
        gificon.setVisibility(View.VISIBLE);
        List<ShopProduct> items = new ArrayList<ShopProduct>();
        mAdapter1 = new AdapterGridShopProductCard(ctx, items);
        recyclerItems.setAdapter(mAdapter1);
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("items").orderByChild("category").equalTo(category);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter1 = new AdapterGridShopProductCard(ctx, items);
                recyclerItems.setAdapter(mAdapter1);
                countAllItems(dataSnapshot.getChildrenCount());
                childSnapShotRaw=dataSnapshot;

                int i=0;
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
                    String category1 = (String) childSnapShot.child("category1").getValue();
                    double price = parseDouble((Number) childSnapShot.child("price").getValue());
                    float rating = parseFloat((Number) childSnapShot.child("rating").getValue());
                    float latitude_ = parseFloat((Number)childSnapShot.child("l/0").getValue());
                    float longitude_ =parseFloat((Number) childSnapShot.child("l/1").getValue());
                    LatLng sellerlocation = new LatLng(latitude_, longitude_);
                    int maxqty = (int) childSnapShot.child("maxqty").getValue(Integer.class).intValue();
                    String distance =getDistanceofShops(name, latitude_, longitude_,mylocation);

                    if( maxqty>0) {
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
                        obj.category1 = category1;
                        obj.ownerid = ownerid;
                        obj.distance = distance;
                        obj.searchtype = true;
                        items.add(obj);
                        //continue inserting here...
                        Log.d("SelectedValues:", "searchtype:" + obj.searchtype);
                        getDestinationInfo(distance, sellerlocation, mylocation, obj, i, items);

                        i++;
                    }


                }
                //  ViewAnimation.fadeOut(lyt_progress);
                mAdapter1 = new AdapterGridShopProductCard(ctx, items);
                recyclerItems.setAdapter(mAdapter1);

                itemClickAdapter();
                ViewAnimation.fadeOut(gificon);

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });




    }

    private String getDistanceofShops(String shopname, double latitude, double longitude,LatLng myLocation){
        LatLng shoploc = new LatLng(latitude,longitude);
        // double distance1 =getdistance(myloc_latitude,myloc_longitude,latitude,longitude);
        String distance = getdistance1(myLocation,shoploc);
       // String distanceString = distance + " Km" ;
        // Log.e("ShopDistance", shopname+"( " +latitude+","+ longitude+") -> d1: " + distance1+ " | d2: "+distance2);
        Log.e("ShopItem", shopname+"( " +latitude+","+ longitude+") -> distance: "+distance);
        return distance;
    }
    private String getdistance1(LatLng from, LatLng to) {
        String distance="";
        Log.e("ShopItem", "from:"+ from +" to: " + to);

        double disInMeters = SphericalUtil.computeDistanceBetween(from,to);
        Log.e("ShopItem", "distance in meters:"+disInMeters);
        double disInKilometers = disInMeters / 1000;
        // Double disOneDp = (double) Math.round(dis * 10) / 10;
        // return String.valueOf(disInKilometers) + " Km";
        distance =String.format("%.1f", disInKilometers) + " km";
        if(disInKilometers<1) distance =String.format("%.1f", disInMeters) + " m";

        Log.e("ShopItem", "final distance:"+distance);
        return distance;
    }

    private void getDestinationInfo(String mydistance,LatLng sellerLocation, LatLng myLocation,ShopProduct obj,int pos, List<ShopProduct> items) {
        String serverKey = getResources().getString(R.string.google_direction_api_key); // Api Key For Google Direction API \\
        final LatLng origin = myLocation;
        final LatLng destination = sellerLocation;
        //Log.d("SelectedValues","user location:"+String.valueOf(origin));
        //  Log.d("SelectedValues","shop location:"+String.valueOf(destination));
        //-------------Using AK Exorcist Google Direction Library---------------\\
        GoogleDirection.withServerKey(serverKey)
                .from(origin)
                .to(destination)
                .transportMode(TransportMode.DRIVING)
                .execute(new DirectionCallback() {
                    @Override
                    public void onDirectionSuccess(Direction direction, String rawBody) {
                        //   dismissDialog();
                        String status = direction.getStatus();
                        if (status.equals(RequestResult.OK)) {
                            Route route = direction.getRouteList().get(0);
                            Leg leg = route.getLegList().get(0);
                            Info distanceInfo = leg.getDistance();
                            Info durationInfo = leg.getDuration();
                            String distance = distanceInfo.getText();
                            String duration = durationInfo.getText();

                            //------------Displaying Distance and Time-----------------\\
                            Log.d("SelectedValues:","gmap distance:"+String.valueOf(distance));
                            // Log.d("SelectedValues:","gmap duration:"+String.valueOf(duration));
                            // view.txtdistance.setText(distance+" km ("+duration+")");  // Showing distance and time to the user in the UI \\
                            distancelist.add(mydistance);
                            distDurList.add(mydistance+" ("+duration+")");

                            obj.distance = mydistance+" ("+duration+")";
                            items.set(pos, obj);
                            mAdapter1.notifyItemChanged(pos);


                        } else if (status.equals(RequestResult.NOT_FOUND)) {
                            Log.d("SelectedValues:","No routes exist");

                        }
                    }

                    @Override
                    public void onDirectionFailure(Throwable t) {
                        // Do something here
                    }
                });


    }

    private void toggleSectionText(View view) {
        boolean show = toggleArrow(view);
        if (show) {
            ViewAnimation.expand(lyt_expand_text, new ViewAnimation.AnimListener() {
                @Override
                public void onFinish() {
                    //   Tools.nestedScrollTo(nested_scroll_view, lyt_expand_text);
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
        mylocation =  new LatLng(latitude, longitude);

    }
    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Search by Category");

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Tools.setSystemBarColor(this);
    }
    private void initComponent() {
    //    changeCategories(category);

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
            startActivity(new Intent(ListItem.this, Wallet.class));
            return true;
        }if (item.getItemId() == R.id.action_cart) {
            startActivity(new Intent(ListItem.this, ShoppingCart.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }



    @Override
    public void onBackPressed() {
        finish();
    }
}