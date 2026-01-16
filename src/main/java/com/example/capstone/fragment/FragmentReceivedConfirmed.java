package com.example.capstone.fragment;

import android.content.Context;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.example.capstone.R;
import com.example.capstone.adapter.AdapterListRequest;
import com.example.capstone.adapter.AdapterListRequest1;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.droidsonroids.gif.GifImageView;


public class FragmentReceivedConfirmed extends Fragment {

     private View parent_view;
    private ImageView imgEmpty;
    private RecyclerView recyclerView;
    private AdapterListRequest1 mAdapter;

    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private String yourname;
    private GifImageView gificon;
    public FragmentReceivedConfirmed() {
        // Required empty public constructor
    }


    public static FragmentReceivedConfirmed newInstance() {
        FragmentReceivedConfirmed fragment = new FragmentReceivedConfirmed();
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        final View root =  inflater.inflate(R.layout.fragment_received_confirmed, container, false);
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
        mAdapter = new AdapterListRequest1(ctx, items);
        recyclerView.setAdapter(mAdapter);

     Query rootmembers = FirebaseDatabase.getInstance().getReference().child("orderrequest").orderByChild("ownerid").equalTo(currentid);
     //   Query rootmembers = FirebaseDatabase.getInstance().getReference().child("orderrequest");

        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter = new AdapterListRequest1(ctx, items);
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

                        double total = parseDouble((Number) childSnapShot.child("total").getValue());
                        String date= (String) childSnapShot.child("date").getValue();
                        String time= (String) childSnapShot.child("time").getValue();
                        String sellerimg= (String) childSnapShot.child("sellerimg").getValue();
                        String sellertitle= (String) childSnapShot.child("sellertitle").getValue();
                        String selleraddress= (String) childSnapShot.child("selleraddress").getValue();
                        String status1= (String) childSnapShot.child("status1").getValue();
                        String buyerimg= (String) childSnapShot.child("buyerimg").getValue();
                        String buyertitle= (String) childSnapShot.child("buyertitle").getValue();
                        String buyeraddress= (String) childSnapShot.child("buyeraddress").getValue();


                        Request obj = new Request();
                        obj.yourname = yourname;
                        obj.image = buyerimg;
                        obj.title = buyertitle;
                        obj.total = String.valueOf(total);
                        obj.address = buyeraddress;
                        obj.status = "confirmed";
                        obj.status1 = status1;

                        //obj.date_time = date + " "+time;
                        obj.date_time =changeDateFormat(date);
                        obj.request_key = key;
                        items.add(obj);

                        checkAllItemsReturned(key);
                    }

                }
                mAdapter = new AdapterListRequest1(ctx, items);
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
    private void updateReturnStatus(String status,String remarks,String key) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("orderrequest");
        root = root.child(key);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("status1", status);
        map.put("status", status);
        map.put("remarks",remarks);
        map.put("completed_time",setCurrentDate()+" "+setCurrentTime());
        root.updateChildren(map);
    }
    private void checkAllItemsReturned(String requestkey) {


        Query database = FirebaseDatabase.getInstance().getReference().child("orderrequest").child(requestkey).child("items");
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                boolean isReturnYes=false;
                boolean isReturnNo=false;
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String isreturn = (String) childSnapShot.child("isreturn").getValue();
                    if(isreturn.equals("no")) isReturnNo =true;
                    if(isreturn.equals("yes")) isReturnYes =true;
                }
                if(isReturnNo==false && isReturnYes==false){
                    String remarks = "The items has been successfully returned and paid by the borrower";
                    String status = "paid";
                    updateReturnStatus(status,remarks,requestkey);
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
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




    }

    private String setCurrentDate() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);
        String toDay = (new StringBuilder().append(pad(month + 1)).append("/").append(pad(day)).append("/").append(year)).toString();
        return toDay;
    }
    private String setCurrentTime() {
        final Calendar c = Calendar.getInstance();
        int hour =  c.get(Calendar.HOUR_OF_DAY);
        int minute =  c.get(Calendar.MINUTE);
        String time=(new StringBuilder().append(convert2digits(hour)).append(":").append(convert2digits(minute))).append(" ").append(checkAMPM(hour)).toString();
        return time;
    }
    private static String pad(int date) {
        if (date >= 10)
            return String.valueOf(date);
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("0").append(String.valueOf(date));
        return stringBuilder.toString();
    }
    private String convert2digits(int date) {
        if (date < 10) {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("0").append(date);
            return stringBuilder.toString();
        }
        return String.valueOf(date);
    }
    private String checkAMPM(int time) {
        return (time < 12) ? "AM" : "PM";
    }

}