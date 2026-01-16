package com.example.capstone;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import android.Manifest;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.capstone.utils.Tools;
import com.firebase.geofire.GeoFire;
import com.firebase.geofire.GeoLocation;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback,
        GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener,
        com.google.android.gms.location.LocationListener {

    GoogleApiClient mGoogleApiClient;
    private DatabaseReference root;

    private Marker currentLocationMarker;


    Location mLastLocation;
    LocationRequest mLocationRequest;
    private GoogleMap mMap;
    private static final int LOCATION_REQUEST = 500;
    private GeoFire geoFire;

    private TextView mTextMessage;
    private BottomNavigationView navigation;
    private View search_bar;

    Map<String, HashMap<String, Object>> maplist = new HashMap<String, HashMap<String, Object>>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);
        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        Tools.setSystemBarColor(this, R.color.colorPrimary);
        initComponent();

        buildGoogleApiClient();


        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);


    }

    /**
     * Manipulates the map once available.
     * This callback is triggered when the map is ready to be used.
     * This is where we can add markers or lines, add listeners or move the camera. In this case,
     * we just add a marker near Sydney, Australia.
     * If Google Play services is not installed on the device, the user will be prompted to install
     * it inside the SupportMapFragment. This method will only be triggered once the user has
     * installed Google Play services and returned to the app.
     */
    public void updateLocationDB(Location location){
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("driversAvailable");
        geoFire = new GeoFire(ref);
        geoFire.setLocation("123", new GeoLocation(location.getLatitude(),location.getLongitude()));
    }
    protected synchronized void buildGoogleApiClient() {
        mGoogleApiClient = new GoogleApiClient.Builder(this)
                .addConnectionCallbacks(this)
                .addOnConnectionFailedListener(this)
                .addApi(LocationServices.API)
                .build();
        mGoogleApiClient.connect();

    }
    @Override
    public void onLocationChanged(Location location) {
      //  Toast.makeText(MapsActivity.this,"location changed."+location.getLatitude()+","+location.getLongitude(), Toast.LENGTH_SHORT).show();
        mLastLocation = location;
        LatLng mylocation = new LatLng(location.getLatitude(), location.getLongitude());
         //LatLng mylocation = new LatLng(37.4219983, -122.084);
         //mMap.addMarker(new MarkerOptions().position(latLng).title("My Updated Location"));
       // mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(mylocation, 15.2f));
        BitmapDescriptor icon = BitmapDescriptorFactory.fromResource(R.drawable.icon_car);
        if (null != currentLocationMarker) {
            currentLocationMarker.remove();
        }
        MarkerOptions markerOptions = new MarkerOptions().position(mylocation)
                .title("My Updated Location")
                .snippet("hello").icon(icon);
        currentLocationMarker = mMap.addMarker(markerOptions);
       updateLocationDB(location);

    }
    @Override
    public void onConnected(@Nullable Bundle bundle) {
        mLocationRequest = new LocationRequest();
        mLocationRequest.setInterval(1000);
        mLocationRequest.setFastestInterval(1000);
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        LocationServices.FusedLocationApi.requestLocationUpdates(mGoogleApiClient, mLocationRequest, this);

    }
    @Override
    public void onConnectionSuspended(int i) {

    }
    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setZoomGesturesEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(true);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_REQUEST);
            return;
        }
         mMap.setMyLocationEnabled(true);



  //   LatLng sydney = new LatLng(7.454096, 125.816661);
     //  mMap.addMarker(new MarkerOptions().position(sydney).title("My Current Location"));
      // mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(sydney, 15.2f));

        // DatabaseReference ref = FirebaseDatabase.getInstance().getReference("driversAvailable");
       // geoFire = new GeoFire(ref);
      //  geoFire.setLocation("1", new GeoLocation(7.4205825,125.8313602));

        // mMap.moveCamera(CameraUpdateFactory.newLatLng(sydney));

/*
        BitmapDescriptor icon = BitmapDescriptorFactory.fromResource(R.drawable.icon_car);

        MarkerOptions markerOptions = new MarkerOptions().position(sydney)
                .title("My Current Location")
                .snippet("hello").icon(icon);
         mMap.addMarker(markerOptions);
*/
        getMyLocation();
       getShops();

        mMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(Marker marker) {
            String id=  String.valueOf(marker.getTag());
            String title=  marker.getTitle();
            String snippet=  marker.getSnippet();
           //     Toast.makeText(MapsActivity.this,"marker clicked at: ", Toast.LENGTH_SHORT).show();
            String status= (String)  maplist.get(id).get("status");
            int tot_items= (int)  maplist.get(id).get("tot_items");
            int tot_trans= (int)  maplist.get(id).get("tot_trans");
            int tot_rev= (int)  maplist.get(id).get("tot_rev");
            float ave_rate= (float)  maplist.get(id).get("ave_rate");
            String imgUrl= (String)  maplist.get(id).get("imgUrl");
            String address= (String)  maplist.get(id).get("address");
                Log.d("display:",title);
            showCustomDialog(title,snippet,id,status,tot_items,tot_trans,ave_rate,imgUrl,tot_rev,address);




              // Log.d("MAPSTATUS:",status);
                return false;
            }
        });

    }

    public  void displayImage(Context ctx, ImageView img, String url) {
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
    private void showCustomDialog(String title,String snippet,String id,String status,int tot_items,int tot_trans,float ave_rate,String imgUrl,int tot_rev,String address) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.dialog_light);
        dialog.setCancelable(true);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

         ((TextView) dialog.findViewById(R.id.title)).setText(title);
         ((TextView) dialog.findViewById(R.id.content)).setText(status);
         ((TextView) dialog.findViewById(R.id.txtitems)).setText(String.valueOf(tot_items));
         ((TextView) dialog.findViewById(R.id.txttrans)).setText(String.valueOf(tot_trans));
         ((RatingBar) dialog.findViewById(R.id.ratingBarAve)).setRating(ave_rate);

            displayImage(this, (ImageView) dialog.findViewById(R.id.profImg), imgUrl);

       // ((CircleImageView) dialog.findViewById(R.id.image)).setImageResource(p.image);

        ((ImageButton) dialog.findViewById(R.id.bt_close)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        ((AppCompatButton) dialog.findViewById(R.id.bt_follow)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), ToolProfile.class);
                intent.putExtra("id", id);
                intent.putExtra("status", status);
                intent.putExtra("name", title);
                intent.putExtra("imgUrl", imgUrl);
                intent.putExtra("tot_items", tot_items);
                intent.putExtra("tot_trans", tot_trans);
                intent.putExtra("tot_rev", tot_rev);
                intent.putExtra("ave_rate", ave_rate);
                intent.putExtra("address", address);
                startActivity(intent);


              //  Toast.makeText(getApplicationContext(), "Follow Clicked", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }
    public void getMyLocation(){
        DatabaseReference shops = FirebaseDatabase.getInstance().getReference().child("driversAvailable").child("123");

        shops.addListenerForSingleValueEvent (new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Double latitude = (Double) dataSnapshot.child("l/0").getValue();
                Double longitude = (Double) dataSnapshot.child("l/1").getValue();
                LatLng mylocation = new LatLng(latitude, longitude);
                BitmapDescriptor icon = BitmapDescriptorFactory.fromResource(R.drawable.icon_car);
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(mylocation, 15.2f));
                if (null != currentLocationMarker) {
                    currentLocationMarker.remove();
                }

                MarkerOptions markerOptions = new MarkerOptions().position(mylocation)
                        .title("My Location")
                        .snippet("My Location").icon(icon);
                currentLocationMarker =mMap.addMarker(markerOptions);

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    public void getShops(){
        DatabaseReference shops = FirebaseDatabase.getInstance().getReference().child("shops");

        shops.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

                    String id = (String) childSnapShot.getKey();

                  //  shops.child(id).child("address").setValue("Purok Landing, Visayan Village, Tagum City");

                    String title = (String) childSnapShot.child("title").getValue();
                    Double latitude = (Double) childSnapShot.child("l/0").getValue();
                    Double longitude = (Double) childSnapShot.child("l/1").getValue();


                    String status = (String) childSnapShot.child("status").getValue();
                    String address = (String) childSnapShot.child("address").getValue();
                    String imgUrl = (String) childSnapShot.child("img").getValue();
                    int tot_items = (int) childSnapShot.child("tot_items").getValue(Integer.class);
                    int tot_trans = (int) childSnapShot.child("tot_trans").getValue(Integer.class);
                    int tot_rev= (int) childSnapShot.child("tot_rev").getValue(Integer.class);
                    float ave_rate = (Float) childSnapShot.child("ave_rate").getValue(Float.class).floatValue();

                  //  Log.d("STATE",id+": "+ave_rate);
                    LatLng shoplocation = new LatLng(latitude, longitude);

                    // add list:
                    HashMap<String, Object> map = new HashMap<String, Object>();
                    map.put("id", id);
                    map.put("title", title);
                    map.put("status", status);
                    map.put("tot_items", tot_items);
                    map.put("tot_trans", tot_trans);
                    map.put("ave_rate", ave_rate);
                    map.put("tot_rev", tot_rev);
                    map.put("imgUrl", imgUrl);
                    map.put("address", address);
                    // adding HashList to Map
                    maplist.put(id, map);



                    BitmapDescriptor icon = BitmapDescriptorFactory.fromResource(R.drawable.icon_tool);

                    MarkerOptions markerOptions = new MarkerOptions().position(shoplocation)
                            .title(title)
                            .snippet(status).icon(icon);
                    mMap.addMarker(markerOptions).setTag(id);

                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });

    }

    private void initComponent() {
        search_bar = (View) findViewById(R.id.search_bar);
        mTextMessage = (TextView) findViewById(R.id.search_text);

        navigation = (BottomNavigationView) findViewById(R.id.navigation);
        navigation.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                switch (item.getItemId()) {
                    case R.id.navigation_movie:
                        mTextMessage.setText(item.getTitle());
                        navigation.setBackgroundColor(getResources().getColor(R.color.blue_grey_700));
                        return true;
                    case R.id.navigation_music:
                        mTextMessage.setText(item.getTitle());
                        navigation.setBackgroundColor(getResources().getColor(R.color.pink_800));
                        return true;
                    case R.id.navigation_books:
                        mTextMessage.setText(item.getTitle());
                        navigation.setBackgroundColor(getResources().getColor(R.color.grey_700));
                        return true;
                    case R.id.navigation_newsstand:
                        mTextMessage.setText(item.getTitle());
                        navigation.setBackgroundColor(getResources().getColor(R.color.teal_800));
                        return true;
                }
                return false;
            }
        });




    }

    public void clickAction(View view) {
        int id = view.getId();
        switch (id) {
            case R.id.map_button:
                Toast.makeText(getApplicationContext(), "Map Clicked", Toast.LENGTH_SHORT).show();
                break;
            case R.id.list_button:
                Toast.makeText(getApplicationContext(), "List Clicked", Toast.LENGTH_SHORT).show();
                break;
            case R.id.add_button:
                Toast.makeText(getApplicationContext(), "Add Clicked", Toast.LENGTH_SHORT).show();
                break;
        }
    }
    @Override
    public void onBackPressed() {
        finish();
    }
}