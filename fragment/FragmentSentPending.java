package com.example.capstone.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.res.TypedArray;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.ActionMode;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.example.capstone.R;
import com.example.capstone.ToolItemDetails;
import com.example.capstone.adapter.AdapterGridShopProductCard;
import com.example.capstone.adapter.AdapterListRequest;
import com.example.capstone.adapter.AdapterOrderList;
import com.example.capstone.data.DataGenerator;
import com.example.capstone.model.Request;
import com.example.capstone.model.ShopProduct;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
import com.example.capstone.widget.LineItemDecoration;
import com.google.android.material.snackbar.Snackbar;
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
import java.util.Collections;
import java.util.List;

import pl.droidsonroids.gif.GifImageView;


public class FragmentSentPending extends Fragment {
    private View parent_view;
    private ImageView imgEmpty;

    private RecyclerView recyclerView;
    private AdapterListRequest mAdapter;

    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private String yourname;

    private GifImageView gificon;
    public FragmentSentPending() {
        // Required empty public constructor
    }


    public static FragmentSentPending newInstance() {
        FragmentSentPending fragment = new FragmentSentPending();
        return fragment;
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        final View root =  inflater.inflate(R.layout.fragment_sent_pending, container, false);
        gificon=(GifImageView) root.findViewById(R.id.gificon);
        imgEmpty=(ImageView) root.findViewById(R.id.imgEmpty);
        parent_view = root.findViewById(R.id.lyt_parent);
        gificon.setVisibility(View.VISIBLE);

        initComponent(root);
     //   Log.e("fragmentsentpending:","shown");
        getMyPersonalInfo();
        return root;
    }
    private void getRequestData(Context ctx) {

        List<Request> items = new ArrayList<>();
        mAdapter = new AdapterListRequest(ctx, items);
        recyclerView.setAdapter(mAdapter);
      //  Query rootmembers = FirebaseDatabase.getInstance().getReference().child("orderrequest");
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

                     if(status.equals("pending")) {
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

                        Request obj = new Request();
                        obj.yourname = yourname;
                        obj.image = sellerimg;
                        obj.title = sellertitle;
                        obj.total = String.valueOf(total);
                        obj.address = selleraddress;
                        obj.status = "pending";
                         obj.status1 = status1;
                        //obj.date_time = date + " "+time;
                        obj.date_time =changeDateFormat(date);
                         obj.request_key = key;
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