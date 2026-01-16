package com.example.capstone.fragment;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.capstone.MainActivity;
import com.example.capstone.MyAccount;
import com.example.capstone.R;
import com.example.capstone.ToolItemCheckout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;


public class FragmentDialogPaymentSuccess extends DialogFragment {
    private View root_view;
    private ImageView card_logo,imgSellerPic;
    private TextView txtdate,txtTime,txtSellerName,txtAddress,txtTotalAmount,txtDeliveryType,txtPaymentType;

    private String sellerpic,date,time,sellername,address,deliverytype,paymenttype;
    private double totalamount;

    public FragmentDialogPaymentSuccess(String sellerpic,String date,String time,String sellername,String address,String deliverytype,String paymenttype,double totalamount) {
        this.sellerpic=sellerpic;
        this.date=changeDateFormat(date);
        this.time=time;
        this.sellername=sellername;
        this.address=address;
        this.deliverytype=deliverytype;
        this.paymenttype=paymenttype;
        this.totalamount=totalamount;

    }
    private String changeDateFormat(String dateString){
        SimpleDateFormat form = new SimpleDateFormat("MM/dd/yyyy");
        java.util.Date date = null;
        try
        {
            date = form.parse(dateString);
        }
        catch (ParseException e)
        {

            e.printStackTrace();
        }
        SimpleDateFormat postFormater = new SimpleDateFormat("MMM dd, yyyy");
        String newDateStr = postFormater.format(date);
        return newDateStr;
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
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        root_view = inflater.inflate(R.layout.fragment_dialog_payment_success, container, false);
        imgSellerPic = root_view.findViewById(R.id.imgSellerPic);
        card_logo =   root_view.findViewById(R.id.card_logo);
        txtdate =   root_view.findViewById(R.id.txtdate);
        txtTime =   root_view.findViewById(R.id.txtTime);
        txtSellerName =   root_view.findViewById(R.id.txtSellerName);
        txtAddress =   root_view.findViewById(R.id.txtAddress);
        txtTotalAmount =   root_view.findViewById(R.id.txtTotalAmount);
        txtDeliveryType =   root_view.findViewById(R.id.txtDeliveryType);
        txtPaymentType =   root_view.findViewById(R.id.txtPaymentType);

        txtPaymentType.setText(String.valueOf(paymenttype));
        txtDeliveryType.setText(String.valueOf(deliverytype));

        txtTotalAmount.setText("₱ "+String.format("%.2f", totalamount));
        txtAddress.setText(String.valueOf(address));
        txtSellerName.setText(String.valueOf(sellername));
        txtTime.setText(String.valueOf(time));
        txtdate.setText(String.valueOf(date));

        displayImage(getActivity(), imgSellerPic, sellerpic);

        if(paymenttype.equals("COD"))  card_logo.setImageDrawable(getResources().getDrawable(R.drawable.ic_cod));

        if(paymenttype.equals("Wallet"))  card_logo.setImageDrawable(getResources().getDrawable(R.drawable.ic_wallet));




        ((FloatingActionButton) root_view.findViewById(R.id.fab)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), MainActivity.class);
               // startActivity(intent);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
             //   getActivity().finish();
                dismiss();
            }
        });

        return root_view;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        return dialog;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

}