package com.example.capstone.myaccount;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.capstone.MainActivity;
import com.example.capstone.R;
import com.example.capstone.fragment.FragmentChangeMap;
import com.example.capstone.model.MapAddress;
import com.firebase.geofire.GeoFire;
import com.firebase.geofire.GeoLocation;
import com.firebase.geofire.core.GeoHash;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.IOException;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class ShopCreateFirst extends AppCompatActivity {
    private AppCompatCheckBox chkShop;
    private ImageView imgProf;
    private ImageButton btnClose;
    private FloatingActionButton fabCamera;
    private TextView txtShopName,txtDescription,txtPhone,txtAddress,txtTitle;
    private Dialog dialogprogress;
    private TextView dialogpmsg;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private String shopid,yourname,yourimg,yourphone;
    private StorageReference mStorage;
    private Location curLocation;
    private GeoFire geoFire;
    private double latitude,longitude;
    private Uri mImageUri = null;
    private boolean withprofpic=false;
    public static final int DIALOG_QUEST_CODE = 300;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop_create_first);
        imgProf = (ImageView) findViewById(R.id.imgProf);
        fabCamera = (FloatingActionButton) findViewById(R.id.fabCamera);
        // txtName = (TextView) findViewById(R.id.txtName);
        txtShopName = (TextView) findViewById(R.id.txtShopName);
        txtDescription = (TextView) findViewById(R.id.txtDescription);
        txtPhone = (TextView) findViewById(R.id.txtPhone);
        txtAddress = (TextView) findViewById(R.id.txtAddress);
        txtTitle = (TextView) findViewById(R.id.txtTitle);
        btnClose = (ImageButton) findViewById(R.id.btnClose);
        chkShop = (AppCompatCheckBox) findViewById(R.id.chkShop);
        mStorage = FirebaseStorage.getInstance().getReference();

        chkShop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(((CompoundButton) view).isChecked()){
                  txtTitle.setText("Setup First Shop");

                } else {
                    txtTitle.setText("Set Default Location");
                }
            }
        });


        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        ((Button) findViewById(R.id.btnSave)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showQuestionDialog("Question","Are you sure you want to save this information?");


            }
        });

        fabCamera.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Intent intent = new Intent("android.intent.action.GET_CONTENT");
                intent.setType("image/*");
                startActivityForResult(intent, 101);
            }
        });
        txtAddress.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMapChangeDialog();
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
                String phone= (String) dataSnapshot.child("phone").getValue();
                yourname = name;
                txtPhone.setText(phone);
                txtShopName.setText(name);


            }
            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void showMapChangeDialog() {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentChangeMap newFragment = new FragmentChangeMap();
        newFragment.setRequestCode(DIALOG_QUEST_CODE);
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        transaction.add(android.R.id.content, newFragment).addToBackStack(null).commit();
        newFragment.setOnCallbackResult(new FragmentChangeMap.CallbackResult() {
            @Override
            public void sendResult(int requestCode, Object obj) {
                if (requestCode == DIALOG_QUEST_CODE) {
                    displayDataResult((MapAddress) obj);
                }
            }
        });
    }

    private void displayDataResult(MapAddress data) {
        txtAddress.setText(data.address);
        curLocation = new Location("dummyprovider");
        curLocation.setLatitude(data.latitude);
        curLocation.setLongitude(data.longitude);
        latitude = data.latitude;
        longitude = data.longitude;

    }
    public void updateLocationDB(String shopid){
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("shops").child(shopid);
        geoFire = new GeoFire(ref);
        geoFire.setLocation("location", new GeoLocation(latitude,longitude));




    }
    private void getShopInfo(String currentid){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("userid").equalTo(currentid);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key = (String) childSnapShot.getKey();
                    String address = (String) childSnapShot.child("address").getValue();
                    String description = (String) childSnapShot.child("description").getValue();
                    String img = (String) childSnapShot.child("img").getValue();
                    String phone = (String) childSnapShot.child("phone").getValue();
                    String title = (String) childSnapShot.child("title").getValue();
                    String userid = (String) childSnapShot.child("userid").getValue();
                    shopid = key;
                    yourimg = img;
                    yourphone =phone;
                    txtAddress.setText(address);
                    txtDescription.setText(description);
                    displayImage(getApplicationContext(), imgProf, img);
                    txtPhone.setText(phone);
                    txtShopName.setText(title);
                    if(img.equals(null) || img.equals("")){
                        withprofpic = false;
                    }else{
                        withprofpic = true;

                    }



                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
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
    public ShopCreateFirst(){
        getPersonalInfo(currentid);
        getShopInfo(currentid);
    }

    private void showQuestionDialog(String title,String msg) {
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
                saveInformation();
                dialog.dismiss();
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
    private void saveInformation() {

        String shopname =txtShopName.getText().toString().trim();
        String description =txtDescription.getText().toString().trim();
        String phone =txtPhone.getText().toString().trim();
        String address =txtAddress.getText().toString().trim();

        if (!TextUtils.isEmpty(shopname) && !TextUtils.isEmpty(description) && !TextUtils.isEmpty(phone) && !TextUtils.isEmpty(address))
        {


            Uri uri =mImageUri;
            if(withprofpic==false ){
                Toast.makeText(ShopCreateFirst.this, "Please add a shop picture picture!", Toast.LENGTH_SHORT).show();
                Log.d("ProfileError:","Please add a shop picture picture!");
                return;
            }
            if (uri != null)  {
                /*
                setDialogProgress();
                dialogpmsg.setText("Updating your data...");
                dialogprogress.show();

                 */
                uploadProfpic(uri, shopname, description, phone, address);
            }

        }else{
            Toast.makeText(ShopCreateFirst.this, "Please complete all fields!", Toast.LENGTH_SHORT).show();
            Log.d("ProfileError:","Please complete all fields!");
        }
        if (mImageUri == null) {
            Toast.makeText(ShopCreateFirst.this, "Please add a shop picture!", Toast.LENGTH_SHORT).show();
            Log.d("ProfileError:","Please add a shop picture picture!");
            /*
            setDialogProgress();
            dialogpmsg.setText("Updating your data...");
            dialogprogress.show();
            saveProfileNoImg(name, shopname, description, phone, address);
            return;

             */
        }
    }
    private void setDialogProgress() {
        dialogprogress= new Dialog(getApplicationContext());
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


    private void gotoMain(){
        Intent intent= new Intent(getApplicationContext(), MainActivity.class);
        startActivity(intent);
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
                gotoMain();
                dialog.dismiss();
                finish();
            }
        });

        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }
    private void uploadProfpic(Uri uri,  final String shopname, final String description, final String phone, final String address) {
        final ProgressDialog progressDialog = new ProgressDialog((Context)this);
        progressDialog.setTitle("Updating shop photo...");
        progressDialog.show();

        StorageReference storageReference =  mStorage;
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("images/");
        stringBuilder.append(UUID.randomUUID().toString());
        storageReference.child(stringBuilder.toString()).putFile(uri)
                .addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                    @Override
                    public void onSuccess(UploadTask.TaskSnapshot param1TaskSnapshot) {
                        progressDialog.dismiss();
                        //     Toast.makeText( Profile.this, "Profile Picture Uploaded", Toast.LENGTH_SHORT).show();
                        param1TaskSnapshot.getMetadata().getReference().getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                            public void onSuccess(Uri param2Uri) {
                                String image = param2Uri.toString();
                                yourimg = image;
                                saveProfile(shopname, description, phone, address, image);
                                saveWallet();
                            }
                        });
                    }
                }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception param1Exception) {
                progressDialog.dismiss();
                StringBuilder stringBuilder = new StringBuilder();
                stringBuilder.append("Profile Picture Upload Failed ");
                stringBuilder.append(param1Exception.getMessage());
                Toast.makeText(ShopCreateFirst.this, stringBuilder.toString(), Toast.LENGTH_SHORT).show();
            }
        }).addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onProgress(UploadTask.TaskSnapshot taskSnapshot) {
                double progress = (100.0 * taskSnapshot.getBytesTransferred()/ taskSnapshot.getTotalByteCount());
                progressDialog.setMessage(new StringBuilder("Uploading: ") .append((int)progress).append("%"));


            }
        });

    }
    private void saveWallet(){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("wallet").child(currentid);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("balance", 0);
        map.put("img", yourimg);
        map.put("name", yourname);
        map.put("phone", yourphone);
        map.put("accnum", generateAccNum());
        map.put("date", setCurrentDate());
        root.updateChildren(map);
    }
    private String generateAccNum(){
        char[] arrayOfChar = "123456789".toCharArray();
        StringBuilder stringBuilder = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < 10; i++)
            stringBuilder.append(arrayOfChar[random.nextInt(arrayOfChar.length)]);
        return stringBuilder.toString();
    }

    private String setCurrentDate() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);
        String toDay = (new StringBuilder().append(pad(month + 1)).append("/").append(pad(day)).append("/").append(year)).toString();
        return toDay;
    }
    public int convert12hr(int hour) {
        return (hour > 12) ? (hour - 12) : ((hour == 0) ? 12 : hour);
    }
    private String setCurrentTime() {
        final Calendar c = Calendar.getInstance();
        int hour =  c.get(Calendar.HOUR_OF_DAY);
        int minute =  c.get(Calendar.MINUTE);
        String time=(new StringBuilder().append(convert2digits(convert12hr(hour))).append(":").append(convert2digits(minute))).append(" ").append(checkAMPM(hour)).toString();
        return time;
    }
    private static String pad(int date) {
        if (date >= 10)
            return String.valueOf(date);
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("0").append(String.valueOf(date));
        return stringBuilder.toString();
    }
    private String convert2digits(int date) {
        if (date < 10) {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("0").append(date);
            return stringBuilder.toString();
        }
        return String.valueOf(date);
    }
    private String checkAMPM(int time) {
        return (time < 12) ? "AM" : "PM";
    }
    private String shoptype(){
        String type="borrower";
        if (chkShop.isChecked()) type="lender";
            else type="borrower";
        return type;
    }
    private void saveProfile(String shopname, String description, String phone, String address, String image) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("shops");
        String randomkey  = root.push().getKey();
        root = root.child(randomkey);

        GeoHash geoHash = new GeoHash(new GeoLocation(latitude, longitude));

        Map<String, Object> map = new HashMap<String, Object>();
        map.put("address", address);
        map.put("ave_rate", 0.0);
        map.put("description", description);
        map.put("img", image);
        map.put("ownername", yourname);
        map.put("phone", "+63"+ phone);
        map.put("status", "Active Now");
        map.put("title", shopname);
        map.put("tot_items", 0);
        map.put("tot_rev", 0);
        map.put("tot_trans", 0);
        map.put("userid", currentid);
        map.put("verification", "unverified");
        map.put("email_verification", "unverified");
        map.put("type", shoptype());
        map.put( "g", geoHash.getGeoHashString());
        map.put("l", Arrays.asList(latitude, longitude));
        root.updateChildren(map);

     //   updateLocationDB(randomkey);
      //  dialogprogress.dismiss();

        showDialogApproved("Success!",
                "You successfully created your first shop!");
    }


    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 200 && grantResults.length > 0 && grantResults[0] == 0)
            Toast.makeText(this, "Thanks for granting Permission", Toast.LENGTH_SHORT).show();
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 101 && resultCode == -1 && data != null && data.getData() != null) {
            mImageUri = data.getData();
            if(mImageUri!=null){
                withprofpic=true;
            }
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(),mImageUri);
                imgProf.setImageBitmap(bitmap);
            } catch (IOException iOException) {
                iOException.printStackTrace();
            }
        }

    }


    @Override
    public void onBackPressed() {
        finish();
    }
}