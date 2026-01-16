package com.example.capstone.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.ListItem;
import com.example.capstone.R;
import com.example.capstone.model.ShopCategory;
import com.example.capstone.myaccount.MyToolsAdd;
import com.example.capstone.utils.Tools;

import java.util.ArrayList;
import java.util.List;


public class AdapterGridShopCategoryNo extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<ShopCategory> items = new ArrayList<>();

    private Context ctx;
    private OnItemClickListener mOnItemClickListener;

    public interface OnItemClickListener {
        void onItemClick(View view, ShopCategory obj, int position);
    }

    public void setOnItemClickListener(final OnItemClickListener mItemClickListener) {
        this.mOnItemClickListener = mItemClickListener;
    }

    public AdapterGridShopCategoryNo(Context context, List<ShopCategory> items) {
        this.items = items;
        ctx = context;
    }

    public class OriginalViewHolder extends RecyclerView.ViewHolder {
        public ImageView image;
        public TextView title;
        public TextView total;
        public View lyt_parent;

        public OriginalViewHolder(View v) {
            super(v);
            image = (ImageView) v.findViewById(R.id.profImg);
            title = (TextView) v.findViewById(R.id.title);
            total = (TextView) v.findViewById(R.id.total);
            lyt_parent = (View) v.findViewById(R.id.lyt_parent);
        }
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder vh;
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_shop_category_card_no, parent, false);
        vh = new OriginalViewHolder(v);
        return vh;
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {
        if (holder instanceof OriginalViewHolder) {
            OriginalViewHolder view = (OriginalViewHolder) holder;

            ShopCategory p = items.get(position);
            view.title.setText(p.title);
            view.total.setText(p.total);
           // Tools.displayImageUrl(ctx, view.image, p.img);
       //     view.image.setImageDrawable(p.img);
            // view.image.setImageResource(R.drawable.icon_handtool);
              view.image.setImageResource(p.image);


            view.lyt_parent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(ctx, MyToolsAdd.class);
                intent.putExtra("category", p.title);
                ctx.startActivity(intent);


            }
            });


        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

}