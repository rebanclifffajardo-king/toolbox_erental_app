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
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.R;
import com.example.capstone.ToolItemCheckout;
import com.example.capstone.model.OrderList;
import com.example.capstone.model.ShopProduct;
import com.example.capstone.service.MyQuery;
import com.example.capstone.utils.Tools;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class AdapterOrderList extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<OrderList> items = new ArrayList<>();

    private Context ctx;

    private OnMoreButtonClickListener onMoreButtonClickListener;

    public void setOnMoreButtonClickListener(final OnMoreButtonClickListener onMoreButtonClickListener) {
        this.onMoreButtonClickListener = onMoreButtonClickListener;
    }

    public AdapterOrderList(Context context, List<OrderList> items) {
        this.items = items;
        ctx = context;
    }

    public class OriginalViewHolder extends RecyclerView.ViewHolder {
        public TextView txtitemname,txtitemtype,txtitemqty,txtitemdays,txtitemprice,txtitemotal,txtIndicator;
        public ImageView imgitempic;
        public ImageButton btnoption,btnqtyminus,btndayminus,btnqtyplus,btndayplus;

        public OriginalViewHolder(View v) {

            super(v);
            txtitemname = (TextView) v.findViewById(R.id.txtitemname);
            txtitemtype = (TextView) v.findViewById(R.id.txtitemtype);
            txtitemqty = (TextView) v.findViewById(R.id.txtitemqty);
            txtitemdays = (TextView) v.findViewById(R.id.txtitemdays);
            txtitemprice = (TextView) v.findViewById(R.id.txtitemprice);
            txtitemotal = (TextView) v.findViewById(R.id.txtitemotal);
            txtIndicator = (TextView) v.findViewById(R.id.txtIndicator);
            imgitempic = (ImageView) v.findViewById(R.id.imgitempic);
            btnqtyminus = (ImageButton) v.findViewById(R.id.btnqtyminus);
            btndayminus = (ImageButton) v.findViewById(R.id.btndayminus);
            btnqtyplus = (ImageButton) v.findViewById(R.id.btnqtyplus);
            btndayplus = (ImageButton) v.findViewById(R.id.btndayplus);
            btnoption = (ImageButton) v.findViewById(R.id.btnoption);

        }


    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder vh;
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_selected, parent, false);
        vh = new OriginalViewHolder(v);
        return vh;
    }

    public void setPrice(OriginalViewHolder view,int qty,double price,int day,OrderList p){
        double newprice = price* qty;
        double newtotal = newprice * day;
         view.txtitemprice.setText(String.valueOf(String.format("%.2f", newprice)));
         view.txtitemotal.setText(String.valueOf(String.format("%.2f", newtotal)));
          p.price = newprice;
          p.total = newtotal;

        updateItemQtyAmt(p.currentid,p.ownerid,p.key,qty,newtotal,day);

        totalPrice(p);


    }

    private void totalPrice(OrderList p) {

        double total = 0;
        for (int j = 0; j < items.size(); j++) {
            total+=items.get(j).total;
        }
        String totalVal =String.format("%.2f", total);
        Log.e("totalamt:",totalVal);
        ToolItemCheckout.txTotalPay.setText("₱ "+totalVal);
     //   ToolItemCheckout.txTotalPayHidden.setText(totalVal);
        ToolItemCheckout.totalPay = totalVal;

        if( ToolItemCheckout.cbx_pickup!=null &&  ToolItemCheckout.cbx_deliver!=null) {
            ToolItemCheckout.cbx_pickup.setChecked(false);
            ToolItemCheckout.cbx_deliver.setChecked(false);
        }
        saveCart(p.currentid, p.ownerid);
       // ToolItemCheckout.txTotalPay.setText(String.valueOf(total));
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {
        if (holder instanceof OriginalViewHolder) {
            OriginalViewHolder view = (OriginalViewHolder) holder;

            final OrderList p = items.get(position);
            int quantity = p.quantity;
            int days = p.days;
            double price = p.price;
            double total = p.total;
            double maxqty = p.maxqty;

            view.txtitemname.setText(p.itemname);
            view.txtitemtype.setText(p.itemtype);
            view.txtitemqty.setText(String.valueOf(quantity));
            view.txtitemdays.setText(String.valueOf(days));
            view.txtitemprice.setText(String.format("%.2f", p.price));
            view.txtitemotal.setText(String.format("%.2f", p.total));
            Tools.displayImageUrl(ctx, view.imgitempic, p.imgUrl);

            if(getItemCount()==1) view.btnoption.setVisibility(View.GONE);
            view.btnqtyminus.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int day = Integer.parseInt(view.txtitemdays.getText().toString());
                    int qty = Integer.parseInt(view.txtitemqty.getText().toString());
                    if(qty==1){
                        setPrice(view,1,price,day,p);

                        return;
                    }
                    view.txtIndicator.setText("");

                    int newqty = valueChange(qty,"sub");


                    view.txtitemqty.setText(String.valueOf(newqty));
                    setPrice(view,newqty,price,day,p);

                }
            });
            view.btnqtyplus.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int day = Integer.parseInt(view.txtitemdays.getText().toString());
                    int qty = Integer.parseInt(view.txtitemqty.getText().toString());

                    if(qty>=maxqty) {
                        view.txtIndicator.setText("MAX");
                        return;
                    }else{
                        view.txtIndicator.setText("");
                    }

                    int newqty = valueChange(qty,"add");
                    view.txtitemqty.setText(String.valueOf(newqty));
                    setPrice(view,newqty,price,day,p);


                }
            });
            view.btndayminus.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int day = Integer.parseInt(view.txtitemdays.getText().toString());
                    int qty = Integer.parseInt(view.txtitemqty.getText().toString());
                    if(day==1) {
                        setPrice(view,qty,price,1,p);
                        return;
                    }
                    int newday = valueChange(day,"sub");
                    view.txtitemdays.setText(String.valueOf(newday));
                    setPrice(view,qty,price,newday,p);

                }
            });
            view.btndayplus.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int day = Integer.parseInt(view.txtitemdays.getText().toString());
                    int qty = Integer.parseInt(view.txtitemqty.getText().toString());
                    int newday = valueChange(day,"add");
                    view.txtitemdays.setText(String.valueOf(newday));
                    setPrice(view,qty,price,newday,p);

                }
            });
            view.btnoption.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    PopupMenu popupMenu = new PopupMenu(ctx, view);
                    popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                        @Override
                        public boolean onMenuItemClick(MenuItem item) {
                            switch (item.getItemId()) {
                                case R.id.action_delete:
                                    showQuestionDialog(
                                            "Question"
                                            ,"Are you sure you want to delete this item?"
                                            ,p.currentid
                                            ,p.key
                                            ,p.ownerid
                                            ,view);
                                    return true;

                                default:
                                    return false;
                            }
                /*
                onMoreButtonClickListener.onItemClick(view, p, item);
                return true;

                 */
                        }
                    });
                    popupMenu.inflate(R.menu.menu_order_opt);
                    popupMenu.show();


                }
            });

            totalPrice(p);
        }

    }
    private void updateItemQtyAmt(String requestkey,String sellerid,String key,int qty,double total,int days){

        DatabaseReference root= FirebaseDatabase.getInstance().getReference().child("order").child(requestkey).child(sellerid);
        root = root.child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("qty", qty);
        map.put("total", total);
        map.put("days", days);
        root.updateChildren(map);

    }
     private void showQuestionDialog(String title,String msg,String currentid,String key,String sellerid,View v) {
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
                deleteOrder(currentid,key,sellerid);
                saveCart(currentid, sellerid);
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
    private void deleteOrder(String currentid,String key,String sellerid){
        DatabaseReference root= FirebaseDatabase.getInstance().getReference().child("order").child(currentid).child(sellerid).child(key);
        root.removeValue();


      }
    private void saveCart(String currentid,String sellerid) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("cart").child(currentid);
        root = root.child(sellerid);
        Map<String, Object> map = new HashMap<String, Object>();

        double totalamt = Double.parseDouble(ToolItemCheckout.totalPay);
        Log.d("totalamt:",String.valueOf(totalamt));
        map.put("total", totalamt);

        root.updateChildren(map);
    }



    private double updatePrice(int day, double price,int qty){
        double newprice =price *qty;
        return newprice;
    }
    private double updateTotal(double price,int day){
        double total =price *day;
        return total;
    }
    private int valueChange(int qty, String type){

        int newquantity =qty;
        if(type.equals("add"))newquantity ++;
        else if(type.equals("sub"))newquantity --;
        else if(newquantity<=1)newquantity=1;
        else newquantity=1;
        return newquantity;
    }

    private void onMoreButtonClick(final View view, final OrderList p) {

    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public interface OnMoreButtonClickListener {
        void onItemClick(View view, OrderList obj, MenuItem item);
    }



}