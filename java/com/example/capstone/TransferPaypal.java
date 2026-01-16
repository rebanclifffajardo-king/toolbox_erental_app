package com.example.capstone;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatRatingBar;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.app.Dialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.capstone.fragment.FragmentPaypalSuccess;
import com.example.capstone.fragment.FragmentTransferSuccess;
import com.example.capstone.utils.Tools;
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

public class TransferPaypal extends AppCompatActivity {
    private TextView txtAmountBal,txtStatus,txtaccname;
    AppCompatButton btnPay;
    EditText txtAmount,txtAccountNum;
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
        setContentView(R.layout.activity_transfer_paypal);
        txtStatus = findViewById(R.id.txtStatus);
        btnPay = findViewById(R.id.btnPay);
        txtAmountBal = findViewById(R.id.txtAmountBal);
        txtAmount=findViewById(R.id.txtAmount);
        txtAccountNum=findViewById(R.id.txtAccountNum);
        txtaccname=findViewById(R.id.txtaccname);
        initToolbar();
        btnPay.setVisibility(View.GONE);
        getWalletData(currentid);


    }

    private void getWalletData(String id){
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("wallet").orderByKey().equalTo(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                     balance = parseDouble((Number)  childSnapShot.child("balance").getValue());
                     accnum= (String) childSnapShot.child("accnum").getValue();
                     accname= (String) childSnapShot.child("name").getValue();
                     accimg= (String) childSnapShot.child("img").getValue();

                    txtAmountBal.setText("₱ "+String.valueOf(String.format("%.2f", balance)));
                    txtStatus.setText(accnum);
                    txtaccname.setText(accname);
                    btnPay.setVisibility(View.VISIBLE);
                    btnPay.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            submitPayment();
                        }
                    });
                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void showPasswordDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.dialog_password);
        dialog.setCancelable(true);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

        EditText txtPassword= ((EditText) dialog.findViewById(R.id.txtPassword));
        AppCompatButton btnConfirm=  ((AppCompatButton) dialog.findViewById(R.id.btnConfirm));
        ImageButton bt_close=  ((ImageButton) dialog.findViewById(R.id.bt_close));



        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String password = txtPassword.getText().toString();
                if(password.isEmpty()){
                    showErrorDialog("Error","Enter your password");
                    return;
                }
                setDialogProgress();
                dialogpmsg.setText("Processing your request...");
                dialogprogress.show();
                checkPassword(password,dialog);



            }
        });

        bt_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();

            }
        });


        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }
    private void checkPassword(String upassword,Dialog dialog){
        Query root = FirebaseDatabase.getInstance().getReference().child("Users").orderByKey().equalTo(currentid);
        root.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.getChildrenCount()>0) {
                    for (DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

                        String password = (String) childSnapShot.child("password").getValue();
                        if(upassword.equals(password)){
                            checkAccExist(dialog);
                        }else{
                            dialogprogress.dismiss();
                            showErrorDialog("Error","Invalid password");
                            return;
                        }

                    }
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void submitPayment(){

        payValue=txtAmount.getText().toString();
        t_accnum=txtAccountNum.getText().toString();

        if(payValue.isEmpty()) {
            showErrorDialog("Error","Enter a valid amount for transfer");
            return;
        }
        if(t_accnum.isEmpty()) {
            showErrorDialog("Error","Enter a valid paypal account");
            return;
        }

        if(payAmt>balance || balance==0){
            showErrorDialog("Error","Insufficient Funds");
            return;
        }



        showQuestionDialog("Question", "Are you sure you want to transfer your funds to your paypal account?");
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


                Log.d("TransferMoney", "t_accnum: "+ String.valueOf( t_accnum));
                showPasswordDialog();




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
    private void checkAccExist(Dialog dialog) {

        Query root = FirebaseDatabase.getInstance().getReference().child("wallet").orderByKey().equalTo(currentid);
        root.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(dataSnapshot.getChildrenCount()>0) {
                    for (DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        String key = (String) childSnapShot.getKey();
                       // String img = (String) childSnapShot.child("img").getValue();
                       String name = (String) childSnapShot.child("name").getValue();
                        double balance = parseDouble((Number) childSnapShot.child("balance").getValue());

                        //for paypal img
                        String img ="https://firebasestorage.googleapis.com/v0/b/toolboxrentalapp.appspot.com/o/ic_paypal.png?alt=media&token=ecf332e0-0a97-4d52-8b9c-03c1c5c1707a";
                        sendRequest(name,img,balance,dialog);

                    }
                }else{
                    showErrorDialog("Error","Wallet Account not found.");
                    return;
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    public double parseDouble(Number number){
        double val =0;
        if(number!=null) val= number.doubleValue();
        return val;

    }
    private void deductBalance(String key, double newbal) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("wallet").child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("balance", newbal);
        root.updateChildren(map);
    }
    private void sendRequest(String name,String img, double userbalance,Dialog dialog) {
        payAmt= Double.parseDouble(payValue);
        double newbal = userbalance - payAmt;
        deductBalance(currentid,newbal);

        addWalletHistory(currentid,"Transfer");
        adminpaymentnotif(payAmt,currentid,accname,t_accnum,"Transfer");



        //to sender
        sendNotification(
                "You transferred your funds  to your paypal account: "+ t_accnum
                ,"Fund Transfer"
                ,img
                ,currentid);


        dialogprogress.dismiss();
        dialog.dismiss();
        showDialogPaymentSuccess(payAmt, t_accnum,t_accname,img);
    }
    private void showDialogPaymentSuccess(double amount, String accnum,String accname,String accimg) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentPaypalSuccess newFragment = new FragmentPaypalSuccess(amount,accnum,accname);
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
    private void adminpaymentnotif(double total,String userid,String accname,String paypal,String type){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("withdraw_request");
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("name", accname);
        map.put("paypal", paypal);
        map.put("userid", userid);
        map.put("amount", total);
        map.put("date", setCurrentDate());
        map.put("time", setCurrentTime());
        map.put("type", type);
        map.put("status", "pending");
        root.updateChildren(map);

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

    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Transfer to Paypal");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        //   Tools.setSystemBarColor(this);
        toolbar.getChildAt(0).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                finish();
            }
        });
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}