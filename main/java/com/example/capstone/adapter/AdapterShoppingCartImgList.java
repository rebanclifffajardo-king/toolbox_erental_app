package com.example.capstone.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.R;
import com.example.capstone.model.Cart;
import com.example.capstone.utils.Tools;

import java.util.ArrayList;
import java.util.List;


public class AdapterShoppingCartImgList extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<Cart> items = new ArrayList<>();

    private Context ctx;




    public AdapterShoppingCartImgList(Context context, List<Cart> items) {
        this.items = items;
        ctx = context;
    }

    public class OriginalViewHolder extends RecyclerView.ViewHolder {

        public ImageView imgitem;

        public OriginalViewHolder(View v) {
            super(v);

            imgitem =   v.findViewById(R.id.imgitem);

        }
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder vh;
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_shoppingcart_img, parent, false);
        vh = new OriginalViewHolder(v);
        return vh;
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {
        if (holder instanceof OriginalViewHolder) {
            OriginalViewHolder view = (OriginalViewHolder) holder;

            final Cart p = items.get(position);

            Tools.displayImageOriginal(ctx, view.imgitem, p.imgUrl);


        }

    }



    @Override
    public int getItemCount() {
        return items.size();
    }





}