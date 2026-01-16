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
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatRatingBar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.R;
import com.example.capstone.model.Request;
import com.example.capstone.model.ReturnList;
import com.example.capstone.myaccount.ReceivedDetails;
import com.example.capstone.myaccount.ReceivedDetailsConfirmed;
import com.example.capstone.myaccount.ReceivedDetailsPaid;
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

import pl.droidsonroids.gif.GifImageView;

public class AdapterListRequestPaid extends RecyclerView.Adapter<AdapterListRequestPaid.ViewHolder> {
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private AdapterReturnListOwner  rAdapter;
    private Context ctx;
    private List<Request> items;

    private OnClickListener onClickListener = null;
    private OnItemClickListener mOnItemClickListener;
    private SparseBooleanArray selected_items;
    private int current_selected_idx = -1;
    double total_late_amt;
    public interface OnItemClickListener {
        void onItemClick(View view, Request obj, int pos);
    }
    public void setOnClickListener(OnClickListener onClickListener) {
        this.onClickListener = onClickListener;
    }
    public void setOnItemClickListener(final OnItemClickListener mItemClickListener) {
        this.mOnItemClickListener = mItemClickListener;
    }
    public class ViewHolder extends RecyclerView.ViewHolder {

        public TextView title, total, address, date_time;
        public ImageView image;
        public RelativeLayout lyt_image;
        public RatingBar ratingBarAve;
        public View lyt_Return,lyt_ReturnPartial,lyt_Rate;
        public View lyt_parent;
        public Button btnConfirm,btnConfirmPartial,btnRate;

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
            btnConfirm = (Button) view.findViewById(R.id.btnConfirm);
            btnConfirmPartial = (Button) view.findViewById(R.id.btnConfirmPartial);
            btnRate = (Button) view.findViewById(R.id.btnRate);
            ratingBarAve = (RatingBar) view.findViewById(R.id.ratingBarAve);
        }
    }

    public AdapterListRequestPaid(Context mContext, List<Request> items) {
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

        if(request.status1.equals("Waiting for Return Confirmation from Owner")){
            holder.btnConfirm.setText("CONFIRM PAID ");
            holder.lyt_Return.setVisibility(View.VISIBLE);
            holder.btnConfirm.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                 //   showConfirmReturnDialog(request.request_key);
                    showQuestionDialog(
                            "Confirmation"
                            ,"Are you confirming that the items are paid by the borrower?"
                            ,request.request_key
                               ,v);
                }
            });
        }
        if(request.status1.equals("Item Delivered") || request.status1.equals("Item Received") ){
         checkReturnedItems(holder,request.request_key);
        }
        /*
        if(request.status1.equals("paid") ){
            holder.lyt_Rate.setVisibility(View.VISIBLE);
            holder.btnRate.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showRateDialog(request.sellerid,request.request_key,request.yourimg,request.yourname,request.title,request.completed_time,request.image,v);
                }
            });
        }

         */
      //  if(request.status1.equals("rated") )getRatingAve(request.request_key,request.sellerid,holder);
        if(request.lender_rated.equals("yes")) {
            holder.ratingBarAve.setVisibility(View.VISIBLE);
            holder.ratingBarAve.setRating(request.borrower_rating);
         //  getRatingAve(request.request_key,request.buyerid,holder);
        }

        if(request.lender_rated.equals("no") && request.status1.equals("rated") ) {
            holder.lyt_Rate.setVisibility(View.VISIBLE);
            holder.btnRate.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showRateDialog(request.buyershopid,request.request_key,request.yourimg,request.yourname,request.title,request.completed_time,request.image,v);
                }
            });
        }


        holder.lyt_parent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent;

                if(request.status.equals("pending")){
                    deleteNotif(currentid,0);
                    intent = new Intent(ctx, ReceivedDetails.class);
                    intent.putExtra("yourname", request.yourname);
                    intent.putExtra("status", "pending");
                    intent.putExtra("requestkey", request.request_key);
                    ctx.startActivity(intent);
                }else if(request.status.equals("confirmed")){
                    deleteNotif(currentid,1);
                    intent = new Intent(ctx, ReceivedDetailsConfirmed.class);
                    intent.putExtra("yourname", request.yourname);
                    intent.putExtra("status", "confirmed");
                    intent.putExtra("requestkey", request.request_key);
                    ctx.startActivity(intent);
                }else if(request.status.equals("paid")){
                    deleteNotif(currentid,2);
                    intent = new Intent(ctx, ReceivedDetailsPaid.class);
                    intent.putExtra("yourname", request.yourname);
                    intent.putExtra("status", "paid");
                    intent.putExtra("requestkey", request.request_key);
                    ctx.startActivity(intent);
                }else{
                    deleteNotif(currentid,0);
                    intent = new Intent(ctx, ReceivedDetails.class);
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
        DatabaseReference root= FirebaseDatabase.getInstance().getReference().child("notif_borr_pending").child(id);
        if(type==0 ) root= FirebaseDatabase.getInstance().getReference().child("notif_borr_pending").child(id);
        if(type==1 ) root= FirebaseDatabase.getInstance().getReference().child("notif_borr_confirmed").child(id);
        if(type==2 ) root= FirebaseDatabase.getInstance().getReference().child("notif_borr_paid").child(id);
        root.removeValue();

        DatabaseReference root1= FirebaseDatabase.getInstance().getReference().child("notif_borr").child(id);
        root1.removeValue();
        DatabaseReference root2= FirebaseDatabase.getInstance().getReference().child("notif").child(id);
        root2.removeValue();
    }
    private void  getRatingAve(String orderkey,String sellerid,ViewHolder holder) {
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

    private void  checkReturnedItems(ViewHolder holder, String requestkey) {
        Query database = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(requestkey).child("items").orderByChild("isreturn").equalTo("yes");
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                if( dataSnapshot.getChildrenCount()>0){
                    holder.lyt_ReturnPartial.setVisibility(View.VISIBLE);
                    holder.btnConfirmPartial.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            showDialogReturnItems(requestkey,v);
                        }
                    });

                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }

    private void showDialogReturnItems(String requestkey,View v) {
        final Dialog dialog = new Dialog(v.getRootView().getContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.dialog_return_items);
        dialog.setCancelable(true);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;


        final ImageButton btnCloseReturn = (ImageButton) dialog.findViewById(R.id.btnCloseReturn);
        final RecyclerView recycler_item_return = (RecyclerView) dialog.findViewById(R.id.recycler_item_return);
        final GifImageView gificon = (GifImageView) dialog.findViewById(R.id.gificon);
        final TextView total_penalty = (TextView) dialog.findViewById(R.id.total_penalty);
        final TextView total_penaltylbl = (TextView) dialog.findViewById(R.id.total_penaltylbl);
        gificon.setVisibility(View.VISIBLE);
        recycler_item_return.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager =new LinearLayoutManager(v.getRootView().getContext());
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        recycler_item_return.setLayoutManager(linearLayoutManager);

        getItemReturnData(requestkey,recycler_item_return,gificon,total_penalty,total_penaltylbl);

        btnCloseReturn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }


    public double parseDouble(Number number){
        double val =0;
        if(number!=null) val= number.doubleValue();
        return val;

    }

 private void getItemReturnData(String requestkey,RecyclerView recycler_item_return,GifImageView gificon,TextView total_penalty,TextView total_penaltylbl) {
         total_late_amt=0; //for database
        List<ReturnList> items = new ArrayList<ReturnList>();
        rAdapter = new AdapterReturnListOwner(ctx, items);
        recycler_item_return.setAdapter(rAdapter);
        DatabaseReference database = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(requestkey).child("items");
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                rAdapter = new AdapterReturnListOwner(ctx, items);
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
                    obj.isreturn = isreturn;
                    obj.days_late = days_late;
                    obj.late_amt = late_amt;
                    obj.late_total = late_total;
                    obj.requestkey = requestkey;
                    items.add(obj);


                }
                rAdapter = new AdapterReturnListOwner(ctx, items);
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

    private void showRateDialog(String buyershopid,String key,String myimg,String myname, String shopname, String completetime, String sellerimg,View v) {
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

                showRateQuestionDialog(title,msg,buyershopid,key, myimg,myname,  rate,  description, date,v,dialog);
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
    private void showRateQuestionDialog(String title,String msg,String buyershopid,String key,String myimg,String myname, float rate, String description,String date, View v,Dialog d) {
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
                updateRateStatusBuyer(buyershopid,key,date,description,myimg,myname,rate);
                fetchOrderDataforRate( key);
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
    private void fetchOrderDataforRate(String key){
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
                    float lender_rate = parseFloat( (Number) childSnapShot.child("lender_rate").getValue());
                    float borrower_rate = parseFloat( (Number) childSnapShot.child("borrower_rate").getValue());

                    setAllNotifRate(buyertitle, buyerimg, buyerid, sellertitle, sellerimg, borrower_rate);
                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }

    private void showQuestionDialog(String title,String msg,String key,View v) {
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
                String remarks = "The items has been successfully paid by the borrower";
                String status = "paid";
                updateReturnStatus(status,remarks,key);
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
    public Request getItem(int position) {
        return items.get(position);
    }
    private void updateRateStatusBuyer(String buyershopid,String key,String date,String description,String img,String name,float rate) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("shops").child(buyershopid).child("review");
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
        updateOrderStatusLender(key,rate);


    }
    private void setAllNotifRate(String buyertitle,String buyerimg,String buyerid,String sellertitle,String sellerimg,float rate){
        //your notification
        sendNotification(
                "You successfully rated your transaction from "+buyertitle+" with "+rate+" stars."
                ,"Borrower Rate Success"
                ,buyerimg
                ,currentid);

        //notification from buyer
        sendNotification(
                sellertitle+" successfully rated you with "+ rate+" stars."
                ,"Lender Rate Success"
                ,sellerimg
                ,buyerid);

        sendNotifAccBadge(currentid);
        sendNotifBorrPaidBadge(currentid);

        sendNotifAccBadge(buyerid);
        sendNotifReqPaidBadge(buyerid);
    }
    private void updateOrderStatusLender(String key,float rate) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("lender_rated", "yes");
        map.put("borrower_rate", rate);
        root.updateChildren(map);
    }
    private void updateReturnStatus(String status,String remarks,String key) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("orderrequest");
        root = root.child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("status1", status);
        map.put("status", status);
        map.put("remarks",remarks);
        map.put("completed_time",setCurrentDate()+" "+setCurrentTime());
        root.updateChildren(map);

        fetchOrderItemQty(key);
        fetchOrderData(key);
    }
    private void updateTotTrans(String sellerid) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("shops").child(sellerid);
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int tot_trans = (int) dataSnapshot.child("tot_trans").getValue(Integer.class);
                int newTot_trans =tot_trans+1;
                ref.child("tot_trans").setValue(newTot_trans);

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void fetchOrderData(String key){
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("orderrequest").orderByKey().equalTo(key);
       rootmembers.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String sellerid= (String) childSnapShot.child("sellerid").getValue();
                    String sellerimg= (String) childSnapShot.child("sellerimg").getValue();
                    String sellertitle= (String) childSnapShot.child("sellertitle").getValue();
                    String buyerid= (String) childSnapShot.child("buyerid").getValue();
                    String buyerimg= (String) childSnapShot.child("buyerimg").getValue();
                    String buyertitle= (String) childSnapShot.child("buyertitle").getValue();
                    setAllNotifPaid( buyertitle, buyerimg, buyerid,  sellertitle, sellerimg);
                    updateTotTrans(sellerid);
                }



            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }

    private void setAllNotifPaid(String buyertitle,String buyerimg,String buyerid, String sellertitle,String sellerimg){
        //your notification
        sendNotification(
                "The items has been successfully returned and paid by "+buyertitle
                ,"Order Returned and Paid"
                ,buyerimg
                ,currentid);
        sendNotifMainBadge(currentid);
        sendNotifAccBadge(currentid);
        sendNotifBorrBadge(currentid);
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
    public int parseInt(Number number){
        int val =0;
        if(number!=null) val= number.intValue();
        return val;

    }
    private void fetchOrderItemQty(String key){


        Query root = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(key).child("items").orderByChild("isreturn").equalTo("no");

        root.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    int qty=  parseInt((Number) childSnapShot.child("qty").getValue());
                    String itemkey= (String)  childSnapShot.getKey();
                   updateItemsQty(key,itemkey,qty);
                    /*

                    HashMap<String, Object> map = new HashMap<String, Object>();
                    map.put("itemkey", itemkey);
                    map.put("quantity", qty);
                    maplist.put(key, map);
                    */

                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }


    private void updateItemsQty(String requestkey,String key,int qty) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(requestkey).child("items").child(key);
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("items").child(key);
        root.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                int maxqty = parseInt((Number) dataSnapshot.child("maxqty").getValue());
                root.child("maxqty").setValue(maxqty + qty);
                ref.child("isreturn").setValue("yes");
                Log.e("maxqty:", "maxqty for " + key + " ->" + String.valueOf(maxqty + qty));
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