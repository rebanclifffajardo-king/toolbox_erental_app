package com.example.capstone;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.capstone.adapter.AdapterOrderList;
import com.example.capstone.fragment.FragmentDialogPaymentSuccess;
import com.example.capstone.model.OrderList;
import com.example.capstone.myaccount.Wallet;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.droidsonroids.gif.GifImageView;

public class ToolItemCheckout extends AppCompatActivity {
    private RecyclerView recyclerItem;
    private AdapterOrderList mAdapter;
    private LinearLayout lyt_progress;
    private GifImageView gificon;
    private View parent_view,lnPickup,lnDeliver,lnEwallet,lnCod;

    public AppCompatCheckBox cbx_cod,cbx_wallet;
    public static AppCompatCheckBox cbx_pickup,cbx_deliver;
    private AppCompatButton btnCheckout;
    private ImageView imgProfile;
    private TextView txTranstype,txAddress,txtSellerName,txtSellerAddress;
    private TextView txBal,txtDeliveryType1,txtDeliveryType;
    public static TextView txTotalPay; //,txTotalPayHidden
    public static String totalPay;
    public  double walletBalance;

    private String owner_id,owner_address,buyer_address,modeofdelivery,modeofpayment,deliveredto,buyerid,sellerid;
    private double deliveryfee;

    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();

    private Dialog dialogprogress;
    private TextView dialogpmsg;
    Map<String, HashMap<String, Object>> ordermaplist = new HashMap<String, HashMap<String, Object>>();

    String sellerimg,sellertitle,selleraddress,buyershopid;
    String buyerimg,buyertitle,buyeraddress,buyerownername;
    Boolean isDeliver =false,isPickup=false,isBoth=false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tool_item_checkout);
        parent_view = findViewById(R.id.parent_view);
        gificon=(GifImageView) findViewById(R.id.gificon);
        gificon.setVisibility(View.VISIBLE);
        recyclerItem = (RecyclerView) findViewById(R.id.recyclerItemInner);
        recyclerItem.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager =new LinearLayoutManager(this);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        recyclerItem.setLayoutManager(linearLayoutManager);

        lnPickup = findViewById(R.id.lnPickup);
        lnDeliver = findViewById(R.id.lnDeliver);
        cbx_pickup = (AppCompatCheckBox) findViewById(R.id.cbx_pickup);
        cbx_deliver = (AppCompatCheckBox) findViewById(R.id.cbx_deliver);
        cbx_cod = (AppCompatCheckBox) findViewById(R.id.cbx_cod);
        cbx_wallet = (AppCompatCheckBox) findViewById(R.id.cbx_wallet);
        txTranstype = (TextView) findViewById(R.id.txTranstype);
        txAddress = (TextView) findViewById(R.id.txAddress);
        txtSellerName = (TextView) findViewById(R.id.txtSellerName);
        txtSellerAddress = (TextView) findViewById(R.id.txtSellerAddress);
        imgProfile = (ImageView) findViewById(R.id.imgProfile);
        txTotalPay = (TextView) findViewById(R.id.txTotalPay);
        txBal = (TextView) findViewById(R.id.txBal);
        txtDeliveryType1 = (TextView) findViewById(R.id.txtDeliveryType1);
        txtDeliveryType= (TextView) findViewById(R.id.txtDeliveryType);
        btnCheckout = (AppCompatButton) findViewById(R.id.btnCheckout);


       getIntentData();
        initToolbar();
        initComponent();
    }
    private void getIntentData() {
        try {


            sellerid = getIntent().getExtras().getString("owner_id");
            getWalletBalance(currentid);
            getSellerInfo(sellerid);
            getBorrowerInfo(currentid);


        }catch(Exception e){
            Snackbar.make(parent_view, "Invalid intent:"+e, Snackbar.LENGTH_SHORT).show();
        }


    }
    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Checkout");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Tools.setSystemBarColor(this);
    }

    private void initComponent() {

        owner_address = selleraddress;
        buyer_address = buyeraddress;
        getItemSelected(this, sellerid);

        cbx_deliver.setChecked(false);
        cbx_pickup.setChecked(false);

        cbx_cod.setChecked(true);
        cbx_wallet.setChecked(false);



        modeofpayment = "COD";
        modeofdelivery = "Deliver";
        txTranstype.setText("Delivered to:");
        txtDeliveryType1.setText("Delivery Details");
        txtDeliveryType.setText("Cash on Delivery");


            cbx_pickup.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView,boolean isChecked) {
                    if(isChecked){

                        cbx_deliver.setChecked(false);
                        setPickup();
                    }else{
                        cbx_deliver.setChecked(true);
                        setDeliver();
                    }
                }
            });

        cbx_deliver.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView,boolean isChecked) {
                if(isChecked){
                    cbx_pickup.setChecked(false);
                    txTranstype.setText("Delivered to:");
                    txAddress.setText(buyeraddress);
                    deliveredto = buyeraddress;
                    modeofdelivery = "Deliver";
                    deliveryfee =50.0;
                    setDeliver();
                }else{
                    cbx_pickup.setChecked(true);
                    txTranstype.setText("Pickup from:");
                    txAddress.setText(selleraddress);
                    deliveredto = selleraddress;
                    modeofdelivery = "Pickup";
                    deliveryfee =0;
                    setPickup();
                }
            }
        });

        cbx_cod.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView,boolean isChecked) {
                if(isChecked){
                    cbx_wallet.setChecked(false);
                    modeofpayment = "COD";
                }else{
                    cbx_wallet.setChecked(true);
                    modeofpayment = "Wallet";
                }
            }
        });

        cbx_wallet.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView,boolean isChecked) {
                if(isChecked){
                    cbx_cod.setChecked(false);
                    modeofpayment = "Wallet";
                }else{
                    cbx_cod.setChecked(true);
                    modeofpayment = "COD";
                }
            }
        });
        btnCheckout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(modeofpayment.equals("Wallet")) {
                    double totpay = Double.parseDouble(totalPay);
                    if(cbx_deliver.isChecked()==false && cbx_pickup.isChecked()==false){
                        showErrorDialog("Error!", "Please select your delivery method.");
                        return;
                    }


                    if (walletBalance >= totpay) {
                        showQuestionDialog("Question", "Are you sure you want to checkout?");
                        //showConfirmDialog();
                    } else {
                        showErrorDialog("Not Enough Funds!", "You don't have enough  balance to pay the total amount. Please top-up your balance to checkout.");
                    }
                }
                if(modeofpayment.equals("COD")) {
                    double totpay = Double.parseDouble(totalPay);
                    if(cbx_deliver.isChecked()==false && cbx_pickup.isChecked()==false){
                        showErrorDialog("Error!", "Please select your delivery method.");
                        return;
                    }

                    showQuestionDialog("Question", "Are you sure you want to checkout?");

                }

            }
        });
        txBal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ToolItemCheckout.this, Wallet.class));

            }
        });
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
                setDialogProgress();
                dialogpmsg.setText("Checking out...");
                dialogprogress.show();
                setOrderDetails();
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



    private void setModeofdelivery(){
    if(isDeliver) lnDeliver.setVisibility(View.VISIBLE);
    if(isPickup) lnPickup.setVisibility(View.VISIBLE);
    if(isBoth) {
        lnPickup.setVisibility(View.VISIBLE);
        lnDeliver.setVisibility(View.VISIBLE);
    }
    //display text Status
    if(isPickup && isDeliver==false){
        cbx_pickup.setChecked(true);
        modeofdelivery = "Pickup";
        setPickup();
    }

}
    private void setDeliver(){
        txTranstype.setText("Delivered to:");
        txtDeliveryType1.setText("Delivery Details");
        txtDeliveryType.setText("Cash on Delivery");
        txAddress.setText(buyeraddress);
        deliveredto = buyeraddress;
        modeofdelivery = "Deliver";
        deliveryfee =50.0;
        double totpay = Double.parseDouble(totalPay);
        txTotalPay.setText("₱ "+  String.format("%.2f", (totpay+50)));

        Log.e("sellerinfo:","deliveryfee ->"+deliveryfee);
    }
private void setPickup(){
    txTranstype.setText("Pickup from:");
    txtDeliveryType1.setText("Pickup Details");
    txtDeliveryType.setText("Cash on Pickup");
    txAddress.setText(selleraddress);
    deliveredto = selleraddress;
    modeofdelivery = "Pickup";
    deliveryfee =0;
    double totpay = Double.parseDouble(totalPay);
    txTotalPay.setText("₱ "+  String.format("%.2f", (totpay)));
    Log.e("sellerinfo:","deliveryfee ->"+deliveryfee);
}
    private void setOrderDetails(){
        String buyerid_ = currentid;
        String sellerid_ = sellerid;
        String modeofpayment_ = modeofpayment;
        String modeofdelivery_ = modeofdelivery;
        String deliveredto_ = deliveredto;
        double deliveryfee_ = deliveryfee;
        String selleraddress_ = selleraddress;
        String sellerimg_ = sellerimg;
        String sellertitle_ = sellertitle;
     //   double total_ = Double.parseDouble(txTotalPay.getText().toString());
       // double total_ = Double.parseDouble(txTotalPayHidden.getText().toString());
        double total_ = Double.parseDouble(totalPay) + deliveryfee_;
        Log.e("sellerinfo:","final deliveryfee ->"+deliveryfee_);

    if(modeofpayment_.equals("Wallet")){
        deductWallet(total_);
        addWalletTransaction(total_);
    }

   saveOrderToCheckout(buyerid_,sellerid_,modeofpayment_,modeofdelivery_, deliveredto_, deliveryfee_,total_,selleraddress_,sellerimg_,sellertitle_);

    }
    private void deductWallet(double total){
        double walletbalance =walletBalance;
        double balance = walletbalance- total;
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("wallet");
        root = root.child(currentid);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("balance", balance);
        root.updateChildren(map);

    }
    private void addWalletTransaction(double total){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("wallet_trans").child(currentid);
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("amount", total);
        map.put("date", setCurrentDate());
        map.put("time", setCurrentTime());
        map.put("type", "Payment");
        root.updateChildren(map);

        adminpaymentnotif(total);
    }
    private void adminpaymentnotif(double total){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("payment_history");
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("name", buyerownername);
        map.put("userid", currentid);
        map.put("amount", total);
        map.put("date", setCurrentDate());
        map.put("time", setCurrentTime());
        map.put("type", "Payment");
        root.updateChildren(map);

    }
    private void saveOrderToCheckout(String buyerid,
                                     String sellerid,
                                     String modeofpayment,
                                     String modeofdelivery,
                                     String deliveredto,
                                     double deliveryfee,
                                     double total,
                                     String selleraddress,
                                     String sellerimg,
                                     String sellertitle
                                       ) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("orderrequest");
       String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("ownerid", owner_id);
        map.put("buyerid", buyerid);
        map.put("buyershopid", buyershopid);
        map.put("sellerid", sellerid);
        map.put("modeofpayment", modeofpayment);
        map.put("modeofdelivery", modeofdelivery);
        map.put("deliveredto", deliveredto);
        map.put("deliveryfee", deliveryfee);
        map.put("total", total);
        map.put("status", "pending");
        map.put("status1", "pending");
        map.put("sellerimg", sellerimg);
        map.put("sellertitle", sellertitle);
        map.put("selleraddress", selleraddress);
        map.put("buyerimg", buyerimg);
        map.put("buyertitle", buyertitle);
        map.put("buyeraddress", buyeraddress);
        map.put("date", setCurrentDate());
        map.put("time", setCurrentTime());
        map.put("ship_time", "-");
        map.put("completed_time", "-");
        map.put("payment_time", "-");
        map.put("payment_hour", "-");
        map.put("remarks", "-");
        map.put("total_late_amt", 0);
        map.put("lender_rated", "no");
        map.put("borrower_rate", 0);
        map.put("lender_rate", 0);
        root.updateChildren(map);

        String sellername = txtSellerName.getText().toString();
        getOrders(randomkey,sellerimg,setCurrentDate(),setCurrentTime(),sellername,selleraddress,modeofdelivery,modeofpayment,total);


        //your notification
        sendNotification(
                "You sent an order request to "+sellertitle
                ,"Request Pending"
                ,sellerimg
                ,buyerid);
        sendNotifMainBadge(currentid);
        sendNotifAccBadge(currentid);
        //sendNotifReqBadge(currentid);
        sendNotifReqPendingBadge(currentid);

        //notification from owner
        sendNotification(
                buyertitle+" sent an order request."
                ,"Request Pending"
                ,buyerimg
                ,owner_id);
        sendNotifMainBadge(owner_id);
        sendNotifAccBadge(owner_id);
        //sendNotifBorrBadge(owner_id);
        sendNotifBorrPendingBadge(owner_id);

        dialogprogress.dismiss();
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
    private void sendNotifMainBadge(String id) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("notif").child(id);
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("date", setCurrentDate());
        root.updateChildren(map);
    }
    private void sendNotifAccBadge(String id) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("notif_acc").child(id);
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("date", setCurrentDate());
        root.updateChildren(map);
    }
    private void sendNotifReqBadge(String id) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("notif_req").child(id);
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("date", setCurrentDate());
        root.updateChildren(map);
    }
    private void sendNotifBorrBadge(String id) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("notif_borr").child(id);
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("date", setCurrentDate());
        root.updateChildren(map);
    }
    private void sendNotifBorrPendingBadge(String id) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("notif_borr_pending").child(id);
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("date", setCurrentDate());
        root.updateChildren(map);
    }
    private void sendNotifReqPendingBadge(String id) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("notif_req_pending").child(id);
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("date", setCurrentDate());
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

    private void showDialogPaymentSuccess(String sellerpic,String date,String time,String sellername,String address,String deliverytype,String paymenttype,double totalamount) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentDialogPaymentSuccess newFragment = new FragmentDialogPaymentSuccess(sellerpic,date,time,sellername,address,deliverytype,paymenttype,totalamount);
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        transaction.add(android.R.id.content, newFragment).addToBackStack(null).commit();
    }
    private void goToMain(){
        Intent intent = new Intent(ToolItemCheckout.this,MainActivity.class);
        startActivity(intent);
        finish();
    }
    private void getOrders(String randomkey,String sellerpic,String date,String time,String sellername,String address,String deliverytype,String paymenttype,double totalamount){

        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(randomkey);

        for (String id :   ordermaplist.keySet())
        {
            String key= (String)  ordermaplist.get(id).get("key");
            String img= (String)  ordermaplist.get(id).get("img");
            String name= (String)  ordermaplist.get(id).get("name");
            String type= (String)  ordermaplist.get(id).get("type");
            int qty= (int)  ordermaplist.get(id).get("qty");
            int days= (int)  ordermaplist.get(id).get("days");
            int maxqty= (int)  ordermaplist.get(id).get("maxqty");
            double price= (double)  ordermaplist.get(id).get("price");
            double total= (double)  ordermaplist.get(id).get("total");


            DatabaseReference db = root.child("items").child(key);
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("days", days);
            map.put("img", img);
            map.put("name", name);
            map.put("sellerid", sellerid);
            map.put("isreturn", "no");
            map.put("days_late",0 );
            map.put("late_amt", 0.0);
            map.put("late_total", 0.0);
            map.put("price", price);
            map.put("qty", qty);
            map.put("maxqty", maxqty);
            map.put("total", total);
            map.put("type", type);
            map.put("rated", "no");

            db.updateChildren(map);

            updateItemQty(key,(maxqty-qty));
        }

        deleteOrders(sellerpic,date,time,sellername,address,deliverytype,paymenttype,totalamount);



    }
    private void updateItemQty(String key,int newqty){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("items").child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("maxqty", newqty);
        root.updateChildren(map);
    }
    private void deleteOrders(String sellerpic,String date,String time,String sellername,String address,String deliverytype,String paymenttype,double totalamount){
        DatabaseReference root= FirebaseDatabase.getInstance().getReference().child("order").child(currentid).child(sellerid);
        root.removeValue();

        DatabaseReference root1= FirebaseDatabase.getInstance().getReference().child("cart").child(currentid).child(sellerid);
      //  DatabaseReference root1= FirebaseDatabase.getInstance().getReference().child("cart").child(currentid);
        root1.removeValue();



        showDialogPaymentSuccess(sellerpic,date,time,sellername,address,deliverytype,paymenttype,totalamount);
        /*
        showDialogApproved("Order created!",
                "The order has been created and to be confirmed by the owner. You may contact the owner for fast approval.");

         */

    }
    private void showConfirmDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Are you sure you want to checkout ?");
        builder.setPositiveButton(R.string.YES, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                setDialogProgress();
                dialogpmsg.setText("Checking out...");
                dialogprogress.show();
                setOrderDetails();
            }
        });
        builder.setNegativeButton(R.string.CANCEL, null);
        builder.show();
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

    private void showDialogApproved(String title, String msg) {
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
        ((AppCompatButton) dialog.findViewById(R.id.bt_close)).setText("CONTINUE");
        ((AppCompatButton) dialog.findViewById(R.id.bt_close)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            goToMain();
            }
        });

        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }
    private void getSellerInfo(String id){
        Log.e("sellerinfo:","id ->"+id);
        DatabaseReference rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").child(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                String img= (String) dataSnapshot.child("img").getValue();
                String title= (String) dataSnapshot.child("title").getValue();
                String address= (String) dataSnapshot.child("address").getValue();
                String userid= (String) dataSnapshot.child("userid").getValue();
                sellerimg =img;
                sellertitle =title;
                selleraddress =address;
                owner_id =userid;

                txtSellerName.setText(title);
                txtSellerAddress.setText(address);


                // Tools.displayImageRoundUrl(getApplicationContext(), imgProfile, buyerimg);
                displayImage(getApplicationContext(), imgProfile, sellerimg);

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }

    private void getWalletBalance(String id){
        DatabaseReference rootmembers = FirebaseDatabase.getInstance().getReference().child("wallet").child(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                Double balance = parseDouble((Number)  dataSnapshot.child("balance").getValue());
                String date= (String) dataSnapshot.child("date").getValue();
                walletBalance =balance;
                txBal.setText("Balance: ₱ "+String.valueOf(String.format("%.2f", balance)));
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void getBorrowerInfo(String id){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("userid").equalTo(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key= (String) childSnapShot.getKey();
                    String img= (String) childSnapShot.child("img").getValue();
                    String title= (String) childSnapShot.child("title").getValue();
                    String address= (String) childSnapShot.child("address").getValue();
                    String ownername= (String) childSnapShot.child("ownername").getValue();
                    buyershopid =key;
                    buyerimg =img;
                    buyertitle =title;
                    buyeraddress =address;
                    buyerownername =ownername;

                    // txtSellerName.setText(buyertitle);
                    // txtSellerAddress.setText(buyeraddress);
                    txAddress.setText(buyeraddress);
                    // Tools.displayImageRoundUrl(getApplicationContext(), imgProfile, buyerimg);
                    //  displayImage(getApplicationContext(), imgProfile, buyerimg);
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
    private void getItemSelected(Context ctx, String sellerid) {

        List<OrderList> items = new ArrayList<OrderList>();
        mAdapter = new AdapterOrderList(ctx, items);
        recyclerItem.setAdapter(mAdapter);
        //order by owner id
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("order").child(currentid).child(sellerid);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter = new AdapterOrderList(ctx, items);
                recyclerItem.setAdapter(mAdapter);

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

                    String key = (String) childSnapShot.getKey();
                    int days = (int) childSnapShot.child("days").getValue(Integer.class).intValue();
                    String img = (String) childSnapShot.child("img").getValue();
                    String name = (String) childSnapShot.child("name").getValue();
                    double price =  parseDouble((Number)  childSnapShot.child("price").getValue());
                    int qty = (int) childSnapShot.child("qty").getValue(Integer.class).intValue();
                    int maxqty = (int) childSnapShot.child("maxqty").getValue(Integer.class).intValue();
                    double total =  parseDouble((Number)  childSnapShot.child("total").getValue());
                    String type = (String) childSnapShot.child("type").getValue();
                    String ownerid = (String) childSnapShot.child("ownerid").getValue();
                    String modeofdelivery = (String) childSnapShot.child("modeofdelivery").getValue();

                    if(modeofdelivery.equals("deliver")){
                        isDeliver=true;
                        Log.e("modeofdelivery:",name+" ->isDeliver ->"+"true");
                    }
                    if(modeofdelivery.equals("pickup")) {
                        isPickup=true;
                        Log.e("modeofdelivery:",name+" ->isPickup ->"+"true");
                    }
                    if(modeofdelivery.equals("both")){
                        isBoth=true;
                        Log.e("modeofdelivery:",name+" ->isBoth ->"+"true");
                    }

                    OrderList obj = new OrderList();
                    obj.currentid = currentid;
                    obj.key = key;
                    obj.maxqty = maxqty;
                    obj.imgUrl = img;
                    obj.itemname = name;
                    obj.itemtype = type;
                    obj.quantity = qty;
                    obj.days = days;
                    obj.price = price;
                    obj.total = total;
                    obj.ownerid = ownerid;
                    items.add(obj);

                    HashMap<String, Object> map = new HashMap<String, Object>();
                    map.put("key", key);
                    map.put("key", key);
                    map.put("img", img);
                    map.put("name", name);
                    map.put("type", type);
                    map.put("qty", qty);
                    map.put("maxqty", maxqty);
                    map.put("days", days);
                    map.put("price", price);
                    map.put("total", total);
                    map.put("ownerid", ownerid);




                    ordermaplist.put(key, map);

                }
                //ViewAnimation.fadeOut(lyt_progress);
                mAdapter = new AdapterOrderList(ctx, items);
                recyclerItem.setAdapter(mAdapter);
                mAdapter.notifyDataSetChanged();
                setModeofdelivery();


/*
                mAdapter.setOnMoreButtonClickListener(new AdapterOrderList.OnMoreButtonClickListener() {
                    @Override
                    public void onItemClick(View view, OrderList obj, MenuItem item) {
                        Snackbar.make(parent_view, obj.itemname + " (" + item.getTitle() + ") clicked", Snackbar.LENGTH_SHORT).show();
                    }
                });

 */
                ViewAnimation.fadeOut(gificon);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });




    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_wallet, menu);
        return true;
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        }   if (item.getItemId() == R.id.action_card) {
            startActivity(new Intent(ToolItemCheckout.this, Wallet.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    public void onBackPressed() {
        finish();
    }
}