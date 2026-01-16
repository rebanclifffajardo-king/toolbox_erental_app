package com.example.capstone.myaccount;
import androidx.appcompat.app.AppCompatActivity;

import android.Manifest;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.graphics.Point;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import com.example.capstone.R;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.DialogFragment;

import android.os.Handler;
import android.os.SystemClock;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.BounceInterpolator;
import android.view.animation.Interpolator;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.example.capstone.R;
import com.example.capstone.utils.Tools;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.Projection;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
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

public class MapChange extends AppCompatActivity  implements OnMapReadyCallback {
    private int request_code = 0;
    private static final int LOCATION_REQUEST = 500;

    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private String shopkey,old_address;

    private TextView txtLoc,txtSelect,txtinfo;
    private Button btnSave;
    private Marker currentLocationMarker;
    private GoogleMap mMap;
    private boolean isLocationSet = false;
    private SupportMapFragment mapFragment;
    View mapView;
    ArrayList<LatLng> listPoints;
    private LatLng Tmplocation;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_change);

        txtLoc =  findViewById(R.id.txtLoc);
        btnSave = findViewById(R.id.btnSave);
        txtinfo = findViewById(R.id.txtinfo);
        txtSelect = findViewById(R.id.txtSelect);
        btnSave.setVisibility(View.INVISIBLE);
        listPoints = new ArrayList<>();
        initToolbar();

        mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapView = mapFragment.getView();
        mapFragment.getMapAsync(this);
        getIntentData();
        setMapButtonPos();
    }
    private void getIntentData() {
        old_address = getIntent().getExtras().getString("address");
        txtLoc.setText(old_address);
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

        getMyShopLocation(currentid);

        mMap.setOnMapLongClickListener(new GoogleMap.OnMapLongClickListener() {
            @Override
            public void onMapLongClick(LatLng latLng) {
                setMarkerPos( latLng);
            }
        });

        mMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(Marker marker) {
                bounceMarker(marker);
                return true;
            }
        });

    }
    private void setMarkerPos(LatLng latLng){
        if (listPoints.size() == 1) {
            listPoints.clear();
            mMap.clear();
            txtinfo.setText("Hold or Long Press specific place in the map to pin a marker for your location");
            txtSelect.setText("Choose Your Location");
        }
        //Save first point select
        listPoints.add(latLng);
        //Create marker
        MarkerOptions markerOptions = new MarkerOptions();
        markerOptions.position(latLng);

        if (listPoints.size() == 1) {
            Log.d("ProfileLocation:","listPoints:"+String.valueOf(listPoints.size()));

            markerOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)).title("You Shop Location");
            Geocoder geocoder;
            List<Address> addresses;
            geocoder = new Geocoder(getApplicationContext(), Locale.getDefault());
            double latitude = latLng.latitude;
            double longitude = latLng.longitude;
            try {
                addresses = geocoder.getFromLocation(latitude, longitude,1); // Here 1 represent max location result to returned, by documents it recommended 1 to 5
                String address = addresses.get(0).getAddressLine(0); // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
                String city = addresses.get(0).getLocality();
                String state = addresses.get(0).getAdminArea();
                String country = addresses.get(0).getCountryName();
                String knownName = addresses.get(0).getFeatureName();

              //  String finalAddress = address + ", "+city+", "+state+", "+country+", "+knownName;
                String finalAddress = address ;
                txtLoc.setText(finalAddress);
                Log.d("ProfileLocation:","finalAddress:"+finalAddress);
                Marker newmarker =mMap.addMarker(markerOptions);
                newmarker.showInfoWindow();

                saveLocation(latitude,longitude,newmarker);
                //   Toast.makeText(getApplicationContext(), finalAddress, Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                e.printStackTrace();
            }


        }

    }

    private void bounceMarker(final Marker marker){
        final Handler handler = new Handler();

        final long startTime = SystemClock.uptimeMillis();
        final long duration = 1500;

        Projection proj = mMap.getProjection();
        final LatLng markerLatLng = marker.getPosition();
        Point startPoint = proj.toScreenLocation(markerLatLng);
        startPoint.offset(0, -50);
        final LatLng startLatLng = proj.fromScreenLocation(startPoint);

        final Interpolator interpolator = new BounceInterpolator();

        handler.post(new Runnable() {
            @Override
            public void run() {
                long elapsed = SystemClock.uptimeMillis() - startTime;
                float t = interpolator.getInterpolation((float) elapsed / duration);
                double lng = t * markerLatLng.longitude + (1 - t) * startLatLng.longitude;
                double lat = t * markerLatLng.latitude + (1 - t) * startLatLng.latitude;
                marker.setPosition(new LatLng(lat, lng));

                if (t < 1.0) {
                    // Post again 16ms later.
                    handler.postDelayed(this, 16);
                }
            }
        });

    }
    private void saveLocation(double latitude, double longitude,Marker newmarker){

        DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int choice) {
                switch (choice) {
                    case DialogInterface.BUTTON_POSITIVE:

                        Tmplocation=listPoints.get(0);
                        btnSave.setVisibility(View.VISIBLE);
                        //      Intent intent = new Intent(MapsActivityRoute1.this, PostActivity.class);
                        //     startActivity(intent);
                        bounceMarker(newmarker);

                        break;
                    case DialogInterface.BUTTON_NEGATIVE:
                        listPoints.clear();
                        mMap.clear();
                        txtinfo.setText("Hold or Long Press specific place in the map to pin a marker for your location");
                        txtSelect.setText("Choose Your Location");
                        txtLoc.setText("");
                        btnSave.setVisibility(View.INVISIBLE);
                        break;
                }
            }
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(MapChange.this);
        builder.setMessage("Are you sure you want to set this route?")
                .setPositiveButton("Yes", dialogClickListener)
                .setNegativeButton("No", dialogClickListener).show();

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showQuestionDialog("Question","Are you sure you want to save this location?",latitude,longitude);

            }
        });
    }

    private void showQuestionDialog(String title,String msg,double latitude,double longitude) {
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
                saveNewLocationDB(dialog,latitude,longitude);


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
  private void  saveNewLocationDB(Dialog dialog,double latitude,double longitude){
      String address = txtLoc.getText().toString();
      DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("shops").child(shopkey);
      Map<String, Object> map = new HashMap<String, Object>();
      map.put("l/0", latitude);
      map.put("l/1",longitude);
      map.put("address",address);
      root.updateChildren(map);

      updateItemLocation(shopkey,latitude,longitude,address);

      showDialogApproved("Success!",
              "Your map location and address has been successfully changed!");
      dialog.dismiss();
    }
    private void  updateItemLocation(String shopkey,double latitude,double longitude,String address){
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("items").orderByChild("ownerid").equalTo(shopkey);
        rootmembers.addListenerForSingleValueEvent (new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key = (String) childSnapShot.getKey();
                    DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("items").child(key);
                    Map<String, Object> map = new HashMap<String, Object>();
                    map.put("l/0", latitude);
                    map.put("l/1",longitude);
                    map.put("address",address);
                    root.updateChildren(map);

                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }


    private void showDialogApproved(String title, String msg) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.dialog_info);
        dialog.setCancelable(false);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        ((TextView) dialog.findViewById(R.id.title)).setText(title);
        ((TextView) dialog.findViewById(R.id.content)).setText(msg);
        ((AppCompatButton) dialog.findViewById(R.id.bt_close)).setText("CONTINUE");
        ((AppCompatButton) dialog.findViewById(R.id.bt_close)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                finish();
            }
        });

        dialog.show();
        dialog.getWindow().setAttributes(lp);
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

    public void getMyShopLocation(String currentid){
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("userid").equalTo(currentid);

        rootmembers.addListenerForSingleValueEvent (new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    Double latitude =parseDouble((Number) childSnapShot.child("l/0").getValue());
                    Double longitude = parseDouble((Number) childSnapShot.child("l/1").getValue());
                    String key = (String) childSnapShot.getKey();
                     shopkey =  key;


                    Log.d("ProfileLocation:","shopkey:"+String.valueOf(shopkey));
                    Log.d("ProfileLocation:","latitude:"+String.valueOf(latitude)+",longitude"+String.valueOf(longitude));

                    LatLng mylocation = new LatLng(latitude, longitude);

                    BitmapDescriptor icon = BitmapDescriptorFactory.fromResource(R.drawable.icon_tool_small);
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(mylocation, 15.2f));
                    if (null != currentLocationMarker) {
                        currentLocationMarker.remove();
                    }

                    MarkerOptions markerOptions = new MarkerOptions().position(mylocation)
                            .title("My Shop Location")
                            .snippet("My Shop Location").icon(icon);
                    currentLocationMarker =mMap.addMarker(markerOptions);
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
        getSupportActionBar().setTitle("Change Location");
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