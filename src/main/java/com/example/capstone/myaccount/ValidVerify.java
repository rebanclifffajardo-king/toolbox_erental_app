package com.example.capstone.myaccount;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;

import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.capstone.R;
import com.example.capstone.utils.Tools;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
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

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class ValidVerify extends AppCompatActivity {
    private Dialog dialogprogress;
    private TextView dialogpmsg;
    private Button btnImgValidid;
    private Button btnImgselfie;
    private Button btnImgselfie2;
    private Button btnupdate;
    private String imageFilePath;
    private String imageFilePath1;
    private String imageFilePath2;
    private ImageView imgviewImgValidid;
    private ImageView imgviewImgselfie;
    private ImageView imgviewImgselfie2;
    private LinearLayout lnImgVerify;
    private Uri mImageUri1 = null;
    private Uri mImageUri2 = null;
    private Uri mImageUri3 = null;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private StorageReference mStorage;
    private EditText txtcardtype;
    ScrollView scrollview;
    private String cardtype,email,name,phone;
    private String selected_validid;
    String[] validIdArray = new String[]{
            "SSS ID", "UMID", "Voters ID", "Passport ID","Drivers License ID","PRC ID","Postal ID","National ID","Other ID"
    };


    public ValidVerify(){
        getUserInfo(currentid);
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_valid_verify);
        mStorage = FirebaseStorage.getInstance().getReference();
        initToolbar();
        initComponent();
        verificationStatus(currentid);
        cameraFunction();

    }
    private void getUserInfo(String id){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("Users").orderByKey().equalTo(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                      email= (String) childSnapShot.child("email").getValue();
                      name= (String) childSnapShot.child("name").getValue();
                      phone= (String) childSnapShot.child("phone").getValue();


                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    public void cameraFunction(){
        btnImgValidid.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                openCameraIntent();
            }
        });
        btnImgselfie.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
              openCameraIntent1();
            }
        });
        btnImgselfie2.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
               openCameraIntent2();
            }
        });
        btnupdate.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                saveImage();
            }
        });
    }
    private void saveImage() {


          cardtype = txtcardtype.getText().toString().trim();
        if (cardtype.isEmpty()) {
            showErrorDialog("Error", "Please select card type.");
            return;
        }


             Uri uri1 =mImageUri1;
             Uri uri2 =mImageUri2;
             Uri uri3 =mImageUri3;
        if (uri1== null ){
            showErrorDialog("Error", "Please add a valid id photo");
            return;
        } if (uri2== null ){
            showErrorDialog("Error", "Please take a picture of your face");
            return;
        } if (uri3== null ){
            showErrorDialog("Error", "Please take a picture with your id");
            return;
        }

        showQuestionDialog("Question", "Are you sure you want to send these photos?",uri1,uri2,uri3);





    }
    private void showQuestionDialog(String title,String msg, Uri uri1 , Uri uri2, Uri uri3) {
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
                dialog.dismiss();
                setDialogProgress();
                dialogpmsg.setText("Saving your photos to the server...");
                dialogprogress.show();

                uploadValidID(uri1);
                uploadSelfie(uri2);
                uploadSelfie1(uri3);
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
    private void uploadSelfie(Uri uri) {
        StorageReference storageReference = mStorage;
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("images/");
        stringBuilder.append(UUID.randomUUID().toString());
        storageReference.child(stringBuilder.toString()).putFile(uri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot param1TaskSnapshot) {
                //  Toast.makeText((Context)Profile.this, "Selfie Picture Uploaded", Toast.LENGTH_SHORT).show();
                param1TaskSnapshot.getMetadata().getReference().getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                    public void onSuccess(Uri param2Uri) {
                        String image = param2Uri.toString();
                        saveSelfie(image);
                    }
                });
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception param1Exception) {
                /*
                StringBuilder stringBuilder = new StringBuilder();
                stringBuilder.append("Selfie Picture Upload Failed ");
                stringBuilder.append(param1Exception.getMessage());
                Toast.makeText(ValidVerify.this, stringBuilder.toString(), Toast.LENGTH_SHORT).show();

                 */
                showErrorDialog("Face Photo Upload Failed", param1Exception.getMessage());
            }
        }).addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onProgress(UploadTask.TaskSnapshot param1TaskSnapshot) {
                double d1 = param1TaskSnapshot.getBytesTransferred();
                Double.isNaN(d1);
                double d2 = param1TaskSnapshot.getTotalByteCount();
                Double.isNaN(d2);
                d1 = d1 * 100.0D / d2;
            }
        });
    }

    private void uploadSelfie1(Uri uri) {
        StorageReference storageReference = mStorage;
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("images/");
        stringBuilder.append(UUID.randomUUID().toString());
        storageReference.child(stringBuilder.toString()).putFile(uri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot param1TaskSnapshot) {
                //  Toast.makeText(Profile.this, "Selfie Picture Uploaded", Toast.LENGTH_SHORT).show();
                param1TaskSnapshot.getMetadata().getReference().getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                    public void onSuccess(Uri param2Uri) {
                        String image = param2Uri.toString();
                        saveSelfie1(image);
                    }
                });
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception param1Exception) {
                /*
                StringBuilder stringBuilder = new StringBuilder();
                stringBuilder.append("Selfie Picture Upload Failed ");
                stringBuilder.append(param1Exception.getMessage());
                Toast.makeText(ValidVerify.this, stringBuilder.toString(), Toast.LENGTH_SHORT).show();

                 */
                showErrorDialog("Face with  ID Photo Upload Failed", param1Exception.getMessage());
            }
        }).addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onProgress(UploadTask.TaskSnapshot param1TaskSnapshot) {
                double d1 = param1TaskSnapshot.getBytesTransferred();
                Double.isNaN(d1);
                double d2 = param1TaskSnapshot.getTotalByteCount();
                Double.isNaN(d2);
                d1 = d1 * 100.0D / d2;
            }
        });
    }

    private void saveSelfie(String image) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference().child("Verification").child(currentid);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("selfie", image);
        databaseReference.updateChildren(map);
    }
    private void saveSelfie1(String image) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference().child("Verification").child(currentid);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("selfie1", image);
        map.put("status", "pending");
        map.put("email", email);
        map.put("name", name);
        map.put("phone", phone);
        databaseReference.updateChildren(map);

        dialogprogress.dismiss();
        showDialogApproved("Verification Request Sent",
                "Thank you for providing the information that we needed. Please wait for 1-5 days for your account to be verified.");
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
    private void uploadValidID(Uri uri) {
        StorageReference storageReference =  mStorage;
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("images/");
        stringBuilder.append(UUID.randomUUID().toString());
        storageReference.child(stringBuilder.toString()).putFile(uri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot snapshot) {
                // Toast.makeText(Profile.this, "Valid ID Uploaded", Toast.LENGTH_SHORT).show();
                snapshot.getMetadata().getReference().getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                    public void onSuccess(Uri param2Uri) {
                        String image = param2Uri.toString();
                        saveValidID(image);
                    }
                });
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception param1Exception) {

                showErrorDialog("Valid ID Photo Upload Failed", param1Exception.getMessage());

            }
        }).addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onProgress(UploadTask.TaskSnapshot param1TaskSnapshot) {
                double d1 = param1TaskSnapshot.getBytesTransferred();
                Double.isNaN(d1);
                double d2 = param1TaskSnapshot.getTotalByteCount();
                Double.isNaN(d2);
                d1 = d1 * 100.0D / d2;
            }
        });
    }
    private void saveValidID(String image) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference().child("Verification").child(currentid);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("validid", image);
        map.put("type", cardtype);
        databaseReference.updateChildren(map);
    }
    private void openCameraIntent() {
        Intent intent = new Intent("android.media.action.IMAGE_CAPTURE");
        if (intent.resolveActivity(getPackageManager()) != null) {
            File file = null;
            try {
                File file1 = createImageFile();
                file = file1;
            } catch (IOException iOException) {}
            if (file != null) {
                intent.putExtra("output", FileProvider.getUriForFile(ValidVerify.this, "com.example.capstone.provider", file));
                startActivityForResult(intent, 100);
            }
        }
    }
    private void openCameraIntent1() {
        Intent intent = new Intent("android.media.action.IMAGE_CAPTURE");
        if (intent.resolveActivity(getPackageManager()) != null) {
            File file = null;
            try {
                File file1 = createImageFile1();
                file = file1;
            } catch (IOException iOException) {}
            if (file != null) {
                intent.putExtra("output", FileProvider.getUriForFile(ValidVerify.this, "com.example.capstone.provider", file));
                startActivityForResult(intent, 200);
            }
        }
    }
    private void openCameraIntent2() {
        Intent intent = new Intent("android.media.action.IMAGE_CAPTURE");
        if (intent.resolveActivity(getPackageManager()) != null) {
            File file = null;
            try {
                File file1 = createImageFile2();
                file = file1;
            } catch (IOException iOException) {}
            if (file != null) {
                intent.putExtra("output", FileProvider.getUriForFile(ValidVerify.this, "com.example.capstone.provider", file));
                startActivityForResult(intent, 300);
            }
        }
    }

    private File createImageFile() throws IOException {
        String str = (new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())).format(new Date());
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("IMG_");
        stringBuilder.append(str);
        stringBuilder.append("_");
        File file = File.createTempFile(stringBuilder.toString(), ".jpg", getExternalFilesDir(Environment.DIRECTORY_PICTURES));
        imageFilePath = file.getAbsolutePath();
        return file;
    }
    private File createImageFile1() throws IOException {
        String str = (new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())).format(new Date());
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("IMG_");
        stringBuilder.append(str);
        stringBuilder.append("_");
        File file = File.createTempFile(stringBuilder.toString(), ".jpg", getExternalFilesDir(Environment.DIRECTORY_PICTURES));
        imageFilePath1 = file.getAbsolutePath();
        return file;
    }

    private File createImageFile2() throws IOException {
        String str = (new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())).format(new Date());
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("IMG_");
        stringBuilder.append(str);
        stringBuilder.append("_");
        File file = File.createTempFile(stringBuilder.toString(), ".jpg", getExternalFilesDir(Environment.DIRECTORY_PICTURES));
        imageFilePath2 = file.getAbsolutePath();
        return file;
    }
    public void verificationStatus(String currentid) {
        Query root =FirebaseDatabase.getInstance().getReference().child("Verification").orderByKey().equalTo(currentid);
        root.addValueEventListener(new ValueEventListener() {

                    public void onDataChange(DataSnapshot dataSnapshot) {
                        for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                            String type = (String)childSnapShot.child("type").getValue();
                            String status = (String)childSnapShot.child("status").getValue();
                            String validid = (String)childSnapShot.child("validid").getValue();
                            String selfie = (String)childSnapShot.child("selfie").getValue();
                            String selfie1 = (String)childSnapShot.child("selfie1").getValue();
                            txtcardtype.setText(type);
                            displayImage(getApplicationContext(), imgviewImgValidid, validid);
                            displayImage(getApplicationContext(), imgviewImgselfie, selfie);
                            displayImage(getApplicationContext(), imgviewImgselfie2, selfie1);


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





        private void showIDOption(){
            AlertDialog.Builder builder = new AlertDialog.Builder(ValidVerify.this);
            builder.setTitle("Select Valid ID Type");
            builder.setSingleChoiceItems(validIdArray, 0, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                    selected_validid = validIdArray[i];
                }
            });
            builder.setPositiveButton(R.string.OK, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                    txtcardtype.setText(selected_validid);
                    //  Snackbar.make(parent_view, "selected : " + single_choice_selected, Snackbar.LENGTH_SHORT).show();
                }
            });
            builder.setNegativeButton(R.string.CANCEL, null);
            builder.show();
        }
    private void validId() {
        selected_validid =validIdArray[0];

        txtcardtype.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    showIDOption();


                }
            }
        });
        txtcardtype.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showIDOption();
            }
        });

    }

    private void initComponent() {
        txtcardtype = findViewById(R.id.txtcardtype);
        btnupdate =  findViewById(R.id.btnupdate);
        lnImgVerify = findViewById(R.id.lnImgVerify);
        btnImgValidid = (Button)findViewById(R.id.btnImgValidid);
        btnImgselfie = (Button)findViewById(R.id.btnImgselfie);
        btnImgselfie2 = (Button)findViewById(R.id.btnImgselfie2);
        imgviewImgValidid = (ImageView)findViewById(R.id.imgviewImgValidid);
        imgviewImgselfie = (ImageView)findViewById(R.id.imgviewImgselfie);
        imgviewImgselfie2 = (ImageView)findViewById(R.id.imgviewImgselfie2);
        scrollview= (ScrollView)findViewById(R.id.scrollview);
        scrollview.smoothScrollTo(0,0);

        validId();
    }
    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Document Verification");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Tools.setSystemBarColor(this);
        toolbar.getChildAt(0).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                finish();
            }
        });
    }
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 200 && grantResults.length > 0 && grantResults[0] == 0)
            Toast.makeText(ValidVerify.this, "Thanks for granting Permission", Toast.LENGTH_SHORT).show();
    }
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 202 && resultCode == -1 && data != null && data.getData() != null) {
            mImageUri1 = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(),mImageUri1);
                imgviewImgValidid.setImageBitmap(bitmap);
            } catch (IOException iOException) {
                iOException.printStackTrace();
            }
        }
        if (requestCode == 303 && resultCode == -1 && data != null && data.getData() != null) {
            mImageUri2 = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(),mImageUri2);
                imgviewImgselfie.setImageBitmap(bitmap);
            } catch (IOException iOException) {
                iOException.printStackTrace();
            }
        }
        if (requestCode == 404 && resultCode == -1 && data != null && data.getData() != null) {
            mImageUri3 = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(),mImageUri3);
                imgviewImgselfie2.setImageBitmap(bitmap);
            } catch (IOException iOException) {
                iOException.printStackTrace();
            }
        }
        if (requestCode == 100 && resultCode == -1) {
            mImageUri1 = Uri.fromFile(new File(imageFilePath));
            imgviewImgValidid.setImageURI(Uri.parse(imageFilePath));
        }
        if (requestCode == 200 && resultCode == -1) {
            mImageUri2 = Uri.fromFile(new File(imageFilePath1));
            imgviewImgselfie.setImageURI(Uri.parse(imageFilePath1));
        }
        if (requestCode == 300 && resultCode == -1) {
            mImageUri3 = Uri.fromFile(new File(imageFilePath2));
            imgviewImgselfie2.setImageURI(Uri.parse(imageFilePath2));
        }
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}