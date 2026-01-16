package com.example.capstone;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.capstone.utils.Tools;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.concurrent.TimeUnit;

import pl.droidsonroids.gif.GifImageView;

public class VerificationPhone extends AppCompatActivity {
    private AppCompatButton btnGoBack,btnContinue;
    private TextInputEditText txtPhone,txtCountrycode;

    private ProgressBar progressBar;
    private GifImageView gificon;
    private String fullname,email,password;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verification_phone);
        Tools.setSystemBarColor(this, R.color.grey_20);
        btnGoBack=(AppCompatButton) findViewById(R.id.btnGoBack);
        btnContinue=(AppCompatButton) findViewById(R.id.btnContinue);
        txtPhone=(TextInputEditText) findViewById(R.id.txtPhone);
        txtCountrycode=(TextInputEditText) findViewById(R.id.txtCountrycode);
        progressBar=(ProgressBar) findViewById(R.id.progressBar);
        gificon=(GifImageView) findViewById(R.id.gificon);
        initToolbar();
        getIntentData();




        btnGoBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String phone = txtPhone.getText().toString();
                String firstChar=phone.substring(0,1);
                if(txtPhone.getText().toString().trim().isEmpty()){
                    notifyUser("Enter your phone number.");
                //    Toast.makeText(getApplicationContext(), "Enter Mobile", Toast.LENGTH_SHORT).show();
                    return;
                }
                if(!(firstChar.equals("9"))){
                    notifyUser("The phone number must start with 9");
                    //    Toast.makeText(getApplicationContext(), "Enter Mobile", Toast.LENGTH_SHORT).show();
                    return;
                }
                if(phone.length()<10 ){
                    notifyUser("The phone number must be 10 digits");
                    //    Toast.makeText(getApplicationContext(), "Enter Mobile", Toast.LENGTH_SHORT).show();
                    return;
                }
                if(phone.length()>10 ){
                    notifyUser("The phone number must be 10 digits only");
                    //    Toast.makeText(getApplicationContext(), "Enter Mobile", Toast.LENGTH_SHORT).show();
                    return;
                }
              //  progressBar.setVisibility(View.VISIBLE);
                gificon.setVisibility(View.VISIBLE);
                btnContinue.setVisibility(View.INVISIBLE);
                checkForPhoneNumber(txtPhone.getText().toString());
               // verifyOTP(txtPhone.getText().toString());
                /*
                Intent intent = new Intent(VerificationPhone.this, VerificationCode.class);
                startActivity(intent);
                */
            }
        });
    }

    private void getIntentData() {
        try {

            fullname = getIntent().getExtras().getString("fullname");
            email = getIntent().getExtras().getString("email");
            password = getIntent().getExtras().getString("password");



        }catch(Exception e){
            notifyUser(e.getMessage());
        //    Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }


    }
    private void checkForPhoneNumber(String phone){
        gificon.setVisibility(View.VISIBLE);
        btnContinue.setVisibility(View.INVISIBLE);

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference();
        Query query = ref.child("Users").orderByChild("phone").equalTo("0"+phone);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if(dataSnapshot.exists()){
                    gificon.setVisibility(View.GONE);
                    btnContinue.setVisibility(View.VISIBLE);
                    notifyUser("Phone number is already associated with another account.");
                }

                else{
                    verifyOTP(phone);
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                gificon.setVisibility(View.GONE);
                btnContinue.setVisibility(View.VISIBLE);
                notifyUser(databaseError.getMessage());

            }
        });

    }
    private void verifyOTP(String phoneNumber) {
        PhoneAuthProvider.getInstance().verifyPhoneNumber(
                "+63"+phoneNumber,
                60,
                TimeUnit.SECONDS,
                VerificationPhone.this,
                new PhoneAuthProvider.OnVerificationStateChangedCallbacks(){
                    @Override
                    public void onVerificationCompleted(@NonNull PhoneAuthCredential phoneAuthCredential) {

                    }

                    @Override
                    public void onVerificationFailed(@NonNull FirebaseException e) {
                       // progressBar.setVisibility(View.GONE);
                        gificon.setVisibility(View.GONE);
                        btnContinue.setVisibility(View.VISIBLE);
                        notifyUser(e.getMessage());
                        Log.e("VerifyOtp","msg:"+e.getMessage());
                       // Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onCodeSent(@NonNull String verificationId, @NonNull PhoneAuthProvider.ForceResendingToken forceResendingToken) {
                        //progressBar.setVisibility(View.GONE);
                        Log.e("VerifyOtp","verification:"+verificationId);
                        gificon.setVisibility(View.GONE);
                        btnContinue.setVisibility(View.VISIBLE);
                        Intent intent = new Intent(getApplicationContext(), VerificationCode.class);
                       intent.putExtra("phoneNumber",phoneNumber);
                       intent.putExtra("email",email);
                       intent.putExtra("password",password);
                       intent.putExtra("fullname",fullname);
                       intent.putExtra("verificationId",verificationId);
                        startActivity(intent);
                    }
                }
        );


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
    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("verify");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Tools.setSystemBarColor(this, android.R.color.white);
        Tools.setSystemBarLight(this);
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        } else {
            Toast.makeText(getApplicationContext(), item.getTitle(), Toast.LENGTH_SHORT).show();
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}