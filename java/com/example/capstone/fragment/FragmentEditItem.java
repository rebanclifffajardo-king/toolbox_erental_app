package com.example.capstone.fragment;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.DialogFragment;

import android.provider.MediaStore;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.capstone.R;
import com.example.capstone.model.ShopProduct;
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
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class FragmentEditItem extends DialogFragment {

    public CallbackResult callbackResult;

    public void setOnCallbackResult(final CallbackResult callbackResult) {
        this.callbackResult = callbackResult;
    }
    private int request_code = 0;
    private View root_view;
    private ImageView imgProf;
    private FloatingActionButton fabCamera;
    private TextView txtName,txtBrand,txtCategory,txtType,txtClass,txtCondition,txtDelivery,txtQuantity,txtPrice;
    private Dialog dialogprogress;
    private TextView dialogpmsg;

    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private StorageReference mStorage;
    private String shopid;
    private Uri mImageUri = null;
    private boolean withprofpic=false;
    String itemkey,img,itemname, brand,category,category1,classification,condition,delivery,type;
    int quantity;
    double price;
    private Spinner spinnerBrand;
    private Spinner spinnerItemType;
    public FragmentEditItem(ShopProduct p) {
        this.itemkey=p.key;
        this.img=p.img;
        this.itemname= p.title;
        this.brand=p.brand;
        this.category=p.category;
      //  this.category1=p.type;
        this.type=p.category1;
        this.classification=p.type;
        this.condition=p.condition;
        this.delivery=p.modeofdelivery;
        this.quantity=p.maxqty;
        this.price= Double.parseDouble(p.price);

    }
    private void setValues(){
        Log.e("FragmentEditItem:","category1:"+String.valueOf(category1));
             displayImage(getActivity(), imgProf, img);
            txtName.setText(String.valueOf(itemname));
            txtBrand.setText(String.valueOf(brand));
            txtCategory.setText(String.valueOf(category));
            txtType.setText(String.valueOf(type));
            txtClass.setText(String.valueOf(classification));
            txtCondition.setText(String.valueOf(condition));
            txtDelivery.setText(deliveryModeReverse(delivery));
            txtQuantity.setText(String.valueOf(quantity));
            txtPrice.setText(String.valueOf(price));
    }
    private String deliveryModeReverse(String delivery){
        String content="";
        if(delivery.equals("deliver")){
            content="For Delivery";
        }
        if(delivery.equals("pickup")){
            content = "For Pickup";
        }
        if(delivery.equals("both")){
            content = "Both";
        }
        return content;
    }
    private String deliveryMode(String delivery){
        String content="";
        if(delivery.equals("For Delivery")){
            content="deliver";
        }
        if(delivery.equals("For Pickup")){
            content = "pickup";
        }
        if(delivery.equals("Both")){
            content = "both";
        }
        return content;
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



    private void getShopInfo(String currentid){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("userid").equalTo(currentid);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key = (String) childSnapShot.getKey();
                    shopid = key;
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void showChoiceDialog(int arrayObj,final TextView tvItem) {
        // String[]  array_states = getResources().getStringArray(R.array.states);
        String[]  array_values= getResources().getStringArray(arrayObj);
        final AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setCancelable(true);

        builder.setSingleChoiceItems(array_values, 0, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                tvItem.setText(array_values[which]);
            }
        });
        builder.show();
    }
    private int getArray(String category) {
        // int title_arr= getResources().getStringArray(R.array.cat_list_automotive);
        int title_arr;
        if(category.equals("Automotive")){
            title_arr = R.array.cat_list_automotive;
        }else if(category.equals("Power Tools")){
            title_arr = R.array.cat_list_power_tools;

        }else if(category.equals("Hand Tools")){
            title_arr = R.array.cat_list_handtools;

        }else if(category.equals("Tools Storage")){
            title_arr = R.array.cat_list_tool_storage;

        }else if(category.equals("Power Tool Accessories")){
            title_arr = R.array.cat_list_pt_accessories;

        }else if(category.equals("Air Compressors")){
            title_arr = R.array.cat_list_compressors;

        }else if(category.equals("Wood Working")){
            title_arr = R.array.cat_list_woodworking;

        }else if(category.equals("Wet/Dry Vaccuums")){
            title_arr = R.array.cat_list_vacuum;

        }else if(category.equals("Welding and Soldering")){
            title_arr = R.array.cat_list_weldering;

        }else if(category.equals("Electrical Tools")){
            title_arr = R.array.cat_list_electrical;

        }else if(category.equals("Workwear and Safety Gear")){
            title_arr = R.array.cat_list_gear;

        }else if(category.equals("Others")){
            title_arr = R.array.cat_list_others;

        }else{
            title_arr = R.array.cat_list_handtools;

        }
        return title_arr;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        root_view = inflater.inflate(R.layout.fragment_edititem, container, false);
        mStorage = FirebaseStorage.getInstance().getReference();
        imgProf = (ImageView) root_view.findViewById(R.id.imgProf);
        fabCamera = (FloatingActionButton) root_view.findViewById(R.id.fabCamera);
        txtName = (TextView) root_view.findViewById(R.id.txtName);
        txtBrand = (TextView) root_view.findViewById(R.id.txtBrand);
        txtCategory = (TextView) root_view.findViewById(R.id.txtCategory);
        txtType = (TextView) root_view.findViewById(R.id.txtType);
        txtClass = (TextView) root_view.findViewById(R.id.txtClass);
        txtCondition = (TextView) root_view.findViewById(R.id.txtCondition);
        txtDelivery = (TextView) root_view.findViewById(R.id.txtDelivery);
        txtQuantity = (TextView) root_view.findViewById(R.id.txtQuantity);
        txtPrice = (TextView) root_view.findViewById(R.id.txtPrice);
        spinnerBrand =  root_view.findViewById(R.id.spinnerBrand);
        spinnerItemType =  root_view.findViewById(R.id.spinnerItemType);
        txtPrice.setFilters(new InputFilter[]{new DecimalDigitsInputFilter(5, 2)});
        getShopInfo(currentid);
        setValues();

        showSpinnerBrandDialog(R.array.tool_brand);
        showSpinnerItemDialog(getArray(category));

        txtBrand.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
              //  showChoiceDialog(R.array.tool_brand,txtBrand);
                MotionEvent motionEvent = MotionEvent.obtain( 0, 0, MotionEvent.ACTION_UP, 0, 0, 0 );
                spinnerBrand.dispatchTouchEvent(motionEvent);
            }
        });

        txtCondition.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showChoiceDialog(R.array.tool_condition,txtCondition);
            }
        });

        txtType.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
            //    showChoiceDialog(getArray(category),txtType);
                MotionEvent motionEvent = MotionEvent.obtain( 0, 0, MotionEvent.ACTION_UP, 0, 0, 0 );
                spinnerItemType.dispatchTouchEvent(motionEvent);
            }
        });

        txtDelivery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showChoiceDialog(R.array.tool_delivery,txtDelivery);
            }
        });








        ((ImageButton) root_view.findViewById(R.id.btnClose)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        ((Button) root_view.findViewById(R.id.btnSave)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showQuestionDialog("Question","Are you sure you want to save this item?");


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
    private void showSpinnerItemDialog(int arrayObj) {

        String[]  array_values= getResources().getStringArray(arrayObj);

        spinnerItemType.setAdapter(new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_dropdown_item,array_values));

        spinnerItemType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                //      ((TextView) view).setTextSize(18);

                if(position==0){

                }else{
                    String value = parent.getItemAtPosition(position).toString();
                    txtType.setText(value);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

    }

    private void showSpinnerBrandDialog(int arrayObj) {

        String[]  array_values= getResources().getStringArray(arrayObj);


        spinnerBrand.setAdapter(new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_dropdown_item,array_values));

        spinnerBrand.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                //      ((TextView) view).setTextSize(18);

                if(position==0){

                }else{
                    String value = parent.getItemAtPosition(position).toString();
                    txtBrand.setText(value);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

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
        String brand =txtBrand.getText().toString().trim();
        String category =txtCategory.getText().toString().trim();
        String type =txtType.getText().toString().trim();
        String classification =txtClass.getText().toString().trim();
        String condition =txtCondition.getText().toString().trim();
        String delivery =txtDelivery.getText().toString().trim();
        String quantity =txtQuantity.getText().toString().trim();
        String price =txtPrice.getText().toString().trim();

        if (!TextUtils.isEmpty(name)
                && !TextUtils.isEmpty(name)
                && !TextUtils.isEmpty(brand)
                && !TextUtils.isEmpty(category)
                && !TextUtils.isEmpty(type)
                && !TextUtils.isEmpty(classification)
                && !TextUtils.isEmpty(condition)
                && !TextUtils.isEmpty(delivery)
                && !TextUtils.isEmpty(quantity)
                && !TextUtils.isEmpty(price))
        {

            Uri uri =mImageUri;
            /*
            if(withprofpic==false ){
                Toast.makeText(getActivity(), "Please add an item picture!", Toast.LENGTH_SHORT).show();
                Log.d("ProfileError:","Please add an item picture!");
                return;
            }
             */
            if (uri != null)  {
                setDialogProgress();
                dialogpmsg.setText("Updating your data...");
                dialogprogress.show();
                uploadProfpic(uri, name, brand, category, type, classification, condition, delivery, quantity, price);
            }

        }else{
            Toast.makeText(getActivity(), "Please complete all fields!", Toast.LENGTH_SHORT).show();
            Log.d("ProfileError:","Please complete all fields!");
        }
        if (mImageUri == null) {
            setDialogProgress();
            dialogpmsg.setText("Updating your data...");
            dialogprogress.show();
            saveProfileNoImg(name, brand, category, type, classification, condition, delivery, quantity, price);
            return;
        }
    }
    private void saveProfileNoImg(final String name,final String  brand,final String  category,final String  type,final String  classification,final String  condition,final String  delivery,final String  quantity,final String  price) {
        DatabaseReference root  = FirebaseDatabase.getInstance().getReference().child("items");
        Map<String, Object> map = new HashMap<String, Object>();
        root = root.child(itemkey);
        map.put("brand", brand);
        map.put("category", category);
        map.put("category1", classification);
        map.put("condition", condition);
        map.put("delivery", deliverydesc(delivery));
        map.put("maxqty", parseInt(quantity));
        map.put("modeofdelivery", deliveryMode(delivery));
        map.put("name", name);
        map.put("price", parseDouble(price));
        map.put("type", type);

        root.updateChildren(map);
        dialogprogress.dismiss();

        showDialogApproved("Success!",
                "Existing Item has been updated!");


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
    private void uploadProfpic(Uri uri,final String name,final String  brand,final String  category,final String  type,final String  classification,final String  condition,final String  delivery,final String  quantity,final String  price) {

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
                                saveProfile( name, brand, category, type, classification, condition, delivery, quantity, price, image);
                            }
                        });
                    }
                }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception param1Exception) {

                StringBuilder stringBuilder = new StringBuilder();
                stringBuilder.append("Item Picture Upload Failed ");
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
    private String deliverydesc(String delivery){
        String content="";
        if(delivery.equals("For Delivery")){
            content="Item is only for delivery.";
        }
        if(delivery.equals("For Pickup")){
            content = "The item must be picked up from the owner's address.";
        }
        if(delivery.equals("Both")){
            content = "Item can be picked up or delivered.";
        }
        return content;
    }
    private int parseInt(String number){
        int content=0;
        if(number!=null || number.equals("")) content= Integer.parseInt(number);
        return content;
    }
    private double parseDouble(String number){
        double content=0.0;
        if(number!=null || number.equals("")) content= Double.parseDouble(number);
        return content;
    }

    private void saveProfile(String name,String brand,String category,String type,String classification,String condition,String delivery,String quantity,String price, String image) {
        DatabaseReference root  = FirebaseDatabase.getInstance().getReference().child("items");
        Map<String, Object> map = new HashMap<String, Object>();
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        map.put("brand", brand);
        map.put("category", category);
        map.put("category1", classification);
        map.put("condition", condition);
        map.put("delivery", deliverydesc(delivery));
        map.put("img", image);
        map.put("maxqty", parseInt(quantity));
        map.put("modeofdelivery", delivery);
        map.put("name", name);
        map.put("ownerid", shopid);
        map.put("price", parseDouble(price));
        map.put("rating", 0.0);
        map.put("tot_rev", 0);
        map.put("type", type);

        root.updateChildren(map);
        dialogprogress.dismiss();

        showDialogApproved("Success!",
                "Existing item has been updated!");
    }
    private void showDialogApproved(String title, String msg) {
        final Dialog dialog = new Dialog(getActivity());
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
                dismiss();
            }
        });

        dialog.show();
        dialog.getWindow().setAttributes(lp);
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

    class DecimalDigitsInputFilter implements InputFilter {
        private Pattern mPattern;
        DecimalDigitsInputFilter(int digitsBeforeZero, int digitsAfterZero) {
            mPattern = Pattern.compile("[0-9]{0," + (digitsBeforeZero - 1) + "}+((\\.[0-9]{0," + (digitsAfterZero - 1) + "})?)||(\\.)?");
        }
        @Override
        public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
            Matcher matcher = mPattern.matcher(dest);
            if (!matcher.matches())
                return "";
            return null;
        }
    }

}