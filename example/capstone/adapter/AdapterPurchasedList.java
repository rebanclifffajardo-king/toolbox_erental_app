package com.example.capstone.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.R;
import com.example.capstone.model.OrderList;
import com.example.capstone.utils.Tools;

import java.util.ArrayList;
import java.util.List;


public class AdapterPurchasedList extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<OrderList> items = new ArrayList<>();

    private Context ctx;





    public AdapterPurchasedList(Context context, List<OrderList> items) {
        this.items = items;
        ctx = context;
    }

    public class OriginalViewHolder extends RecyclerView.ViewHolder {
        public TextView item_name,item_qty,item_price,item_days;
        public ImageView item_image;


        public OriginalViewHolder(View v) {

            super(v);
            item_name =  v.findViewById(R.id.item_name);
            item_qty =  v.findViewById(R.id.item_qty);
            item_price =  v.findViewById(R.id.item_price);
            item_image =  v.findViewById(R.id.item_image);
            item_days =  v.findViewById(R.id.item_days);


        }


    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder vh;
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_purchased, parent, false);
        vh = new OriginalViewHolder(v);
        return vh;
    }




    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {
        if (holder instanceof OriginalViewHolder) {
            OriginalViewHolder view = (OriginalViewHolder) holder;

            final OrderList p = items.get(position);
            view.item_name.setText(p.itemname);
            view.item_qty.setText("Qty : "+String.valueOf(p.quantity));
            view.item_price.setText("₱ "+String.format("%.2f", p.price));
            view.item_days.setText("Days : "+p.days);

            Tools.displayImageUrl(ctx, view.item_image, p.imgUrl);

        }

    }

    @Override
    public int getItemCount() {
        return items.size();
    }





}