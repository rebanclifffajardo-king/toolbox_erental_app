package com.example.capstone;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.capstone.utils.Tools;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class VerificationCode extends AppCompatActivity {
    private AppCompatButton btnGoBack,btnVerify;
    private TextInputEditText txtnum1,txtnum2,txtnum3,txtnum4,txtnum5,txtnum6;
    private String  verificationId,phoneNumber,fullname,email,password;
    private Dialog dialogprogress;
    private TextView dialogpmsg;
    private FirebaseAuth firebaseAuth;
    private  FirebaseAuth.AuthStateListener firebaseAuthListener;
    private TextView tv_coundown;
    private CountDownTimer countDownTimer;
    private LinearLayout resendotplayout;
    private TextView txtresendOtp1,txtresendOtp2;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verification_code);
        initToolbar();
        getIntentData();

        firebaseAuth = FirebaseAuth.getInstance();


        resendotplayout=(LinearLayout) findViewById(R.id.resendotplayout);
        txtresendOtp2=(TextView) findViewById(R.id.txtresendOtp2);
        txtresendOtp1=(TextView) findViewById(R.id.txtresendOtp1);
        btnGoBack=(AppCompatButton) findViewById(R.id.btnGoBack);
        btnVerify=(AppCompatButton) findViewById(R.id.btnVerify);
        txtnum1=(TextInputEditText) findViewById(R.id.txtnum1);
        txtnum2=(TextInputEditText) findViewById(R.id.txtnum2);
        txtnum3=(TextInputEditText) findViewById(R.id.txtnum3);
        txtnum4=(TextInputEditText) findViewById(R.id.txtnum4);
        txtnum5=(TextInputEditText) findViewById(R.id.txtnum5);
        txtnum6=(TextInputEditText) findViewById(R.id.txtnum6);
        setOTPInputs();
        tv_coundown = (TextView) findViewById(R.id.tv_coundown);
        countDownTimer();



        setDialogProgress();


        txtresendOtp2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                verifyOTP(phoneNumber);
            }
        });
        txtresendOtp1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                verifyOTP(phoneNumber);
            }
        });

        btnGoBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnVerify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(txtnum1.getText().toString().trim().isEmpty()
                        || txtnum2.getText().toString().trim().isEmpty()
                        || txtnum3.getText().toString().trim().isEmpty()
                        || txtnum4.getText().toString().trim().isEmpty()
                        || txtnum5.getText().toString().trim().isEmpty()
                        || txtnum6.getText().toString().trim().isEmpty()
                ){
                    notifyUser("Please enter valid code");
                   // Toast.makeText(getApplicationContext(), "Please enter valid code", Toast.LENGTH_SHORT).show();
                    return;

                }

                String code = combineVerificationCode();
                if(verificationId!=null){
                    dialogpmsg.setText("Validating the code you entered...");
                    dialogprogress.show();
                    createUser( email, password, fullname,code);

                }



            }
        });

    }

    private void countDownTimer() {
        countDownTimer = new CountDownTimer(1000 * 60 * 2, 1000) {
            @Override
            public void onTick(long l) {
                String text = String.format(Locale.getDefault(), "%02d:%02d",
                        TimeUnit.MILLISECONDS.toMinutes(l) % 60,
                        TimeUnit.MILLISECONDS.toSeconds(l) % 60);
                tv_coundown.setText(text);
            }

            @Override
            public void onFinish() {
                tv_coundown.setText("00:00");
                resendotplayout.setVisibility(View.VISIBLE);
            }
        };
        countDownTimer.start();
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

    private void verifyOTP(String phoneNumber) {
        PhoneAuthProvider.getInstance().verifyPhoneNumber(
                "+63"+phoneNumber,
                60,
                TimeUnit.SECONDS,
                VerificationCode.this,
                new PhoneAuthProvider.OnVerificationStateChangedCallbacks(){
                    @Override
                    public void onVerificationCompleted(@NonNull PhoneAuthCredential phoneAuthCredential) {

                    }

                    @Override
                    public void onVerificationFailed(@NonNull FirebaseException e) {
                        notifyUser(e.getMessage());

                    }

                    @Override
                    public void onCodeSent(@NonNull String verificationId_, @NonNull PhoneAuthProvider.ForceResendingToken forceResendingToken) {
                        //progressBar.setVisibility(View.GONE);
                        resendotplayout.setVisibility(View.INVISIBLE);
                        verificationId = verificationId_;
                        countDownTimer();

                    }
                }
        );


    }
    private void createUser(String email,String password,String fullname,String code){

        firebaseAuth.createUserWithEmailAndPassword(email,password).addOnSuccessListener(new OnSuccessListener<AuthResult>() {
            @Override
            public void onSuccess(AuthResult authResult) {

                String user_id = firebaseAuth.getCurrentUser().getUid();
                saveAccountDB(user_id,email,fullname,password);
                PhoneAuthCredential phoneAuthCredential = PhoneAuthProvider.getCredential(verificationId, code);
                verifyAuthentication(phoneAuthCredential);

            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {

                Log.e("firebaseAuth:",e.getMessage());
                notifyUser(e.getMessage());

            }
        });
    }
    private void saveAccountDB(String user_id,String email,String fullname,String password){

        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Users");
        DatabaseReference message_root = root.child(user_id);
        Map<String,Object> map = new HashMap<String,Object>();
        map.put("email",email);
        map.put("name",fullname);
        map.put("password",password);
        message_root.updateChildren(map);

    }
    private void updatePhoneAccountDB(String user_id,String phone){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("Users");
        DatabaseReference message_root = root.child(user_id);
        Map<String,Object> map = new HashMap<String,Object>();
        map.put("phone","0"+phone);
        message_root.updateChildren(map);

    }
    public void verifyAuthentication(PhoneAuthCredential credential){

        firebaseAuth.getCurrentUser().linkWithCredential(credential)
                .addOnSuccessListener(new OnSuccessListener<AuthResult>() {
            @Override
            public void onSuccess(AuthResult authResult) {
                String user_id = firebaseAuth.getCurrentUser().getUid();
                updatePhoneAccountDB( user_id, phoneNumber);
                dialogprogress.dismiss();
                showCustomDialogSuccess("Account Verified!", "You successfully created an account");
               // Toast.makeText(VerificationCode.this, "Acccount Created and Linked.", Toast.LENGTH_SHORT).show();
                // send to dashboard.
            }

        })
        .addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                dialogprogress.dismiss();
                notifyUser(e.getLocalizedMessage());
            }
        });

    }

    private String combineVerificationCode(){
        String code="";
        String code1= txtnum1.getText().toString();
        String code2= txtnum2.getText().toString();
        String code3= txtnum3.getText().toString();
        String code4= txtnum4.getText().toString();
        String code5= txtnum5.getText().toString();
        String code6= txtnum6.getText().toString();
        code = code1+code2+code3+code4+code5+code6;

        return code;
    }



    private void getIntentData() {
        try {

            phoneNumber = getIntent().getExtras().getString("phoneNumber");
            email = getIntent().getExtras().getString("email");
            password = getIntent().getExtras().getString("password");
            fullname = getIntent().getExtras().getString("fullname");
            verificationId = getIntent().getExtras().getString("verificationId");


        }catch(Exception e){
            notifyUser(e.getMessage());

        }


    }

    private void setOTPInputs() {
        txtnum1.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            if(!s.toString().trim().isEmpty()){
                txtnum2.requestFocus();
            }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        txtnum2.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(!s.toString().trim().isEmpty()){
                    txtnum3.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        txtnum3.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(!s.toString().trim().isEmpty()){
                    txtnum4.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        txtnum4.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(!s.toString().trim().isEmpty()){
                    txtnum5.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        txtnum5.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(!s.toString().trim().isEmpty()){
                    txtnum6.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

    }
    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("verify");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Tools.setSystemBarColor(this, android.R.color.white);
        Tools.setSystemBarLight(this);
    }
    private void notifyUser(String msg){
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
    private void showCustomDialogSuccess(String title, String msg) {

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

        ((AppCompatButton) dialog.findViewById(R.id.bt_close)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent;
                intent = new Intent(VerificationCode.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        dialog.show();
        dialog.getWindow().setAttributes(lp);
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