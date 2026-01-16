package com.example.capstone.myaccount;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.capstone.R;
import com.example.capstone.ShoppingCart;
import com.example.capstone.adapter.AdapterPurchasedList;
import com.example.capstone.model.OrderList;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.droidsonroids.gif.GifImageView;

public class ReceivedDetails extends AppCompatActivity {
    private String status,requestkey,yourname;
    private TextView txtStatus,txtName,txtAddress,txtSubTotal,txtShippingFee,txtTotal,txtMethod,txDeliveredTo;
    private TextView txtOrderId,txtOrderTime,txtPaymentTime,txtShipTime,txtCompleteTime,txtRemarks;
    public ImageView imgProfile;
    private Button btnContact,btnAccept,btnReject;
    public RecyclerView recyclerItem;
    private AdapterPurchasedList mAdapter;
    private GifImageView gificon;
    private boolean paywallet=false;
    private double totOrderAmt =0;

    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private String sellertitle,sellerimg,buyerid,buyerimg,buyertitle,mainBuyerId,mainBuyerName;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_received_details);
        initToolbar();

        gificon=(GifImageView) findViewById(R.id.gificon);
        gificon.setVisibility(View.VISIBLE);
        recyclerItem = (RecyclerView) findViewById(R.id.recyclerItemInner);
        recyclerItem.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager =new LinearLayoutManager(this);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        recyclerItem.setLayoutManager(linearLayoutManager);

        imgProfile = findViewById(R.id.imgProfile);
        txtStatus = findViewById(R.id.txtStatus);
        txtName = findViewById(R.id.txtName);
        txtAddress = findViewById(R.id.txtAddress);
        txDeliveredTo = findViewById(R.id.txDeliveredTo);
        txtSubTotal = findViewById(R.id.txtSubTotal);
        txtShippingFee = findViewById(R.id.txtShippingFee);
        txtTotal = findViewById(R.id.txtTotal);
        txtMethod = findViewById(R.id.txtMethod);
        txtOrderId = findViewById(R.id.txtOrderId);
        txtOrderTime = findViewById(R.id.txtOrderTime);
        txtPaymentTime = findViewById(R.id.txtPaymentTime);
        txtShipTime = findViewById(R.id.txtShipTime);
        txtCompleteTime = findViewById(R.id.txtCompleteTime);
        txtRemarks = findViewById(R.id.txtRemarks);
        btnContact = findViewById(R.id.btnContact);
        btnAccept = findViewById(R.id.btnAccept);
        btnReject = findViewById(R.id.btnReject);



        getYourInfo(currentid);

        getIntentData();
        initComponent();
        getData();
        getItemData();
    }
    private void getBorrowerInfo(String id){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("userid").equalTo(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key= (String) childSnapShot.getKey();
                    String title= (String) childSnapShot.child("title").getValue();
                    String status= (String) childSnapShot.child("status").getValue();
                    String userid= (String) childSnapShot.child("userid").getValue();
                    String img= (String) childSnapShot.child("img").getValue();
                    String ownername= (String) childSnapShot.child("ownername").getValue();

                    buyerid = id;
                    buyerimg = img;
                    buyertitle = title;
                    mainBuyerName = ownername;

                    btnContact.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            Intent intent= new Intent(getApplicationContext(), MessagesList.class);
                            intent.putExtra("key_receiver", userid);
                            intent.putExtra("from", title);
                            intent.putExtra("status", status);
                            intent.putExtra("img", img);
                            startActivity(intent);
                        }
                    });
                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }

    private void getYourInfo(String id){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("userid").equalTo(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String title= (String) childSnapShot.child("title").getValue();
                    String status= (String) childSnapShot.child("status").getValue();
                    String userid= (String) childSnapShot.child("userid").getValue();
                    String img= (String) childSnapShot.child("img").getValue();
                    sellertitle = title;
                    sellerimg = img;
                    /*
                    btnContact.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            Intent intent= new Intent(getApplicationContext(), MessagesList.class);
                            intent.putExtra("key_receiver", userid);
                            intent.putExtra("from", title);
                            intent.putExtra("status", status);
                            intent.putExtra("img", img);
                            startActivity(intent);
                        }
                    });

                     */
                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void getItemData() {
        List<OrderList> items = new ArrayList<OrderList>();
        mAdapter = new AdapterPurchasedList(getApplicationContext(), items);
        recyclerItem.setAdapter(mAdapter);
         DatabaseReference database = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(requestkey).child("items");
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter = new AdapterPurchasedList(getApplicationContext(), items);
                recyclerItem.setAdapter(mAdapter);

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

                    String key = (String) childSnapShot.getKey();
                    int days = (int) childSnapShot.child("days").getValue(Integer.class).intValue();
                    String img = (String) childSnapShot.child("img").getValue();
                    String name = (String) childSnapShot.child("name").getValue();
                    double price = parseDouble((Number) childSnapShot.child("price").getValue());
                    int qty = (int) childSnapShot.child("qty").getValue(Integer.class).intValue();
                    double total = parseDouble((Number)  childSnapShot.child("total").getValue());
                    String type = (String) childSnapShot.child("type").getValue();
                    String ownerid = (String) childSnapShot.child("ownerid").getValue();




                    OrderList obj = new OrderList();
                    obj.key = key;
                    obj.imgUrl = img;
                    obj.itemname = name;
                    obj.itemtype = type;
                    obj.quantity = qty;
                    obj.days = days;
                    obj.price = price;
                    obj.total = total;
                    obj.ownerid = ownerid;
                    items.add(obj);


                }
                mAdapter = new AdapterPurchasedList(getApplicationContext(), items);
                recyclerItem.setAdapter(mAdapter);
                mAdapter.notifyDataSetChanged();

                ViewAnimation.fadeOut(gificon);
                gificon.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private String changeDateFormat(String dateString){
        SimpleDateFormat form = new SimpleDateFormat("MM/dd/yyyy");
        java.util.Date date = null;
        try
        {
            date = form.parse(dateString);
        }
        catch (ParseException e)
        {

            e.printStackTrace();
        }
        SimpleDateFormat postFormater = new SimpleDateFormat("MMM dd, yyyy");
        String newDateStr = postFormater.format(date);
        return newDateStr;
    }
    private void getData() {


        DatabaseReference database = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(requestkey);
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {


                String sellertitle = (String) dataSnapshot.child("sellertitle").getValue();
                String status = (String) dataSnapshot.child("status").getValue();
                String selleraddress = (String) dataSnapshot.child("selleraddress").getValue();
                String sellerimg= (String) dataSnapshot.child("sellerimg").getValue();
                String modeofdelivery= (String) dataSnapshot.child("modeofdelivery").getValue();
                String modeofpayment= (String) dataSnapshot.child("modeofpayment").getValue();
          //      int deliveryfee = (int) dataSnapshot.child("deliveryfee").getValue(Integer.class).intValue();
                double deliveryfee = parseDouble((Number) dataSnapshot.child("deliveryfee").getValue());
                String deliveredto= (String) dataSnapshot.child("deliveredto").getValue();
                String orderid = requestkey.toUpperCase();
                String time= (String) dataSnapshot.child("time").getValue();
                String date= (String) dataSnapshot.child("date").getValue();
                String order_time = date + " "+ time;
                String payment_time = (String) dataSnapshot.child("payment_time").getValue();
                String ship_time =(String) dataSnapshot.child("ship_time").getValue();
                String completed_time = (String) dataSnapshot.child("completed_time").getValue();
                String remarks = (String) dataSnapshot.child("remarks").getValue();
                double total =  parseDouble((Number) dataSnapshot.child("total").getValue());
                String payment_hour = (String) dataSnapshot.child("payment_hour").getValue();
                String buyerid = (String) dataSnapshot.child("buyerid").getValue();
                getBorrowerInfo(buyerid);

                String buyerimg= (String) dataSnapshot.child("buyerimg").getValue();
                String buyertitle= (String) dataSnapshot.child("buyertitle").getValue();
                String buyeraddress= (String) dataSnapshot.child("buyeraddress").getValue();

                if(modeofpayment.equals("Wallet")) paywallet = true;
                totOrderAmt = total;
                mainBuyerId = buyerid;

                txtStatus.setText(status.toUpperCase());
                txtName.setText(buyertitle);
                Tools.displayImageRoundUrl(getApplicationContext(), imgProfile, buyerimg);
                txtAddress.setText(buyeraddress);
                txDeliveredTo.setText(deliveredto);
                /*
                txtSubTotal.setText("₱ "+String.valueOf(total));
                txtShippingFee.setText("₱ "+String.valueOf(deliveryfee));
                txtTotal.setText("₱ "+String.valueOf(total));
                 */
                txtSubTotal.setText("₱ "+String.format("%.2f",total));
                txtShippingFee.setText("₱ "+String.format("%.2f",deliveryfee));
                txtTotal.setText("₱ "+String.format("%.2f",total));

                txtMethod.setText(setPaymentMode(modeofdelivery));
                txtOrderId.setText(orderid);
                txtOrderTime.setText(order_time);
                txtPaymentTime.setText(payment_time+" "+payment_hour);
                txtShipTime.setText(ship_time);
                txtCompleteTime.setText(completed_time);
                txtRemarks.setText(remarks);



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
    private String setPaymentMode(String method) {
        String output ="";
        if(method.equals("Deliver"))output ="Cash on Delivery";
        else output ="Cash on Pickup";
        return output;
    }
    private void getIntentData() {
        try {
            yourname = getIntent().getExtras().getString("yourname");
            status = getIntent().getExtras().getString("status");
            requestkey = getIntent().getExtras().getString("requestkey");
            txtStatus.setText(status.toUpperCase());

        }catch(Exception e){
            Toast.makeText(ReceivedDetails.this, "Invalid intent:"+e, Toast.LENGTH_SHORT).show();
        }
    }
    private void initComponent() {
        btnAccept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showQuestionDialog("Question","Are you sure you want to accept this request ?","accept");


            }
        });
        btnReject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showQuestionDialog("Question","Are you sure you want to reject this request ?","reject");


            }
        });
        /*
        btnAccept.setOnClickListener(v ->
                showConfirmDialog("accept")

        );
        btnReject.setOnClickListener(v ->
                showConfirmDialog("reject")
        );
        */

    }
    private void showQuestionDialog(String title,String msg,String status) {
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
                if(status.equals("accept")){


                    setOrderStatusApproved();
                    showDialogApproved("Request Confirmed!",
                            "The order request has been approved by owner and now ready for delivery/pickup.");
               dialog.dismiss();
                } if(status.equals("reject")){

                    setOrderStatusRejected();
                    showDialogRejected("Request Rejected!",
                            "The request has been rejected by owner and is now canceled.");
                    dialog.dismiss();
                }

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
    private void showConfirmDialog(String status) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Are you sure you want to "+status+" this request ?");
        builder.setPositiveButton(R.string.YES, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                if(status.equals("accept")){


                    setOrderStatusApproved();
                    showDialogApproved("Request Confirmed!",
                            "The order request has been approved by owner and now ready for delivery/pickup.");
                } if(status.equals("reject")){

                    setOrderStatusRejected();
                    showDialogRejected("Request Rejected!",
                            "The request has been rejected by owner and is now canceled.");
                }

            }
        });
        builder.setNegativeButton(R.string.CANCEL, null);
        builder.show();
    }
    private void setOrderStatusRejected(){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("orderrequest");
        root = root.child(requestkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("status", "rejected");
        map.put("remarks", "The request has been rejected and is now canceled.");
        root.updateChildren(map);

        if(paywallet) addWallettoBuyer(mainBuyerId,"denied");


    }
    private void addWallettoBuyer(String buyerid,String type){

        Query root = FirebaseDatabase.getInstance().getReference().child("wallet").orderByKey().equalTo(buyerid);
        root.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

            for (DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                String key = (String) childSnapShot.getKey();
                double balance = parseDouble((Number) childSnapShot.child("balance").getValue());

                if(type.equals("denied"))  refundWalletUser(key,balance);
                if(type.equals("approved"))  receiveWalletPayment(buyerid,balance);

            }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void receiveWalletPayment(String key,double userbalance) {
        double total = totOrderAmt + userbalance;
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("wallet").child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("balance", total);
        root.updateChildren(map);

        addWalletHistory(key,"Received",totOrderAmt);

        //to sender
        sendNotification(
                "You received a wallet payment from "+mainBuyerName+" after  approving the order."
                ,"Payment Received"
                ,buyerimg
                ,currentid);
        //to receiver
        sendNotification(
                sellertitle+ " received your wallet payment after approving the order."
                ,"Payment Received"
                ,sellerimg
                ,mainBuyerId);


    }
    private void refundWalletUser(String key,double userbalance) {

        double total = totOrderAmt + userbalance;
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("wallet").child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("balance", total);
        root.updateChildren(map);

        addWalletHistory(key,"Received",totOrderAmt);

        //to sender
        sendNotification(
                "The wallet payment has been refunded to "+mainBuyerName+" due to denied order."
                ,"Payment Refund"
                ,buyerimg
                ,currentid);

        //to receiver
        sendNotification(
                sellertitle+ " refunded your wallet payment due to denied order."
                ,"Wallet Transfer"
                ,sellerimg
                ,key);
    }
    private void setOrderStatusApproved(){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("orderrequest");
        root = root.child(requestkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("status", "confirmed");
        map.put("status1", "confirmed");
        map.put("ship_time", setCurrentDate()+ " "+setCurrentTime());
        map.put("payment_time", setCurrentDate());
        map.put("payment_hour", setCurrentTime());
        map.put("remarks", "The order request has been approved and now ready for delivery/pickup.");
        root.updateChildren(map);

        if(paywallet) addWallettoBuyer(currentid,"approved");

        setAllNotif();

    }
    private void addWalletHistory(String key,String type,double amount) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("wallet_trans").child(key);
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("amount", amount);
        map.put("date", setCurrentDate());
        map.put("time", setCurrentTime());
        map.put("type", type);
        root.updateChildren(map);
    }
    private void setAllNotif(){
        //your notification
        sendNotification(
                "You approved the request of "+buyertitle
                ,"Request Approved"
                ,buyerimg
                ,currentid);
        sendNotifMainBadge(currentid);
        sendNotifAccBadge(currentid);
        //sendNotifBorrBadge(currentid);
        sendNotifBorrConfirmedBadge(currentid);

        //notification from buyer
        sendNotification(
                sellertitle+" approved your order request."
                ,"Request Approved"
                ,sellerimg
                ,buyerid);
        sendNotifMainBadge(buyerid);
        sendNotifAccBadge(buyerid);
        //sendNotifReqBadge(buyerid);
        sendNotifReqConfirmedBadge(buyerid);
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
    private void sendNotifBorrConfirmedBadge(String id) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("notif_borr_confirmed").child(id);
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("date", setCurrentDate());
        root.updateChildren(map);
    }
    private void sendNotifReqConfirmedBadge(String id) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("notif_req_confirmed").child(id);
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("date", setCurrentDate());
        root.updateChildren(map);
    }


    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Received Request Details");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
     //   Tools.setSystemBarColor(this);
        toolbar.getChildAt(0).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                finish();
            }
        });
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
                finish();
            }
        });

        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }
    private void showDialogRejected(String title, String msg) {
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
        ((AppCompatButton) dialog.findViewById(R.id.bt_close)).setText("CONTINUE");
        ((AppCompatButton) dialog.findViewById(R.id.bt_close)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                finish();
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
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_cart_setting, menu);
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        }   if (item.getItemId() == R.id.action_card) {
            startActivity(new Intent(ReceivedDetails.this, Wallet.class));
            return true;
        }if (item.getItemId() == R.id.action_cart) {
            startActivity(new Intent(ReceivedDetails.this, ShoppingCart.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    public void onBackPressed() {
        finish();
    }
}