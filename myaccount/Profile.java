package com.example.capstone.myaccount;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.ColorDrawable;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.capstone.MainActivity;
import com.example.capstone.R;
import com.example.capstone.ShoppingCart;
import com.example.capstone.ToolItemCheckout;
import com.example.capstone.fragment.FragmentProfile;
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
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class Profile extends AppCompatActivity implements OnMapReadyCallback  {
    private Marker currentLocationMarker;
    private GoogleMap mMap;

    private boolean isLocationSet = false;
    private SupportMapFragment mapFragment;
    private Dialog dialogprogress;
    private TextView dialogpmsg;


    private TextView txtShopName,txtName,txtTransTotal,txtSocialScore,txtItemsTotal,txtDescription;
    private TextView txtEmail,txtAddress,txtPhone,txtStatus;
    private ImageView imgProf,imgValid,imgMail;
    private AppCompatCheckBox chkShop;
    private FloatingActionButton fabEdit;
    private Button btnChange,btnChangePass;

    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private FirebaseUser mCurrentUser = this.mAuth.getCurrentUser();
    private String currentid =mAuth.getCurrentUser().getUid();
    public static final int DIALOG_QUEST_CODE = 300;
    public static final int DIALOG_QUEST_CODE1 = 301;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        initToolbar();
        initComponent();

        getPersonalInfo(currentid);
        getShopInfo(currentid);
        checkVerification(currentid);

          mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
        mapFragment.getView().setClickable(false);


    }
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setAllGesturesEnabled(false);

/*
           LatLng sydney = new LatLng(7.454096, 125.816661);
          mMap.addMarker(new MarkerOptions().position(sydney).title("No Location Set Yet."));
         mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(sydney, 15.2f));

        mMap.moveCamera(CameraUpdateFactory.newLatLng(sydney));
*/
        getMyShopLocation(currentid);



    }
    private void showDialogVerify() {
        try{
            final Dialog dialog = new Dialog(this);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
            dialog.setContentView(R.layout.dialog_header_polygon);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
            dialog.setCancelable(false);

            ((Button) dialog.findViewById(R.id.bt_join)).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(Profile.this, ValidVerify.class);
                    startActivity(intent);
                    dialog.dismiss();
                    // Toast.makeText(getApplicationContext(), "Button Join Clicked", Toast.LENGTH_SHORT).show();
                }
            });

            ((Button) dialog.findViewById(R.id.bt_decline)).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    // Toast.makeText(getApplicationContext(), "Button Decline Clicked", Toast.LENGTH_SHORT).show();
                }
            });


            dialog.show();
        }catch (Exception e){

        }

    }

    public void checkVerification(String id){
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("Verification").orderByKey().equalTo(id);
        rootmembers.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.getChildrenCount()==0){
                    showDialogVerify();
                    return;
                }
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String status= (String) childSnapShot.child("status").getValue();
                    if(status.equals("unverified")){
                        showDialogVerify();

                        return;
                    }


                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });

    }
    public void getMyShopLocation(String currentid){
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("userid").equalTo(currentid);

        rootmembers.addValueEventListener (new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    Double latitude =parseDouble((Number) childSnapShot.child("l/0").getValue());
                    Double longitude = parseDouble((Number) childSnapShot.child("l/1").getValue());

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
                    mapFragment.getView().setVisibility(View.INVISIBLE);
                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }




    private void getPersonalInfo(String currentid){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("Users").child(currentid);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                String email= (String) dataSnapshot.child("email").getValue();
                String name= (String) dataSnapshot.child("name").getValue();
                txtName.setText(name);
                txtEmail.setText(email);
                fabEdit.setVisibility(View.VISIBLE);
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {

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
                    String address = (String) childSnapShot.child("address").getValue();
                    float ave_rate = parseFloat((Number)  childSnapShot.child("ave_rate").getValue());
                    String description = (String) childSnapShot.child("description").getValue();
                    String img = (String) childSnapShot.child("img").getValue();
                    String phone = (String) childSnapShot.child("phone").getValue();
                    double latitude =parseDouble((Number) childSnapShot.child("l/0").getValue());
                    double longitude = parseDouble((Number) childSnapShot.child("l/1").getValue());
                    String type = (String) childSnapShot.child("type").getValue();
                    String status = (String) childSnapShot.child("status").getValue();
                    String title = (String) childSnapShot.child("title").getValue();
                    int tot_items = (int) childSnapShot.child("tot_items").getValue(Integer.class);
                    int tot_trans = (int) childSnapShot.child("tot_trans").getValue(Integer.class);
                    int tot_rev= (int) childSnapShot.child("tot_rev").getValue(Integer.class);
                    String verification = (String) childSnapShot.child("verification").getValue();
                    String email_verification = (String) childSnapShot.child("email_verification").getValue();

                    if(email_verification.equals("verified")) imgMail.setVisibility(View.VISIBLE);
                    if(email_verification.equals("unverified")) imgMail.setVisibility(View.GONE);
                    if(verification.equals("verified")) imgValid.setVisibility(View.VISIBLE);
                    if(verification.equals("unverified")) imgValid.setVisibility(View.GONE);

                    txtTransTotal.setText(String.valueOf(tot_trans));
                    txtSocialScore.setText(String.valueOf(ave_rate));
                    txtItemsTotal.setText(String.valueOf(tot_items));
                    displayImage(getApplicationContext(), imgProf, img);
                    txtShopName.setText(String.valueOf(title));
                    txtDescription.setText(description);
                    txtStatus.setText(verification);
                    txtPhone.setText(phone);
                    txtAddress.setText(address);
                    Log.e("Profile:","type ->"+type);
                    if(type.equals("borrower")){
                        Log.e("Profile:","type ->"+type);
                        setShopChk(key);
                    }

                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private   void setShopChk(String key){
        chkShop.setVisibility(View.VISIBLE);
        chkShop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(((CompoundButton) view).isChecked()){
                    showQuestionDialog("Question",
                            "Are you sure you want to set as a shop? Doing this will not undo any changes.",
                            key);

                } else {

                }
            }
        });
    }
    private void showQuestionDialog(String title,String msg,String key) {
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
                updateShopStatus(key);
                dialog.dismiss();
            }
        });

        ((Button) dialog.findViewById(R.id.btnNo)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                chkShop.setChecked(false);
                dialog.dismiss();

            }
        });


        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }
    private void updateShopStatus(String key) {
        DatabaseReference root  = FirebaseDatabase.getInstance().getReference().child("shops");

        Map<String, Object> map = new HashMap<String, Object>();
        root = root.child(key);
        map.put("type", "lender");
        root.updateChildren(map);

        chkShop.setVisibility(View.GONE);
    }
    private   void displayImage(Context ctx, ImageView img, String url) {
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





    private void initComponent(){
        chkShop =  findViewById(R.id.chkShop);
        txtShopName =  findViewById(R.id.txtShopName);
        txtName =  findViewById(R.id.txtName);
        txtTransTotal =  findViewById(R.id.txtTransTotal);
        txtSocialScore =  findViewById(R.id.txtSocialScore);
        txtItemsTotal =  findViewById(R.id.txtItemsTotal);
        txtDescription =  findViewById(R.id.txtDescription);
        txtEmail =  findViewById(R.id.txtEmail);
        txtAddress =  findViewById(R.id.txtAddress);
        txtPhone =  findViewById(R.id.txtPhone);
        txtStatus =  findViewById(R.id.txtStatus);
        imgProf =  findViewById(R.id.imgProf);
        imgValid =  findViewById(R.id.imgValid);
        imgMail =  findViewById(R.id.imgMail);
        fabEdit =  findViewById(R.id.fabEdit);
        btnChange =  findViewById(R.id.btnChange);
        btnChangePass =  findViewById(R.id.btnChangePass);


        fabEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialogFullscreen();
            }
        });

        btnChange.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(getApplicationContext(), MapChange.class);
                intent.putExtra("address", txtAddress.getText().toString());
                startActivity(intent);


            }
        });
        btnChangePass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPasswordDialog();


            }
        });

    }
    private void showPasswordDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.dialog_password_change);
        dialog.setCancelable(true);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

        EditText txtPasswordOld= ((EditText) dialog.findViewById(R.id.txtPasswordOld));
        EditText txtPasswordNew= ((EditText) dialog.findViewById(R.id.txtPasswordNew));
        AppCompatButton btnConfirm=  ((AppCompatButton) dialog.findViewById(R.id.btnConfirm));
        ImageButton bt_close=  ((ImageButton) dialog.findViewById(R.id.bt_close));



        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String passwordOld = txtPasswordOld.getText().toString();
                String passwordNew = txtPasswordNew.getText().toString();
                if(passwordOld.isEmpty()){
                    showErrorDialog("Error","Enter your old password");
                    return;
                }
                if(passwordNew.isEmpty()){
                    showErrorDialog("Error","Enter your new password");
                    return;
                }
                setDialogProgress();
                dialogpmsg.setText("Checking your account...");
                dialogprogress.show();
                checkAccExist( dialog,passwordOld,passwordNew);


            }
        });

        bt_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();

            }
        });


        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }
    private void setDialogProgress() {
        dialogprogress= new Dialog(this);
        dialogprogress.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialogprogress.setContentView(R.layout.dialog_progress);
        dialogprogress.setCancelable(false);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialogprogress.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        dialogprogress.getWindow().setAttributes(lp);
        dialogpmsg= (TextView) dialogprogress.findViewById(R.id.content);

    }
    private void checkAccExist(Dialog dialog,String oldpass, String newpass) {

        Query root = FirebaseDatabase.getInstance().getReference().child("Users").orderByKey().equalTo(currentid);
        root.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.getChildrenCount()>0) {
                    for (DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        String email = (String) childSnapShot.child("email").getValue();
                        String password = (String) childSnapShot.child("password").getValue();


                        if(newpass.equals(password)){
                            showErrorDialog("Error","The new password must be different from the old one.");
                            dialogprogress.dismiss();
                            return;
                        }
                        if(!(oldpass.equals(password))){
                            showErrorDialog("Error","The old password is incorrect.");
                            dialogprogress.dismiss();
                            return;
                        }
                        changePassword(email,oldpass, newpass,dialog);

                    }
                }else{
                    showErrorDialog("Error","User Account not found.");
                    return;
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void changePassword(String email,String oldpass,String newpass,Dialog dialog) {
        dialogpmsg.setText("Updating account...");
        dialogprogress.show();

        AuthCredential authCredential = EmailAuthProvider.getCredential(email, oldpass);
        mCurrentUser.reauthenticate(authCredential).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> param1Task) {
                if (param1Task.isSuccessful()) {
                    mCurrentUser.updatePassword(newpass).addOnCompleteListener(new OnCompleteListener<Void>() {
                        public void onComplete(@NonNull Task<Void> param2Task) {
                            if (!param2Task.isSuccessful()) {
                                dialogprogress.dismiss();
                               showErrorDialog("Error","Something went wrong. Please try again later");
                                return;
                            }
                            updateUserPass(newpass);
                            dialogprogress.dismiss();
                            dialog.dismiss();
                            showDialogSuccess("Success ",  "Your password has been successfully updated!");

                        }
                    });
                    return;
                }
                dialogprogress.dismiss();
                showErrorDialog("Error","Authentication Failed");

            }
        });

   }
    private void showDialogSuccess(String title, String msg) {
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

            }
        });

        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }
    private void updateUserPass(String newPass) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference().child("Users").child(currentid);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("password", newPass);
        databaseReference.updateChildren(map);

    }
    private void showErrorDialog(String title, String msg) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.dialog_warning);
        dialog.setCancelable(false);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        ((TextView) dialog.findViewById(R.id.title)).setText(title);
        ((TextView) dialog.findViewById(R.id.content)).setText(msg);
        ((AppCompatButton) dialog.findViewById(R.id.bt_close)).setText("CONFIRM");
        ((AppCompatButton) dialog.findViewById(R.id.bt_close)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();

            }
        });

        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }
    private void showDialogFullscreen() {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentProfile newFragment = new FragmentProfile("old_user");
        newFragment.setRequestCode(DIALOG_QUEST_CODE);
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        transaction.add(android.R.id.content, newFragment).addToBackStack(null).commit();
        newFragment.setOnCallbackResult(new FragmentProfile.CallbackResult() {
            @Override
            public void sendResult(int requestCode, Object obj) {
                if (requestCode == DIALOG_QUEST_CODE) {
                   // displayDataResult((Event) obj);
                }
            }
        });
    }
    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Profile");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Tools.setSystemBarColor(this);
        toolbar.getChildAt(0).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                finish();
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
            startActivity(new Intent(Profile.this, Wallet.class));
            return true;
        }if (item.getItemId() == R.id.action_cart) {
            startActivity(new Intent(Profile.this, ShoppingCart.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    public void onBackPressed() {
        finish();
    }
}