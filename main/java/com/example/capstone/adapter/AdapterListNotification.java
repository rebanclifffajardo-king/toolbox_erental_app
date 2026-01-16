package com.example.capstone.adapter;


import android.content.Context;
import android.util.SparseBooleanArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.R;

import com.example.capstone.model.Notif;
import com.example.capstone.model.ShopProduct;
import com.example.capstone.utils.Tools;

import java.util.ArrayList;
import java.util.List;

public class AdapterListNotification extends RecyclerView.Adapter<AdapterListNotification.ViewHolder> implements Filterable {

    private Context ctx;
    private List<Notif> items;
    private List<Notif> itemsFiltered;
    private OnClickListener onClickListener = null;

    private SparseBooleanArray selected_items;
    private int current_selected_idx = -1;

    public void setOnClickListener(OnClickListener onClickListener) {
        this.onClickListener = onClickListener;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        public TextView txtTitle, txtDescription, txtDateTime, txtTime;
        public ImageView image;
        public View lyt_parent;
        public RelativeLayout lyt_checked, lyt_image;

        public ViewHolder(View view) {
            super(view);
            txtTitle = (TextView) view.findViewById(R.id.txtTitle);
            txtDescription = (TextView) view.findViewById(R.id.txtDescription);
            txtDateTime = (TextView) view.findViewById(R.id.txtDateTime);
            txtTime = (TextView) view.findViewById(R.id.txtTime);
            image = (ImageView) view.findViewById(R.id.image);
            lyt_parent = (View) view.findViewById(R.id.lyt_parent);
            lyt_checked = (RelativeLayout) view.findViewById(R.id.lyt_checked);
            lyt_image = (RelativeLayout) view.findViewById(R.id.lyt_image);
        }
    }
    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence charSequence) {
                String charString = charSequence.toString();
                if (charString.isEmpty()) {
                    itemsFiltered = items;
                } else {
                    List<Notif> filteredList = new ArrayList<>();
                    for (Notif row : items) {

                        // name match condition. this might differ depending on your requirement
                        // here we are looking for name or phone number match
                        if (row.title.toLowerCase().contains(charString.toLowerCase()) || row.title.contains(charSequence)
                       || row.description.toLowerCase().contains(charString.toLowerCase()) || row.description.contains(charSequence)) {
                            filteredList.add(row);
                        }
                    }

                    itemsFiltered = filteredList;
                }

                FilterResults filterResults = new FilterResults();
                filterResults.values = itemsFiltered;
                return filterResults;
            }

            @Override
            protected void publishResults(CharSequence charSequence, FilterResults filterResults) {
                itemsFiltered = (ArrayList<Notif>) filterResults.values;
                notifyDataSetChanged();
            }
        };
    }
    public AdapterListNotification(Context mContext, List<Notif> items) {
        this.ctx = mContext;
        this.items = items;
        this.itemsFiltered = items;
        selected_items = new SparseBooleanArray();
    }
    public void remove(Notif item) {
        int position = itemsFiltered.indexOf(item);
        //  peopleListFiltered.remove(position);
        items.remove(position);
        notifyItemRemoved(position);
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notif, parent, false);
        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, final int position) {
        final Notif inbox = itemsFiltered.get(position);

        // displaying text view data
        holder.txtTitle.setText(inbox.title);
        holder.txtDescription.setText(inbox.description);
        holder.txtDateTime.setText(inbox.date);
        holder.txtTime.setText(inbox.time);


        holder.lyt_parent.setActivated(selected_items.get(position, false));

        holder.lyt_parent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onClickListener == null) return;
                onClickListener.onItemClick(v, inbox, position);
            }
        });

        holder.lyt_parent.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (onClickListener == null) return false;
                onClickListener.onItemLongClick(v, inbox, position);
                return true;
            }
        });

        toggleCheckedIcon(holder, position);
       displayImage(holder, inbox);

    }
    public Notif getItem(int position) {
        return itemsFiltered.get(position);
    }
    private void toggleCheckedIcon(ViewHolder holder, int position) {
        if (selected_items.get(position, false)) {
            holder.lyt_image.setVisibility(View.GONE);
            holder.lyt_checked.setVisibility(View.VISIBLE);
            if (current_selected_idx == position) resetCurrentIndex();
        } else {
            holder.lyt_checked.setVisibility(View.GONE);
            holder.lyt_image.setVisibility(View.VISIBLE);
            if (current_selected_idx == position) resetCurrentIndex();
        }
    }
    private void displayImage(ViewHolder holder, Notif notif) {
        if (notif.img != null) {
            Tools.displayImageRoundUrl(ctx, holder.image,notif.img);
            holder.image.setColorFilter(null);

        } else {
            holder.image.setImageResource(R.drawable.shape_circle);
            holder.image.setColorFilter(notif.color);
            holder.image.setImageResource(R.drawable.icon_notif);

        }
    }


/*
    public Notif getItem(int position) {
        return items.get(position);
    }

 */

    @Override
    public int getItemCount() {
        return itemsFiltered.size();
    }

    public void toggleSelection(int pos) {
        current_selected_idx = pos;
        if (selected_items.get(pos, false)) {
            selected_items.delete(pos);
        } else {
            selected_items.put(pos, true);
        }
        notifyItemChanged(pos);
    }

    public void clearSelections() {
        selected_items.clear();
        notifyDataSetChanged();
    }

    public int getSelectedItemCount() {
        return selected_items.size();
    }

    public List<Integer> getSelectedItems() {
        List<Integer> items = new ArrayList<>(selected_items.size());
        for (int i = 0; i < selected_items.size(); i++) {
            items.add(selected_items.keyAt(i));
        }
        return items;
    }

    public void removeData(int position) {
        itemsFiltered.remove(position);
        resetCurrentIndex();
    }

    private void resetCurrentIndex() {
        current_selected_idx = -1;
    }

    public interface OnClickListener {
        void onItemClick(View view, Notif obj, int pos);

        void onItemLongClick(View view, Notif obj, int pos);
    }
}