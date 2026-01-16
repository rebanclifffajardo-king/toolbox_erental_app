package com.example.capstone;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatCheckBox;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.text.Spanned;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

import pl.droidsonroids.gif.GifImageView;

public class Register extends AppCompatActivity {
    private Button btnNext;
    private AppCompatCheckBox chkPolicy;
    private EditText txtPassword,txtEmail,txtFullname;
    private FirebaseAuth firebaseAuth;
    private GifImageView gificon;
    private ImageView imgLogo;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        btnNext=(Button) findViewById(R.id.btnNext);
        imgLogo=(ImageView) findViewById(R.id.imgLogo);
        chkPolicy=(AppCompatCheckBox) findViewById(R.id.chkPolicy);
        txtPassword=(EditText) findViewById(R.id.txtPassword);
        gificon=(GifImageView) findViewById(R.id.gificon);
        txtEmail= (EditText) findViewById(R.id.txtEmail);
        txtFullname= (EditText) findViewById(R.id.txtFullname);
      //  animateLogo();
        firebaseAuth = FirebaseAuth.getInstance();

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = txtEmail.getText().toString();
                String password = txtPassword.getText().toString();
                String fullname = txtFullname.getText().toString();
                if(TextUtils.isEmpty(email)
                        || TextUtils.isEmpty(password)
                        || TextUtils.isEmpty(fullname)
                ){
                    notifyUser("Please complete the field/s");
                //    Toast.makeText(getApplicationContext(), "Please complete the field/s", Toast.LENGTH_SHORT).show();
                    return;

                }
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    notifyUser("You entered an invalid email address.");
               //     Toast.makeText(Register.this, "You entered an invalid email address.", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!chkPolicy.isChecked()) {
                    notifyUser("You need to agree to the Privacy Policy and Terms of Use.");
                 //   Toast.makeText(Register.this, "Please check the Privacy Policy and Terms of Use", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (password.length() < 6) {
                    notifyUser("Password must be atleast 6 characters.");
                   // Toast.makeText(Register.this, "Password must be atleast 6 characters.", Toast.LENGTH_SHORT).show();
                    return;
                }
                checkAccountExist( email, password, fullname);
               // createUser(email, password, fullname);



            }
        });

        chkPolicy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(((CompoundButton) view).isChecked()){
                    getPolicy();
                } else {

                }
            }
        });



    }

    private void animateLogo(){
        RotateAnimation rotate = new RotateAnimation(0, 360, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        rotate.setDuration(3000);
        rotate.setRepeatCount(Animation.INFINITE);
        rotate.setInterpolator(new LinearInterpolator());
        imgLogo.startAnimation(rotate);
    }
    private void getPolicy(){
        showTermServicesDialog();
    }
    private void showTermServicesDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.dialog_term_of_services);
        dialog.setCancelable(true);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.MATCH_PARENT;



        ((Button) dialog.findViewById(R.id.bt_accept)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

             //   Toast.makeText(getApplicationContext(), "Button Accept Clicked", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        });

        ((Button) dialog.findViewById(R.id.bt_decline)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                chkPolicy.setChecked(false); //to check
             //   Toast.makeText(getApplicationContext(), "Button Decline Clicked", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        });

        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }


    private void checkAccountExist(String email,String password,String fullname){
        gificon.setVisibility(View.VISIBLE);
        btnNext.setVisibility(View.INVISIBLE);

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference();
        Query query = ref.child("Users").orderByChild("email").equalTo(email);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    gificon.setVisibility(View.GONE);
                    btnNext.setVisibility(View.VISIBLE);
                    notifyUser("This email is already associated with another account.");
                }

                else{
                    gificon.setVisibility(View.INVISIBLE);
                    btnNext.setVisibility(View.VISIBLE);
                    Intent intent = new Intent(Register.this,VerificationPhone.class);
                    intent.putExtra("fullname",fullname);
                    intent.putExtra("email",email);
                    intent.putExtra("password",password);
                    startActivity(intent);
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                gificon.setVisibility(View.GONE);
                btnNext.setVisibility(View.VISIBLE);
                notifyUser(databaseError.getMessage());

            }
        });

    }


    private void notifyUser(String msg){
      //  createErrorDialog( "Error",  msg);
        showCustomDialogError( "Error",  msg);
    }
    private void showCustomDialogError(String title, String msg) {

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

        ((AppCompatButton) dialog.findViewById(R.id.bt_close)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }
    @Override
    public void onBackPressed() {
        finish();
    }
}