package com.example.capstone.adapter;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatRatingBar;
import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.R;
import com.example.capstone.model.ItemDisplayList;
import com.example.capstone.model.ReturnList;
import com.example.capstone.myaccount.MessagesList;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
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


public class AdapterPurchasedListDetailed extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private List<ReturnList> items = new ArrayList<>();

    private Context ctx;





    public AdapterPurchasedListDetailed(Context context, List<ReturnList> items) {
        this.items = items;
        ctx = context;
    }

    public class OriginalViewHolder extends RecyclerView.ViewHolder {
        public TextView item_name,item_qty,item_days,item_days_late,item_price,item_late_amt;
        public ImageView item_image;
        public Button btnRate;
        public RatingBar ratingBarAve;


        public OriginalViewHolder(View v) {

            super(v);
            item_name =  v.findViewById(R.id.item_name);
            item_qty =  v.findViewById(R.id.item_qty);
            item_price =  v.findViewById(R.id.item_price);
            item_image =  v.findViewById(R.id.item_image);
            item_days =  v.findViewById(R.id.item_days);
            item_days_late =  v.findViewById(R.id.item_days_late);
            item_late_amt =  v.findViewById(R.id.item_late_amt);
            btnRate =  v.findViewById(R.id.btnRate);
            ratingBarAve =  v.findViewById(R.id.ratingBarAve);



        }


    }
    float parseFloat(Number number){
        float val =0.0f;
        if(number!=null) val= number.floatValue();
        return val;

    }
    double parseDouble(Number number){
        double val =0.0;
        if(number!=null) val= number.doubleValue();
        return val;

    }

    private void  getRatingAveItem(String orderkey, String itemid, OriginalViewHolder holder) {
        Query database = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(orderkey).child("items").child(itemid).child("review").orderByChild("orderkey").equalTo(orderkey);
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key = (String) childSnapShot.getKey();
                    float rating= parseFloat((Number) childSnapShot.child("rating").getValue());
                    String description= (String) childSnapShot.child("description").getValue();
                    Log.e("PurchasedListDetailed:","rating ->"+String.valueOf(rating) );
                    Log.e("PurchasedListDetailed:","description ->"+String.valueOf(description) );
                    holder.ratingBarAve.setVisibility(View.VISIBLE);
                    holder.ratingBarAve.setRating(rating);
                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder vh;
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_detailed, parent, false);
        vh = new OriginalViewHolder(v);
        return vh;
    }




    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {
        if (holder instanceof OriginalViewHolder) {
            OriginalViewHolder view = (OriginalViewHolder) holder;

            final ReturnList p = items.get(position);
            view.item_name.setText(p.itemname);
            view.item_qty.setText("Qty : "+String.valueOf(p.quantity));
            view.item_price.setText("₱ "+String.format("%.2f", p.price));
            view.item_days.setText("Days : "+p.days);

            if(p.days_late>0){
                view.item_days_late.setText("(Late for "+p.days_late+" days)");
                view.item_late_amt.setText("₱ "+String.format("%.2f", p.late_amt));
            }else{
                view.item_days_late.setText("");
                view.item_late_amt.setText("");

            }

            if(p.rated.equals("no") && p.displaytype.equals("sent")){
                view.btnRate.setVisibility(View.VISIBLE);
                view.btnRate.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showRateDialog(p.key ,p.requestkey,p.myimg,p.myname,p.itemname,String.valueOf( p.price),  p.imgUrl,v);
                    }
                });

            }

            if(p.rated.equals("yes")) getRatingAveItem( p.requestkey,  p.key,  view);



            Tools.displayImageUrl(ctx, view.item_image, p.imgUrl);




        }

    }
    private void showRateDialog(String itemid,String key,String myimg,String myname, String shopname, String completetime, String sellerimg,View v) {
        final Dialog dialog = new Dialog(v.getRootView().getContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.dialog_add_review);
        dialog.setCancelable(true);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

        TextView txtSellerShopName= ((TextView) dialog.findViewById(R.id.txtSellerShopName));
        TextView txtCompleteTime=  ((TextView) dialog.findViewById(R.id.txtCompleteTime));
        ImageView imgProf=  ((ImageView) dialog.findViewById(R.id.imgProf));
        AppCompatRatingBar rating_bar=  ((AppCompatRatingBar) dialog.findViewById(R.id.rating_bar));
        EditText et_post=  ((EditText) dialog.findViewById(R.id.et_post));
        AppCompatButton bt_cancel=  ((AppCompatButton) dialog.findViewById(R.id.bt_cancel));
        AppCompatButton bt_submit=  ((AppCompatButton) dialog.findViewById(R.id.bt_submit));

        txtSellerShopName.setText(shopname);
        txtCompleteTime.setText(completetime);
        Tools.displayImageRoundUrl(ctx, imgProf, sellerimg);

        bt_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title ="Question";
                String msg ="Are you sure you want to submit this review?";
                String description = et_post.getText().toString();
                String date =setCurrentDate();
                float rate =rating_bar.getRating();

                showRateQuestionDialog(itemid,title,msg,key, myimg,myname,  rate,  description, date,v,dialog);
            }
        });

        bt_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();

            }
        });


        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }
    private void showRateQuestionDialog(String itemid,String title,String msg,String key,String myimg,String myname, float rate, String description,String date, View v,Dialog d) {
        final Dialog dialog = new Dialog(v.getRootView().getContext());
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
                updateRateStatus(itemid,key,date,description,myimg,myname,rate);
                dialog.dismiss();
                d.dismiss();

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
    private void updateRateStatus(String itemid,String key,String date,String description,String img,String name,float rate) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(key).child("items").child(itemid).child("review");
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("date", date);
        map.put("description", description);
        map.put("img",img);
        map.put("name",name);
        map.put("rating",rate);
        map.put("orderkey",key);
        root.updateChildren(map);

        updateItemStatus(itemid, date, description, img, name, rate);
        updateRateRequestStatus( itemid,key);
        fetchOrderData(key);
        calculateItemRating(itemid);

        fetchItemHistory(key,itemid,rate);
    }

    private void setAllNotifRate(String buyertitle,String buyerimg,String ownerid,String sellertitle,String sellerimg){
        //your notification
        sendNotification(
                "You successfully rated your rented items from "+sellertitle
                ,"Item Rate Success"
                ,sellerimg
                ,currentid);

        //notification from seller
        sendNotification(
                buyertitle+" successfully rated your items."
                ,"Item Rate Success"
                ,buyerimg
                ,ownerid);
        sendNotifMainBadge(ownerid);
        sendNotifAccBadge(ownerid);
        sendNotifBorrBadge(ownerid);
        sendNotifBorrPaidBadge(ownerid);
    }
    private void fetchOrderData(String key){
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(key);
        rootmembers.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {


                String sellerimg= (String) dataSnapshot.child("sellerimg").getValue();
                String sellertitle= (String) dataSnapshot.child("sellertitle").getValue();
                String buyerid= (String) dataSnapshot.child("buyerid").getValue();
                String buyerimg= (String) dataSnapshot.child("buyerimg").getValue();
                String buyertitle= (String) dataSnapshot.child("buyertitle").getValue();
                String ownerid= (String) dataSnapshot.child("ownerid").getValue();

                setAllNotifRate( buyertitle, buyerimg, ownerid,  sellertitle, sellerimg);



            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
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
    private void updateRatingitemHistory(String key,float rating) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("item_history").child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("rating", rating);
        root.updateChildren(map);
    }
    private void fetchItemHistory(String orderid,String itemid,float rating) {
        Query root = FirebaseDatabase.getInstance().getReference().child("item_history").orderByChild("orderid").equalTo(orderid);
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key = (String) childSnapShot.getKey();
                    String item_id = (String) childSnapShot.child("itemid").getValue();
                    if(itemid.equals(item_id))  updateRatingitemHistory( key,rating);

                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });

    }
    private void updateItemStatus(String key,String date,String description,String img,String name,float rate) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("items").child(key).child("review");
        String randomkey = root.push().getKey();
        root = root.child(randomkey);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("date", date);
        map.put("description", description);
        map.put("img",img);
        map.put("name",name);
        map.put("rating",rate);
        map.put("orderkey",key);

        root.updateChildren(map);


    }
    private void updateRateRequestStatus(String itemid,String key) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(key).child("items").child(itemid);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("rated", "yes");
        root.updateChildren(map);

    }
    private void calculateItemRating(String itemid) {
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("items").child(itemid).child("review");
        rootmembers.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int ratecount = (int) dataSnapshot.getChildrenCount();
                if(ratecount>0) {
                    double total_rate = 0.0;
                    for (DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                        double rating = parseDouble((Number) childSnapShot.child("rating").getValue());
                        total_rate = total_rate + rating;
                    }
                    double ave_rate = total_rate / ratecount;
                    DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("items").child(itemid);
                    Map<String, Object> map = new HashMap<String, Object>();
                    map.put("rating", (int)(ave_rate));
                    map.put("tot_rev", ratecount);
                    root.updateChildren(map);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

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
    public int convert12hr(int hour) {
        return (hour > 12) ? (hour - 12) : ((hour == 0) ? 12 : hour);
    }
    private String setCurrentTime() {
        final Calendar c = Calendar.getInstance();
        int hour =  c.get(Calendar.HOUR_OF_DAY);
        int minute =  c.get(Calendar.MINUTE);
        String time=(new StringBuilder().append(convert2digits(convert12hr(hour))).append(":").append(convert2digits(minute))).append(" ").append(checkAMPM(hour)).toString();
        return time;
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

    private void showQuestionDialog(String title,String msg,String requestkey,String key,View v) {
        final Dialog dialog = new Dialog(v.getRootView().getContext());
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
                deleteItem(requestkey,key);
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
    private void deleteItem(String requestkey,String key){
         DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(requestkey).child("items");
        root = root.child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("isreturn","yes");
        root.updateChildren(map);

    }

    @Override
    public int getItemCount() {
        return items.size();
    }





}