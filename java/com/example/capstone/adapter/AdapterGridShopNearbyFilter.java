package com.example.capstone.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.R;
import com.example.capstone.model.ShopNearby;
import com.example.capstone.model.ShopNearby;
import com.example.capstone.utils.ItemAnimation;
import com.example.capstone.utils.Tools;

import java.util.ArrayList;
import java.util.List;


public class AdapterGridShopNearbyFilter extends RecyclerView.Adapter<RecyclerView.ViewHolder> implements Filterable {

    private List<ShopNearby> items;
    private List<ShopNearby> itemsFiltered;

    private Context ctx;
    private OnItemClickListener mOnItemClickListener;
    private OnMoreButtonClickListener onMoreButtonClickListener;


    public void setOnItemClickListener(final OnItemClickListener mItemClickListener) {
        this.mOnItemClickListener = mItemClickListener;
    }

    public void setOnMoreButtonClickListener(final OnMoreButtonClickListener onMoreButtonClickListener) {
        this.onMoreButtonClickListener = onMoreButtonClickListener;
    }

    public AdapterGridShopNearbyFilter(Context context, List<ShopNearby> items) {
        this.items = items;
        this.itemsFiltered = items;
        ctx = context;
    }

    public class OriginalViewHolder extends RecyclerView.ViewHolder {
        public ImageView image;
        public TextView title;
       // public TextView txttrans;
        public TextView txtdistance;
        public TextView txtRating;
        //public TextView txttotitems;
        public TextView txtName;
        public ImageButton more;
        public RatingBar itemrating;
        public View lyt_parent;

        public OriginalViewHolder(View v) {
            super(v);
            image = (ImageView) v.findViewById(R.id.profImg);
            title = (TextView) v.findViewById(R.id.title);
            txtName = (TextView) v.findViewById(R.id.txtName);
            txtdistance = (TextView) v.findViewById(R.id.txtdistance);
          //  txttrans = (TextView) v.findViewById(R.id.txttrans);
            txtRating = (TextView) v.findViewById(R.id.txtRating);
          //  txttotitems = (TextView) v.findViewById(R.id.txttotitems);
            more = (ImageButton) v.findViewById(R.id.more);
            itemrating = (RatingBar) v.findViewById(R.id.itemrating);
            lyt_parent = (View) v.findViewById(R.id.lyt_parent);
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
                    List<ShopNearby> filteredList = new ArrayList<>();
                    for (ShopNearby row : items) {

                        // name match condition. this might differ depending on your requirement
                        // here we are looking for name or phone number match
                        if (row.title.toLowerCase().contains(charString.toLowerCase()) || row.title.contains(charSequence)) {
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
                itemsFiltered = (ArrayList<ShopNearby>) filterResults.values;
                notifyDataSetChanged();
            }
        };
    }
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder vh;
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_shop_nearby_card, parent, false);
        vh = new OriginalViewHolder(v);
        return vh;
    }
    public void remove(ShopNearby item) {
        int position = itemsFiltered.indexOf(item);
        //  peopleListFiltered.remove(position);
        items.remove(position);
        notifyItemRemoved(position);
    }
    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {
        if (holder instanceof OriginalViewHolder) {
            OriginalViewHolder view = (OriginalViewHolder) holder;

            final ShopNearby p = itemsFiltered.get(position);
             view.title.setText(p.title);
             view.txtName.setText(p.ownername);
              view.txtRating.setText(String.format("%.1f", p.ave_rate)+" ");
            // view.txtRating.setText(String.valueOf(Math.round(p.ave_rate)));
           // view.txttrans.setText(String.valueOf( p.tot_trans));
          //   view.txttotitems.setText(String.valueOf( p.tot_items));
             view.itemrating.setRating((float) p.ave_rate);
             view.txtdistance.setText(p.distance);
            Tools.displayImageUrl(ctx, view.image, p.img);

            view.lyt_parent.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (mOnItemClickListener != null) {
                        mOnItemClickListener.onItemClick(view, items.get(position), position);
                    }
                }
            });

            view.more.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (onMoreButtonClickListener == null) return;
                    onMoreButtonClick(view, p);
                }
            });
        }
        setAnimation(holder.itemView, position);
    }

    private void onMoreButtonClick(final View view, final ShopNearby p) {
        android.widget.PopupMenu popup = new android.widget.PopupMenu(ctx, view);
        popup.setOnMenuItemClickListener(new android.widget.PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                onMoreButtonClickListener.onItemClick(view, p, item);
                return true;

            }
        });
        popup.inflate(R.menu.menu_shop);
        popup.show();

    }


    @Override
    public int getItemCount() {
        return itemsFiltered.size();
    }

    public interface OnItemClickListener {
        void onItemClick(View view, ShopNearby obj, int pos);
    }

    public interface OnMoreButtonClickListener {
        void onItemClick(View view, ShopNearby obj, MenuItem item);
    }

    @Override
    public void onAttachedToRecyclerView(RecyclerView recyclerView) {
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                on_attach = false;
                super.onScrollStateChanged(recyclerView, newState);
            }
        });
        super.onAttachedToRecyclerView(recyclerView);
    }

    private int lastPosition = -1;
    private boolean on_attach = true;

    private void setAnimation(View view, int position) {
        if (position > lastPosition) {
            ItemAnimation.animate(view, on_attach ? position : -1, ItemAnimation.FADE_IN);
            lastPosition = position;
        }
    }
}