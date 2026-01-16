package com.example.capstone;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.SearchManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import com.akexorcist.googledirection.DirectionCallback;
import com.akexorcist.googledirection.GoogleDirection;
import com.akexorcist.googledirection.constant.RequestResult;
import com.akexorcist.googledirection.constant.TransportMode;
import com.akexorcist.googledirection.model.Direction;
import com.akexorcist.googledirection.model.Info;
import com.akexorcist.googledirection.model.Leg;
import com.akexorcist.googledirection.model.Route;
import com.example.capstone.adapter.AdapterGridShopNearbyFilter;
import com.example.capstone.fragment.FragmentFilterShop;
import com.example.capstone.model.FilterTool;
import com.example.capstone.model.ShopNearby;
import com.example.capstone.model.ShopProduct;
import com.example.capstone.myaccount.Wallet;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
import com.example.capstone.widget.SpacingItemDecoration;
import com.google.android.gms.maps.model.LatLng;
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

public class SearchMapActivity extends AppCompatActivity {
  private RecyclerView recyclerItems;
    private AdapterGridShopNearbyFilter mAdapter;
    private GifImageView gificon;
    private String searchkeyword;
    private SearchView searchView;
    private List<ShopNearby> items = new ArrayList<ShopNearby>();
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
    public SearchMapActivity(){

    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_map);
        initToolbar();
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

        getMyLocation();
        searchkeyword ="";

        btnFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
             updateItemSearch();
            }
        });


    }
      private void updateItemSearch(){
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentFilterShop newFragment = new FragmentFilterShop();
        newFragment.setRequestCode(DIALOG_QUEST_CODE);
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        transaction.add(android.R.id.content, newFragment).addToBackStack(null).commit();
        newFragment.setOnCallbackResult(new FragmentFilterShop.CallbackResult() {
            @Override
            public void sendResult(int requestCode, Object obj) {
                if (requestCode == DIALOG_QUEST_CODE) {
                   displayDataResult((FilterTool) obj);
                }
            }
        });
    }
      private void displayDataResult(FilterTool selectedValues) {

        fetchValues(selectedValues.rating,"rating");
        Log.i("SelectedValues", "distance_min: "+ String.valueOf( selectedValues.distance_min));
        Log.i("SelectedValues", "distance_max: "+ String.valueOf( selectedValues.distance_max));


        getFilterData(selectedValues);
    }
    private void fetchValues(String[] arrayvalues,String label){

        for (int i=0; i<arrayvalues.length;i++)
            Log.i("SelectedValues", label+": "+ String.valueOf( arrayvalues[i]));


    }
      private void getFilterData(FilterTool selectedValues){
        Log.i("SelectedValues","resetting adapter");
        gificon.setVisibility(View.VISIBLE);
        items.clear();
        mAdapter = new AdapterGridShopNearbyFilter(getApplicationContext(), items);
        recyclerItems.setAdapter(mAdapter);

        int i=0;
        for(DataSnapshot childSnapShot :  childSnapShotRaw.getChildren()){
            String key = (String) childSnapShot.getKey();
            String address = (String) childSnapShot.child("address").getValue();
            float ave_rate = parseFloat((Number) childSnapShot.child("ave_rate").getValue());
            String description = (String) childSnapShot.child("description").getValue();
            String img = (String) childSnapShot.child("img").getValue();
            String phone = (String) childSnapShot.child("phone").getValue();
            String status = (String) childSnapShot.child("status").getValue();
            String title = (String) childSnapShot.child("title").getValue();
            int tot_items = (int) childSnapShot.child("tot_items").getValue(Integer.class);
            int tot_rev= (int) childSnapShot.child("tot_rev").getValue(Integer.class);
            int tot_trans = (int) childSnapShot.child("tot_trans").getValue(Integer.class);
            String userid = (String) childSnapShot.child("userid").getValue();
            String verification = (String) childSnapShot.child("verification").getValue();
            String ownername = (String) childSnapShot.child("ownername").getValue();
            double latitude_ = parseDouble((Number) childSnapShot.child("l/0").getValue());
            double longitude_ = parseDouble((Number) childSnapShot.child("l/1").getValue());
//            int maxqty =parseInt((Number) childSnapShot.child("maxqty").getValue());
           // if( maxqty>0) {
                if (!(userid.equals(currentid))) {
                    if (checkFilterRating(ave_rate, selectedValues.rating) && checkFilterDistance(distancelist.get(i), selectedValues.distance_min, selectedValues.distance_max)) {
                        ShopNearby obj = new ShopNearby();
                        obj.key = key;
                        obj.address = address;
                        obj.ave_rate = ave_rate;
                        obj.description = description;
                        obj.img = img;
                        obj.phone = phone;
                        obj.status = status;
                        obj.title = title;
                        obj.tot_items = tot_items;
                        obj.tot_rev = tot_rev;
                        obj.tot_trans = tot_trans;
                        obj.userid = userid;
                        obj.verification = verification;
                        obj.ownername = ownername;
                        obj.distance = distDurList.get(i);
                        items.add(obj);

                    }
                    i++;
                }
          //  }


        }
        mAdapter = new AdapterGridShopNearbyFilter(getApplicationContext(), items);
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
       private boolean checkFilterRating(float rating,String[] array){
        boolean status=false;
        for (int i=0; i<array.length;i++) {
            if (array[i].equals("All")){
                status= true;
    Log.i("SelectedValues","all modeofdelivery detected ="+ status);
                break;
            }
           int selRate = convertRatingLabel(array[i]);
           int intrate = Math.round(rating);
            if (selRate == intrate) {
                status = true;
           Log.i("SelectedValues", "compared rating: " + rating + "->" + String.valueOf(selRate) + " =" + status);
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
    private void getData(){
        gificon.setVisibility(View.VISIBLE);
        mAdapter = new AdapterGridShopNearbyFilter(getApplicationContext(), items);
        recyclerItems.setAdapter(mAdapter);

        Query root = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("type").equalTo("lender");
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter = new AdapterGridShopNearbyFilter(getApplicationContext(), items);
                recyclerItems.setAdapter(mAdapter);
                childSnapShotRaw=dataSnapshot;
                int i=0;
                for(DataSnapshot childSnapShot :  dataSnapshot.getChildren()){
                    String key = (String) childSnapShot.getKey();
                    String address = (String) childSnapShot.child("address").getValue();
                    float ave_rate = parseFloat((Number) childSnapShot.child("ave_rate").getValue());
                    String description = (String) childSnapShot.child("description").getValue();
                    String img = (String) childSnapShot.child("img").getValue();
                    String phone = (String) childSnapShot.child("phone").getValue();
                    String status = (String) childSnapShot.child("status").getValue();
                    String title = (String) childSnapShot.child("title").getValue();
                    int tot_items = (int) childSnapShot.child("tot_items").getValue(Integer.class);
                    int tot_rev= (int) childSnapShot.child("tot_rev").getValue(Integer.class);
                    int tot_trans = (int) childSnapShot.child("tot_trans").getValue(Integer.class);
                    String userid = (String) childSnapShot.child("userid").getValue();
                    String verification = (String) childSnapShot.child("verification").getValue();
                    String ownername = (String) childSnapShot.child("ownername").getValue();
                    double latitude_ = parseDouble((Number) childSnapShot.child("l/0").getValue());
                    double longitude_ = parseDouble((Number) childSnapShot.child("l/1").getValue());
                    LatLng sellerlocation = new LatLng(latitude_, longitude_);
                  //  LatLng userlocation = new LatLng(7.4536757, 125.8172836);
                 //  String distance ="";
                     //double distanceVal =getDistanceofShops(title, latitude_, longitude_,mylocation);
                  //  String distance =String.format("%.1f", distanceVal)+" km";
                    String distance =getDistanceofShops(title, latitude_, longitude_,mylocation);

                    if(!(userid.equals(currentid))) {
                        ShopNearby obj = new ShopNearby();
                        obj.key = key;
                        obj.address = address;
                        obj.ave_rate = ave_rate;
                        obj.description = description;
                        obj.img = img;
                        obj.phone = phone;
                        obj.status = status;
                        obj.title = title;
                        obj.tot_items = tot_items;
                        obj.tot_rev = tot_rev;
                        obj.tot_trans = tot_trans;
                        obj.userid = userid;
                        obj.verification = verification;
                        obj.ownername = ownername;
                        obj.distance = distance;
                        items.add(obj);

                      getDestinationInfo(distance,sellerlocation,mylocation,obj,i,items);
                        i++;
                    }
                }


                mAdapter = new AdapterGridShopNearbyFilter(getApplicationContext(), items);
                recyclerItems.setAdapter(mAdapter);
                ViewAnimation.fadeOut(gificon);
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
        Log.e("ShopDistance", shopname+"( " +latitude+","+ longitude+") -> distance: "+distanceString);
        return distance;
    }
    private double getdistance1(LatLng from, LatLng to) {
        Log.e("ShopDistance", "from:"+ from +" to: " + to);
        double disInMeters = SphericalUtil.computeDistanceBetween(from,to);
        double disInKilometers = disInMeters / 1000;
        // Double disOneDp = (double) Math.round(dis * 10) / 10;
        // return String.valueOf(disInKilometers) + " Km";
        return disInKilometers;
    }

     */
    private void getDestinationInfo(String mydistance,LatLng sellerLocation, LatLng myLocation, ShopNearby obj, int pos, List<ShopNearby> items) {
        String serverKey = getResources().getString(R.string.google_direction_api_key); // Api Key For Google Direction API \\
        final LatLng origin = myLocation;
        final LatLng destination = sellerLocation;
        Log.d("ShopDistance","user location:"+String.valueOf(origin));
          Log.d("ShopDistance","shop location:"+String.valueOf(destination));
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
                            Log.d("ShopDistance:","gmap distance:"+String.valueOf(mydistance));
                             Log.d("ShopDistance:","gmap duration:"+String.valueOf(duration));
                            // view.txtdistance.setText(distance+" km ("+duration+")");  // Showing distance and time to the user in the UI \\
                            distancelist.add(mydistance);
                            distDurList.add(mydistance+" ("+duration+")");

                            obj.distance = mydistance+" ("+duration+")";
                            items.set(pos, obj);
                            mAdapter.notifyItemChanged(pos);


                        } else if (status.equals(RequestResult.NOT_FOUND)) {
                            Log.d("ShopDistance:","No routes exist");

                        }
                    }

                    @Override
                    public void onDirectionFailure(Throwable t) {
                        // Do something here
                    }
                });


    }
      private void itemClickAdapter(){

        mAdapter.setOnItemClickListener(new AdapterGridShopNearbyFilter.OnItemClickListener() {
            @Override
            public void onItemClick(View view, ShopNearby obj, int pos) {
                gotoToolProfile(obj);
            }
        });
        mAdapter.setOnMoreButtonClickListener(new AdapterGridShopNearbyFilter.OnMoreButtonClickListener() {
            @Override
            public void onItemClick(View view, ShopNearby obj, MenuItem item) {
                switch (item.getItemId()) {
                    case R.id.action_details:
                        gotoToolProfile(obj);
                        return;


                    default:  return;

                }
            }
        });



    }
    private void gotoToolProfile(ShopNearby obj) {
        Intent intent = new Intent(getApplicationContext(), ToolProfile.class);
        intent.putExtra("id", obj.key);
        intent.putExtra("userid", obj.userid);
        intent.putExtra("status", obj.status);
        intent.putExtra("name", obj.title);
        intent.putExtra("imgUrl", obj.img);
        intent.putExtra("tot_items", obj.tot_items);
        intent.putExtra("tot_trans", obj.tot_trans);
        intent.putExtra("tot_rev", obj.tot_rev);
        intent.putExtra("ave_rate", obj.ave_rate);
        intent.putExtra("address", obj.address);
        startActivity(intent);
    }

    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Search");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Tools.setSystemBarColor(this);
    }
    public void getMyLocation(){
        DatabaseReference shops = FirebaseDatabase.getInstance().getReference().child("driversAvailable").child(currentid);

        shops.addListenerForSingleValueEvent (new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                String key = (String) dataSnapshot.getKey();
                 latitude =  parseDouble((Number) dataSnapshot.child("l/0").getValue());
                 longitude = parseDouble((Number) dataSnapshot.child("l/1").getValue());
                 mylocation = new LatLng(latitude, longitude);
                Log.i("SelectedValues", "current user: "+ currentid+ " --> and query key: "+key );
                Log.i("SelectedValues", "currentlocation: "+ String.valueOf( latitude)+","+String.valueOf( longitude));

                getData();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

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
    public float parseFloat(Number number){
        float val =0;
        if(number!=null) val= number.floatValue();
        return val;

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

        searchView.setQueryHint("Search shops");
        //set value


        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
            mAdapter.getFilter().filter(query);

                return false;
            }

            @Override
            public boolean onQueryTextChange(String query) {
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
            startActivity(new Intent(SearchMapActivity.this, Wallet.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    public void onBackPressed() {
        finish();
    }
}