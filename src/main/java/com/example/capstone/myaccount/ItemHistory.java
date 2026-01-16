package com.example.capstone.myaccount;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.capstone.R;
import com.example.capstone.adapter.AdapterItemList;
import com.example.capstone.adapter.AdapterPurchasedListDetailed;
import com.example.capstone.model.GraphSale;
import com.example.capstone.model.ItemDisplayList;
import com.example.capstone.model.ReturnList;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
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
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import pl.droidsonroids.gif.GifImageView;

public class ItemHistory extends AppCompatActivity {
    private View parent_view;
    private TextView txtLabel,txttotsales;
    private Button btnFilter;
    private RecyclerView recyclerView;
    private AdapterItemList mAdapter;
    private Toolbar toolbar;
    private GifImageView gificon;
    private ImageView imgEmpty;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private String myimg,myname;
    private List<ItemDisplayList> items = new ArrayList<ItemDisplayList>();
    private List<String> optYear = new ArrayList<String>();
    private String filter_year="",filter_month="";
    private int selmonth=0,selyear=0;
    private double over_total;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_history);
        initToolbar();
        initComponent();
        getYourInfo(currentid);
        getItemData(currentid,setCurrentYear(),"All");
    }
    private String setCurrentYear() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        return String.valueOf(year);
    }
    private void getYourInfo(String id){

        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("userid").equalTo(id);
        rootmembers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String title= (String) childSnapShot.child("title").getValue();
                    String status= (String) childSnapShot.child("status").getValue();
                    String userid= (String) childSnapShot.child("userid").getValue();
                    String img= (String) childSnapShot.child("img").getValue();
                    myimg =img;
                    myname =title;

                }


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void sortList(){
        Collections.sort(items, new Comparator<ItemDisplayList>() {
            @Override
            public int compare(ItemDisplayList u1, ItemDisplayList u2) {
                return u2.rent_date.compareTo(u1.rent_date);
            }
        });
        for(ItemDisplayList mod : items){
            //  Log.e("FATAL_values:","SORTED year: ->"+mod.year);

        }
    }
    private void fetchDataAll(DataSnapshot dataSnapshot,String setYear){
        Log.e("FATAL_values:","--------SEARCH BY YEAR:"+setYear);
        items.clear();

        mAdapter = new AdapterItemList(getApplicationContext(), items);
        recyclerView.setAdapter(mAdapter);
        for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
            String key = (String) childSnapShot.getKey();
            int days = parseInt((Number) childSnapShot.child("days").getValue());
            String img = (String) childSnapShot.child("img").getValue();
            String name = (String) childSnapShot.child("name").getValue();
            double price = parseDouble((Number)  childSnapShot.child("price").getValue());
            int qty = parseInt((Number) childSnapShot.child("qty").getValue());
            float rating = parseFloat((Number) childSnapShot.child("rating").getValue());
            String rent_date = (String) childSnapShot.child("rent_date").getValue();
            String rent_time = (String) childSnapShot.child("rent_time").getValue();
            String sellerid = (String) childSnapShot.child("sellerid").getValue();
            double total = parseDouble((Number)  childSnapShot.child("total").getValue());
            String month = changeDateFormatMonth(rent_date);
            String year = changeDateFormatYear(rent_date);

            if (!(optYear.contains(year))){
                optYear.add(year);

            }

            if(year.equals(setYear)) {
                ItemDisplayList obj = new ItemDisplayList();
                obj.key = key;
                obj.quantity = qty;
                obj.days = days;
                obj.imgUrl = img;
                obj.itemname = name;
                obj.price = price;
                obj.rating = rating;
                obj.rent_date = changeDateFormat(rent_date);
                obj.rent_time = rent_time;
                obj.total = total;

                over_total=over_total+total;

                items.add(obj);
            }

        }
        sortList();
        mAdapter = new AdapterItemList(getApplicationContext(), items);
        recyclerView.setAdapter(mAdapter);
        mAdapter.notifyDataSetChanged();
        txttotsales.setText("₱ "+  String.format("%.2f", (over_total)));
        txtLabel.setText("Rented Items as of "+ setYear);


        ViewAnimation.fadeOut(gificon);
        gificon.setVisibility(View.GONE);
        btnFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showFilterDialog();
            }
        });

    }
    private void fetchDataperMonth(DataSnapshot dataSnapshot,String setYear,String setMonth){
        Log.e("FATAL_values:","--------SEARCH BY MONTH:"+setMonth+", "+setYear);
        items.clear();

        mAdapter = new AdapterItemList(getApplicationContext(), items);
        recyclerView.setAdapter(mAdapter);
        for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
            String key = (String) childSnapShot.getKey();
            int days = parseInt((Number) childSnapShot.child("days").getValue());
            String img = (String) childSnapShot.child("img").getValue();
            String name = (String) childSnapShot.child("name").getValue();
            double price = parseDouble((Number)  childSnapShot.child("price").getValue());
            int qty = parseInt((Number) childSnapShot.child("qty").getValue());
            float rating = parseFloat((Number) childSnapShot.child("rating").getValue());
            String rent_date = (String) childSnapShot.child("rent_date").getValue();
            String rent_time = (String) childSnapShot.child("rent_time").getValue();
            String sellerid = (String) childSnapShot.child("sellerid").getValue();
            double total = parseDouble((Number)  childSnapShot.child("total").getValue());
            String month = changeDateFormatMonth(rent_date);
            String year = changeDateFormatYear(rent_date);

            if (!(optYear.contains(year))){
                optYear.add(year);

            }

            if(year.equals(setYear) && month.equals(setMonth)) {
                ItemDisplayList obj = new ItemDisplayList();
                obj.key = key;
                obj.quantity = qty;
                obj.days = days;
                obj.imgUrl = img;
                obj.itemname = name;
                obj.price = price;
                obj.rating = rating;
                obj.rent_date = changeDateFormat(rent_date);
                obj.rent_time = rent_time;
                obj.total = total;

                over_total=over_total+total;

                items.add(obj);
            }

        }
        sortList();
        mAdapter = new AdapterItemList(getApplicationContext(), items);
        recyclerView.setAdapter(mAdapter);
        mAdapter.notifyDataSetChanged();
        txttotsales.setText("₱ "+  String.format("%.2f", (over_total)));
        txtLabel.setText("Rented Items as of "+ setYear);


        ViewAnimation.fadeOut(gificon);
        gificon.setVisibility(View.GONE);
        btnFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showFilterDialog();
            }
        });

    }
    private void getItemData(String id,String setYear,String searchType) {
        over_total=0;
        optYear.clear();

        mAdapter = new AdapterItemList(getApplicationContext(), items);
        recyclerView.setAdapter(mAdapter);
        Query root = FirebaseDatabase.getInstance().getReference().child("item_history").orderByChild("ownerid").equalTo(id);
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                if(searchType.equals("All"))  fetchDataAll( dataSnapshot, setYear);
                if(!(searchType.equals("All")))  fetchDataperMonth( dataSnapshot, setYear,searchType);

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });

     }
    private void showFilterDialog() {

        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.dialog_filter_pie);
        dialog.setCancelable(false);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

        ImageButton bt_close= ((ImageButton) dialog.findViewById(R.id.bt_close));
        TextView txtTitle=  ((TextView) dialog.findViewById(R.id.txtTitle));
        TextView txtMonth=  ((TextView) dialog.findViewById(R.id.txtMonth));
        TextView txtYear=  ((TextView) dialog.findViewById(R.id.txtYear));
        Button btnReset=  ((Button) dialog.findViewById(R.id.btnReset));
        Button btnApply=  ((Button) dialog.findViewById(R.id.btnApply));
        txtYear.setText(setCurrentYear());
        txtTitle.setText("Search Filter");
        if(!(filter_year.isEmpty())) txtYear.setText(filter_year);
        if(!(filter_month.isEmpty())) txtMonth.setText(filter_month);


        Collections.sort(optYear);
        String[] yearArr = optYear.toArray(new String[optYear.size()]);




        txtMonth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showChoiceDialog(R.array.month_choice,txtMonth,selmonth);
            }
        });
        txtYear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showYearDialog(yearArr,txtYear, selyear);

            }
        });



        bt_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();

            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                txtMonth.setText("All");
                txtYear.setText(setCurrentYear());

            }
        });
        btnApply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String month = txtMonth.getText().toString();
                String year = txtYear.getText().toString();
                filter_year = year;
                filter_month = month;
                gificon.setVisibility(View.VISIBLE);

                getItemData(currentid,year,month);


                dialog.dismiss();
            }
        });
        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }
    private void showYearDialog(String[]  array_values,final TextView tvItem,int selitem) {
        final AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCancelable(true);
        builder.setTitle("Select Year");
        builder.setSingleChoiceItems(array_values, selitem, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                tvItem.setText(array_values[which]);
                selyear = which;
            }
        });
        builder.show();
    }

    private void showChoiceDialog(int arrayObj,final TextView tvItem,int selitem) {
        String[]  array_values= getResources().getStringArray(arrayObj);
        final AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCancelable(true);
        builder.setTitle("Select Month");
        builder.setSingleChoiceItems(array_values, selitem, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                String selected = array_values[which];
                selmonth = which;
                tvItem.setText(selected);

            }
        });
        builder.show();
    }

    private String changeDateFormatMonth(String dateString){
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
        SimpleDateFormat postFormater = new SimpleDateFormat("MMMM");
        String newDateStr = postFormater.format(date);
        return newDateStr;
    }
    private String changeDateFormatYear(String dateString){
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
        SimpleDateFormat postFormater = new SimpleDateFormat("yyyy");
        String newDateStr = postFormater.format(date);
        return newDateStr;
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
        SimpleDateFormat postFormater = new SimpleDateFormat("MMMM d, yyyy");
        String newDateStr = postFormater.format(date);
        return newDateStr;
    }

    public double parseDouble(Number number){
        double val =0;
        if(number!=null) val= number.doubleValue();
        return val;

    }
    public int parseInt(Number number){
        int val =0;
        if(number!=null) val= number.intValue();
        return val;

    }  public float parseFloat(Number number){
        float val =0.0f;
        if(number!=null) val= number.floatValue();
        return val;

    }
    private void initComponent() {
        txtLabel = findViewById(R.id.txtLabel);
        txttotsales = findViewById(R.id.txttotsales);
        btnFilter = findViewById(R.id.btnFilter);

        gificon=(GifImageView) findViewById(R.id.gificon);
        gificon.setVisibility(View.VISIBLE);
        recyclerView = (RecyclerView) findViewById(R.id.recyclerView);
        imgEmpty=(ImageView) findViewById(R.id.imgEmpty);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
       // recyclerView.addItemDecoration(new LineItemDecoration(this, LinearLayout.VERTICAL));
        LinearLayoutManager linearLayoutManager =new LinearLayoutManager(this);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setHasFixedSize(true);

    }
    private void initToolbar() {
        toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Rented Items");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Tools.setSystemBarColor(this);
        toolbar.getChildAt(0).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                finish();
            }
        });
    }
    @Override
    public void onBackPressed() {
        finish();
    }
}