package com.example.capstone.fragment;

import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.capstone.R;
import com.example.capstone.VerificationCode;
import com.example.capstone.model.FilterTool;
import com.example.capstone.utils.Tools;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.Locale;
import java.util.concurrent.TimeUnit;


public class FragmentVerifyOTP extends DialogFragment {
    private View root_view;
    public CallbackResult callbackResult;
    private int request_code = 0;
    private AppCompatButton btnGoBack,btnVerify;
    private TextInputEditText txtnum1,txtnum2,txtnum3,txtnum4,txtnum5,txtnum6;
    private String  verificationId,phoneNumber,fullname,email,password,sentcode;
    private Dialog dialogprogress;
    private TextView dialogpmsg;
    private TextView tv_coundown;
    private CountDownTimer countDownTimer;
    private LinearLayout resendotplayout;
    private TextView txtresendOtp1,txtresendOtp2;
    private FirebaseAuth firebaseAuth;
    private  FirebaseAuth.AuthStateListener firebaseAuthListener;


    public FragmentVerifyOTP(String phoneNumber) {
        firebaseAuth = FirebaseAuth.getInstance();
        this.phoneNumber = phoneNumber;
        Log.e("VerifyOtp","phoneNumber ->"+phoneNumber);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        root_view= inflater.inflate(R.layout.fragment_verify_o_t_p, container, false);
        resendotplayout=(LinearLayout) root_view.findViewById(R.id.resendotplayout);
        txtresendOtp2=(TextView) root_view.findViewById(R.id.txtresendOtp2);
        txtresendOtp1=(TextView) root_view.findViewById(R.id.txtresendOtp1);
        btnGoBack=(AppCompatButton) root_view.findViewById(R.id.btnGoBack);
        btnVerify=(AppCompatButton) root_view.findViewById(R.id.btnVerify);
        txtnum1=(TextInputEditText) root_view.findViewById(R.id.txtnum1);
        txtnum2=(TextInputEditText) root_view.findViewById(R.id.txtnum2);
        txtnum3=(TextInputEditText) root_view.findViewById(R.id.txtnum3);
        txtnum4=(TextInputEditText) root_view.findViewById(R.id.txtnum4);
        txtnum5=(TextInputEditText) root_view.findViewById(R.id.txtnum5);
        txtnum6=(TextInputEditText) root_view.findViewById(R.id.txtnum6);

        verifyOTP(phoneNumber);

        setOTPInputs();
        tv_coundown = (TextView) root_view.findViewById(R.id.tv_coundown);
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
                dismiss();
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
                Log.e("VerifyOtp","code ->"+code);
                Log.e("VerifyOtp","verificationId ->"+verificationId);
                if(verificationId!=null){
                    if(code.equals(sentcode)){
                        sendDataResult("true");
                    }else{
                        notifyUser("Invalid code! Please try again!");
                    }
                  //  dialogpmsg.setText("Validating the code you entered...");
                 //   dialogprogress.show();
                 //   Log.e("VerifyOtp","verificationId ->"+verificationId);
                    //Log.e("VerifyOtp","code ->"+code);
                    /*
                    PhoneAuthCredential phoneAuthCredential = PhoneAuthProvider.getCredential(verificationId, code);
                    FirebaseAuth.getInstance().signInWithCredential(phoneAuthCredential)
                            .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                                @Override
                                public void onComplete(@NonNull Task<AuthResult> task) {
                                    if(task.isSuccessful()){
                                      //  sendDataResult("true");
                                        notifyUser("Correct Code!");

                                    }else{
                                        notifyUser("Invalid code! Please try again!");
                                    }
                                }
                            });

                     */


                }



            }
        });







        return root_view;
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
    private void verifyOTP(String phoneNumber) {
        PhoneAuthProvider.getInstance().verifyPhoneNumber(
                "+63"+phoneNumber,
                60,
                TimeUnit.SECONDS,
                getActivity(),
                new PhoneAuthProvider.OnVerificationStateChangedCallbacks(){
                    @Override
                    public void onVerificationCompleted(@NonNull PhoneAuthCredential phoneAuthCredential) {
                        sentcode =phoneAuthCredential.getSmsCode();

                         Log.e("VerifyOtp","sentcode ->"+sentcode);
                    }

                    @Override
                    public void onVerificationFailed(@NonNull FirebaseException e) {
                        notifyUser(e.getMessage());

                    }

                    @Override
                    public void onCodeSent(@NonNull String verificationId_, @NonNull PhoneAuthProvider.ForceResendingToken forceResendingToken) {
                        //progressBar.setVisibility(View.GONE);
                        Log.e("VerifyOtp","verificationId ->"+verificationId);
                        resendotplayout.setVisibility(View.INVISIBLE);
                        verificationId = verificationId_;
                        countDownTimer();

                    }
                }
        );


    }
    private void notifyUser(String msg){
        showCustomDialogError( "Error",  msg);
    }
    private void showCustomDialogError(String title, String msg) {

        final Dialog dialog = new Dialog(getActivity());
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








    private void sendDataResult(String status) {
        FilterTool selectedvalues = new FilterTool();
         selectedvalues.status = status;


        if (callbackResult != null) {
        callbackResult.sendResult(request_code, selectedvalues);
        }
    }


    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        return dialog;
    }
    public void setOnCallbackResult(final CallbackResult callbackResult) {
        this.callbackResult = callbackResult;
    }

    public void setRequestCode(int request_code) {
        this.request_code = request_code;
    }

    public interface CallbackResult {
        void sendResult(int requestCode, Object obj);
    }
}