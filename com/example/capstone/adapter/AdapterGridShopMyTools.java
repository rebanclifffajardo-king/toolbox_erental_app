package com.example.capstone.adapter;


import android.app.Activity;
import android.app.Dialog;
import android.content.Context;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.R;
import com.example.capstone.ToolItemDetails;
import com.example.capstone.fragment.FragmentEditItem;
import com.example.capstone.fragment.FragmentProfile;
import com.example.capstone.model.ShopProduct;
import com.example.capstone.myaccount.MapChange;
import com.example.capstone.utils.ItemAnimation;
import com.example.capstone.utils.Tools;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;



public class AdapterGridShopMyTools extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    public static final int DIALOG_QUEST_CODE = 300;
    private List<ShopProduct> items = new ArrayList<>();

    private Context ctx;
    private OnItemClickListener mOnItemClickListener;
    private OnMoreButtonClickListener onMoreButtonClickListener;


    public void setOnItemClickListener(final OnItemClickListener mItemClickListener) {
        this.mOnItemClickListener = mItemClickListener;
    }

    public void setOnMoreButtonClickListener(final OnMoreButtonClickListener onMoreButtonClickListener) {
        this.onMoreButtonClickListener = onMoreButtonClickListener;
    }

    public AdapterGridShopMyTools(Context context, List<ShopProduct> items) {
        this.items = items;
        ctx = context;
    }

    public class OriginalViewHolder extends RecyclerView.ViewHolder {
        public ImageView image;
        public TextView title;
        public TextView price;
        public ImageButton more;
        public RatingBar itemrating;
        public View lyt_parent;

        public OriginalViewHolder(View v) {
            super(v);
            image = (ImageView) v.findViewById(R.id.profImg);
            title = (TextView) v.findViewById(R.id.title);
            price = (TextView) v.findViewById(R.id.price);
            more = (ImageButton) v.findViewById(R.id.more);
            itemrating = (RatingBar) v.findViewById(R.id.itemrating);
            lyt_parent = (View) v.findViewById(R.id.lyt_parent);
        }
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder vh;
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_shop_product_card_mytool, parent, false);
        vh = new OriginalViewHolder(v);
        return vh;
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {
        if (holder instanceof OriginalViewHolder) {
            OriginalViewHolder view = (OriginalViewHolder) holder;

            final ShopProduct p = items.get(position);
            view.title.setText(p.title);
            view.price.setText("₱ "+p.price);
            view.itemrating.setRating(p.rating);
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


            /*
            view.more.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    android.widget.PopupMenu popup = new android.widget.PopupMenu(ctx, view);
                    popup.setOnMenuItemClickListener(new android.widget.PopupMenu.OnMenuItemClickListener() {
                        @Override
                        public boolean onMenuItemClick(MenuItem item) {
                            //    Toast.makeText(ctx, "Selected Item: " +item.getTitle(), Toast.LENGTH_SHORT).show();
                            switch (item.getItemId()) {
                                case R.id.action_details:
                                    if (mOnItemClickListener != null) {
                                        mOnItemClickListener.onItemClick(view, items.get(position), position);
                                    }
                                      return true;
                                case R.id.action_update:
                                    updateItem(p);
                                    return true;
                                case R.id.action_delete:
                                    showQuestionDialog("Question"
                                            ,"Are you sure you want to save this information?"
                                            ,p.key
                                            ,view);

                                    return true;
                                default:
                                    return false;
                            }
                        }
                    });
                    popup.inflate(R.menu.menu_product_mine);
                    popup.show();
                }
            });
            */
        }



        setAnimation(holder.itemView, position);
    }



    private void onMoreButtonClick(final View view, final ShopProduct p) {
        android.widget.PopupMenu popup = new android.widget.PopupMenu(ctx, view);
        popup.setOnMenuItemClickListener(new android.widget.PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                onMoreButtonClickListener.onItemClick(view, p, item);
                return true;
                /*
                //    Toast.makeText(ctx, "Selected Item: " +item.getTitle(), Toast.LENGTH_SHORT).show();
                switch (item.getItemId()) {
                    case R.id.action_details:
                        if (mOnItemClickListener != null) {
                            mOnItemClickListener.onItemClick(view, items.get(position), position);
                        }
                        return true;
                    case R.id.action_update:
                        updateItem(p);
                        return true;
                    case R.id.action_delete:
                        showQuestionDialog("Question"
                                ,"Are you sure you want to save this information?"
                                ,p.key
                                ,view);

                        return true;
                    default:
                        return false;
                }

                 */
            }
        });
        popup.inflate(R.menu.menu_product_mine);
        popup.show();
        /*
        PopupMenu popupMenu = new PopupMenu(ctx, view);
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                onMoreButtonClickListener.onItemClick(view, p, item);
                return true;
            }
        });
        popupMenu.inflate(R.menu.menu_product_mine);
        popupMenu.show();

         */
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public interface OnItemClickListener {
        void onItemClick(View view, ShopProduct obj, int pos);
    }

    public interface OnMoreButtonClickListener {
        void onItemClick(View view, ShopProduct obj, MenuItem item);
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