package com.example.capstone.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.R;
import com.example.capstone.model.ReviewListName;
import com.example.capstone.model.WalletInfo;
import com.example.capstone.utils.Tools;

import java.util.ArrayList;
import java.util.List;


public class AdapterWallet extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<WalletInfo> items = new ArrayList<>();

    private Context ctx;




    public AdapterWallet(Context context, List<WalletInfo> items) {
        this.items = items;
        ctx = context;
    }

    public class OriginalViewHolder extends RecyclerView.ViewHolder {
        public ImageView imgType;
        public TextView txtType,txtDateTime,txtAmount;


        public OriginalViewHolder(View v) {
            super(v);
            imgType = (ImageView) v.findViewById(R.id.imgType);
            txtType = (TextView) v.findViewById(R.id.txtType);
            txtAmount = (TextView) v.findViewById(R.id.txtAmount);
            txtDateTime = (TextView) v.findViewById(R.id.txtDateTime);

        }
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder vh;
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_wallet, parent, false);
        vh = new OriginalViewHolder(v);
        return vh;
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {
        if (holder instanceof OriginalViewHolder) {
            OriginalViewHolder view = (OriginalViewHolder) holder;

            final WalletInfo p = items.get(position);
            view.txtType.setText(p.type);
            view.txtDateTime.setText(p.date+" "+p.time);

       if(p.type.equals("Transfer")) {
           view.txtAmount.setText("- ₱ "+String.valueOf(String.format("%.2f", p.amount)));
           view.txtAmount.setTextColor(Color.RED);
           view.imgType.setImageDrawable(ctx.getResources().getDrawable(R.drawable.ic_transfer));
       }
       if(p.type.equals("Top-up")) {
           view.txtAmount.setText("+ ₱ "+String.valueOf(String.format("%.2f", p.amount)));
       }
         if(p.type.equals("Received")) {
             view.txtAmount.setTextColor(Color.GREEN);
           view.txtAmount.setText("+ ₱ "+String.valueOf(String.format("%.2f", p.amount)));
       }

        if(p.type.equals("Payment")) {
            view.txtAmount.setText("- ₱ "+String.valueOf(String.format("%.2f", p.amount)));
            view.txtAmount.setTextColor(Color.RED);
            view.imgType.setImageDrawable(ctx.getResources().getDrawable(R.drawable.icon_peso1));
        }
        }

    }



    @Override
    public int getItemCount() {
        return items.size();
    }





}