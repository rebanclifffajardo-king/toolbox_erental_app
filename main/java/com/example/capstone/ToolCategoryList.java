package com.example.capstone;

import androidx.appcompat.app.AppCompatActivity;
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

import com.example.capstone.adapter.AdapterGridShopProductCard;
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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import pl.droidsonroids.gif.GifImageView;

public class ToolCategoryList extends AppCompatActivity {
    private View parent_view;
    private Button btnFilter;
    private RecyclerView recyclerView;
   // private AdapterListShopCategory mAdapter;
   private DataSnapshot childSnapShotRaw;
    public static final int DIALOG_QUEST_CODE = 300;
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
    private FloatingActionButton fbAll,fbOthers,fbGear,fbElectric,fbWelding,fbVacuum,fbWoodworking,fbCompressor,fbAccessories,fbToolstorage,fbHandtool,fbPowertool,fbAutomotive;
    private ImageView imgEmpty;
    private  String title_arr[];
    private String category,sellerid;
    private DataSnapshot itemDbCat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tool_category_list);
        parent_view = findViewById(R.id.parent_view);
        initToolbar();
        getIntentData();
        initComponent();
        initComponentFilter();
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


        getProducts();

        bt_toggle_text.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
             //   toggleSectionText(bt_toggle_text);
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
        FragmentFilterItem newFragment;
        if(category.equals("All") || category.equals("All Items")){
            newFragment = new FragmentFilterItem(true);
        }else{
             newFragment = new FragmentFilterItem(true,category,true);
        }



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
        Log.i("SelectedValues","resetting adapter");
        gificon.setVisibility(View.VISIBLE);
        List<ShopProduct> items = new ArrayList<ShopProduct>();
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
            String category_ = (String) childSnapShot.child("category").getValue();
            String category1_ = (String) childSnapShot.child("category1").getValue();
            double price = parseDouble((Number) childSnapShot.child("price").getValue());
            float rating = parseFloat((Number) childSnapShot.child("rating").getValue());
            int maxqty = (int) childSnapShot.child("maxqty").getValue(Integer.class).intValue();
            String finalcategory;
            if(category.equals("All") || category.equals("All Items")){
                finalcategory = category_;
            }else{
                finalcategory = category1_;
            }

            if(checkFilterBrand(brand,selectedValues.brand) &&
                    checkFilterCondition(condition,selectedValues.condition) &&
                    checkFilterRating(rating,selectedValues.rating) &&
                    checkFilterCategory(finalcategory,selectedValues.category) &&
                    checkFilterPrice(price,selectedValues.price_min,selectedValues.price_max) &&
                    checkFilterMOD(modeofdelivery,selectedValues.modeofdelivery)
            ) {
                if( maxqty>0) {
                    Log.i("SelectedValues", "category1: " + finalcategory);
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
                    obj.category = category_;
                    obj.category1 = category1_;
                    obj.ownerid = ownerid;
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


    private void countItemsBadge(int count){
        if(count>0){
            txtBadge.setText(String.valueOf(count));
            txtBadge.setVisibility(View.VISIBLE);
        }else{
            txtBadge.setText("0");
            txtBadge.setVisibility(View.GONE);
        }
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
            obj.brief = String.valueOf(randomNumber) + " items" ;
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

        getProductsDB(this,sellerid);


      //  getCategories();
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
      //  if(category.equals(newcategory)) return; //if already the same. do not update
        checkImageIcon(newcategory);
        txCategory.setText(newcategory);
        category = newcategory;

        if(newcategory.equals("All Items")) {
            getProductsDB(this,sellerid);
            recyclerCategories.setAdapter(null);
            return;
        }

        getProductsDBFilterCategory(getApplicationContext() ,sellerid,newcategory);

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
        if(dataSnapshot.getChildrenCount()==0) imgEmpty.setVisibility(View.VISIBLE);
        if(dataSnapshot.getChildrenCount()>0) imgEmpty.setVisibility(View.GONE);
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
                intent.putExtra("id", sellerid);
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
                Snackbar.make(parent_view, obj.title + " (" + item.getTitle() + ") clicked", Snackbar.LENGTH_SHORT).show();
            }
        });

    }

    private int countCategoryfromDb(String subcategory){
        DataSnapshot dataSnapshot =itemDbCat;
       int count =0;
        for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
            String category1 = (String) childSnapShot.child("category1").getValue();
            if(subcategory.equals(category1)) count++;
        }
        return count;

    }
    private void getProductsDBFilterCategory(Context ctx,String id,String newcategory) {
        gificon.setVisibility(View.VISIBLE);
        List<ShopProduct> items = new ArrayList<ShopProduct>();
        mAdapter1 = new AdapterGridShopProductCard(ctx, items);
        recyclerItems.setAdapter(mAdapter1);
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("items").orderByChild("ownerid").equalTo(id);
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
                childSnapShotRaw=dataSnapshot;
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
    private void getProductsDB(Context ctx,String id) {
        gificon.setVisibility(View.VISIBLE);
        List<ShopProduct> items = new ArrayList<ShopProduct>();
        mAdapter1 = new AdapterGridShopProductCard(ctx, items);
        recyclerItems.setAdapter(mAdapter1);
       Query rootmembers = FirebaseDatabase.getInstance().getReference().child("items").orderByChild("ownerid").equalTo(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter1 = new AdapterGridShopProductCard(ctx, items);
                recyclerItems.setAdapter(mAdapter1);
                countAllItems(dataSnapshot.getChildrenCount());
                if(dataSnapshot.getChildrenCount()==0) imgEmpty.setVisibility(View.VISIBLE);
                if(dataSnapshot.getChildrenCount()>0) imgEmpty.setVisibility(View.GONE);
                childSnapShotRaw=dataSnapshot;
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
                    int maxqty = (int) childSnapShot.child("maxqty").getValue(Integer.class).intValue();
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
                        //  obj.imageDrw = ctx.getResources().getDrawable(obj.image);
                        items.add(obj);
                        //  Log.e("databaseItem:",name);
                    }



                }
                //  ViewAnimation.fadeOut(lyt_progress);
                mAdapter1 = new AdapterGridShopProductCard(ctx, items);
                recyclerItems.setAdapter(mAdapter1);
                mAdapter1.notifyDataSetChanged();
                itemClickAdapter();
                /*
                mAdapter1.setOnItemClickListener(new AdapterGridShopProductCard.OnItemClickListener() {
                        @Override
                        public void onItemClick(View view, ShopProduct obj, int position) {
                            Intent intent = new Intent(getApplicationContext(), ToolItemDetails.class);
                            intent.putExtra("key", obj.key);
                            intent.putExtra("id", id);
                            intent.putExtra("ownerid", obj.ownerid);
                            intent.putExtra("modeofdelivery", obj.modeofdelivery);
                            intent.putExtra("name", obj.title);
                            intent.putExtra("imgUrl", obj.img);
                            intent.putExtra("price", obj.price);
                            intent.putExtra("ave_rate", obj.rating);
                            intent.putExtra("type", obj.type);
                            intent.putExtra("condition", obj.condition);
                            intent.putExtra("brand", obj.brand);
                            intent.putExtra("delivery", obj.delivery);
                            intent.putExtra("category", obj.category);
                            intent.putExtra("maxqty", obj.maxqty);
                            intent.putExtra("classification", obj.category1);
                            //   intent.putExtra("owner_address", owner_address);
                            startActivity(intent);
                            //   Snackbar.make(parent_view, "Item " + obj.title + " clicked", Snackbar.LENGTH_SHORT).show();
                        }
                    });

                mAdapter1.setOnMoreButtonClickListener(new AdapterGridShopProductCard.OnMoreButtonClickListener() {
                        @Override
                        public void onItemClick(View view, ShopProduct obj, MenuItem item) {
                            Snackbar.make(parent_view, obj.title + " (" + item.getTitle() + ") clicked", Snackbar.LENGTH_SHORT).show();
                        }
                });
                //    gificon.setVisibility(View.INVISIBLE);

                 */
                ViewAnimation.fadeOut(gificon);

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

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
        sellerid = getIntent().getExtras().getString("sellerid");

    }
    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("All Items");

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Tools.setSystemBarColor(this);
    }

    private void initComponent() {

        fbOthers =   findViewById(R.id.fbOthers);
        fbGear =   findViewById(R.id.fbGear);
        fbElectric =   findViewById(R.id.fbElectric);
        fbWelding =   findViewById(R.id.fbWelding);
        fbVacuum =   findViewById(R.id.fbVacuum);
        fbWoodworking =   findViewById(R.id.fbWoodworking);
        fbCompressor =   findViewById(R.id.fbCompressor);
        fbAccessories =   findViewById(R.id.fbAccessories);
        fbToolstorage =   findViewById(R.id.fbToolstorage);
        fbHandtool =   findViewById(R.id.fbHandtool);
        fbPowertool =   findViewById(R.id.fbPowertool);
        fbAutomotive =   findViewById(R.id.fbAutomotive);
        fbAll =   findViewById(R.id.fbAll);

        fbAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeCategories("All Items");
            }
        });
        fbAutomotive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeCategories("Automotive");
            }
        });
        fbPowertool.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeCategories("Power Tools");
            }
        });
        fbHandtool.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeCategories("Hand Tools");
            }
        });
        fbToolstorage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeCategories("Tools Storage");
            }
        });
        fbAccessories.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeCategories("Power Tool Accessories");
            }
        });
        fbCompressor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeCategories("Air Compressors");
            }
        });
        fbWoodworking.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeCategories("Wood Working");
            }
        });
        fbVacuum.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeCategories("Wet/Dry Vaccuums");
            }
        });
        fbWelding.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeCategories("Welding and Soldering");
            }
        });
        fbElectric.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeCategories("Electrical Tools");
            }
        });
        fbGear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeCategories("Workwear and Safety Gear");
            }
        });
        fbOthers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeCategories("Others");
            }
        });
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
            startActivity(new Intent(ToolCategoryList.this, Wallet.class));
            return true;
        }if (item.getItemId() == R.id.action_cart) {
            startActivity(new Intent(ToolCategoryList.this, ShoppingCart.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    public void onBackPressed() {
        finish();
    }
}