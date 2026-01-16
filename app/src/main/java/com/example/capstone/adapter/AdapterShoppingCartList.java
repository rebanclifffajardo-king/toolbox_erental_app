package com.example.capstone.adapter;

import android.app.Dialog;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;


import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.capstone.R;
import com.example.capstone.model.Cart;
import com.example.capstone.model.Notif;
import com.example.capstone.utils.Tools;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;


public class AdapterShoppingCartList extends RecyclerView.Adapter<RecyclerView.ViewHolder> implements Filterable {

    private List<Cart> items = new ArrayList<>();
    private List<Cart> itemsFiltered;
    AdapterShoppingCartImgList innerAdapter;
    private Context ctx;

    private OnItemClickListener mOnItemClickListener;
    private OnMoreButtonClickListener onMoreButtonClickListener;

    public void setOnItemClickListener(final OnItemClickListener mItemClickListener) {
        this.mOnItemClickListener = mItemClickListener;
    }
   public void setOnMoreButtonClickListener(final OnMoreButtonClickListener onMoreButtonClickListener) {
        this.onMoreButtonClickListener = onMoreButtonClickListener;
    }

    public AdapterShoppingCartList(Context context, List<Cart> items) {
        this.items = items;
        this.itemsFiltered = items;
        ctx = context;
    }
    public void remove(Cart item) {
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
                    List<Cart> filteredList = new ArrayList<>();
                    for (Cart row : items) {

                        // name match condition. this might differ depending on your requirement
                        // here we are looking for name or phone number match
                        if (row.sellername.toLowerCase().contains(charString.toLowerCase()) || row.sellername.contains(charSequence) ) {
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
                itemsFiltered = (ArrayList<Cart>) filterResults.values;
                notifyDataSetChanged();
            }
        };
    }

    public class OriginalViewHolder extends RecyclerView.ViewHolder {
        public TextView txtName,txtDateTime,txCountItems,txtTotal;
        public RecyclerView recyclerItemInner;
        public ImageButton more;
        public ImageView imgProfile;
        public View main_content;
        public Button btnCheck;

        public OriginalViewHolder(View v) {
            super(v);
            txtName =   v.findViewById(R.id.txtName);
            txtDateTime =   v.findViewById(R.id.txtDateTime);
            txCountItems =   v.findViewById(R.id.txCountItems);
            recyclerItemInner =   v.findViewById(R.id.recyclerItemInner);
            more =    (ImageButton) v.findViewById(R.id.more);
            imgProfile =   v.findViewById(R.id.imgProfile);
            main_content =   v.findViewById(R.id.main_content);
            btnCheck =   v.findViewById(R.id.btnCheck);
            txtTotal =   v.findViewById(R.id.txtTotal);


            LinearLayoutManager horizontalLayoutManager = new LinearLayoutManager(ctx, LinearLayoutManager.HORIZONTAL, false);
            horizontalLayoutManager.setStackFromEnd(true);
            recyclerItemInner.setLayoutManager(horizontalLayoutManager);
        }
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder vh;
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_shoppingcart, parent, false);
        vh = new OriginalViewHolder(v);
        return vh;
    }

    // Replace the contents of a view (invoked by the layout manager)
    private void getShopInfobyKey(String key,   OriginalViewHolder view ){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").orderByKey().equalTo(key);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String title  = (String) childSnapShot.child("title").getValue();
                    String img  = (String) childSnapShot.child("img").getValue();
                    view.txtName.setText(title);
                    displayImage(ctx, view.imgProfile, img);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {
        if (holder instanceof OriginalViewHolder) {
            OriginalViewHolder view = (OriginalViewHolder) holder;

            final Cart p = itemsFiltered.get(position);

            view.txtName.setText(p.sellername);
            if(p.sellername==null)getShopInfobyKey(p.key,view);

            view.txtDateTime.setText(p.date);
            view.txtTotal.setText("₱ "+String.format("%.2f", p.total));
          //  Tools.displayImageRoundUrl(ctx, view.imgProfile, p.imgUrl);
            displayImage(ctx, view.imgProfile, p.imgUrl);

            getShoppingCartImgs(ctx,view,p.currentid,p.key);

            view.main_content.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (mOnItemClickListener != null) {
                        mOnItemClickListener.onItemClick(view, items.get(position), position);
                    }
                }
            });
            view.btnCheck.setOnClickListener(new View.OnClickListener() {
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
                    PopupMenu popup = new PopupMenu(ctx, view);
                    popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                        @Override
                        public boolean onMenuItemClick(MenuItem item) {
                        //    Toast.makeText(ctx, "Selected Item: " +item.getTitle(), Toast.LENGTH_SHORT).show();
                            switch (item.getItemId()) {
                                case R.id.action_delete:
                                    showQuestionDialog(
                                            "Question"
                                            ,"Are you sure you want to delete this order?"
                                            ,p.currentid
                                            ,p.key
                                            ,view);
                                    return true;

                                default:
                                    return false;
                            }
                        }
                    });
                    popup.inflate(R.menu.menu_order_opt);
                    popup.show();
                }
            });
        }

    }

    private void showQuestionDialog(String title,String msg,String currentid,String sellerid,View v) {
        final Dialog dialog = new Dialog(v.getRootView().getContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.dialog_question);
        dialog.setCancelable(true);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

        ((TextView) dialog.findViewById(R.id.txtTitle)).setText(title);
        ((TextView) dialog.findViewById(R.id.txtContent)).setText(msg);

        ((Button) dialog.findViewById(R.id.btnYes)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteOrder(currentid,sellerid);
                dialog.dismiss();

            }
        });

        ((Button) dialog.findViewById(R.id.btnNo)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();

            }
        });


        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }
    private void deleteOrder(String currentid,String sellerid){
        DatabaseReference root= FirebaseDatabase.getInstance().getReference().child("order").child(currentid).child(sellerid);
        root.removeValue();

        DatabaseReference root1= FirebaseDatabase.getInstance().getReference().child("cart").child(currentid).child(sellerid);
        root1.removeValue();
      }

    private   void displayImage(Context ctx, ImageView img, String url) {
        try {
            Glide.with(ctx).load(url)
                    .crossFade()
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    //  .diskCacheStrategy(DiskCacheStrategy.NONE)
                    //  .placeholder(R.drawable.ic_placeholder)
                    .into(img);
        } catch (Exception e) {
            Log.d("IMAGEEXCEPTION:",String.valueOf(e));
        }
    }


    private void getShoppingCartImgs(Context ctx, OriginalViewHolder view,String id,String key) {
        List<Cart> items = new ArrayList<Cart>();
        innerAdapter = new AdapterShoppingCartImgList(ctx, items);
        view.recyclerItemInner.setAdapter(innerAdapter);
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("order").child(id).child(key);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                innerAdapter = new AdapterShoppingCartImgList(ctx, items);
                view.recyclerItemInner.setAdapter(innerAdapter);
                int count =(int) dataSnapshot.getChildrenCount();
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String img = (String) childSnapShot.child("img").getValue();
                    String name = (String) childSnapShot.child("name").getValue();

                    Cart obj = new Cart();
                    obj.imgUrl = img;

                    Log.e("innerrecycler","inner name ->"+name);

                    items.add(obj);


                }
                String label = " ITEMS";
                if(count==1) label = " ITEM";

                view.txCountItems.setText("TOTAL: "+count+label);
                innerAdapter = new AdapterShoppingCartImgList(ctx, items);
                view.recyclerItemInner.setAdapter(innerAdapter);
                innerAdapter.notifyDataSetChanged();


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });

    }

    private void onMoreButtonClick(final View view, final Cart p) {
        PopupMenu popupMenu = new PopupMenu(ctx, view);
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                onMoreButtonClickListener.onItemClick(view, p, item);
                return true;
            }
        });
        popupMenu.inflate(R.menu.menu_order_opt);
        popupMenu.show();
    }
    @Override
    public int getItemCount() {
        return itemsFiltered.size();
    }


    public interface OnItemClickListener {
        void onItemClick(View view, Cart obj, int position);
    }
    public interface OnMoreButtonClickListener {
        void onItemClick(View view, Cart obj, MenuItem item);
    }



}