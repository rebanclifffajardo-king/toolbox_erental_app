package com.example.capstone.fragment;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.capstone.MainActivity;
import com.example.capstone.R;
import com.example.capstone.service.MyQuery;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;

public class FragmentTopupSuccess extends DialogFragment {
    private View root_view;
    private MyQuery myQuery = new MyQuery();
    private ImageView card_logo;
    private TextView txtdate,txtTime,txtTotalAmount,txtAccountNum,txtPaymentType;
    private Double amount;
    private String paymenttype;




    public FragmentTopupSuccess(Double amount, String paymenttype) {
        this.amount = amount;
        this.paymenttype = paymenttype;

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
        root_view = inflater.inflate(R.layout.fragment_topup_success, container, false);
        card_logo =   root_view.findViewById(R.id.card_logo);
        txtdate =   root_view.findViewById(R.id.txtdate);
        txtTime =   root_view.findViewById(R.id.txtTime);
        txtTotalAmount =   root_view.findViewById(R.id.txtTotalAmount);
        txtAccountNum =   root_view.findViewById(R.id.txtAccountNum);
        txtPaymentType =   root_view.findViewById(R.id.txtPaymentType);

        txtTime.setText(String.valueOf(myQuery.setCurrentTime()));

        txtdate.setText(String.valueOf(changeDateFormat(myQuery.setCurrentDate())));
        txtTotalAmount.setText("₱ "+String.format("%.2f", amount));

        String paymentmethod = "Payment via Card";
        if(paymenttype.equals("MASTERCARD")) {
            card_logo.setImageDrawable(getResources().getDrawable(R.drawable.bt_ic_vaulted_mastercard));
            paymentmethod = "Payment via Master Card";
        }
        if(paymenttype.equals("VISA")) {
            card_logo.setImageDrawable(getResources().getDrawable(R.drawable.bt_ic_vaulted_visa));
            paymentmethod = "Payment via Visa";
        }
        if(paymenttype.equals("PAYPAL")) {
            card_logo.setImageDrawable(getResources().getDrawable(R.drawable.bt_ic_paypal));
            paymentmethod = "Payment via Paypal";
        }
        txtAccountNum.setText(String.valueOf("****************"));

        txtPaymentType.setText(paymentmethod);



        ((FloatingActionButton) root_view.findViewById(R.id.fab)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getActivity().finish();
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