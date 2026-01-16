package com.example.capstone.adapter;


import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.util.SparseBooleanArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatRatingBar;
import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.ListItem;
import com.example.capstone.R;
import com.example.capstone.model.Request;
import com.example.capstone.myaccount.ReceivedDetails;
import com.example.capstone.myaccount.ReceivedDetailsConfirmed;
import com.example.capstone.myaccount.ReceivedDetailsPaid;
import com.example.capstone.myaccount.SentDetails;
import com.example.capstone.myaccount.SentDetailsConfirmed;
import com.example.capstone.myaccount.SentDetailsPaid;
import com.example.capstone.utils.Tools;
import com.google.firebase.FirebaseError;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdapterListRequest extends RecyclerView.Adapter<AdapterListRequest.ViewHolder> {
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private Context ctx;
    private List<Request> items;
    private OnClickListener onClickListener = null;

    private SparseBooleanArray selected_items;
    private int current_selected_idx = -1;

    public void setOnClickListener(OnClickListener onClickListener) {
        this.onClickListener = onClickListener;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        public TextView title, total, address, date_time;
        public ImageView image;
        public RelativeLayout lyt_image;
        public RatingBar ratingBarAve;
        public View lyt_Return,lyt_ReturnPartial,lyt_Rate,lyt_received;
        public View lyt_parent;
        public Button btnConfirm,btnConfirmPartial,btnRate,btnReceived;


        public ViewHolder(View view) {
            super(view);
            title = (TextView) view.findViewById(R.id.title);
            total = (TextView) view.findViewById(R.id.total);
            address = (TextView) view.findViewById(R.id.address);
            date_time = (TextView) view.findViewById(R.id.date_time);
            image = (ImageView) view.findViewById(R.id.image);
            lyt_image = (RelativeLayout) view.findViewById(R.id.lyt_image);
            lyt_parent = (View) view.findViewById(R.id.lyt_parent);
            lyt_Return = (View) view.findViewById(R.id.lyt_Return);
            lyt_ReturnPartial = (View) view.findViewById(R.id.lyt_ReturnPartial);
            lyt_Rate = (View) view.findViewById(R.id.lyt_Rate);
            lyt_received = (View) view.findViewById(R.id.lyt_received);
            btnConfirm = (Button) view.findViewById(R.id.btnConfirm);
            btnReceived = (Button) view.findViewById(R.id.btnReceived);
            btnConfirmPartial = (Button) view.findViewById(R.id.btnConfirmPartial);
            btnRate = (Button) view.findViewById(R.id.btnRate);
            ratingBarAve = (RatingBar) view.findViewById(R.id.ratingBarAve);
        }
    }

    public AdapterListRequest(Context mContext, List<Request> items) {
        this.ctx = mContext;
        this.items = items;
        selected_items = new SparseBooleanArray();
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_request_return, parent, false);
        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, final int position) {
        final Request request = items.get(position);

        // displaying text view data
        holder.title.setText(request.title);
        holder.total.setText("₱ "+request.total);
        holder.address.setText(request.address);
        holder.date_time.setText(request.date_time);
        Tools.displayImageRoundUrl(ctx, holder.image, request.image);
        holder.lyt_parent.setActivated(selected_items.get(position, false));
        if(request.status1.equals("Item on Delivery") || request.status1.equals("Ready for Pickup")){
            holder.lyt_received.setVisibility(View.VISIBLE);
            holder.btnReceived.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showQuestionDialog("Confirmation",
                            "Are you confirming that you received the item?",
                             v,
                            holder,
                            request.request_key,
                            request.modeofdelivery,
                            request.title,
                            request.image,
                            request.yourname,
                            request.yourimg,
                            request.sellerid
                    );
                     }
            });
        }
        if(request.status1.equals("paid") ){
            holder.lyt_Rate.setVisibility(View.VISIBLE);
            holder.btnRate.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showRateDialog(request.sellerid,request.request_key,request.yourimg,request.yourname,request.title,request.completed_time,request.image,v);
                }
            });
        }
        if(request.status1.equals("rated") ){
            holder.ratingBarAve.setVisibility(View.VISIBLE);
            holder.ratingBarAve.setRating(request.lender_rating);
            //getRatingAve(request.request_key,request.sellerid,holder);
        }



        holder.lyt_parent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent;
                if(request.status.equals("pending")){
                    deleteNotif(currentid,0);
                    intent = new Intent(ctx, SentDetails.class);
                    intent.putExtra("yourname", request.yourname);
                    intent.putExtra("status", "pending");
                    intent.putExtra("requestkey", request.request_key);
                    ctx.startActivity(intent);
                }else if(request.status.equals("confirmed")){
                    deleteNotif(currentid,1);
                    intent = new Intent(ctx, SentDetailsConfirmed.class);
                    intent.putExtra("yourname", request.yourname);
                    intent.putExtra("status", "confirmed");
                    intent.putExtra("requestkey", request.request_key);
                    ctx.startActivity(intent);
                }else if(request.status.equals("paid")){
                    deleteNotif(currentid,2);
                    intent = new Intent(ctx, SentDetailsPaid.class);
                    intent.putExtra("yourname", request.yourname);
                    intent.putExtra("status", "paid");
                    intent.putExtra("requestkey", request.request_key);
                    ctx.startActivity(intent);
                }else{
                    deleteNotif(currentid,0);
                    intent = new Intent(ctx, SentDetails.class);
                    intent.putExtra("yourname", request.yourname);
                    intent.putExtra("status", request.status);
                    intent.putExtra("requestkey", request.request_key);
                    ctx.startActivity(intent);

                }
                if (onClickListener == null) return;
                onClickListener.onItemClick(v, request, position);
            }
        });

        holder.lyt_parent.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (onClickListener == null) return false;
                onClickListener.onItemLongClick(v, request, position);
                return true;
            }
        });



    }
    private void deleteNotif(String id, int type){
        DatabaseReference root= FirebaseDatabase.getInstance().getReference().child("notif_req_pending").child(id);
        if(type==0 ) root= FirebaseDatabase.getInstance().getReference().child("notif_req_pending").child(id);
        if(type==1 ) root= FirebaseDatabase.getInstance().getReference().child("notif_req_confirmed").child(id);
        if(type==2 ) root= FirebaseDatabase.getInstance().getReference().child("notif_req_paid").child(id);
        root.removeValue();

        DatabaseReference root1= FirebaseDatabase.getInstance().getReference().child("notif_req").child(id);
        root1.removeValue();
        DatabaseReference root2= FirebaseDatabase.getInstance().getReference().child("notif").child(id);
        root2.removeValue();
    }
    private void  getRatingAve(String orderkey, String sellerid, ViewHolder holder) {
        Query database = FirebaseDatabase.getInstance().getReference().child("shops").child(sellerid).child("review").orderByChild("orderkey").equalTo(orderkey);
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key = (String) childSnapShot.getKey();
                    float rating= parseFloat((Number) childSnapShot.child("rating").getValue());
                    String description= (String) childSnapShot.child("description").getValue();
                    Log.e("AdapterListRequest1:","rating ->"+String.valueOf(rating) );
                    Log.e("AdapterListRequest1:","description ->"+String.valueOf(description) );
                    holder.ratingBarAve.setVisibility(View.VISIBLE);
                    holder.ratingBarAve.setRating(rating);
                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }

    private void showRateDialog(String sellerid,String key,String myimg,String myname, String shopname, String completetime, String sellerimg,View v) {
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

                showRateQuestionDialog(title,msg,sellerid,key, myimg,myname,  rate,  description, date,v,dialog);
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
    float parseFloat(Number number){
        float val =0.0f;
        if(number!=null) val= number.floatValue();
        return val;

    }
    private void receiveOrderStatus(String key,String status1,String sellertitle, String sellerimg,String buyertitle, String buyerimg, String sellerid) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("status1",status1);
        root.updateChildren(map);
        sendNotification(
                "You successfully received your order from "+sellertitle
                ,"Item Received"
                ,sellerimg
                ,currentid);
        sendNotifAccBadge(currentid);

        sendNotification(
                buyertitle+" successfully received the ordered items"
                ,"Item Received"
                ,buyerimg
                ,sellerid);
        sendNotifAccBadge(sellerid);
        Log.e("FATAL_notif:","sending notif to ->"+sellerid);
    }



    private void showQuestionDialog(String title,String msg,View v,ViewHolder holder,String key, String status1,String sellertitle, String sellerimg,String buyertitle, String buyerimg, String sellerid) {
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
                String output="Item Delivered";
                if(status1.equals("Deliver"))  output="Item Delivered";
                if(status1.equals("Pickup"))  output="Item Received";
                receiveOrderStatus(key, output, sellertitle,  sellerimg, buyertitle,  buyerimg,  sellerid);
                dialog.dismiss();
                holder.lyt_received.setVisibility(View.GONE);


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
    private void showRateQuestionDialog(String title,String msg,String sellerid,String key,String myimg,String myname, float rate, String description,String date, View v,Dialog d) {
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
                updateRateStatus(sellerid,key,date,description,myimg,myname,rate);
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
    public  float round2(float number) {
        return BigDecimal.valueOf(number).setScale(2,BigDecimal.ROUND_HALF_UP).floatValue();
    }
    private void updateTotRevTrans(String sellerid) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("shops").child(sellerid);
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("shops").child(sellerid).child("review");
        root.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                float totrating = 0.0f;
                int count = (int) dataSnapshot.getChildrenCount();
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    float rating= parseFloat((Number) childSnapShot.child("rating").getValue());
                    totrating = totrating+rating;
                }
                    float tot_rev = round2(totrating/count);
                   ref.child("tot_rev").setValue(count);
                   ref.child("tot_trans").setValue(count);
                   ref.child("ave_rate").setValue(tot_rev);
                  Log.e("tot_rev:","tot_rev ->"+String.valueOf(tot_rev) );
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void updateRateStatus(String sellerid,String key,String date,String description,String img,String name,float rate) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("shops").child(sellerid).child("review");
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

        updateOrderStatus(key,rate);
        updateTotRevTrans(sellerid);
    }

     private void updateOrderStatus(String key, float rate) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("status1", "rated");
        map.put("lender_rate", rate);
        root.updateChildren(map);

         fetchOrderData(key);

    }
    public double parseDouble(Number number){
        double val =0;
        if(number!=null) val= number.doubleValue();
        return val;

    }
    private void fetchOrderData(String key){
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("orderrequest").orderByKey().equalTo(key);
        rootmembers.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String sellerimg = (String) childSnapShot.child("sellerimg").getValue();
                    String sellertitle = (String) childSnapShot.child("sellertitle").getValue();
                    String buyerid = (String) childSnapShot.child("buyerid").getValue();
                    String buyerimg = (String) childSnapShot.child("buyerimg").getValue();
                    String buyertitle = (String) childSnapShot.child("buyertitle").getValue();
                    String ownerid = (String) childSnapShot.child("ownerid").getValue();
                    float borrower_rate = parseFloat((Number) childSnapShot.child("borrower_rate").getValue());
                    float lender_rate = parseFloat((Number) childSnapShot.child("lender_rate").getValue());
                    Log.e("AdapterListRequest:","borrower_rate ->"+String.valueOf(lender_rate) );
                    setAllNotifRate(buyertitle, buyerimg, ownerid, sellertitle, sellerimg, lender_rate);
                }



            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void setAllNotifRate(String buyertitle,String buyerimg,String ownerid,String sellertitle,String sellerimg,float rate){
        //your notification
        sendNotification(
                "You successfully rated your order from "+sellertitle+" with "+rate+" stars."
                ,"Shop Rate Success"
                ,sellerimg
                ,currentid);

        //notification from seller
        sendNotification(
                buyertitle+" successfully rated your shop with "+ rate+" stars."
                ,"Shop Rate Success"
                ,buyerimg
                ,ownerid);
        sendNotifMainBadge(ownerid);
        sendNotifAccBadge(ownerid);
        sendNotifBorrBadge(ownerid);
        sendNotifBorrPaidBadge(ownerid);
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


    public Request getItem(int position) {
        return items.get(position);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }



    private void resetCurrentIndex() {
        current_selected_idx = -1;
    }

    public interface OnClickListener {
        void onItemClick(View view, Request obj, int pos);

        void onItemLongClick(View view, Request obj, int pos);
    }
}