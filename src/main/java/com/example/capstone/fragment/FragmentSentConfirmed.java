package com.example.capstone.fragment;

import android.content.Context;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.example.capstone.R;
import com.example.capstone.adapter.AdapterListRequest;
import com.example.capstone.model.Request;
import com.example.capstone.widget.LineItemDecoration;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.droidsonroids.gif.GifImageView;

public class FragmentSentConfirmed extends Fragment {
    private View parent_view;
    private ImageView imgEmpty;
    private RecyclerView recyclerView;
    private AdapterListRequest mAdapter;

    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private String yourname;
    private GifImageView gificon;
    public FragmentSentConfirmed() {
        // Required empty public constructor
    }


    public static FragmentSentConfirmed newInstance() {
        FragmentSentConfirmed fragment = new FragmentSentConfirmed();
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        final View root =  inflater.inflate(R.layout.fragment_sent_confirmed, container, false);
        gificon=(GifImageView) root.findViewById(R.id.gificon);
        imgEmpty=(ImageView) root.findViewById(R.id.imgEmpty);
        parent_view = root.findViewById(R.id.lyt_parent);
        gificon.setVisibility(View.VISIBLE);

        initComponent(root);
        getMyPersonalInfo();

        return root;
    }
    private void getMyPersonalInfo(){

        DatabaseReference rootmembers = FirebaseDatabase.getInstance().getReference().child("Users").child(currentid);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                String name= (String) dataSnapshot.child("name").getValue();
                yourname  = name;

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void getRequestData(Context ctx) {

        List<Request> items = new ArrayList<>();
        mAdapter = new AdapterListRequest(ctx, items);
        recyclerView.setAdapter(mAdapter);

       Query rootmembers = FirebaseDatabase.getInstance().getReference().child("orderrequest").orderByChild("buyerid").equalTo(currentid);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter = new AdapterListRequest(ctx, items);
                recyclerView.setAdapter(mAdapter);
                if(dataSnapshot.getChildrenCount()==0) imgEmpty.setVisibility(View.VISIBLE);
                if(dataSnapshot.getChildrenCount()>0) imgEmpty.setVisibility(View.GONE);
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String status= (String) childSnapShot.child("status").getValue();
                    if(status.equals("confirmed")) {
                        String key = (String) childSnapShot.getKey();
                        int deliveryfee = (int) childSnapShot.child("deliveryfee").getValue(Integer.class).intValue();
                        String buyerid= (String) childSnapShot.child("buyerid").getValue();
                        String sellerid= (String) childSnapShot.child("sellerid").getValue();
                        String ownerid= (String) childSnapShot.child("ownerid").getValue();

                        double total = parseDouble((Number) childSnapShot.child("total").getValue());
                        String date= (String) childSnapShot.child("date").getValue();
                        String time= (String) childSnapShot.child("time").getValue();

                        String buyerimg= (String) childSnapShot.child("buyerimg").getValue();
                        String sellerimg= (String) childSnapShot.child("sellerimg").getValue();
                        String sellertitle= (String) childSnapShot.child("sellertitle").getValue();
                        String selleraddress= (String) childSnapShot.child("selleraddress").getValue();
                        String status1= (String) childSnapShot.child("status1").getValue();
                        String modeofdelivery= (String) childSnapShot.child("modeofdelivery").getValue();



                        Request obj = new Request();
                        obj.yourname = yourname;
                        obj.image = sellerimg;
                        obj.title = sellertitle;
                        obj.total = String.valueOf(total);
                        obj.address = selleraddress;
                        obj.status = "confirmed";
                        obj.status1 = status1;
                        //obj.date_time = date + " "+time;
                        obj.date_time = changeDateFormat(date);
                        obj.request_key = key;
                        obj.sellerid = ownerid;
                        obj.yourimg = buyerimg;
                        obj.modeofdelivery = modeofdelivery;

                        items.add(obj);
                    }

                }
                mAdapter = new AdapterListRequest(ctx, items);
                recyclerView.setAdapter(mAdapter);
                mAdapter.notifyDataSetChanged();
                gificon.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });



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
    public double parseDouble(Number number){
        double val =0;
        if(number!=null) val= number.doubleValue();
        return val;

    }
    private void initComponent(View root) {
        recyclerView = (RecyclerView) root.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        recyclerView.addItemDecoration(new LineItemDecoration(getActivity(), LinearLayout.VERTICAL));
        recyclerView.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager =new LinearLayoutManager(root.getContext());
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        recyclerView.setLayoutManager(linearLayoutManager);
        getRequestData(getActivity());

     /*
        mAdapter.setOnClickListener(new AdapterListRequest.OnClickListener() {
            @Override
            public void onItemClick(View view, Request obj, int pos) {
                if (mAdapter.getSelectedItemCount() > 0) {

                } else {
                    // read the inbox which removes bold from the row
                    Request request = mAdapter.getItem(pos);
                    Toast.makeText(getActivity(), "Read: " + request.from, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onItemLongClick(View view, Request obj, int pos) {

            }
        });
*/


    }


}