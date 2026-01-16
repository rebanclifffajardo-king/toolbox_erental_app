package com.example.capstone.adapter;


import android.content.Context;
import android.content.Intent;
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
import com.example.capstone.model.Inbox;
import com.example.capstone.model.Notif;
import com.example.capstone.myaccount.MessagesDirect;
import com.example.capstone.myaccount.MessagesList;
import com.example.capstone.myaccount.ReceivedDetails;
import com.example.capstone.myaccount.SentDetails;
import com.example.capstone.utils.Tools;

import java.util.ArrayList;
import java.util.List;

public class AdapterListInbox extends RecyclerView.Adapter<AdapterListInbox.ViewHolder> implements Filterable {

    private Context ctx;
    private List<Inbox> items;
    private List<Inbox> itemsFiltered;
    private OnClickListener onClickListener = null;
   private OnItemClickListener mOnItemClickListener;
    private SparseBooleanArray selected_items;
    private int current_selected_idx = -1;

    public void setOnClickListener(OnClickListener onClickListener) {
        this.onClickListener = onClickListener;
    }
   public void setOnItemClickListener(final OnItemClickListener mItemClickListener) {
        this.mOnItemClickListener = mItemClickListener;
    }
    public class ViewHolder extends RecyclerView.ViewHolder {

        public TextView txtName, txtMessage, txtDateTime,image_letter;
        public ImageView ImgProf;
        public RelativeLayout lyt_checked, lyt_image;
        public View lyt_parent;

        public ViewHolder(View view) {
            super(view);
            txtName = (TextView) view.findViewById(R.id.txtName);
            txtMessage = (TextView) view.findViewById(R.id.txtMessage);
            txtDateTime = (TextView) view.findViewById(R.id.txtDateTime);
            image_letter = (TextView) view.findViewById(R.id.image_letter);
            ImgProf = (ImageView) view.findViewById(R.id.ImgProf);
            lyt_checked = (RelativeLayout) view.findViewById(R.id.lyt_checked);
            lyt_image = (RelativeLayout) view.findViewById(R.id.lyt_image);
            lyt_parent = (View) view.findViewById(R.id.lyt_parent);
        }
    }

    public AdapterListInbox(Context mContext, List<Inbox> items) {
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
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence charSequence) {
                String charString = charSequence.toString();
                if (charString.isEmpty()) {
                    itemsFiltered = items;
                } else {
                    List<Inbox> filteredList = new ArrayList<>();
                    for (Inbox row : items) {

                        // name match condition. this might differ depending on your requirement
                        // here we are looking for name or phone number match
                        if (row.from.toLowerCase().contains(charString.toLowerCase()) || row.from.contains(charSequence)
                                || row.message.toLowerCase().contains(charString.toLowerCase()) || row.message.contains(charSequence)) {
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
                itemsFiltered = (ArrayList<Inbox>) filterResults.values;
                notifyDataSetChanged();
            }
        };
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
     //   View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_inbox, parent, false);
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_messages, parent, false);
        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, final int position) {
        final Inbox inbox = itemsFiltered.get(position);

        // displaying text view data
        holder.txtName.setText(inbox.from);
        holder.txtMessage.setText(inbox.message);
    //    holder.txtDateTime.setText(inbox.date + " "+inbox.time);
        holder.txtDateTime.setText(inbox.time);
        holder.image_letter.setText(inbox.from.substring(0, 1));

        holder.lyt_parent.setActivated(selected_items.get(position, false));

/*

        holder.lyt_parent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent= new Intent(ctx, MessagesList.class);
                intent.putExtra("key_receiver", inbox.key);
                intent.putExtra("from", inbox.from);
                intent.putExtra("status", inbox.status);
                intent.putExtra("img", inbox.imgUrl);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
                ctx.startActivity(intent);


            }
        });

 */
    holder.lyt_parent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onClickListener == null) return;
                onClickListener.onItemClick(v, inbox, position);
            }
        });
    /*
        holder.lyt_parent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (mOnItemClickListener != null) {
                    mOnItemClickListener.onItemClick(view, items.get(position), position);
                }
            }
        });
*/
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




    private void displayImage(ViewHolder holder, Inbox inbox) {
        if (inbox.imgUrl != null) {
           // Tools.displayImageRound(ctx, holder.ImgProf, inbox.image);
            Tools.displayImageRoundUrl(ctx, holder.ImgProf,inbox.imgUrl);
            holder.ImgProf.setColorFilter(null);
            holder.image_letter.setVisibility(View.GONE);
        } else {
            holder.ImgProf.setImageResource(R.drawable.shape_circle);
            holder.ImgProf.setColorFilter(inbox.color);
            holder.image_letter.setVisibility(View.VISIBLE);
        }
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

   /* public Inbox getItem(int position) {
        return items.get(position);
    }

    */

    @Override
    public int getItemCount() {
        return itemsFiltered.size();
    }

     public interface OnItemClickListener {
        void onItemClick(View view, Inbox obj, int pos);
    }

    public Inbox getItem(int position) {
        return itemsFiltered.get(position);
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
        void onItemClick(View view, Inbox obj, int pos);

        void onItemLongClick(View view, Inbox obj, int pos);
    }
}