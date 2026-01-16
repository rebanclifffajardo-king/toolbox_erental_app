package com.example.capstone;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.MenuItemCompat;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.app.SearchManager;
import android.content.Context;
import android.content.Intent;
import android.database.DataSetObserver;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Filter;
import android.widget.ImageView;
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
import com.example.capstone.adapter.AdapterGridShopMyTools;
import com.example.capstone.adapter.AdapterGridShopProductCard;
import com.example.capstone.adapter.AdapterGridShopProductCardFilter;
import com.example.capstone.fragment.FragmentEditItem;
import com.example.capstone.fragment.FragmentFilterItem;
import com.example.capstone.model.FilterTool;
import com.example.capstone.model.ShopProduct;
import com.example.capstone.myaccount.MessagesList;
import com.example.capstone.myaccount.Wallet;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
import com.example.capstone.widget.SpacingItemDecoration;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.model.LatLng;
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

import pl.droidsonroids.gif.GifImageView;

public class SearchActivity extends AppCompatActivity {
    private RecyclerView recyclerItems;
    private AdapterGridShopProductCardFilter mAdapter;
    private GifImageView gificon;
    private String searchkeyword;
    private String myshopid;
    private  SearchView searchView;
    private List<ShopProduct> items = new ArrayList<ShopProduct>();
    private List<String> distancelist = new ArrayList<>();
    private List<String> distDurList = new ArrayList<>();
    private DataSnapshot childSnapShotRaw;
    private View parent_view;
    private ImageView imgEmpty;
    private Button btnFilter;
    private double latitude, longitude;
    private LatLng mylocation;
    public static final int DIALOG_QUEST_CODE = 300;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();

    public SearchActivity(){

        getShopInfo(currentid);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        parent_view = findViewById(R.id.parent_view);
        recyclerItems = (RecyclerView) findViewById(R.id.recyclerItems);
        gificon=(GifImageView) findViewById(R.id.gificon);
        imgEmpty = (ImageView) findViewById(R.id.imgEmpty);
        btnFilter = (Button) findViewById(R.id.btnFilter);
        recyclerItems.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerItems.addItemDecoration(new SpacingItemDecoration(2, Tools.dpToPx(this, 8), true));
        recyclerItems.setHasFixedSize(true);
        recyclerItems.setNestedScrollingEnabled(false);
        getIntentData();

    }
    private void getIntentData() {

       //  searchkeyword =getIntent().getExtras().getString("searchkeyword");

     //    latitude =getIntent().getExtras().getDouble("latitude");
      //  longitude =getIntent().getExtras().getDouble("longitude");
    //    mylocation =  new LatLng(latitude, longitude);

        //latitude = (float) 7.454096 ;
      //  longitude =(float) 125.816661;
        //mylocation =  new LatLng(latitude, longitude);

         searchkeyword ="";

         initToolbar();
       // searchkeyword ="Keter";
      //  getData();
        getMyLocation();
        btnFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateItemSearch();
            }
        });

    }
    private void getShopInfo(String currentid){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("userid").equalTo(currentid);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key = (String) childSnapShot.getKey();
                    myshopid = key;


                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    public void getMyLocation(){
        Query shops = FirebaseDatabase.getInstance().getReference().child("driversAvailable").orderByKey().equalTo(currentid);

        shops.addListenerForSingleValueEvent (new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot :  dataSnapshot.getChildren()){
                    double latitude =  parseDouble((Number) childSnapShot.child("l/0").getValue());
                    double longitude = parseDouble((Number) childSnapShot.child("l/1").getValue());
                    mylocation = new LatLng(latitude, longitude);
                    getData(mylocation);
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void updateItemSearch(){
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentFilterItem newFragment = new FragmentFilterItem();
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
/*
        Log.i("SelectedValues", "brand: "+ String.valueOf( selectedValues.brand));
        Log.i("SelectedValues", "modeofdelivery: "+ String.valueOf( selectedValues.modeofdelivery));
        Log.i("SelectedValues", "condition: "+ String.valueOf( selectedValues.condition));
        Log.i("SelectedValues", "rating: "+ String.valueOf( selectedValues.rating));

 */
        Log.i("SelectedValues", "price_min: "+ String.valueOf( selectedValues.price_min));
        Log.i("SelectedValues", "price_max: "+ String.valueOf( selectedValues.price_max));
        Log.i("SelectedValues", "distance_min: "+ String.valueOf( selectedValues.distance_min));
        Log.i("SelectedValues", "distance_max: "+ String.valueOf( selectedValues.distance_max));


        getFilterData(selectedValues);
    }
    private void fetchValues(String[] arrayvalues,String label){

        for (int i=0; i<arrayvalues.length;i++)
            Log.i("SelectedValues", label+": "+ String.valueOf( arrayvalues[i]));


    }
    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
       getSupportActionBar().setTitle("Search");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Tools.setSystemBarColor(this);
    }
    private void getFilterData(FilterTool selectedValues){
        Log.i("SelectedValues","resetting adapter");
        gificon.setVisibility(View.VISIBLE);
        items.clear();
        mAdapter = new AdapterGridShopProductCardFilter(getApplicationContext(), items);
        recyclerItems.setAdapter(mAdapter);

        int i=0;
        for(DataSnapshot childSnapShot :  childSnapShotRaw.getChildren()){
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

            if(!(myshopid.equals(ownerid))) {
                if (checkFilterBrand(brand, selectedValues.brand) &&
                        checkFilterCondition(condition, selectedValues.condition) &&
                        checkFilterRating(rating, selectedValues.rating) &&
                        checkFilterCategory(category, selectedValues.category) &&
                        checkFilterPrice(price, selectedValues.price_min, selectedValues.price_max) &&
                        checkFilterDistance(distancelist.get(i), selectedValues.distance_min, selectedValues.distance_max) &&
                        checkFilterMOD(modeofdelivery, selectedValues.modeofdelivery)
                ) {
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
                }

                i++;
            }
        }
        mAdapter = new AdapterGridShopProductCardFilter(getApplicationContext(), items);
        recyclerItems.setAdapter(mAdapter);

        ViewAnimation.fadeOut(gificon);

        //   searchView.setQuery(searchkeyword, true);
        itemClickAdapter();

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
          //      Log.i("SelectedValues","all brands detected ="+ status);
             //   Log.i("SelectedValues","compared brand: "+brand+"->"+ String.valueOf(array[i])+" ="+status);
                break;
            }
            /*
            if (brand.equals(array[i])){
                status= true;
                Log.i("SelectedValues","compared brand: "+brand+"->"+ String.valueOf(array[i])+" ="+status);
            }

             */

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

        if ( value.indexOf(" m") != -1 ) {
            value = value.replace("km", "");
            value = value.replace("m", "");
            value = value.replace(" ", "");
            distance = (Double.parseDouble(value)) /1000;
        }
        if ( value.indexOf(" km") != -1 ){
            value = value.replace("km", "");
            value = value.replace("m", "");
            value = value.replace(" ", "");
            distance = Double.parseDouble(value);
        }

        //  distance = Double.parseDouble(value);
        Log.i("SelectedValues","distance"+distance);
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
    private void getData(LatLng mylocation){
        gificon.setVisibility(View.VISIBLE);
        mAdapter = new AdapterGridShopProductCardFilter(getApplicationContext(), items);
        recyclerItems.setAdapter(mAdapter);

        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("items");
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                //Loading data from firebase to the temporary listItem data
                items.clear();
                mAdapter = new AdapterGridShopProductCardFilter(getApplicationContext(), items);
                recyclerItems.setAdapter(mAdapter);
                childSnapShotRaw=dataSnapshot;
               // if(dataSnapshot.getChildrenCount()==0) imgEmpty.setVisibility(View.VISIBLE);
             //   if(dataSnapshot.getChildrenCount()>0) imgEmpty.setVisibility(View.GONE);
                int i=0;
                for(DataSnapshot childSnapShot :  dataSnapshot.getChildren()){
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
                    int maxqty = (int) childSnapShot.child("maxqty").getValue(Integer.class).intValue();
                     LatLng sellerlocation = new LatLng(latitude_, longitude_);
               //     String distance =getKmFromLatLong(latitude, longitude, latitude_, longitude_);
                    //  String distance ="";
                   // double distanceVal =getDistanceofShops(name, latitude_, longitude_,mylocation);
                   // String distance =String.format("%.1f", distanceVal)+" km";
                    String distance =getDistanceofShops(name, latitude_, longitude_,mylocation);

                    if(!(myshopid.equals(ownerid)) && maxqty>0) {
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

                        getDestinationInfo(distance,sellerlocation, mylocation, obj, i, items);

                        i++;
                    }
                }


                mAdapter = new AdapterGridShopProductCardFilter(getApplicationContext(), items);
                recyclerItems.setAdapter(mAdapter);
               // mAdapter.notifyDataSetChanged();
                ViewAnimation.fadeOut(gificon);

             //   searchView.setQuery(searchkeyword, true);
                itemClickAdapter();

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
    /*
    private double getDistanceofShops(String shopname, double latitude, double longitude,LatLng myLocation){
        LatLng shoploc = new LatLng(latitude,longitude);
        // double distance1 =getdistance(myloc_latitude,myloc_longitude,latitude,longitude);
        double distance = getdistance1(myLocation,shoploc);
        String distanceString = distance + " Km" ;
        // Log.e("ShopDistance", shopname+"( " +latitude+","+ longitude+") -> d1: " + distance1+ " | d2: "+distance2);
        Log.e("ShopItem", shopname+"( " +latitude+","+ longitude+") -> distance: "+distanceString);
        return distance;
    }
    private double getdistance1(LatLng from, LatLng to) {
        Log.e("ShopItem", "from:"+ from +" to: " + to);
        double disInMeters = SphericalUtil.computeDistanceBetween(from,to);
        double disInKilometers = disInMeters / 1000;
        // Double disOneDp = (double) Math.round(dis * 10) / 10;
        // return String.valueOf(disInKilometers) + " Km";
        return disInKilometers;
    }

     */
    private void itemClickAdapter(){
        mAdapter.setOnItemClickListener(new AdapterGridShopProductCardFilter.OnItemClickListener() {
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
        mAdapter.setOnMoreButtonClickListener(new AdapterGridShopProductCardFilter.OnMoreButtonClickListener() {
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
    public static String getKmFromLatLong(float lat1, float lng1, float lat2, float lng2){
        String distance="";
        Location loc1 = new Location(LocationManager.GPS_PROVIDER);
        loc1.setLatitude(lat1);
        loc1.setLongitude(lng1);
        Location loc2 = new Location(LocationManager.GPS_PROVIDER);
        loc2.setLatitude(lat2);
        loc2.setLongitude(lng2);
        float distanceInMeters = loc1.distanceTo(loc2);
    //    distance = String.valueOf(distanceInMeters/1000);
        if(distanceInMeters>=1000)   distance =   String.format("%.1f", distanceInMeters/1000)+" km";
        if(distanceInMeters<1000)   distance =   String.valueOf(Math.round(distanceInMeters/1000))+" m";

        Log.d("SelectedValues","distance:"+distance);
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
                            Log.d("ShopItem:","gmap distance:"+String.valueOf(mydistance));
                           Log.d("ShopItem:","gmap duration:"+String.valueOf(duration));
                           // view.txtdistance.setText(distance+" km ("+duration+")");  // Showing distance and time to the user in the UI \\
                            distancelist.add(mydistance);
                            distDurList.add(mydistance+" ("+duration+")");

                            obj.distance = mydistance+" ("+duration+")";
                            items.set(pos, obj);
                            mAdapter.notifyItemChanged(pos);


                        } else if (status.equals(RequestResult.NOT_FOUND)) {
                            Log.d("ShopItem:","No routes exist");

                        }
                    }

                    @Override
                    public void onDirectionFailure(Throwable t) {
                        // Do something here
                    }
                });


    }



    @Override
    public boolean onCreateOptionsMenu(Menu menu) {


        // Inflate the menu; this adds items to the action bar if it is present.
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_search,menu);


        SearchManager searchManager = (SearchManager) getSystemService(Context.SEARCH_SERVICE);
        searchView = (SearchView) menu.findItem(R.id.action_search)
                .getActionView();
        searchView.setSearchableInfo(searchManager
                .getSearchableInfo(getComponentName()));
        searchView.setMaxWidth(Integer.MAX_VALUE);

        searchView.setQueryHint("Search items");
        //set value
      //  getData();
     //   searchView.setQuery(searchkeyword, true);
     //   searchView.onActionViewExpanded();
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
            startActivity(new Intent(SearchActivity.this, Wallet.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    public void onBackPressed() {
        finish();
    }
}