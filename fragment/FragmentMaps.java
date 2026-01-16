package com.example.capstone.fragment;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import android.Manifest;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.location.Location;
import android.os.Bundle;
import android.transition.Slide;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RatingBar;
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
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.capstone.R;
import com.example.capstone.ToolProfile;
import com.example.capstone.service.MyQuery;
import com.example.capstone.utils.Tools;
import com.firebase.geofire.GeoFire;
import com.firebase.geofire.GeoLocation;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.ResultCallback;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResult;
import com.google.android.gms.location.LocationSettingsStates;
import com.google.android.gms.location.LocationSettingsStatusCodes;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.GroundOverlayOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.slider.RangeSlider;
import com.google.android.material.slider.Slider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.google.maps.android.SphericalUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.droidsonroids.gif.GifImageView;

public class FragmentMaps extends Fragment  implements
        GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener,
        com.google.android.gms.location.LocationListener{

    GoogleApiClient mGoogleApiClient;
    private DatabaseReference root;
    private MyQuery myQuery = new MyQuery();

    private Marker currentLocationMarker;
    private String timeStatus;
    private Slider sliderDistance;
    private TextView txtDistance;
    private DataSnapshot shopDataSnapshot;
    private Circle circle;
    Location mLastLocation;
    LocationRequest mLocationRequest;
    private LatLng myLocation;
    private LatLng myloc;
    private GoogleMap mMap;
    View mapView;
    private static final int LOCATION_REQUEST = 500;
    private GeoFire geoFire;
    private double myloc_latitude,myloc_longitude;
    private int maxdistance =60;

    private TextView mTextMessage;
    private BottomNavigationView navigation;
    private View search_bar;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    Map<String, HashMap<String, Object>> maplist = new HashMap<String, HashMap<String, Object>>();
    private static final String GOOGLEMAP_ZOOMIN_BUTTON = "GoogleMapZoomInButton";        // [2]child[0]
    private static final String GOOGLEMAP_ZOOMOUT_BUTTON = "GoogleMapZoomOutButton";      // [2]child[1]
    private static final String TAG = FragmentMaps.class.getSimpleName();


    public static FragmentMaps newInstance() {
        FragmentMaps fragment = new FragmentMaps();
        return fragment;
    }
    public FragmentMaps(){
        getMyLocation();

    }

    private OnMapReadyCallback callback = new OnMapReadyCallback() {


        @Override
        public void onMapReady(GoogleMap googleMap) {
            /*
            LatLng sydney = new LatLng(-34, 151);
            googleMap.addMarker(new MarkerOptions().position(sydney).title("Marker in Sydney"));
            googleMap.moveCamera(CameraUpdateFactory.newLatLng(sydney));
            */



            if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                    && ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_REQUEST);
                return;
            }
            mMap = googleMap;
            mMap.getUiSettings().setZoomControlsEnabled(true);
            mMap.getUiSettings().setZoomGesturesEnabled(true);
            mMap.getUiSettings().setCompassEnabled(true);
            mMap.getUiSettings().setMyLocationButtonEnabled(true);
            mMap.getUiSettings().setMapToolbarEnabled(true);
            mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
            mMap.setMyLocationEnabled(true);

/*
            getMyLocation();
            getShops();

 */
            if (mapView != null &&
                    mapView.findViewById(Integer.parseInt("1")) != null) {

                // Get the button view
                View locationButton = ((View) mapView.findViewById(Integer.parseInt("1")).getParent()).findViewById(Integer.parseInt("2"));
                // and next place it, on bottom right (as Google Maps app)
                RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams)
                        locationButton.getLayoutParams();
                // position on right bottom
               // layoutParams.addRule(RelativeLayout.ALIGN_PARENT_TOP, 0);
                layoutParams.addRule(RelativeLayout.ALIGN_PARENT_TOP, RelativeLayout.TRUE);
               // layoutParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
                 layoutParams.setMargins(0, 200, 4, 0);
              //  layoutParams.setMargins(0, 180, 180, 0);

                // move zoom controls to bottom right


                moveZoomControls(mapView, -1,-1,20,-1,false,true);
            }



            mMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
                @Override
                public boolean onMarkerClick(Marker marker) {
                    String id=  String.valueOf(marker.getTag());
                    String title=  marker.getTitle();
                    String snippet=  marker.getSnippet();
                    //     Toast.makeText(MapsActivity.this,"marker clicked at: ", Toast.LENGTH_SHORT).show();
                    String userid= (String)  maplist.get(id).get("userid");
                    String status= (String)  maplist.get(id).get("status");
                    String distance= (String)  maplist.get(id).get("distance");
                    int tot_items= (int)  maplist.get(id).get("tot_items");
                    int tot_trans= (int)  maplist.get(id).get("tot_trans");
                    int tot_rev= (int)  maplist.get(id).get("tot_rev");
                    float ave_rate= (float)  maplist.get(id).get("ave_rate");
                    String imgUrl= (String)  maplist.get(id).get("imgUrl");
                    String address= (String)  maplist.get(id).get("address");
                    Double sellerlatitude= (Double)  maplist.get(id).get("sellerlatitude");
                    Double sellerlongitude= (Double)  maplist.get(id).get("sellerlongitude");
                    LatLng sellerlocation = new LatLng(sellerlatitude, sellerlongitude);

                    showCustomDialog(title,snippet,id,userid,status,tot_items,tot_trans,ave_rate,imgUrl,tot_rev,address,sellerlocation,myLocation,distance);


                    marker.hideInfoWindow();



                    // Log.d("MAPSTATUS:",status);
                    return true;
                }
            });

        }
    };
    private void moveZoomControls(View mapView, int left, int top, int right, int bottom, boolean horizontal, boolean vertical) {

        assert mapView != null;

        View zoomIn = mapView.findViewWithTag(GOOGLEMAP_ZOOMIN_BUTTON);

        // we need the parent view of the zoomin/zoomout buttons - it didn't have a tag
        // so we must get the parent reference of one of the zoom buttons
        View zoomInOut = (View) zoomIn.getParent();

        if (zoomInOut != null) {
            moveView(zoomInOut,left,top,right,bottom,horizontal,vertical);
        }
    }
    private void moveView(View view, int left, int top, int right, int bottom, boolean horizontal, boolean vertical) {
        try {
            assert view != null;

            // replace existing layout params
            RelativeLayout.LayoutParams rlp = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.WRAP_CONTENT,
                    RelativeLayout.LayoutParams.WRAP_CONTENT);

            if (left >= 0) {
                rlp.addRule(RelativeLayout.ALIGN_PARENT_START, RelativeLayout.TRUE);
                rlp.addRule(RelativeLayout.ALIGN_PARENT_LEFT, RelativeLayout.TRUE);
            }

            if (top >= 0) {
                rlp.addRule(RelativeLayout.ALIGN_PARENT_TOP, RelativeLayout.TRUE);
            }

            if (right >= 0) {
                rlp.addRule(RelativeLayout.ALIGN_PARENT_END, RelativeLayout.TRUE);
                rlp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT, RelativeLayout.TRUE);
            }

            if (bottom >= 0) {
                rlp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
            }

            if (horizontal) {
                rlp.addRule(RelativeLayout.CENTER_HORIZONTAL, RelativeLayout.TRUE);
            }

            if (vertical) {
                rlp.addRule(RelativeLayout.CENTER_VERTICAL, RelativeLayout.TRUE);
            }

            rlp.setMargins(left, top, right, bottom);

            view.setLayoutParams(rlp);
        } catch (Exception ex) {
            Log.e(TAG, "moveView() - failed: " + ex.getLocalizedMessage());
            ex.printStackTrace();
        }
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
    private void getTimeRecord(String id,Dialog dialog){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("online").orderByKey().equalTo(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.getChildrenCount()==0)  ((TextView) dialog.findViewById(R.id.content)).setText("OFFLINE");
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String date= (String) childSnapShot.child("date").getValue();
                    String time1= (String) childSnapShot.child("time1").getValue();
                    timeStatus= myQuery.dateTimeDiff(date,time1);
                    ((TextView) dialog.findViewById(R.id.content)).setText(timeStatus);
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });

    }
    private void showCustomDialog(String title,String snippet,String id,String userid,String status,int tot_items,int tot_trans,float ave_rate,String imgUrl,int tot_rev,String address,LatLng sellerlocation, LatLng myLocation,String distance) {
        final Dialog dialog = new Dialog(getActivity());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.dialog_light);
        dialog.setCancelable(true);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

        ((TextView) dialog.findViewById(R.id.title)).setText(title);


        getTimeRecord(userid,dialog);


        ((TextView) dialog.findViewById(R.id.txtitems)).setText(String.valueOf(tot_items));
        ((TextView) dialog.findViewById(R.id.txttrans)).setText(String.valueOf(tot_trans));
        ((RatingBar) dialog.findViewById(R.id.ratingBarAve)).setRating(ave_rate);
        View lyt_direction =  (dialog.findViewById(R.id.lyt_direction));
        TextView txtDisDesc =  (dialog.findViewById(R.id.txtDisDesc));
        txtDisDesc.setText("Calculating ETA from your location...");

        getDestinationInfo(sellerlocation, myLocation, dialog,distance);
        displayImage(getActivity(), (ImageView) dialog.findViewById(R.id.profImg), imgUrl);
        String online_status = ((TextView) dialog.findViewById(R.id.content)).getText().toString();
      //  Log.e("Time_Result", title+ " online_status: "+online_status);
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
                Intent intent = new Intent(getActivity(), ToolProfile.class);
                intent.putExtra("id", id);
                intent.putExtra("userid", userid);
                intent.putExtra("status", online_status);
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
    private void showingDistanceTime(String distance,String  duration,Dialog dialog){
        ((TextView) dialog.findViewById(R.id.txtDisDesc)).setText("Estimated Distance and Duration");
        ((View) dialog.findViewById(R.id.lyt_direction)).setVisibility(View.VISIBLE);
        ((GifImageView) dialog.findViewById(R.id.gificon)).setVisibility(View.GONE);
        ((TextView) dialog.findViewById(R.id.txtTime)).setText(distance);
        ((TextView) dialog.findViewById(R.id.txtDistance)).setText("("+duration+")");
    }
    private void getDestinationInfo(LatLng sellerLocation, LatLng myLocation, Dialog dialog,String mydistance) {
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
                            showingDistanceTime(mydistance, duration,dialog); // Showing distance and time to the user in the UI \\

                        } else if (status.equals(RequestResult.NOT_FOUND)) {
                            Toast.makeText(getActivity(), "No routes exist", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onDirectionFailure(Throwable t) {
                        // Do something here
                    }
                });


    }


    public void getMyLocation(){
        Query shops = FirebaseDatabase.getInstance().getReference().child("driversAvailable").orderByKey().equalTo(currentid);
        shops.addListenerForSingleValueEvent (new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                for (DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    double latitude = parseDouble((Number) childSnapShot.child("l/0").getValue());
                    double longitude = parseDouble((Number) childSnapShot.child("l/1").getValue());
                    myloc_latitude = latitude;
                    myloc_longitude = longitude;

                    if (latitude != 0 || longitude != 0) {
                        LatLng mylocation = new LatLng(latitude, longitude);
                        myloc = mylocation;
                        myLocation = mylocation;

                        //  mMap.addMarker(new MarkerOptions().position(mylocation).title("My Current Location"));
                        try{
                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(mylocation, 15.2f));
                        }catch (Exception e){

                        }

                        setCircle(maxdistance,mylocation);
                        getShops();


                    }

                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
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
    public void fetchShopData(DataSnapshot dataSnapshot, int maxdistance){

        for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

            String id = (String) childSnapShot.getKey();
            String title = (String) childSnapShot.child("title").getValue();
            double latitude = parseDouble ((Number) childSnapShot.child("l/0").getValue());
            double longitude =parseDouble ( (Number) childSnapShot.child("l/1").getValue());
            String userid = (String) childSnapShot.child("userid").getValue();
            String status = (String) childSnapShot.child("status").getValue();
            String address = (String) childSnapShot.child("address").getValue();
            String imgUrl = (String) childSnapShot.child("img").getValue();
            int tot_items = (int) childSnapShot.child("tot_items").getValue(Integer.class);
            int tot_trans = (int) childSnapShot.child("tot_trans").getValue(Integer.class);
            int tot_rev= (int) childSnapShot.child("tot_rev").getValue(Integer.class);
            float ave_rate = parseFloat((Number) childSnapShot.child("ave_rate").getValue());

            if(!(userid.equals(currentid))) {
                // Log.d("Map_User",userid+"is equal to : "+currentid);
                LatLng shoplocation = new LatLng(latitude, longitude);
                String distance =  getDistanceofShops(title, latitude, longitude);

                if(convertdistanceLabel(distance)<=maxdistance){


                    // add list:
                    HashMap<String, Object> map = new HashMap<String, Object>();
                    map.put("userid", userid);
                    map.put("id", id);
                    map.put("title", title);
                    map.put("status", status);
                    map.put("tot_items", tot_items);
                    map.put("tot_trans", tot_trans);
                    map.put("ave_rate", ave_rate);
                    map.put("tot_rev", tot_rev);
                    map.put("imgUrl", imgUrl);
                    map.put("address", address);
                    map.put("sellerlatitude", latitude);
                    map.put("sellerlongitude", longitude);
                    map.put("distance", distance);
                    // adding HashList to Map
                    maplist.put(id, map);




                    BitmapDescriptor icon = BitmapDescriptorFactory.fromResource(R.drawable.icon_tool_small);

                    MarkerOptions markerOptions = new MarkerOptions().position(shoplocation)
                            .title(title)
                            .snippet(status).icon(icon);
                    mMap.addMarker(markerOptions).setTag(id);


/*
                    Bitmap bitmap = BitmapFactory.decodeResource(getResources(),R.drawable.icon_tool);
                    BitmapDescriptor bitmapDescriptor = BitmapDescriptorFactory.fromBitmap(bitmap);
                    mMap.addGroundOverlay(new GroundOverlayOptions()
                            .image(bitmapDescriptor)
                            .position(shoplocation,100));

 */
                }
            }

        }
    }
    public void getShops(){
        Query shops = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("type").equalTo("lender");

        shops.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                shopDataSnapshot = dataSnapshot;
                fetchShopData(dataSnapshot,maxdistance);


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

    }   public int parseInt(Number number){
        int val =0;
        if(number!=null) val= number.intValue();
        return val;

    }
    public float parseFloat(Number number){
        float val =0;
        if(number!=null) val= number.floatValue();
        return val;

    }



    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        final View root =  inflater.inflate(R.layout.fragment_maps, container, false);
        Tools.setSystemBarColor(getActivity(), R.color.colorPrimary);

        buildGoogleApiClient();
        search_bar = (View) root.findViewById(R.id.search_bar);
        mTextMessage = (TextView) root.findViewById(R.id.search_text);
        txtDistance = (TextView) root.findViewById(R.id.txtDistance);
        sliderDistance = (Slider) root.findViewById(R.id.sliderDistance);

        sliderDistance.addOnSliderTouchListener(new Slider.OnSliderTouchListener() {
            @Override
            public void onStartTrackingTouch(@NonNull Slider slider) {

            }

            @Override
            public void onStopTrackingTouch(@NonNull Slider slider) {
                Number value = slider.getValue();
                int distance = parseInt(value);
                 maxdistance = distance;
                txtDistance.setText(String.valueOf(distance)+"km");
                adjustDistanceRadius(distance);
            }
        });



        return root;
    }
    private void setCircle(int maxdistance,LatLng mylocation){
        try {
            circle = mMap.addCircle(new CircleOptions()
                    .center(mylocation)
                    .radius((maxdistance) * 1000)
                    .strokeColor(Color.parseColor("#BBDEFB"))
                    .fillColor(0x70ffffff)
                    //.fillColor(Color.parseColor("#BBDEFB"))
                    .strokeWidth(2.0f));
        }catch(Exception e){

        }



    }
    private void adjustDistanceRadius(int distance){
    //    circle.setRadius(distance* 1000);
        Log.e("ShopDistance",  "Change radius to: "+distance+ " km.");
        if(shopDataSnapshot!=null){
           mMap.clear();
            setCircle(distance,myLocation);

            fetchShopData(shopDataSnapshot,maxdistance);
        }else{
            Log.e("ShopDistance",  "shopDataSnapshot is empty [null]");
        }

    }
    protected synchronized void buildGoogleApiClient() {
        /*
        mGoogleApiClient = new GoogleApiClient.Builder(getActivity())
                .addConnectionCallbacks(this)
                .addOnConnectionFailedListener(this)
                .addApi(LocationServices.API)
                .build();
        mGoogleApiClient.connect();
        */
        if (mGoogleApiClient == null) {
            mGoogleApiClient = new GoogleApiClient.Builder(getActivity())
                    .addApi(LocationServices.API).addConnectionCallbacks(this)
                    .addOnConnectionFailedListener(this).build();
            mGoogleApiClient.connect();
            LocationRequest locationRequest = LocationRequest.create();
            locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
            locationRequest.setInterval(30 * 1000);
            locationRequest.setFastestInterval(5 * 1000);
            LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder()
                    .addLocationRequest(locationRequest);

            // **************************
            builder.setAlwaysShow(true); // this is the key ingredient
            // **************************

            PendingResult<LocationSettingsResult> result = LocationServices.SettingsApi
                    .checkLocationSettings(mGoogleApiClient, builder.build());
            result.setResultCallback(new ResultCallback<LocationSettingsResult>() {
                @Override
                public void onResult(LocationSettingsResult result) {
                    final Status status = result.getStatus();
                    final LocationSettingsStates state = result
                            .getLocationSettingsStates();
                    switch (status.getStatusCode()) {
                        case LocationSettingsStatusCodes.SUCCESS:
                            // All location settings are satisfied. The client can
                            // initialize location
                            // requests here.
                            break;
                        case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                            // Location settings are not satisfied. But could be
                            // fixed by showing the user
                            // a dialog.
                            try {
                                // Show the dialog by calling
                                // startResolutionForResult(),
                                // and check the result in onActivityResult().
                                status.startResolutionForResult(getActivity(), 1000);
                            } catch (IntentSender.SendIntentException e) {
                                // Ignore the error.
                            }
                            break;
                        case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                            // Location settings are not satisfied. However, we have
                            // no way to fix the
                            // settings so we won't show the dialog.
                            break;
                    }
                }
            });
        }
    }
    @Override
    public void onLocationChanged(Location location) {
        mLastLocation = location;
        myLocation = new LatLng(location.getLatitude(), location.getLongitude());
        updateLocationDB(location);

        // Log.d("MAPSTATUS:","mLastLocation: "+location);
         /*
        LatLng mylocation = new LatLng(location.getLatitude(), location.getLongitude());
        BitmapDescriptor icon = BitmapDescriptorFactory.fromResource(R.drawable.icon_car);
        if (null != currentLocationMarker) {
            currentLocationMarker.remove();
        }

        MarkerOptions markerOptions = new MarkerOptions().position(mylocation)
                .title("My Updated Location")
                .snippet("hello").icon(icon);
        currentLocationMarker = mMap.addMarker(markerOptions);
        */

        //updateLocationDB(location);

    }

    @Override
    public void onConnected(@Nullable Bundle bundle) {
        mLocationRequest = new LocationRequest();
        mLocationRequest.setInterval(1000);
        mLocationRequest.setFastestInterval(1000);
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        if (ActivityCompat.checkSelfPermission(getActivity(), android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(getActivity(), android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        LocationServices.FusedLocationApi.requestLocationUpdates(mGoogleApiClient, mLocationRequest, this);
        Location location = LocationServices.FusedLocationApi.getLastLocation(mGoogleApiClient);
        if (location != null) {
            //Getting longitude and latitude
           Double longitude = location.getLongitude();
            Double  latitude = location.getLatitude();

            //moving the map to location
            moveMap(latitude,longitude);
        }

    }
    private void moveMap(Double latitude, Double longitude) {
        /**
         * Creating the latlng object to store lat, long coordinates
         * adding marker to map
         * move the camera with animation
         */
        LatLng latLng = new LatLng(latitude, longitude);


        mMap.moveCamera(CameraUpdateFactory.newLatLng(latLng));
        mMap.animateCamera(CameraUpdateFactory.zoomTo(15.2f));
        mMap.getUiSettings().setZoomControlsEnabled(true);


    }
    @Override
    public void onConnectionSuspended(int i) {

    }
    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);


        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(callback);
        if (mapFragment != null) {
            mapFragment.getMapAsync(callback);
            mapView = mapFragment.getView();
        }

        if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_REQUEST);
            return;
        }




    }


    public void updateLocationDB(Location location){
        try {
            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("driversAvailable");
            geoFire = new GeoFire(ref);
            geoFire.setLocation(currentid, new GeoLocation(location.getLatitude(), location.getLongitude()));
        }catch (Exception e){

        }
    }

    private String getDistanceofShops(String shopname, double latitude, double longitude){
        LatLng shoploc = new LatLng(latitude,longitude);
       // double distance1 =getdistance(myloc_latitude,myloc_longitude,latitude,longitude);
        String distance = getdistance1(myLocation,shoploc);
       // Log.e("ShopDistance", shopname+"( " +latitude+","+ longitude+") -> d1: " + distance1+ " | d2: "+distance2);
        Log.e("ShopDistance", shopname+"( " +latitude+","+ longitude+") -> distance: "+distance);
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

    private double getdistance(double lat1, double lon1, double lat2, double lon2) {
            double theta = lon1 - lon2;
            double dist = Math.sin(deg2rad(lat1))
            * Math.sin(deg2rad(lat2))
            + Math.cos(deg2rad(lat1))
            * Math.cos(deg2rad(lat2))
            * Math.cos(deg2rad(theta));
            dist = Math.acos(dist);
            dist = rad2deg(dist);
            dist = dist * 60 * 1.1515;
            return (dist);
    }

    private double deg2rad(double deg) {
    return (deg * Math.PI / 180.0);
    }

    private double rad2deg(double rad) {
    return (rad * 180.0 / Math.PI);
    }




}