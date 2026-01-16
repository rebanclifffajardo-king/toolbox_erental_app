package com.example.capstone;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.capstone.utils.Tools;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;

import pl.droidsonroids.gif.GifImageView;


public class Login extends AppCompatActivity{
    private static final int LOCATION_REQUEST = 500;
    private View parent_view;
    private Dialog dialogprogress;
    private TextView dialogpmsg;
    private EditText txtUsername,txtPassword;
    private Button btnLogin;
    private ImageView imgLogo;
    private LinearLayout sign_up;
    private Button sign_up1,sign_up2;
    private ProgressDialog mProgress;

    private FirebaseAuth mAuth;
    private  FirebaseAuth.AuthStateListener firebaseAuthListener;

    private FirebaseAuth firebaseAuth;
    private FirebaseAuth.AuthStateListener authStateListener;

    private GifImageView gificon;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        parent_view = findViewById(R.id.parent_view);
        gificon=(GifImageView) findViewById(R.id.gificon);
        imgLogo=(ImageView) findViewById(R.id.imgLogo);
        mProgress=new ProgressDialog(this);
        txtUsername=(EditText) findViewById(R.id.txtUsername);
        txtPassword=(EditText) findViewById(R.id.txtPassword);
        btnLogin= (Button) findViewById(R.id.btnLogin);
        sign_up= (LinearLayout) findViewById(R.id.sign_up);
        sign_up1= (Button) findViewById(R.id.sign_up1);
        sign_up2= (Button) findViewById(R.id.sign_up2);
       // animateLogo();
        checkInternet();
        checkPermission();
        mAuth = FirebaseAuth.getInstance();

        firebaseAuthListener = new FirebaseAuth.AuthStateListener() {
            @Override
            public void onAuthStateChanged(@NonNull FirebaseAuth firebaseAuth) {
                FirebaseUser user  = FirebaseAuth.getInstance().getCurrentUser();
                if(user!=null){
                    Intent intent  = new Intent(Login.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }


            }
        };




        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                startLogin();

            }
        });

        sign_up.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent;
                intent = new Intent(Login.this, Register.class);
                startActivity(intent);

            }
        });
        sign_up1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent;
                intent = new Intent(Login.this, Register.class);
                startActivity(intent);

            }
        });
        sign_up2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent;
                intent = new Intent(Login.this, Register.class);
                startActivity(intent);

            }
        });
        Tools.setSystemBarColor(this);

    }


    private boolean isNetworkConnected() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        return cm.getActiveNetworkInfo() != null;
    }
    public boolean internetIsConnected() {
        try {
            String command = "ping -c 1 google.com";
            return (Runtime.getRuntime().exec(command).waitFor() == 0);
        } catch (Exception e) {
            return false;
        }
    }
    private void checkInternet(){
        if(isNetworkConnected()==false || internetIsConnected()==false)  showCustomDialogError( "No Internet",  "Please check your connection.");


    }
    private void checkPermission(){
        if (ActivityCompat.checkSelfPermission(Login.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(Login.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(Login.this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_REQUEST);
            return;
        }
        if (ActivityCompat.checkSelfPermission(Login.this,
                Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

    }
private void animateLogo(){
    RotateAnimation rotate = new RotateAnimation(0, 360, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
    rotate.setDuration(3000);
    rotate.setRepeatCount(Animation.INFINITE);
    rotate.setInterpolator(new LinearInterpolator());
    imgLogo.startAnimation(rotate);
}

    private void startLogin(){
            setDialogProgress();
            gificon.setVisibility(View.VISIBLE);
            btnLogin.setVisibility(View.INVISIBLE);

            final String email = txtUsername.getText().toString();
            final String password = txtPassword.getText().toString();
             checkInternet();

            if(!TextUtils.isEmpty(email) && !TextUtils.isEmpty(password)){
             //   dialogpmsg.setText("Logging in to your account...");
              //  dialogprogress.show();


                mAuth.signInWithEmailAndPassword(email,password)
                        .addOnCompleteListener(Login.this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        gificon.setVisibility(View.INVISIBLE);
                        btnLogin.setVisibility(View.VISIBLE);
                        if(task.isSuccessful()){

                           dialogpmsg.setText("Redirecting you to the dashboard...");
                            dialogprogress.show();

                           showCustomDialogRedirect();

                        }else{
                            dialogprogress.dismiss();
                        }
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        dialogprogress.dismiss();
                        gificon.setVisibility(View.INVISIBLE);
                        btnLogin.setVisibility(View.VISIBLE);

                        if (e instanceof FirebaseAuthInvalidCredentialsException) {
                            String errorCode = ((FirebaseAuthInvalidCredentialsException) e).getErrorCode();
                            if (errorCode.equals("ERROR_INVALID_EMAIL")) {
                                notifyUser("Invalid email/username");
                            } else if (errorCode.equals("ERROR_WRONG_PASSWORD")) {
                                notifyUser("Your password is wrong.");
                            } else {
                                notifyUser(e.getLocalizedMessage());
                            }

                        } else if (e instanceof FirebaseAuthInvalidUserException) {
                            String errorCode = ((FirebaseAuthInvalidUserException) e).getErrorCode();

                            if (errorCode.equals("ERROR_USER_NOT_FOUND")) {
                                notifyUser("No matching account found");
                            } else if (errorCode.equals("ERROR_USER_DISABLED")) {
                                notifyUser("User account has been disabled");
                            } else {
                                notifyUser(e.getLocalizedMessage());
                            }
                            dialogprogress.dismiss();
                        }
                    }
                });
            }else{
                gificon.setVisibility(View.INVISIBLE);
                btnLogin.setVisibility(View.VISIBLE);
                notifyUser("Please complete the field/s");

            }

        }

    private void notifyUser(String msg){
        showCustomDialogError( "Error",  msg);

    }


    private void showCustomDialogRedirect() {
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
            //    dialogprogress.dismiss();
                Intent intent;
                intent = new Intent(Login.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        }, 3000);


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