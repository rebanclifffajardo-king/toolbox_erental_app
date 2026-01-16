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
import com.example.capstone.R;
import com.example.capstone.ToolItemCheckout;
import com.example.capstone.myaccount.Wallet;
import com.example.capstone.service.MyQuery;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;

public class FragmentTransferSuccess extends DialogFragment {
    private View root_view;
    private MyQuery myQuery = new MyQuery();
    private ImageView imgProf;
    private TextView txtdate,txtTime,txtTotalAmount,txtAccountNum,txtAccountName;
    private Double amount;
    private String accnum,accname,accimg;



    public FragmentTransferSuccess(double amount, String accnum,String accname,String accimg) {
        this.amount = amount;
        this.accnum = accnum;
        this.accname = accname;
        this.accimg = accimg;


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

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        root_view = inflater.inflate(R.layout.fragment_transfer_success, container, false);
        imgProf =   root_view.findViewById(R.id.imgProf);
        txtdate =   root_view.findViewById(R.id.txtdate);
        txtTime =   root_view.findViewById(R.id.txtTime);
        txtTotalAmount =   root_view.findViewById(R.id.txtTotalAmount);
        txtAccountNum =   root_view.findViewById(R.id.txtAccountNum);
        txtAccountName =   root_view.findViewById(R.id.txtAccountName);

        txtTime.setText(String.valueOf(myQuery.setCurrentTime()));

        txtdate.setText(String.valueOf(changeDateFormat(myQuery.setCurrentDate())));
        txtTotalAmount.setText("₱ "+String.format("%.2f", amount));


        txtAccountName.setText(accname);
        txtAccountNum.setText(accnum);
        displayImage(getActivity(), imgProf, accimg);


        ((FloatingActionButton) root_view.findViewById(R.id.fab)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getActivity().finish();
                dismiss();
                startActivity(new Intent(getActivity(), Wallet.class));
            }
        });
        return root_view;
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