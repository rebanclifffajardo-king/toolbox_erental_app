package com.example.capstone.myaccount;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.Spanned;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.braintreepayments.api.dropin.DropInActivity;
import com.braintreepayments.api.dropin.DropInRequest;
import com.braintreepayments.api.dropin.DropInResult;
import com.braintreepayments.api.interfaces.HttpResponseCallback;
import com.braintreepayments.api.internal.HttpClient;
import com.braintreepayments.api.models.PaymentMethodNonce;
import com.example.capstone.R;
import com.example.capstone.fragment.FragmentDialogPaymentSuccess;
import com.example.capstone.fragment.FragmentTopupSuccess;
import com.example.capstone.service.MyQuery;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CheckWallet extends AppCompatActivity {
    private static final int REQUEST_CODE = 1234;
    private String paymenttype;
    private MyQuery myQuery = new MyQuery();
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
   // final String API_GET_TOKEN="http://10.0.2.2/braintree/main.php";
    final String API_GET_TOKEN="https://toolboxerentalapp.herokuapp.com/main.php";
  //  final String API_CHECKOUT="http://10.0.2.2/braintree/checkout.php";
    final String API_CHECKOUT="https://toolboxerentalapp.herokuapp.com/checkout.php";

    String token,amount,accname;
    HashMap<String,String> paramsHash;
    AppCompatButton btnPay;
    AppCompatEditText txtAmount;
    LinearLayout group_payment;
    ProgressDialog paydialog;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_check_wallet);
        txtAmount=findViewById(R.id.txtAmount);
      //  txtAmount.setFilters(new InputFilter[]{new DecimalDigitsInputFilter(5, 2)});
        btnPay=findViewById(R.id.btnPay);
        group_payment=(LinearLayout)findViewById(R.id.group_payment);
        paydialog=new ProgressDialog(CheckWallet.this,android.R.style.Theme_DeviceDefault_Light_Dialog);
        paydialog.setCancelable(false);
        paydialog.setMessage("Processing Payment, Please Wait");
        accname = getIntent().getExtras().getString("accname");
        initToolbar();
        new CheckWallet.getToken().execute();

        btnPay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                submitPayment();
            }
        });
    }
    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Top-Up Wallet");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        //   Tools.setSystemBarColor(this);
        toolbar.getChildAt(0).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                finish();
            }
        });
    }
    private void submitPayment(){
        String payValue=txtAmount.getText().toString();
        if(!payValue.isEmpty())
        {
            DropInRequest dropInRequest=new DropInRequest().clientToken(token.trim());
            startActivityForResult(dropInRequest.getIntent(this),REQUEST_CODE);

        }
        else
            showErrorDialog("Error","Enter a valid amount for payment");
         //   Toast.makeText(this, "Enter a valid amount for payment", Toast.LENGTH_SHORT).show();

    }
    private class getToken extends AsyncTask {
        ProgressDialog mDailog;

        @Override
        protected Object doInBackground(Object[] objects) {
            HttpClient client=new HttpClient();
            client.get(API_GET_TOKEN, new HttpResponseCallback() {
                @Override
                public void success(final String responseBody) {
                    mDailog.dismiss();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            group_payment.setVisibility(View.VISIBLE);
                            token=responseBody;
                            Log.d("WalletStatus","mytoken:"+token);
                        }
                    });
                }

                @Override
                public void failure(Exception exception) {
                    mDailog.dismiss();
                    Log.d("Response",exception.toString());
                }
            });
            return null;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            mDailog=new ProgressDialog(CheckWallet.this,android.R.style.Theme_DeviceDefault_Light_Dialog);
            mDailog.setCancelable(false);
            mDailog.setMessage("Loading Wallet, Please Wait");
            mDailog.show();
        }

        @Override
        protected void onPostExecute(Object o){
            super.onPostExecute(o);
        }
    }
    private void showDialogPaymentSuccess() {
        Double amount = Double.parseDouble(txtAmount.getText().toString());
        FragmentManager fragmentManager = getSupportFragmentManager();
       // FragmentTopupSuccess newFragment = new FragmentTopupSuccess(sellerpic,date,time,sellername,address,deliverytype,paymenttype,totalamount);
        FragmentTopupSuccess newFragment = new FragmentTopupSuccess(amount,paymenttype);
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        transaction.add(android.R.id.content, newFragment).addToBackStack(null).commit();

        getWalletBalance(amount);
        updateWalletTrans(amount);
        adminpaymentnotif(amount,currentid,accname,"Top-up");
    }
    private void getWalletBalance(Double amount){
        DatabaseReference rootmembers = FirebaseDatabase.getInstance().getReference().child("wallet").child(currentid);
        rootmembers.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                Double balance = myQuery.parseDouble((Number)  dataSnapshot.child("balance").getValue());
                updateWallet(balance,amount);

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void updateWallet(Double walletbalance,Double amount){
        double balance = walletbalance + amount;
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("wallet");
        root = root.child(currentid);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("balance", balance);
        map.put("date", myQuery.setCurrentDate());
        root.updateChildren(map);

    }
    private void updateWalletTrans(Double amount){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("wallet_trans").child(currentid);
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("amount", amount);
        map.put("date", myQuery.setCurrentDate());
        map.put("time", myQuery.setCurrentTime());
        map.put("type", "Top-up");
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
        map.put("date", myQuery.setCurrentDate());
        map.put("time", myQuery.setCurrentTime());
        map.put("type", type);
        root.updateChildren(map);

    }
    private void sendPayments(){
        RequestQueue queue= Volley.newRequestQueue(CheckWallet.this);
        StringRequest stringRequest=new StringRequest(Request.Method.POST, API_CHECKOUT,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        if(response.toString().contains("Successful")){
                            //Toast.makeText(CheckWallet.this, "Payment Success", Toast.LENGTH_SHORT).show();
                            Log.d("WalletStatus","Payment Success");
                            Log.d("WalletStatus","response: "+response);
                            showDialogPaymentSuccess();
                            paydialog.dismiss();
                        }
                        else {
                            //Toast.makeText(CheckWallet.this, "Payment Failed", Toast.LENGTH_SHORT).show();
                            Log.d("WalletStatus","Payment Failed, Please Try Again");
                            showErrorDialog("Payment Failed!", "There is something wrong with your selected payment method. Please try again.");
                            paydialog.dismiss();
                        }
                        Log.d("WalletStatus","Response:"+response);
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d("WalletStatus",error.toString());
                paydialog.dismiss();
            }
        }){
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                if(paramsHash==null)
                    return null;
                Map<String,String> params=new HashMap<>();
                for(String key:paramsHash.keySet())
                {
                    params.put(key,paramsHash.get(key));
                }
                return params;
            }

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String,String> params=new HashMap<>();
                params.put("Content-type","application/x-www-form-urlencoded");
                return params;
            }
        };
        RetryPolicy mRetryPolicy=new DefaultRetryPolicy(0,DefaultRetryPolicy.DEFAULT_MAX_RETRIES,DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
        stringRequest.setRetryPolicy(mRetryPolicy);
        queue.add(stringRequest);
    }





    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
          super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                DropInResult result = data.getParcelableExtra(DropInResult.EXTRA_DROP_IN_RESULT);
                PaymentMethodNonce nonce = result.getPaymentMethodNonce();
                    paymenttype=  result.getPaymentMethodType().toString();


                String strNounce = nonce.getNonce();
                if (!txtAmount.getText().toString().isEmpty()) {
                    amount = txtAmount.getText().toString();
                    paramsHash = new HashMap<>();
                    paramsHash.put("amount", amount);
                    paramsHash.put("nonce", strNounce);

                    Log.d("WalletStatus","strNounce: "+strNounce);
                    Log.d("WalletStatus","nonce: "+nonce);
                    Log.d("WalletStatus","paymenttype: "+paymenttype);


                    paydialog.show();
                    sendPayments();
                } else {
                    showErrorDialog("Error", "Please enter a valid amount!");
                 //   Toast.makeText(this, "Please enter a valid amount", Toast.LENGTH_SHORT).show();
                }
            } else if (resultCode == RESULT_CANCELED) {
                showErrorDialog("Error", "User canceled!");
              //  Toast.makeText(this, "User canceled", Toast.LENGTH_SHORT).show();
            } else {
                Exception error = (Exception) data.getSerializableExtra(DropInActivity.EXTRA_ERROR);
                Log.d("WalletStatus", error.toString());
            }
        }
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
    @Override
    public void onBackPressed() {
        finish();
    }
}