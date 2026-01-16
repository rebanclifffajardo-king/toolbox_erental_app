package com.example.capstone;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.Spanned;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.braintreepayments.api.dropin.DropInRequest;
import com.example.capstone.fragment.FragmentDialogPaymentSuccess;
import com.example.capstone.fragment.FragmentFilterItem;
import com.example.capstone.fragment.FragmentTransferSuccess;
import com.example.capstone.fragment.FragmentVerifyOTP;
import com.example.capstone.model.FilterTool;
import com.example.capstone.myaccount.CheckWallet;
import com.example.capstone.myaccount.Wallet;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TransferMoney extends AppCompatActivity {
    private TextView txtAmountBal,txtStatus,txtaccname;
    AppCompatButton btnPay;
    Button btnPaypal;
    EditText txtAmount,txtAccountNum,txtAccountName;
    private Dialog dialogprogress;
    private TextView dialogpmsg;
    String payValue,t_accname,t_accnum,accnum,accname,accimg,phonenumber;
    double balance,payAmt;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    public static final int DIALOG_QUEST_CODE = 300;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transfer_money);
        txtStatus = findViewById(R.id.txtStatus);
        btnPay = findViewById(R.id.btnPay);
        btnPaypal = findViewById(R.id.btnPaypal);
        txtAmountBal = findViewById(R.id.txtAmountBal);
        txtAmount=findViewById(R.id.txtAmount);
        txtAccountNum=findViewById(R.id.txtAccountNum);
        txtAccountName=findViewById(R.id.txtAccountName);
        txtaccname=findViewById(R.id.txtaccname);
     //   txtAmount.setFilters(new InputFilter[]{new DecimalDigitsInputFilter(5, 2)});
        initToolbar();
        getIntentData();

        btnPay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                submitPayment();
            }
        });
        btnPaypal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(TransferMoney.this, TransferPaypal.class));
                finish();

            }
        });

    }

    private void submitPayment(){

          payValue=txtAmount.getText().toString();


          t_accname=txtAccountName.getText().toString();
          t_accnum=txtAccountNum.getText().toString();

        if(payValue.isEmpty()) {
            showErrorDialog("Error","Enter a valid amount for transfer");
            return;
        }
        if(t_accnum.isEmpty()) {
            showErrorDialog("Error","Enter a valid account number");
            return;
        }
       if(t_accname.isEmpty()) {
        showErrorDialog("Error","Enter a valid account name");
        return;
         }
        if(payAmt>balance || balance==0){
            showErrorDialog("Error","Insufficient Funds");
            return;
        }
        if(accnum.equals(t_accnum)) {

            showErrorDialog("Error","You cannot send to your own account!");
            return;
        }


        showQuestionDialog("Question", "Are you sure you want to transfer your wallet funds?");
    }
    private void verifypayment(){
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentVerifyOTP newFragment = new FragmentVerifyOTP(phonenumber);
        newFragment.setRequestCode(DIALOG_QUEST_CODE);
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        transaction.add(android.R.id.content, newFragment).addToBackStack(null).commit();
        newFragment.setOnCallbackResult(new FragmentVerifyOTP.CallbackResult() {
            @Override
            public void sendResult(int requestCode, Object obj) {
                if (requestCode == DIALOG_QUEST_CODE) {
                    displayDataResult((FilterTool) obj);
                }
            }
        });
    }
    private void displayDataResult(FilterTool selectedValues) {
        Log.i("VerifyOtp", "status: "+ String.valueOf( selectedValues.status));


    }
    private void checkAccExist() {

        Query root = FirebaseDatabase.getInstance().getReference().child("wallet").orderByChild("accnum").equalTo(t_accnum);
        root.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.getChildrenCount()>0) {
                    for (DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        String key = (String) childSnapShot.getKey();
                        String img = (String) childSnapShot.child("img").getValue();
                        String name = (String) childSnapShot.child("name").getValue();
                        String accnum = (String) childSnapShot.child("accnum").getValue();
                        double balance = parseDouble((Number) childSnapShot.child("balance").getValue());
                        if(!(name.equals(t_accname))) {
                            dialogprogress.dismiss();
                            showErrorDialog("Error","The account name is not associated to any account.");
                            return;
                        }

                        sendWalletUser(key,balance,img);

                    }
                }else{
                    dialogprogress.dismiss();
                    showErrorDialog("Error","The account number is not associated to any account.");
                    return;
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void sendWalletUser(String key,double userbalance,String img) {
        payAmt= Double.parseDouble(payValue);
        double total = payAmt + userbalance;
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("wallet").child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("balance", total);
        root.updateChildren(map);

        deductBalance(currentid);

        addWalletHistory(key,"Received");
        addWalletHistory(currentid,"Transfer");

        adminpaymentnotif(payAmt,currentid,accname,"Transfer");
        adminpaymentnotif(payAmt,key,t_accname,"Received");

        //to sender
        sendNotification(
                "You transferred a wallet amount to "+t_accname + " with account number: "+ t_accnum
                ,"Wallet Transfer"
                ,img
                ,currentid);
        //to receiver
        sendNotification(
                "You received a wallet amount from "+accname
                ,"Wallet Transfer"
                ,accimg
                ,key);

        dialogprogress.dismiss();
        showDialogPaymentSuccess(payAmt, t_accnum,t_accname,img);
    }
    private void deductBalance(String key) {
        payAmt= Double.parseDouble(payValue);
        double total = balance- payAmt;
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("wallet").child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("balance", total);
        root.updateChildren(map);
    }
    private void addWalletHistory(String key,String type) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("wallet_trans").child(key);
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("amount", payAmt);
        map.put("date", setCurrentDate());
        map.put("time", setCurrentTime());
        map.put("type", type);
        root.updateChildren(map);



    }
    private void adminpaymentnotif(double total,String userid,String accname,String type){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("payment_history");
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("name", accname);
        map.put("userid", userid);
        map.put("amount", total);
        map.put("date", setCurrentDate());
        map.put("time", setCurrentTime());
        map.put("type", type);
        root.updateChildren(map);

    }
    private void showDialogPaymentSuccess(double amount, String accnum,String accname,String accimg) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransferSuccess newFragment = new FragmentTransferSuccess(amount,accnum,accname,accimg);
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        transaction.add(android.R.id.content, newFragment).addToBackStack(null).commit();
    }
    private void sendNotification(String description,String title,String img,String id) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("notification").child(id);
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("date", setCurrentDate());
        map.put("description", description);
        map.put("img", img);
        map.put("time", setCurrentTime());
        map.put("title", title);
        root.updateChildren(map);
    }
    private void getIntentData() {

        accnum = getIntent().getExtras().getString("accnum");
        accname = getIntent().getExtras().getString("accname");
        accimg = getIntent().getExtras().getString("accimg");
        phonenumber = getIntent().getExtras().getString("phonenumber");
        balance = getIntent().getDoubleExtra("balance",0);
        txtAmountBal.setText("₱ "+String.valueOf(String.format("%.2f", balance)));
        txtStatus.setText(accnum);
        txtaccname.setText(accname);


    }

    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Transfer Wallet");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        //   Tools.setSystemBarColor(this);
        toolbar.getChildAt(0).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                finish();
            }
        });
    }

    public double parseDouble(Number number){
        double val =0;
        if(number!=null) val= number.doubleValue();
        return val;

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
                dialog.dismiss();
             //    verifypayment();

                dialog.dismiss();
                setDialogProgress();
                dialogpmsg.setText("Checking account...");
                dialogprogress.show();
                Log.d("TransferMoney", "t_accnum: "+ String.valueOf( t_accnum));
                checkAccExist();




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

    private String setCurrentDate() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);
        String toDay = (new StringBuilder().append(pad(month + 1)).append("/").append(pad(day)).append("/").append(year)).toString();
        return toDay;
    }
    private String setCurrentTime() {
        final Calendar c = Calendar.getInstance();
        int hour =  c.get(Calendar.HOUR_OF_DAY);
        int minute =  c.get(Calendar.MINUTE);
        String time=(new StringBuilder().append(convert2digits(convert12hr(hour))).append(":").append(convert2digits(minute))).append(" ").append(checkAMPM(hour)).toString();
        return time;
    }
    public int convert12hr(int hour) {
        return (hour > 12) ? (hour - 12) : ((hour == 0) ? 12 : hour);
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

    @Override
    public void onBackPressed() {
        finish();
    }
}