package com.example.capstone.myaccount;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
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
import com.akexorcist.googledirection.util.DirectionConverter;
import com.example.capstone.R;
import com.example.capstone.utils.Tools;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MapViewLocation extends AppCompatActivity implements OnMapReadyCallback {
 private int request_code = 0;
    private static final int LOCATION_REQUEST = 500;

    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private String shopkey,sellerid,buyerid,myshopid,type;

    private TextView txtTime,txtDistance;
    private ImageButton btnMyLocation,btnSellerLocation,btnContact;
    private Marker currentLocationMarker,currentLocationMarker1;
    private GoogleMap mMap;
    private boolean isLocationSet = false;
    private SupportMapFragment mapFragment;
    View mapView;
    ArrayList<LatLng> listPoints;
    private LatLng myLocation,sellerLocation;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_view_location);

        txtDistance = findViewById(R.id.txtDistance);
        txtTime = findViewById(R.id.txtTime);
        btnContact = findViewById(R.id.btnContact);
        btnSellerLocation = findViewById(R.id.btnSellerLocation);
        btnMyLocation = findViewById(R.id.btnMyLocation);

        listPoints = new ArrayList<>();
        initToolbar();

        mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapView = mapFragment.getView();
        mapFragment.getMapAsync(this);

        setMapButtonPos();
    }
    private void getIntentData() {
        sellerid = getIntent().getExtras().getString("sellerid");
        myshopid = getIntent().getExtras().getString("myshopid");
        buyerid = getIntent().getExtras().getString("buyerid");
        type = getIntent().getExtras().getString("type");
        Log.d("ProfileLocation:","type:"+String.valueOf(type));
        Log.d("ProfileLocation:","buyerid:"+String.valueOf(buyerid));

        getMyShopLocation(currentid);
      if(type.equals("sent"))getSellerLocation(sellerid);
      if(type.equals("receive")){
          getbuyerCurrentLocation(buyerid);
          getbuyerData(buyerid);
      }





        btnMyLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(myLocation, 15.2f));

            }
        });
        btnSellerLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(sellerLocation, 15.2f));

            }
        });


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


        LatLng sydney = new LatLng(7.454096, 125.816661);
       // mMap.addMarker(new MarkerOptions().position(sydney).title("No Location Set Yet."));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(sydney, 15.2f));

        mMap.moveCamera(CameraUpdateFactory.newLatLng(sydney));

        getIntentData();

    }



    private void setMapButtonPos(){
        if (mapView != null &&
                mapView.findViewById(Integer.parseInt("1")) != null) {
            // Get the button view
            View locationButton = ((View) mapView.findViewById(Integer.parseInt("1")).getParent()).findViewById(Integer.parseInt("2"));
            RelativeLayout.LayoutParams rlp = (RelativeLayout.LayoutParams) locationButton.getLayoutParams();
            // position on right bottom


            rlp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
            rlp.addRule(RelativeLayout.ALIGN_PARENT_LEFT, RelativeLayout.TRUE);
            rlp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT, 0);
            rlp.addRule(RelativeLayout.ALIGN_PARENT_TOP, 0);

            rlp.addRule(RelativeLayout.ALIGN_PARENT_END, 0);
            rlp.addRule(RelativeLayout.ALIGN_END, 0);
            rlp.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
            rlp.setMargins(30, 0, 0, 40);
        }
    }
    public void getbuyerCurrentLocation(String buyerid){
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("driversAvailable").orderByKey().equalTo(buyerid);
        rootmembers.addValueEventListener (new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

                    Double latitude =parseDouble((Number) childSnapShot.child("l/0").getValue());
                    Double longitude = parseDouble((Number) childSnapShot.child("l/1").getValue());
                    String key = (String) childSnapShot.getKey();
                    shopkey =  key;

                    Log.d("ProfileLocation:","Buyer shopkey:"+String.valueOf(shopkey));
                    Log.d("ProfileLocation:","Buyer latitude:"+String.valueOf(latitude)+",longitude"+String.valueOf(longitude));

                    LatLng mylocation = new LatLng(latitude, longitude);
                    sellerLocation = mylocation;
                    BitmapDescriptor icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN);
                    //  BitmapDescriptor icon = BitmapDescriptorFactory.fromResource(R.drawable.icon_tool_small);
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(mylocation, 15.2f));

                    if (null != currentLocationMarker) {
                        currentLocationMarker.remove();
                    }

                    MarkerOptions markerOptions = new MarkerOptions().position(mylocation)
                            .title("Buyer Location")
                            .snippet("Buyer Location").icon(icon);
                    currentLocationMarker =mMap.addMarker(markerOptions);

                    mMap.addCircle(new CircleOptions()
                            .center(mylocation)
                            .radius(100)
                            .strokeColor(Color.parseColor("#BBDEFB"))
                            .fillColor(Color.parseColor("#BBDEFB"))
                            .strokeWidth(1.0f));

                    isLocationSet=true;
                    getDestinationInfo();
                }


                if(isLocationSet==false){
                    //  mapFragment.getView().setVisibility(View.INVISIBLE);
                }

            }







            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    public void getbuyerData(String buyerid){
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("userid").equalTo(buyerid);
        rootmembers.addValueEventListener (new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String title= (String) childSnapShot.child("title").getValue();
                    String status= (String) childSnapShot.child("status").getValue();
                    String userid= (String) childSnapShot.child("userid").getValue();
                    String img= (String) childSnapShot.child("img").getValue();
                    btnContact.setOnClickListener(new View.OnClickListener() {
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

/*
                    Double latitude =parseDouble((Number) childSnapShot.child("l/0").getValue());
                    Double longitude = parseDouble((Number) childSnapShot.child("l/1").getValue());
                    String key = (String) childSnapShot.getKey();
                    shopkey =  key;


                    Log.d("ProfileLocation:","Buyer shopkey:"+String.valueOf(shopkey));
                    Log.d("ProfileLocation:","Buyer latitude:"+String.valueOf(latitude)+",longitude"+String.valueOf(longitude));

                    LatLng mylocation = new LatLng(latitude, longitude);
                    sellerLocation = mylocation;
                    BitmapDescriptor icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN);
                    //  BitmapDescriptor icon = BitmapDescriptorFactory.fromResource(R.drawable.icon_tool_small);
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(mylocation, 15.2f));

                    if (null != currentLocationMarker) {
                        currentLocationMarker.remove();
                    }

                    MarkerOptions markerOptions = new MarkerOptions().position(mylocation)
                            .title("Buyer Location")
                            .snippet("Buyer Location").icon(icon);
                    currentLocationMarker =mMap.addMarker(markerOptions);

                    mMap.addCircle(new CircleOptions()
                            .center(mylocation)
                            .radius(100)
                            .strokeColor(Color.parseColor("#BBDEFB"))
                            .fillColor(Color.parseColor("#BBDEFB"))
                            .strokeWidth(1.0f));

                    isLocationSet=true;
                    getDestinationInfo();
                }


                if(isLocationSet==false){
                    //  mapFragment.getView().setVisibility(View.INVISIBLE);

 */
                }

            }







            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    public void getSellerLocation(String sellerid){
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").child(sellerid);

        rootmembers.addValueEventListener (new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                String title= (String) dataSnapshot.child("title").getValue();
                String status= (String) dataSnapshot.child("status").getValue();
                String userid= (String) dataSnapshot.child("userid").getValue();
                String img= (String) dataSnapshot.child("img").getValue();
                btnContact.setOnClickListener(new View.OnClickListener() {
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



                    Double latitude =parseDouble((Number) dataSnapshot.child("l/0").getValue());
                    Double longitude = parseDouble((Number) dataSnapshot.child("l/1").getValue());
                    String key = (String) dataSnapshot.getKey();
                    shopkey =  key;


                    Log.d("ProfileLocation:","seller shopkey:"+String.valueOf(shopkey));
                    Log.d("ProfileLocation:","seller latitude:"+String.valueOf(latitude)+",longitude"+String.valueOf(longitude));

                    LatLng mylocation = new LatLng(latitude, longitude);
                    sellerLocation = mylocation;

               // BitmapDescriptor icon = BitmapDescriptorFactory.fromResource(R.drawable.icon_car);
                BitmapDescriptor icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN);
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(mylocation, 15.2f));
                    if (null != currentLocationMarker) {
                        currentLocationMarker.remove();
                    }

                    MarkerOptions markerOptions = new MarkerOptions().position(mylocation)
                            .title("Owner Current Location")
                            .snippet("Owner Current Location").icon(icon);
                    currentLocationMarker =mMap.addMarker(markerOptions);

                    mMap.addCircle(new CircleOptions()
                            .center(mylocation)
                            .radius(100)
                            .strokeColor(Color.parseColor("#BBDEFB"))
                            .fillColor(Color.parseColor("#BBDEFB"))
                            .strokeWidth(1.0f));

                    isLocationSet=true;
                getDestinationInfo();
                }







            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void   showingDistanceTime(String distance,String  duration){
        txtTime.setText(duration);
        txtDistance.setText("( "+distance+" )");
    }

    private void getDestinationInfo() {
     //   progressDialog();

        String serverKey = getResources().getString(R.string.google_direction_api_key); // Api Key For Google Direction API \\
        final LatLng origin = myLocation;
        final LatLng destination = sellerLocation;
        Log.d("ProfileLocation:","LatLng origin:"+String.valueOf(origin));
        Log.d("ProfileLocation:","LatLng destination:"+String.valueOf(destination));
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
                            Log.d("ProfileLocation:","distance:"+String.valueOf(distance));
                            Log.d("ProfileLocation:","duration:"+String.valueOf(duration));
                            showingDistanceTime(distance, duration); // Showing distance and time to the user in the UI \\
//                            String message = "Total Distance is " + distance + " and Estimated Time is " + duration;
//                            StaticMethods.customSnackBar(consumerHomeActivity.parentLayout, message,
//                                    getResources().getColor(R.color.colorPrimary),
//                                    getResources().getColor(R.color.colorWhite), 3000);

                            //--------------Drawing Path-----------------\\
                            ArrayList<LatLng> directionPositionList = leg.getDirectionPoint();
                            PolylineOptions polylineOptions = DirectionConverter.createPolyline(getApplicationContext(),
                                    directionPositionList, 15, getResources().getColor(R.color.colorPrimary));
                            mMap.addPolyline(polylineOptions);
                            //--------------------------------------------\\

                            //-----------Zooming the map according to marker bounds-------------\\
                            LatLngBounds.Builder builder = new LatLngBounds.Builder();
                            builder.include(origin);
                            builder.include(destination);
                            LatLngBounds bounds = builder.build();

                            int width = getResources().getDisplayMetrics().widthPixels;
                            int height = getResources().getDisplayMetrics().heightPixels;
                            int padding = (int) (width * 0.20); // offset from edges of the map 10% of screen

                            CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, width, height, padding);
                          //  mMap.animateCamera(cu); use this when seller view
                            //------------------------------------------------------------------\\

                        } else if (status.equals(RequestResult.NOT_FOUND)) {
                            Toast.makeText(getApplicationContext(), "No routes exist", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onDirectionFailure(Throwable t) {
                        // Do something here
                    }
                });


    }


    public void getMyShopLocation(String currentid){
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("userid").equalTo(currentid);

        rootmembers.addValueEventListener (new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String title= (String) childSnapShot.child("title").getValue();
                    String status= (String) childSnapShot.child("status").getValue();
                    String userid= (String) childSnapShot.child("userid").getValue();
                    String img= (String) childSnapShot.child("img").getValue();
                    btnContact.setOnClickListener(new View.OnClickListener() {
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


                    Double latitude =parseDouble((Number) childSnapShot.child("l/0").getValue());
                    Double longitude = parseDouble((Number) childSnapShot.child("l/1").getValue());
                    String key = (String) childSnapShot.getKey();
                     shopkey =  key;


                    Log.d("ProfileLocation:","shopkey:"+String.valueOf(shopkey));
                    Log.d("ProfileLocation:","latitude:"+String.valueOf(latitude)+",longitude"+String.valueOf(longitude));

                    LatLng mylocation = new LatLng(latitude, longitude);
                    myLocation = mylocation;
                    BitmapDescriptor icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE);
                  //  BitmapDescriptor icon = BitmapDescriptorFactory.fromResource(R.drawable.icon_tool_small);
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(mylocation, 15.2f));

                    if (null != currentLocationMarker1) {
                        currentLocationMarker1.remove();
                    }

                    MarkerOptions markerOptions = new MarkerOptions().position(mylocation)
                            .title("My Current Location")
                            .snippet("My Current Location").icon(icon);
                    currentLocationMarker1 =mMap.addMarker(markerOptions);

                    mMap.addCircle(new CircleOptions()
                            .center(mylocation)
                            .radius(100)
                            .strokeColor(Color.parseColor("#FFCDD2"))
                            .fillColor(Color.parseColor("#FFCDD2"))
                            .strokeWidth(1.0f));

                    isLocationSet=true;

                }


                if(isLocationSet==false){
                  //  mapFragment.getView().setVisibility(View.INVISIBLE);
                }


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
    public float parseFloat(Number number){
        float val =0;
        if(number!=null) val= number.floatValue();
        return val;

    }
    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Location Update");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Tools.setSystemBarColor(this);
        toolbar.getChildAt(0).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                finish();
            }
        });
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}