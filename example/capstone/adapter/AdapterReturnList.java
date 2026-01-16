package com.example.capstone.adapter;

import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.R;
import com.example.capstone.model.ReturnList;
import com.example.capstone.utils.Tools;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class AdapterReturnList extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<ReturnList> items = new ArrayList<>();

    private Context ctx;





    public AdapterReturnList(Context context, List<ReturnList> items) {
        this.items = items;
        ctx = context;
    }

    public class OriginalViewHolder extends RecyclerView.ViewHolder {
        public TextView item_name,item_qty,item_days,item_days_late,item_price,item_late_amt,item_total;
        public ImageView item_image;
        public Button btnReturn;


        public OriginalViewHolder(View v) {

            super(v);
            item_name =  v.findViewById(R.id.item_name);
            item_qty =  v.findViewById(R.id.item_qty);
            item_price =  v.findViewById(R.id.item_price);
            item_image =  v.findViewById(R.id.item_image);
            item_days =  v.findViewById(R.id.item_days);
            item_days_late =  v.findViewById(R.id.item_days_late);
            item_late_amt =  v.findViewById(R.id.item_late_amt);
            item_total =  v.findViewById(R.id.item_total);
            btnReturn =  v.findViewById(R.id.btnReturn);


        }


    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder vh;
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_returned, parent, false);
        vh = new OriginalViewHolder(v);
        return vh;
    }




    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {
        if (holder instanceof OriginalViewHolder) {
            OriginalViewHolder view = (OriginalViewHolder) holder;

            final ReturnList p = items.get(position);
            view.item_name.setText(p.itemname);
            view.item_qty.setText("Qty : "+String.valueOf(p.quantity));
            view.item_price.setText("₱ "+String.format("%.2f", p.price));
            view.item_days.setText("Days : "+p.days);

            if(p.days_late>0){
                view.item_days_late.setText("(Late for "+p.days_late+" days)");
                view.item_late_amt.setText("₱ "+String.format("%.2f", p.late_amt));
                view.item_total.setText("₱ "+String.format("%.2f", p.late_total));
            }else{
                view.item_days_late.setText("");
                view.item_late_amt.setText("");
                view.item_total.setText("");

            }




            Tools.displayImageUrl(ctx, view.item_image, p.imgUrl);

            if(p.isreturn.equals("no"))   view.btnReturn.setVisibility(View.VISIBLE);

            view.btnReturn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showQuestionDialog(
                            "Question"
                            ,"Are you sure you want to return this item?"
                            ,p.requestkey
                            ,p.key
                            ,v);
                }
            });
        }

    }
    private void showQuestionDialog(String title,String msg,String requestkey,String key,View v) {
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
                deleteItem(requestkey,key);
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
    private void deleteItem(String requestkey,String key){
         DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(requestkey).child("items");
        root = root.child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("isreturn","yes");
        root.updateChildren(map);

    }

    @Override
    public int getItemCount() {
        return items.size();
    }





}