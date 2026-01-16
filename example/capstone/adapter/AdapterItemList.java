package com.example.capstone.adapter;

import android.app.Dialog;
import android.content.Context;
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
import com.example.capstone.utils.Tools;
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


public class AdapterItemList extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private List<ItemDisplayList> items = new ArrayList<>();

    private Context ctx;





    public AdapterItemList(Context context, List<ItemDisplayList> items) {
        this.items = items;
        ctx = context;
    }

    public class OriginalViewHolder extends RecyclerView.ViewHolder {
        public TextView item_name,item_qty,item_days,item_price,item_total,item_rating,item_date;
        public ImageView item_image;
        public RatingBar ratingBarAve;


        public OriginalViewHolder(View v) {

            super(v);
            item_name =  v.findViewById(R.id.item_name);
            item_qty =  v.findViewById(R.id.item_qty);
            item_price =  v.findViewById(R.id.item_price);
            item_image =  v.findViewById(R.id.item_image);
            item_date =  v.findViewById(R.id.item_date);
            item_days =  v.findViewById(R.id.item_days);
            ratingBarAve =  v.findViewById(R.id.ratingBarAve);
            item_total =  v.findViewById(R.id.item_total);
            item_rating =  v.findViewById(R.id.item_rating);



        }


    }


    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder vh;
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_display, parent, false);
        vh = new OriginalViewHolder(v);
        return vh;
    }




    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {
        if (holder instanceof OriginalViewHolder) {
            OriginalViewHolder view = (OriginalViewHolder) holder;

            final ItemDisplayList p = items.get(position);
            view.item_name.setText(p.itemname);
            view.item_date.setText(p.rent_date);
            view.item_qty.setText("Qty : "+String.valueOf(p.quantity));
            view.item_price.setText("₱ "+String.format("%.2f", p.price));
            view.item_total.setText("₱ "+String.format("%.2f", p.total));
            view.item_days.setText("Days : "+p.days);
            view.ratingBarAve.setRating(p.rating);
            view.item_rating.setText(String.format("%.1f", p.rating));


            Tools.displayImageUrl(ctx, view.item_image, p.imgUrl);




        }

    }

    @Override
    public int getItemCount() {
        return items.size();
    }





}