package com.example.capstone.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.R;
import com.example.capstone.model.ReviewList;


import java.util.ArrayList;
import java.util.List;


public class AdapterReviewList extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<ReviewList> items = new ArrayList<>();

    private Context ctx;




    public AdapterReviewList(Context context, List<ReviewList> items) {
        this.items = items;
        ctx = context;
    }

    public class OriginalViewHolder extends RecyclerView.ViewHolder {
        public TextView txtNameRev;
        public RatingBar appCompatRatingBar;

        public OriginalViewHolder(View v) {
            super(v);
            txtNameRev = (TextView) v.findViewById(R.id.txtNameRev);
            appCompatRatingBar = (RatingBar) v.findViewById(R.id.appCompatRatingBar);
        }
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder vh;
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review, parent, false);
        vh = new OriginalViewHolder(v);
        return vh;
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {
        if (holder instanceof OriginalViewHolder) {
            OriginalViewHolder view = (OriginalViewHolder) holder;

            final ReviewList p = items.get(position);
            view.txtNameRev.setText(p.reviewname);
            view.appCompatRatingBar.setRating(p.rating);


        }

    }



    @Override
    public int getItemCount() {
        return items.size();
    }





}