package com.example.capstone.myaccount;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.capstone.R;
import com.example.capstone.ShoppingCart;
import com.example.capstone.adapter.AdapterPurchasedList;
import com.example.capstone.adapter.AdapterPurchasedListDetailed;
import com.example.capstone.model.OrderList;
import com.example.capstone.model.ReturnList;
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

public class ReceivedDetailsConfirmed extends AppCompatActivity {
    private List<String> option;
    private ArrayAdapter<String> spinner_option;

    private String status,requestkey,deliveryStatus,yourname,current_sellerid,current_buyerid,myshopid;
    private TextView txtStatus,txtName,txtAddress,txtSubTotal,txtShippingFee,txtTotal,txtMethod,txDeliveredTo;
    private TextView txtOrderId,txtOrderTime,txtPaymentTime,txtShipTime,txtCompleteTime,txtRemarks,txtpenaltyTotal;
    public ImageView imgProfile;
    private Button btnContact,btnChangeStatus,btnMap;
    public RecyclerView recyclerItem;
   // private AdapterPurchasedList mAdapter;
    private AdapterPurchasedListDetailed mAdapter;
    private GifImageView gificon;
    double total_late_amt;
    private View lytpenaltyTotalLbl;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private String sellertitle,sellerimg,buyerid,buyerimg,buyertitle;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_received_details_confirmed);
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
        btnMap = findViewById(R.id.btnMap);
        btnChangeStatus = findViewById(R.id.btnChangeStatus);
        lytpenaltyTotalLbl = findViewById(R.id.lytpenaltyTotalLbl);
        txtpenaltyTotal = findViewById(R.id.txtpenaltyTotal);

        getYourInfo(currentid);
        getIntentData();
        //setSpinnerOptions();
        initComponent();

        getData();
        getItemData();

    }
    private void checkDeliveryStatus(String status1){
        if(status1.equals("Item on Pickup") || status1.equals("Item Delivered") || status1.equals("Item Received") ){
            btnMap.setVisibility(View.VISIBLE);

        }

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
                    myshopid = key;
                    buyerid = id;
                    buyerimg = img;
                    buyertitle = title;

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
                    String key= (String) childSnapShot.getKey();
                    String title= (String) childSnapShot.child("title").getValue();
                    String status= (String) childSnapShot.child("status").getValue();
                    String userid= (String) childSnapShot.child("userid").getValue();
                    String img= (String) childSnapShot.child("img").getValue();
                    myshopid = key;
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
       total_late_amt=0; //for database
        List<ReturnList> items = new ArrayList<ReturnList>();
        mAdapter = new AdapterPurchasedListDetailed(getApplicationContext(), items);
        recyclerItem.setAdapter(mAdapter);
        DatabaseReference database = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(requestkey).child("items");
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter = new AdapterPurchasedListDetailed(getApplicationContext(), items);
                recyclerItem.setAdapter(mAdapter);

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

                    String key = (String) childSnapShot.getKey();
                    int days = (int) childSnapShot.child("days").getValue(Integer.class).intValue();
                    String img = (String) childSnapShot.child("img").getValue();
                    String name = (String) childSnapShot.child("name").getValue();
                    double price = parseDouble((Number)  childSnapShot.child("price").getValue());
                    int qty = (int) childSnapShot.child("qty").getValue(Integer.class).intValue();
                    double total = parseDouble((Number) childSnapShot.child("total").getValue());
                    String type = (String) childSnapShot.child("type").getValue();
                    String ownerid = (String) childSnapShot.child("ownerid").getValue();
                    String isreturn = (String) childSnapShot.child("isreturn").getValue();
                    int days_late = (int) childSnapShot.child("days_late").getValue(Integer.class).intValue();
                    double late_amt =  parseDouble((Number) childSnapShot.child("late_amt").getValue());
                    double late_total = parseDouble((Number) childSnapShot.child("late_total").getValue());
                    total_late_amt = total_late_amt+late_amt;
                    String status1 = (String) dataSnapshot.child("status1").getValue();
                    String sellerid = (String) childSnapShot.child("sellerid").getValue();
                    String rated = (String) childSnapShot.child("rated").getValue();
                    current_sellerid = sellerid;



                    ReturnList obj = new ReturnList();
                    obj.rated = rated;
                    obj.key = key;
                    obj.imgUrl = img;
                    obj.itemname = name;
                    obj.itemtype = type;
                    obj.quantity = qty;
                    obj.days = days;
                    obj.price = price;
                    obj.total = total;
                    obj.ownerid = ownerid;
                    obj.isreturn = isreturn;
                    obj.days_late = days_late;
                    obj.late_amt = late_amt;
                    obj.late_total = late_total;
                    obj.requestkey = requestkey;
                    obj.displaytype = "received";
                    items.add(obj);


                }
                mAdapter = new AdapterPurchasedListDetailed(getApplicationContext(), items);
                recyclerItem.setAdapter(mAdapter);
                mAdapter.notifyDataSetChanged();

                if(total_late_amt>0){
                    txtpenaltyTotal.setText("₱ "+String.format("%.2f",total_late_amt));
                }else{
                    lytpenaltyTotalLbl.setVisibility(View.GONE);
                }



                ViewAnimation.fadeOut(gificon);
                gificon.setVisibility(View.GONE);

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
    private void getData() {


        DatabaseReference database = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(requestkey);
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {


                String sellertitle = (String) dataSnapshot.child("sellertitle").getValue();
                String status = (String) dataSnapshot.child("status").getValue();
                String status1 = (String) dataSnapshot.child("status1").getValue();
                String selleraddress = (String) dataSnapshot.child("selleraddress").getValue();
                String sellerimg= (String) dataSnapshot.child("sellerimg").getValue();
                String modeofdelivery= (String) dataSnapshot.child("modeofdelivery").getValue();
             //   int deliveryfee = (int) dataSnapshot.child("deliveryfee").getValue(Integer.class).intValue();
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
                double total = parseDouble((Number) dataSnapshot.child("total").getValue());
                String payment_hour = (String) dataSnapshot.child("payment_hour").getValue();
                String sellerid = (String) dataSnapshot.child("sellerid").getValue();
                String buyerid = (String) dataSnapshot.child("buyerid").getValue();
                current_sellerid = sellerid;
                current_buyerid=buyerid;

                String buyerimg= (String) dataSnapshot.child("buyerimg").getValue();
                String buyertitle= (String) dataSnapshot.child("buyertitle").getValue();
                String buyeraddress= (String) dataSnapshot.child("buyeraddress").getValue();

                getBorrowerInfo(buyerid);


                deliveryStatus =  modeofdelivery;
                checkDeliveryStatus(status1);


                txtStatus.setText(status1.toUpperCase());
                setSpinnerOptions(modeofdelivery,status1);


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
    private String setPaymentMode(String method) {
        String output ="";
        if(method.equals("Deliver"))output ="Cash on Delivery";
        else output ="Cash on Pickup";
        return output;
    }
    private void showSpinnerOptions(){
        (new AlertDialog.Builder((Context)ReceivedDetailsConfirmed.this))
                .setTitle("Select Order Status")
                .setAdapter(spinner_option,
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                              //  showDialogConfirmSpinner(option.get(which),dialog);
                               // setItemReturnStatus

                                showQuestionDialog(
                                        "Question"
                                        ,"Are you sure you want to change the status of this request to: \n[ "+option.get(which)+" ] ? \n Doing this will not undo any changes."
                                        ,option.get(which)
                                        ,dialog
                                );

                            }
                        }).create().show();
    }

    private void showQuestionDialog(String title,String msg,String option,DialogInterface dialogspinner) {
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
                if(option.equals("Return All Items")){
                    setItemReturnStatus( option);
                }else{
                    setItemStatus( option,  setRemarks(option));

                }

                txtStatus.setText(option.toUpperCase());
                dialogspinner.dismiss();
                dialog.dismiss();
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



    private void showDialogConfirmSpinner(String option,DialogInterface dialogspinner){
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Question");
        builder.setMessage("Are you sure you want to change the status of this request to: \n[ "+option+" ] ?");
        builder.setPositiveButton(R.string.YES, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                setItemStatus( option,  setRemarks(option));
                txtStatus.setText(option.toUpperCase());
                dialogspinner.dismiss();
                dialogInterface.dismiss();
            }
        });
        builder.setNegativeButton(R.string.CANCEL, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
            }
        });
        builder.show();

    }
    private String setRemarks(String remarks){
        String output ="";
        if(remarks.equals("Preparing the Item")){
            output ="The owner is now preparing the item for delivery/pickup.";
        }else if(remarks.equals("Item on Delivery")){
            output ="The item is now currently on delivery.";
        }else if(remarks.equals("Item on Pickup")){
            output ="The item is now currently on pickup.";
        }else if(remarks.equals("Ready for Pickup")){
            output ="The item is now ready for pickup.";
        }else if(remarks.equals("Ready for Delivery")){
            output ="The item is now ready for delivery.";
        }else if(remarks.equals("Item Delivered")){
            output ="The item has been successfully delivered to the borrower.";
        }else if(remarks.equals("Item Received")){
            output ="The item has been successfully received by the borrower.";
        }else{
            output ="confirmed";
        }
        return output;
    }
    private void setItemStatus(String status, String remarks){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("orderrequest");
        root = root.child(requestkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("status1", status);
        map.put("remarks",remarks);
        root.updateChildren(map);

        setAllNotifStatus( status, remarks);
    }
    private void setItemReturnStatus(String status){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("orderrequest");
        root = root.child(requestkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("status1","paid" );
        map.put("remarks","The items has been successfully returned and paid by the borrower");
        map.put("status","paid");
        map.put("completed_time",setCurrentDate()+" "+setCurrentTime());
        root.updateChildren(map);

        setAllNotifPaid();
    }

    private void setAllNotifStatus(String status1,String remarks){
        //your notification
        sendNotification(
                "You updated the request of "+buyertitle
                ,status1
                ,buyerimg
                ,currentid);
        sendNotifMainBadge(currentid);

        //notification from buyer
        sendNotification(
                changelabel(remarks)
                ,status1
                ,sellerimg
                ,buyerid);
        sendNotifMainBadge(buyerid);
        sendNotifAccBadge(buyerid);
        //sendNotifReqBadge(buyerid);
        sendNotifReqConfirmedBadge(buyerid);
    }

    private String changelabel(String remarks){
     String output=remarks;
        if(remarks.equals("The owner is now preparing the item for delivery/pickup.")){
            output =sellertitle+" is now preparing the item for delivery/pickup.";
        }else if(remarks.equals("The item is now currently on delivery.")){
            output ="The item you ordered from "+sellertitle+" is now currently on delivery.";
        }else if(remarks.equals("The item is now currently on pickup.")){
            output ="The item you ordered from "+sellertitle+" is now currently on pickup.";
        }else if(remarks.equals("The item is now ready for pickup.")){
            output ="The item you ordered from "+sellertitle+" is now ready for pickup.";
        }else if(remarks.equals("The item is now ready for delivery.")){
            output ="The item you ordered from "+sellertitle+" is now ready for delivery.";
        }else if(remarks.equals("The item has been successfully delivered to the borrower.")){
            output ="The item you ordered from "+sellertitle+" has been successfully delivered to the borrower.";
        }else if(remarks.equals("The item has been successfully received by the borrower.")){
            output ="The item you ordered from "+sellertitle+" has been successfully received by the borrower.";
        }else{
            output =remarks;
        }

     return output;
    }
    private void setAllNotifPaid(){
        //your notification
        sendNotification(
                "The items has been successfully returned and paid by "+buyertitle
                ,"Order Returned and Paid"
                ,buyerimg
                ,currentid);
        sendNotifMainBadge(currentid);
        sendNotifAccBadge(currentid);
        //sendNotifBorrBadge(currentid);
        sendNotifBorrPaidBadge(currentid);

        //notification from buyer
        sendNotification(
                "You successfully returned and paid your order from "+sellertitle
                ,"Order Returned and Paid"
                ,sellerimg
                ,buyerid);
        sendNotifMainBadge(buyerid);
        sendNotifAccBadge(buyerid);
        sendNotifReqBadge(buyerid);
        sendNotifReqPaidBadge(buyerid);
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
    private void sendNotifBorrPaidBadge(String id) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("notif_borr_paid").child(id);
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("date", setCurrentDate());
        root.updateChildren(map);
    }
    private void sendNotifReqPaidBadge(String id) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("notif_req_paid").child(id);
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
    private void setSpinnerOptions(String modeofdelivery,String status1){
        option = new ArrayList<String>();
        if(status1.equals("confirmed")) option.add("Preparing the Item");
        if(status1.equals("Preparing the Item") && modeofdelivery.equals("Deliver")) option.add("Ready for Delivery");
        if(status1.equals("Preparing the Item") && modeofdelivery.equals("Pickup")) option.add("Ready for Pickup");
        if(status1.equals("Ready for Delivery") && modeofdelivery.equals("Deliver")) option.add("Item on Delivery");
        if(status1.equals("Ready for Pickup")) btnChangeStatus.setVisibility(View.GONE);
        if(status1.equals("Item on Delivery")) btnChangeStatus.setVisibility(View.GONE);
        if(status1.equals("Item Delivered")) btnChangeStatus.setVisibility(View.GONE);
        if(status1.equals("Item Received")) btnChangeStatus.setVisibility(View.GONE);




      //
        /*
        if(modeofdelivery.equals("Deliver")){
            option.add("Ready for Delivery");
            option.add("Item on Delivery");
            option.add("Item Delivered");
        }
        if(modeofdelivery.equals("Pickup")){
            option.add("Ready for Pickup");
            option.add("Item on Pickup");
            option.add("Item Received");
        }

         */


      //  if(txtStatus.getText().toString().equals("ITEM DELIVERED") || txtStatus.getText().toString().equals("ITEM RECEIVED"))
      //      option.add("Return All Items");
       spinner_option = new ArrayAdapter(ReceivedDetailsConfirmed.this, android.R.layout.simple_spinner_dropdown_item, option);

        btnChangeStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSpinnerOptions();

            }
        });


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

    private void getIntentData() {
        try {
            yourname = getIntent().getExtras().getString("yourname");
            status = getIntent().getExtras().getString("status");
            requestkey = getIntent().getExtras().getString("requestkey");
            txtStatus.setText(status.toUpperCase());

        }catch(Exception e){
            Toast.makeText(ReceivedDetailsConfirmed.this, "Invalid intent:"+e, Toast.LENGTH_SHORT).show();
        }
    }
    private void initComponent(){



        btnMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getSellerLocation(current_sellerid);

            }
        });
    }
    private void getSellerLocation(String sellerid){
        Intent intent= new Intent(getApplicationContext(), MapViewLocation.class);
        intent.putExtra("sellerid", sellerid);
        intent.putExtra("myshopid", myshopid);
        intent.putExtra("buyerid", current_buyerid);
        intent.putExtra("type", "receive");

        startActivity(intent);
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
            startActivity(new Intent(ReceivedDetailsConfirmed.this, Wallet.class));
            return true;
        }if (item.getItemId() == R.id.action_cart) {
            startActivity(new Intent(ReceivedDetailsConfirmed.this, ShoppingCart.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}