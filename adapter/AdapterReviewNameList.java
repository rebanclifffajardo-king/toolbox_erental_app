package com.example.capstone.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.R;
import com.example.capstone.model.ReviewList;
import com.example.capstone.model.ReviewListName;
import com.example.capstone.utils.Tools;

import java.util.ArrayList;
import java.util.List;


public class AdapterReviewNameList extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<ReviewListName> items = new ArrayList<>();

    private Context ctx;




    public AdapterReviewNameList(Context context, List<ReviewListName> items) {
        this.items = items;
        ctx = context;
    }

    public class OriginalViewHolder extends RecyclerView.ViewHolder {
        public ImageView imgProf;
        public TextView txtName,txtDescription,txtDateTime;
        public RatingBar ratingBar;

        public OriginalViewHolder(View v) {
            super(v);
            imgProf = (ImageView) v.findViewById(R.id.imgProf);
            txtName = (TextView) v.findViewById(R.id.txtName);
            txtDescription = (TextView) v.findViewById(R.id.txtDescription);
            txtDateTime = (TextView) v.findViewById(R.id.txtDateTime);
            ratingBar = (RatingBar) v.findViewById(R.id.ratingBar);
        }
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder vh;
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review_name, parent, false);
        vh = new OriginalViewHolder(v);
        return vh;
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {
        if (holder instanceof OriginalViewHolder) {
            OriginalViewHolder view = (OriginalViewHolder) holder;

            final ReviewListName p = items.get(position);
            view.txtName.setText(p.name);
            view.txtDescription.setText(p.description);
            view.txtDateTime.setText(p.date);
            view.ratingBar.setRating(p.rating);
            Tools.displayImageRoundUrl(ctx, view.imgProf, p.img);

        }

    }



    @Override
    public int getItemCount() {
        return items.size();
    }





}