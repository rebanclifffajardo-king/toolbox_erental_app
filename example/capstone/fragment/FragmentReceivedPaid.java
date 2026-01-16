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
import com.example.capstone.adapter.AdapterListRequestPaid;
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
import java.util.List;

import pl.droidsonroids.gif.GifImageView;


public class FragmentReceivedPaid extends Fragment {
 private View parent_view;
    private ImageView imgEmpty;
    private RecyclerView recyclerView;
    private AdapterListRequestPaid mAdapter;

    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private String yourname,yourshopname,yourimg;
    private GifImageView gificon;

    public FragmentReceivedPaid() {
        // Required empty public constructor
        getMyPersonalInfo();
        getYourInfo(currentid);
    }


    public static FragmentReceivedPaid newInstance() {
        FragmentReceivedPaid fragment = new FragmentReceivedPaid();

        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        final View root = inflater.inflate(R.layout.fragment_received_paid, container, false);
        gificon=(GifImageView) root.findViewById(R.id.gificon);
        imgEmpty=(ImageView) root.findViewById(R.id.imgEmpty);
        parent_view = root.findViewById(R.id.lyt_parent);
        gificon.setVisibility(View.VISIBLE);

        initComponent(root);


        return root;
    }
    private void getYourInfo(String id){
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("userid").equalTo(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String title= (String) childSnapShot.child("title").getValue();
                    String img= (String) childSnapShot.child("img").getValue();
                    yourshopname = title;
                    yourimg = img;
                    /*
                    btnContact.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            Intent intent= new Intent(getApplicationContext(), MessagesList.class);
                            intent.putExtra("key_receiver", userid);
                            intent.putExtra("from", title);
                            intent.putExtra("status", status);
                            intent.putExtra("img", img);
                            startActivity(intent);
                        }
                    });

                     */
                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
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
    public double parseDouble(Number number){
        double val =0;
        if(number!=null) val= number.doubleValue();
        return val;

    }
    float parseFloat(Number number){
        float val =0.0f;
        if(number!=null) val= number.floatValue();
        return val;

    }
    private void getRequestData(Context ctx) {

        List<Request> items = new ArrayList<>();
        mAdapter = new AdapterListRequestPaid(ctx, items);
        recyclerView.setAdapter(mAdapter);
        //Query rootmembers = FirebaseDatabase.getInstance().getReference().child("orderrequest");
      Query rootmembers = FirebaseDatabase.getInstance().getReference().child("orderrequest").orderByChild("ownerid").equalTo(currentid);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter = new AdapterListRequestPaid(ctx, items);
                recyclerView.setAdapter(mAdapter);
                if(dataSnapshot.getChildrenCount()==0) imgEmpty.setVisibility(View.VISIBLE);
                if(dataSnapshot.getChildrenCount()>0) imgEmpty.setVisibility(View.GONE);
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String status= (String) childSnapShot.child("status").getValue();
                    if(status.equals("paid")) {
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
                        String completed_time= (String) childSnapShot.child("completed_time").getValue();
                        String buyerimg= (String) childSnapShot.child("buyerimg").getValue();
                        String buyertitle= (String) childSnapShot.child("buyertitle").getValue();
                        String buyeraddress= (String) childSnapShot.child("buyeraddress").getValue();
                        String lender_rated= (String) childSnapShot.child("lender_rated").getValue();
                        String buyershopid= (String) childSnapShot.child("buyershopid").getValue();
                        float borrower_rating= parseFloat ((Number) childSnapShot.child("borrower_rate").getValue());
                        Request obj = new Request();
                        obj.yourshopname = yourshopname;
                        obj.yourimg = yourimg;
                        obj.yourname = yourname;
                        obj.image = buyerimg;
                        obj.title = buyertitle;
                        obj.total = String.valueOf(total);
                        obj.address = buyeraddress;
                        obj.status = "paid";
                        //obj.date_time = date + " "+time;
                        obj.date_time = changeDateFormat(date);
                        obj.request_key = key;
                        obj.status1 = status1;
                        obj.completed_time = completed_time;
                        obj.sellerid = sellerid;
                        obj.buyerid = buyerid;
                        obj.buyershopid = buyershopid;
                        obj.lender_rated = lender_rated;
                        obj.borrower_rating = borrower_rating;
                        items.add(obj);
                    }

                }
                mAdapter = new AdapterListRequestPaid(ctx, items);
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
    private void rateCustomer(){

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


}