package com.example.capstone.fragment;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.DialogFragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.example.capstone.R;
import com.example.capstone.model.MapAddress;
import com.example.capstone.myaccount.MapChange;
import com.example.capstone.utils.Tools;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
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


public class FragmentChangeMap  extends DialogFragment  implements OnMapReadyCallback  {
      public CallbackResult callbackResult;

    public void setOnCallbackResult(final CallbackResult callbackResult) {
        this.callbackResult = callbackResult;
    }
    private int request_code = 0;
    private View root_view;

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
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setZoomGesturesEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(true);

        if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_REQUEST);
            return;
        }
        mMap.setMyLocationEnabled(true);


        LatLng sydney = new LatLng(7.454096, 125.816661);
        // mMap.addMarker(new MarkerOptions().position(sydney).title("No Location Set Yet."));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(sydney, 15.2f));

        mMap.moveCamera(CameraUpdateFactory.newLatLng(sydney));



        mMap.setOnMapLongClickListener(new GoogleMap.OnMapLongClickListener() {
            @Override
            public void onMapLongClick(LatLng latLng) {
                setMarkerPos( latLng);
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
            geocoder = new Geocoder(getActivity(), Locale.getDefault());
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
                saveLocation(latitude,longitude);
                //   Toast.makeText(getApplicationContext(), finalAddress, Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                e.printStackTrace();
            }

            mMap.addMarker(markerOptions).showInfoWindow();        }

    }
    private void sendDataResult(String address, double latitude,  double longitude) {
        MapAddress data = new MapAddress();
        data.address = address;
        data.latitude = latitude;
        data.longitude = longitude;


        if (callbackResult != null) {
            callbackResult.sendResult(request_code, data);

        }
    }

    private void saveLocation(double latitude, double longitude){

        DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int choice) {
                switch (choice) {
                    case DialogInterface.BUTTON_POSITIVE:

                        Tmplocation=listPoints.get(0);
                        btnSave.setVisibility(View.VISIBLE);
                        //      Intent intent = new Intent(MapsActivityRoute1.this, PostActivity.class);
                        //     startActivity(intent);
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
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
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
        final Dialog dialog = new Dialog(getActivity());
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
        sendDataResult( address,  latitude,   longitude);
        dismiss();
       dialog.dismiss();
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        root_view = inflater.inflate(R.layout.fragment_change_map, container, false);
        txtLoc = (TextView) root_view.findViewById(R.id.txtLoc);
        btnSave = (Button) root_view.findViewById(R.id.btnSave);
        txtinfo = root_view.findViewById(R.id.txtinfo);
        txtSelect = root_view.findViewById(R.id.txtSelect);
        btnSave.setVisibility(View.INVISIBLE);
        listPoints = new ArrayList<>();
        initToolbar();
          mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapView = mapFragment.getView();
            mapFragment.getMapAsync(this);
        }
      /*
        mapFragment = (SupportMapFragment) getActivity().getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
        
       */

        setMapButtonPos();
        return root_view;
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

    private void initToolbar() {
        Toolbar toolbar = (Toolbar) root_view.findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        ((AppCompatActivity)getActivity()).setSupportActionBar(toolbar);
        ((AppCompatActivity)getActivity()).getSupportActionBar().setTitle("Change Location");
        ((AppCompatActivity)getActivity()).getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Tools.setSystemBarColor(getActivity());
        toolbar.getChildAt(0).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                dismiss();
            }
        });
    }
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        return dialog;
    }

    public void setRequestCode(int request_code) {
        this.request_code = request_code;
    }


        public interface CallbackResult {
            void sendResult(int requestCode, Object obj);
        }



}