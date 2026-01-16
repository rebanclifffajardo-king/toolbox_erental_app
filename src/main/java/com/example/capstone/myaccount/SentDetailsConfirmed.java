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
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Adapter;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.capstone.R;
import com.example.capstone.ShoppingCart;
import com.example.capstone.adapter.AdapterPurchasedList;
import com.example.capstone.adapter.AdapterPurchasedListDetailed;
import com.example.capstone.adapter.AdapterReturnList;
import com.example.capstone.model.ReturnList;
import com.example.capstone.model.ReturnList;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
import com.google.android.gms.maps.MapView;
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
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.droidsonroids.gif.GifImageView;

public class SentDetailsConfirmed extends AppCompatActivity {
    final List<String> option = new ArrayList<String>();
    ArrayAdapter<String> spinner_option;
    private AdapterPurchasedListDetailed mAdapter;
    private AdapterReturnList rAdapter;

    private String status,requestkey,deliveryStatus,payment_date,yourname,current_sellerid,current_buyerid,myshopid;
    private TextView txtStatus,txtName,txtAddress,txtSubTotal,txtShippingFee,txtTotal,txtMethod,txDeliveredTo;
    private TextView txtOrderId,txtOrderTime,txtPaymentTime,txtShipTime,txtCompleteTime,txtRemarks,txtpenaltyTotal;
    public ImageView imgProfile;
    private Button btnContact,btnReturn,btnMap;
    public RecyclerView recyclerItem;

    private GifImageView gificon;
    private View lytpenaltyTotalLbl;
    boolean allReturned =false;
    double total_late_amt;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private String ownerid, sellertitle,sellerimg,buyerid,buyerimg,buyertitle,buyername;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sent_details_confirmed);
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
        txtpenaltyTotal = findViewById(R.id.txtpenaltyTotal);
        txtRemarks = findViewById(R.id.txtRemarks);
        btnContact = findViewById(R.id.btnContact);
        btnReturn = findViewById(R.id.btnReturn);
        btnMap = findViewById(R.id.btnMap);
        lytpenaltyTotalLbl = findViewById(R.id.lytpenaltyTotalLbl);

        getYourInfo(currentid);
        getIntentData();
        setSpinnerOptions();
        initComponent();

        getData();
       // getItemData();
        getItemData1();
        checkAllItemsReturned();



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
    private void getSellerInfo(String id){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").child(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                    String key= (String) dataSnapshot.getKey();
                    String title= (String) dataSnapshot.child("title").getValue();
                    String status= (String) dataSnapshot.child("status").getValue();
                    String userid= (String) dataSnapshot.child("userid").getValue();
                    String img= (String) dataSnapshot.child("img").getValue();

                    sellerimg = img;
                    sellertitle = title;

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

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }

    private void getSellerLocation(String sellerid){
        Intent intent= new Intent(getApplicationContext(), MapViewLocation.class);
        intent.putExtra("sellerid", sellerid);
        intent.putExtra("myshopid", myshopid);
        intent.putExtra("buyerid", current_buyerid);
        intent.putExtra("type", "sent");

        startActivity(intent);
    }


    private void checkDeliveryStatus(String status1){
        if(status1.equals("Item on Delivery") ){
            btnMap.setVisibility(View.VISIBLE);

        }

    }



    private void getYourInfo(String id){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("userid").equalTo(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key= (String) childSnapShot.getKey();
                    String title= (String) childSnapShot.child("title").getValue();
                    String ownername= (String) childSnapShot.child("ownername").getValue();
                    String status= (String) childSnapShot.child("status").getValue();
                    String userid= (String) childSnapShot.child("userid").getValue();
                    String img= (String) childSnapShot.child("img").getValue();
                    myshopid = key;

                    buyerid = id;
                    buyerimg = img;
                    buyertitle = title;
                    buyername = ownername;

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
    private void checkAllItemsReturned() {
        Query database = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(requestkey).child("items").orderByChild("isreturn").equalTo("no");
        database.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                if( dataSnapshot.getChildrenCount()==0){

                    Log.e("FATAL_notif:","buyername ->"+buyername);
                    String option = "Return All Items";
                    setItemStatus(option ,  setRemarks(buyername,option));
                    txtStatus.setText(option.toUpperCase());
                    btnReturn.setVisibility(View.GONE);
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void getItemData1() {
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
                    String buyerid = (String) childSnapShot.child("buyerid").getValue();
                    String buyertitle = (String) childSnapShot.child("buyertitle").getValue();
                    String sellerid = (String) childSnapShot.child("sellerid").getValue();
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
                    String rated = (String) childSnapShot.child("rated").getValue();
                    current_buyerid=buyerid;


                    total_late_amt = total_late_amt+late_amt;
                    current_sellerid = sellerid;
                    ReturnList obj = new ReturnList();
                    obj.key = key;
                    obj.rated = rated;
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
                   // obj.displaytype = "sent";
                    obj.displaytype = "sent_confirmed";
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
    /*
    private void getItemData() {

        List<ReturnList> items = new ArrayList<ReturnList>();
        mAdapter = new AdapterReturnList(getApplicationContext(), items);
        recyclerItem.setAdapter(mAdapter);
        DatabaseReference database = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(requestkey).child("items");
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter = new AdapterReturnList(getApplicationContext(), items);
                recyclerItem.setAdapter(mAdapter);

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

                    String key = (String) childSnapShot.getKey();
                    int days = (int) childSnapShot.child("days").getValue(Integer.class).intValue();
                    String img = (String) childSnapShot.child("img").getValue();
                    String name = (String) childSnapShot.child("name").getValue();
                    Double price = (Double) childSnapShot.child("price").getValue();
                    int qty = (int) childSnapShot.child("qty").getValue(Integer.class).intValue();
                    Double total = (Double) childSnapShot.child("total").getValue();
                    String type = (String) childSnapShot.child("type").getValue();
                    String ownerid = (String) childSnapShot.child("ownerid").getValue();

                    ReturnList obj = new ReturnList();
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

                mAdapter = new AdapterReturnList(getApplicationContext(), items);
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
 */
    private void getData() {


        DatabaseReference database = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(requestkey);
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {


                String buyerid = (String) dataSnapshot.child("buyerid").getValue();
                String sellertitle = (String) dataSnapshot.child("sellertitle").getValue();
                String status = (String) dataSnapshot.child("status").getValue();
                String status1 = (String) dataSnapshot.child("status1").getValue();
                String selleraddress = (String) dataSnapshot.child("selleraddress").getValue();
                String sellerimg= (String) dataSnapshot.child("sellerimg").getValue();
                String modeofdelivery= (String) dataSnapshot.child("modeofdelivery").getValue();
              //  int deliveryfee = (int) dataSnapshot.child("deliveryfee").getValue(Integer.class).intValue();
                double deliveryfee = parseDouble((Number) dataSnapshot.child("deliveryfee").getValue());
                String deliveredto= (String) dataSnapshot.child("deliveredto").getValue();
                String orderid = requestkey.toUpperCase();
                String time= (String) dataSnapshot.child("time").getValue();
                String date= (String) dataSnapshot.child("date").getValue();
                String order_time = date + " "+ time;
                String payment_time = (String) dataSnapshot.child("payment_time").getValue();
                String payment_hour = (String) dataSnapshot.child("payment_hour").getValue();
                payment_date =payment_time;
                current_buyerid=buyerid;
                String sellerid = (String) dataSnapshot.child("sellerid").getValue();
                  ownerid = (String) dataSnapshot.child("ownerid").getValue();


                getSellerInfo(sellerid);

                checkDeliveryStatus(status1);


                String ship_time =(String) dataSnapshot.child("ship_time").getValue();
                String completed_time = (String) dataSnapshot.child("completed_time").getValue();
                String remarks = (String) dataSnapshot.child("remarks").getValue();
                double total = parseDouble((Number)  dataSnapshot.child("total").getValue());

                deliveryStatus =  modeofdelivery;
                if(status1.equals("Item Delivered") || status1.equals("Item Received"))
                    btnReturn.setVisibility(View.VISIBLE);

                txtStatus.setText(status1.toUpperCase());
                txtName.setText(sellertitle);
                Tools.displayImageRoundUrl(getApplicationContext(), imgProfile, sellerimg);
                txtAddress.setText(selleraddress);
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
        (new AlertDialog.Builder((Context)SentDetailsConfirmed.this))
                .setTitle("Select Item Status")
                .setAdapter(spinner_option,
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                if(option.get(which).equals("Return All Items")){
                               //    showDialogConfirmSpinner(option.get(which),dialog);
                                    showQuestionDialog(
                                            "Question"
                                            ,"Are you sure you want to change the status of this request to: \n[ "+option.get(which)+" ] ?"
                                            ,option.get(which)
                                            ,dialog
                                    );
                                }

                                if(option.get(which).equals("Return Specific Items"))
                                    showDialogReturnItems();






                            }
                        }).create().show();
    }
    public double parseDouble(Number number){
        double val =0;
        if(number!=null) val= number.doubleValue();
        return val;

    }
    private void getItemReturnData(RecyclerView recycler_item_return,GifImageView gificon,TextView total_penalty,TextView total_penaltylbl) {
        total_late_amt=0; //for database
        List<ReturnList> items = new ArrayList<ReturnList>();
        rAdapter = new AdapterReturnList(getApplicationContext(), items);
        recycler_item_return.setAdapter(rAdapter);
        DatabaseReference database = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(requestkey).child("items");
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                rAdapter = new AdapterReturnList(getApplicationContext(), items);
                recycler_item_return.setAdapter(rAdapter);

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
                    String rated = (String) childSnapShot.child("rated").getValue();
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
                    items.add(obj);


                }
                rAdapter = new AdapterReturnList(getApplicationContext(), items);
                recycler_item_return.setAdapter(rAdapter);
                rAdapter.notifyDataSetChanged();

             if(total_late_amt>0){
                 total_penalty.setText("₱ "+String.format("%.2f",total_late_amt));
             }else{
                 total_penalty.setVisibility(View.GONE);
                 total_penaltylbl.setVisibility(View.GONE);
             }

                ViewAnimation.fadeOut(gificon);
                gificon.setVisibility(View.GONE);

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });


    }
    private void showDialogReturnItems() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.dialog_return_items);
        dialog.setCancelable(true);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

      //  final Button btnSaveReturn = (Button) dialog.findViewById(R.id.btnSaveReturn);
        final ImageButton btnCloseReturn = (ImageButton) dialog.findViewById(R.id.btnCloseReturn);
        final RecyclerView recycler_item_return = (RecyclerView) dialog.findViewById(R.id.recycler_item_return);
        final GifImageView gificon = (GifImageView) dialog.findViewById(R.id.gificon);
        final TextView total_penalty = (TextView) dialog.findViewById(R.id.total_penalty);
        final TextView total_penaltylbl = (TextView) dialog.findViewById(R.id.total_penaltylbl);
        gificon.setVisibility(View.VISIBLE);
        recycler_item_return.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager =new LinearLayoutManager(this);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        recycler_item_return.setLayoutManager(linearLayoutManager);

        getItemReturnData(recycler_item_return,gificon,total_penalty,total_penaltylbl);

        btnCloseReturn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }

    private void calculateLate(String requestkey,String payment_date){
        Query database = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(requestkey).child("items").orderByChild("isreturn").equalTo("no");
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key = (String) childSnapShot.getKey();
                    int days = (int) childSnapShot.child("days").getValue(Integer.class).intValue();
                    double total = parseDouble((Number)  childSnapShot.child("total").getValue());
                    String payment_time =payment_date;

                    checkLateDiff(payment_time,days,total, requestkey, key);


                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) { }
        });
    }
    private void checkLateDiff(String payment_date,int days,double total,String requestkey,String key){
        try{

            String startdate =payment_date;
            String enddate = setCurrentDate();
            Log.d("checkLateDiff_", "payment_date: "+startdate);
            Log.d("checkLateDiff_", "current_date: "+enddate);

            SimpleDateFormat dates = new SimpleDateFormat("MM/dd/yyyy");

            Date date1 =dates.parse(startdate);
            Date date2=dates.parse(enddate);

            long difference = Math.abs(date1.getTime() - date2.getTime());
            long differenceDates = difference / (24 * 60 * 60 * 1000);

            /*
            //Convert long to String
            String dayDifference = Long.toString(differenceDates);
            Log.d("MyDate_", "dayDifference: "+dayDifference);
            */

            int datediff = (int) differenceDates;
            int dayslate = datediff - days;

            if(dayslate >0){
                double late_amt = dayslate * total;
                Log.d("checkLateDiff_", "requestkey: "+requestkey);
                Log.d("checkLateDiff_", "key: "+key);
                updateLateAmount(late_amt,dayslate,requestkey,key);
                Log.d("checkLateDiff_", "dayslate: "+dayslate);
                Log.d("checkLateDiff_", "late_amt: "+late_amt);
            }


        }catch (Exception exception) {
            Log.e("DIDN'T WORK", "exception " + exception);
        }



    }
    private void updateLateAmount(double late_amt,int dayslate,String requestkey,String key){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(requestkey).child("items");
        root = root.child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("days_late",dayslate);
        map.put("late_amt",late_amt);
        map.put("late_total",late_amt);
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
                setItemStatus( option,  setRemarks(buyername,option));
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
                setItemStatus( option,  setRemarks(buyername,option));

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
    private String setRemarks(String buyername,String remarks){
        String output ="";
   //     if(buyername.equals("")) buyername="The borrower";
        if(remarks.equals("Return All Items")){
            output =buyername+" requested to return all items. Awaiting confirmation from the owner.";
        }else{
            output ="confirmed";
        }
        return output;
    }
    private void setItemStatus(String status, String remarks){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("orderrequest");
        root = root.child(requestkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("status1","Waiting for Return Confirmation from Owner" );
        map.put("remarks",remarks);
        root.updateChildren(map);

        if(status.equals("Return All Items")){
            setAllNotifStatus( "Request Return"
                    , remarks
                    ,"You requested to return all items. Awaiting confirmation from "+sellertitle);
        }else{
            setAllNotifStatus( "Request Return"
                    , buyername+" requested to return specific items. Awaiting confirmation from you."
                    ,"You requested to return specific items. Awaiting confirmation from "+sellertitle);

        }



    }
    private void setAllNotifStatus(String status1,String remarks,String description){
        //your notification
        sendNotification(
                description
                ,"Request Return"
                ,sellerimg
                ,currentid);
        sendNotifMainBadge(currentid);

        //notification from seller
        sendNotification(
                remarks
                ,"Request Return"
                ,buyerimg
                ,ownerid);
        sendNotifMainBadge(ownerid);
        sendNotifAccBadge(ownerid);
        //sendNotifReqBadge(ownerid);
        sendNotifReqConfirmedBadge(ownerid);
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

    private void setSpinnerOptions(){
        option.add("Return Specific Items");
        option.add("Return All Items");
        spinner_option = new ArrayAdapter(SentDetailsConfirmed.this, android.R.layout.simple_spinner_dropdown_item, option);

    }
    private void getIntentData() {
        try {
            yourname = getIntent().getExtras().getString("yourname");
            status = getIntent().getExtras().getString("status");
            requestkey = getIntent().getExtras().getString("requestkey");
            //txtStatus.setText(status.toUpperCase());
            txtStatus.setText(status);

        }catch(Exception e){
            Toast.makeText(SentDetailsConfirmed.this, "Invalid intent:"+e, Toast.LENGTH_SHORT).show();
        }
    }
    private void initComponent(){


        btnReturn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSpinnerOptions();

            }
        });
        btnMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getSellerLocation(current_sellerid);

            }
        });
    }
    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Sent Request Details");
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
            startActivity(new Intent(SentDetailsConfirmed.this, Wallet.class));
            return true;
        }if (item.getItemId() == R.id.action_cart) {
            startActivity(new Intent(SentDetailsConfirmed.this, ShoppingCart.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        finish();
    }

}