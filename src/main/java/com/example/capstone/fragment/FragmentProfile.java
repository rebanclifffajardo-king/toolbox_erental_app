package com.example.capstone.fragment;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.capstone.MainActivity;
import com.example.capstone.R;
import com.example.capstone.ToolCategoryList;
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

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


public class FragmentProfile extends DialogFragment {

    public CallbackResult callbackResult;

    public void setOnCallbackResult(final CallbackResult callbackResult) {
        this.callbackResult = callbackResult;
    }
    private int request_code = 0;
    private View root_view;
    private ImageView imgProf;
    private ImageButton btnClose;
    private FloatingActionButton fabCamera;
    private TextView txtName,txtShopName,txtDescription,txtPhone,txtAddress;
    private Dialog dialogprogress;
    private TextView dialogpmsg;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private String shopid;
    private StorageReference mStorage;

    private Uri mImageUri = null;
    private boolean withprofpic=false;
    private String type="";
    public FragmentProfile(String type) {
        this.type=type;
    }


    private void getPersonalInfo(String currentid){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("Users").child(currentid);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                String email= (String) dataSnapshot.child("email").getValue();
                String name= (String) dataSnapshot.child("name").getValue();
                txtName.setText(name);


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
                    String description = (String) childSnapShot.child("description").getValue();
                    String img = (String) childSnapShot.child("img").getValue();
                    String phone = (String) childSnapShot.child("phone").getValue();
                    String title = (String) childSnapShot.child("title").getValue();
                    String userid = (String) childSnapShot.child("userid").getValue();
                    shopid = key;
                    txtAddress.setText(address);
                    txtDescription.setText(description);
                    displayImage(getActivity(), imgProf, img);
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



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        root_view = inflater.inflate(R.layout.fragment_profile, container, false);
        imgProf = (ImageView) root_view.findViewById(R.id.imgProf);
        fabCamera = (FloatingActionButton) root_view.findViewById(R.id.fabCamera);
        txtName = (TextView) root_view.findViewById(R.id.txtName);
        txtShopName = (TextView) root_view.findViewById(R.id.txtShopName);
        txtDescription = (TextView) root_view.findViewById(R.id.txtDescription);
        txtPhone = (TextView) root_view.findViewById(R.id.txtPhone);
        txtAddress = (TextView) root_view.findViewById(R.id.txtAddress);
        btnClose = (ImageButton) root_view.findViewById(R.id.btnClose);
        mStorage = FirebaseStorage.getInstance().getReference();

        if(type.equals("first_user")) btnClose.setVisibility(View.INVISIBLE);
        getPersonalInfo(currentid);
        getShopInfo(currentid);




        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        ((Button) root_view.findViewById(R.id.btnSave)).setOnClickListener(new View.OnClickListener() {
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
        return root_view;
    }
    private void showQuestionDialog(String title,String msg) {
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
        String name =txtName.getText().toString().trim();
        String shopname =txtShopName.getText().toString().trim();
        String description =txtDescription.getText().toString().trim();
        String phone =txtPhone.getText().toString().trim();
        String address =txtAddress.getText().toString().trim();

        if (!TextUtils.isEmpty(name) && !TextUtils.isEmpty(shopname) && !TextUtils.isEmpty(description) && !TextUtils.isEmpty(phone) && !TextUtils.isEmpty(address))
        {


            Uri uri =mImageUri;
            if(withprofpic==false ){
                Toast.makeText(getActivity(), "Please add a profile picture!", Toast.LENGTH_SHORT).show();
                Log.d("ProfileError:","Please add a profile picture!");
                return;
            }
            if (uri != null)  {
                setDialogProgress();
                dialogpmsg.setText("Updating your data...");
                dialogprogress.show();
                uploadProfpic(uri, name, shopname, description, phone, address);
            }

        }else{
            Toast.makeText(getActivity(), "Please complete all fields!", Toast.LENGTH_SHORT).show();
            Log.d("ProfileError:","Please complete all fields!");
        }
        if (mImageUri == null) {
            setDialogProgress();
            dialogpmsg.setText("Updating your data...");
            dialogprogress.show();
            saveProfileNoImg(name, shopname, description, phone, address);
            return;
        }
        }
    private void setDialogProgress() {
        dialogprogress= new Dialog(getActivity());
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

    private void saveProfileNoImg(String name, String shopname, String description, String phone, String address) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference().child("shops").child(shopid);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("name", name);
        map.put("title", shopname);
        map.put("description", description);
        map.put("phone", phone);
        map.put("address", address);
        databaseReference.updateChildren(map);
        updateUser(name);
        updateWallet(currentid,name,"",phone);
    }

    private void uploadProfpic(Uri uri, final String name, final String shopname, final String description, final String phone, final String address) {

        StorageReference storageReference =  mStorage;
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("images/");
        stringBuilder.append(UUID.randomUUID().toString());
        storageReference.child(stringBuilder.toString()).putFile(uri)
                .addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                    @Override
                    public void onSuccess(UploadTask.TaskSnapshot param1TaskSnapshot) {
                        //     Toast.makeText( Profile.this, "Profile Picture Uploaded", Toast.LENGTH_SHORT).show();
                        param1TaskSnapshot.getMetadata().getReference().getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                            public void onSuccess(Uri param2Uri) {
                                String image = param2Uri.toString();
                                saveProfile(name, shopname, description, phone, address, image);
                            }
                        });
                    }
                }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception param1Exception) {

                StringBuilder stringBuilder = new StringBuilder();
                stringBuilder.append("Profile Picture Upload Failed ");
                stringBuilder.append(param1Exception.getMessage());
                Toast.makeText(getActivity(), stringBuilder.toString(), Toast.LENGTH_SHORT).show();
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
    private void saveProfile(String name, String shopname, String description, String phone, String address, String image) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference().child("shops").child(shopid);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("name", name);
        map.put("ownername", name);
        map.put("title", shopname);
        map.put("description", description);
        map.put("phone", phone);
        map.put("address", address);
        map.put("img", image);
        databaseReference.updateChildren(map);

        updateUser(name);
        updateWallet(currentid,name,image,phone);

    }
    private void updateWallet(String key,String name,String img,String phone) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference().child("wallet").child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("name", name);
        map.put("phone", phone);
        if(!(img.isEmpty())) map.put("img", img);
        databaseReference.updateChildren(map);
        updateUser(name);
    }
    private void updateUser(String name) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference().child("Users").child(currentid);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("name", name);
        databaseReference.updateChildren(map);

        dialogprogress.dismiss();


        if(type.equals("first_user")){
            Intent intent = new Intent(getActivity(), MainActivity.class);
            startActivity(intent);
        }else{
            dismiss();
        }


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

    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 200 && grantResults.length > 0 && grantResults[0] == 0)
            Toast.makeText(getActivity(), "Thanks for granting Permission", Toast.LENGTH_SHORT).show();
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 101 && resultCode == -1 && data != null && data.getData() != null) {
            mImageUri = data.getData();
            if(mImageUri!=null){
                withprofpic=true;
            }
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getActivity().getContentResolver(),mImageUri);
                imgProf.setImageBitmap(bitmap);
            } catch (IOException iOException) {
                iOException.printStackTrace();
            }
        }

    }


}