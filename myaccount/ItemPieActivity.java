package com.example.capstone.myaccount;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;

import com.example.capstone.R;
import com.example.capstone.utils.ViewAnimation;
import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.interfaces.datasets.IDataSet;
import com.github.mikephil.charting.listener.OnChartValueSelectedListener;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import pl.droidsonroids.gif.GifImageView;

public class ItemPieActivity extends DemoBase implements OnChartValueSelectedListener {
    private GifImageView gificon;
    private TextView txtLabel,txttotQty;
    private PieChart chart;
    private Button btnFilter;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private int over_qty;
    ArrayList<String> itemvalues = new ArrayList<>();
    ArrayList<Integer> itemQtys = new ArrayList<>();
    private List<String> optYear = new ArrayList<String>();
    private String filter_year="",filter_month="";
    private int selmonth=0,selyear=0;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_pie);
        initToolbar();
        initComponent();
       // getItemHistory(currentid,setCurrentYear(),"All");
        getItemHistory(currentid,"All","All");

    }
    private void fetchData(DataSnapshot dataSnapshot){
        Log.e("FATAL_values:","--------SEARCH BY ALL");
        over_qty =0;
        optYear.clear();
        optYear.add("All");
        itemvalues.clear();
        itemQtys.clear();
        for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

            String key = (String) childSnapShot.getKey();
            // double total = parseDouble((Number) childSnapShot.child("total").getValue());
            String name= (String) childSnapShot.child("name").getValue();
            String itemid= (String) childSnapShot.child("itemid").getValue();
            int qty=parseInt((Number) childSnapShot.child("qty").getValue());
            String rent_date= (String) childSnapShot.child("rent_date").getValue();
            String month = changeDateFormatMonth(rent_date);
            String year = changeDateFormatYear(rent_date);


            if (!(optYear.contains(year))){
                optYear.add(year);

            }



                if (!(itemvalues.contains(name))){
                    itemvalues.add(name);
                    itemQtys.add(0);
                    Log.e("FATAL_values:","adding:->"+name);
                }
                if (itemvalues.contains(name)){
                    int position = itemvalues.indexOf(name);
                    Log.e("FATAL_values:"," position :"+name+ " ->"+position);
                    //  Log.e("FATAL_values:"," value of :"+name+ " ->"+itemQtys.get(position));
                    int tmpQty = itemQtys.get(position) + qty;
                    itemQtys.set( position, tmpQty );
                       Log.e("FATAL_values:","updating qty value of:"+name+ " ->"+tmpQty);

                }

                over_qty = over_qty+qty;





            if( dataSnapshot.getChildrenCount()>0){
                Log.e("FATAL_values:","--------SEARCH BY ALL------------");
                Log.e("FATAL_values:","over_qty ->"+over_qty);
                txtLabel.setText("All Rented Items");
                txttotQty.setText(String.valueOf(over_qty) );
                setData((int)itemvalues.size(), over_qty);
                chart.invalidate();
                ViewAnimation.fadeOut(gificon);
                gificon.setVisibility(View.GONE);

                btnFilter.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showFilterDialog();
                    }
                });
            }


        }
    }
    private void fetchDataAll(DataSnapshot dataSnapshot,String setYear){
        Log.e("FATAL_values:","--------SEARCH BY YEAR:"+setYear);
        over_qty =0;
        optYear.clear();
        optYear.add("All");
        itemvalues.clear();
        itemQtys.clear();
        for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

            String key = (String) childSnapShot.getKey();
            // double total = parseDouble((Number) childSnapShot.child("total").getValue());
            String name= (String) childSnapShot.child("name").getValue();
            String itemid= (String) childSnapShot.child("itemid").getValue();
            int qty=parseInt((Number) childSnapShot.child("qty").getValue());
            String rent_date= (String) childSnapShot.child("rent_date").getValue();
            String month = changeDateFormatMonth(rent_date);
            String year = changeDateFormatYear(rent_date);


            if (!(optYear.contains(year))){
                optYear.add(year);

            }

            if(year.equals(setYear) ){

                if (!(itemvalues.contains(name))){
                    itemvalues.add(name);
                    itemQtys.add(0);
                    Log.e("FATAL_values:","adding:->"+name);
                }
                if (itemvalues.contains(name)){
                    int position = itemvalues.indexOf(name);
                    Log.e("FATAL_values:"," position :"+name+ " ->"+position);
                    //  Log.e("FATAL_values:"," value of :"+name+ " ->"+itemQtys.get(position));
                    int tmpQty = itemQtys.get(position) + qty;
                    itemQtys.set( position, tmpQty );
                       Log.e("FATAL_values:","updating qty value of:"+name+ " ->"+tmpQty);

                }

                over_qty = over_qty+qty;
            }




            if( dataSnapshot.getChildrenCount()>0){
                Log.e("FATAL_values:","--------SEARCH BY YEAR------------");
                Log.e("FATAL_values:","over_qty ->"+over_qty);
                txtLabel.setText("Rented Items as of "+setYear);
                txttotQty.setText(String.valueOf(over_qty) );
                setData((int)itemvalues.size(), over_qty);
                chart.invalidate();
                ViewAnimation.fadeOut(gificon);
                gificon.setVisibility(View.GONE);

                btnFilter.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showFilterDialog();
                    }
                });
            }


        }
    }
    private void fetchDataMonth(DataSnapshot dataSnapshot,String setYear,String setMonth){
        Log.e("FATAL_values:","--------SEARCH BY MONTH:"+setMonth+","+setYear);
        over_qty =0;
        optYear.clear();
        optYear.add("All");
        itemvalues.clear();
        itemQtys.clear();
        for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

            String key = (String) childSnapShot.getKey();
            // double total = parseDouble((Number) childSnapShot.child("total").getValue());
            String name= (String) childSnapShot.child("name").getValue();
            String itemid= (String) childSnapShot.child("itemid").getValue();
            int qty=parseInt((Number) childSnapShot.child("qty").getValue());
            String rent_date= (String) childSnapShot.child("rent_date").getValue();
            String month = changeDateFormatMonth(rent_date);
            String year = changeDateFormatYear(rent_date);

            if (!(optYear.contains(year))){
                optYear.add(year);

            }
            Log.e("FATAL_values:","data value month:->"+month);
            if(year.equals(setYear) && month.equals(setMonth)){
                Log.e("FATAL_values:","FOUND data value month:->"+month);
                if (!(itemvalues.contains(name))){
                    itemvalues.add(name);
                    itemQtys.add(0);
                    Log.e("FATAL_values:","adding:->"+name);
                }
                over_qty = over_qty+qty;
            }

            if (itemvalues.contains(name)){
                int position = itemvalues.indexOf(name);
                Log.e("FATAL_values:"," position :"+name+ " ->"+position);
                //  Log.e("FATAL_values:"," value of :"+name+ " ->"+itemQtys.get(position));
                int tmpQty = itemQtys.get(position) + qty;
                itemQtys.set( position, tmpQty );
                Log.e("FATAL_values:","updating qty value of:"+name+ " ->"+tmpQty);

            }


            if( dataSnapshot.getChildrenCount()>0){
                Log.e("FATAL_values:","--------SEARCH BY MONTH------------");
                Log.e("FATAL_values:","over_qty ->"+over_qty);
                txtLabel.setText("Rented Items as of "+setMonth+", "+setYear);
                txttotQty.setText(String.valueOf(over_qty) );
                setData((int)itemvalues.size(), over_qty);
                chart.invalidate();
                ViewAnimation.fadeOut(gificon);
                gificon.setVisibility(View.GONE);

                btnFilter.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showFilterDialog();
                    }
                });
            }


        }
    }
    private void getItemHistory(String id,String setYear,String searchtype){

        Query root = FirebaseDatabase.getInstance().getReference().child("item_history").orderByChild("ownerid").equalTo(id);
        root.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                 if(searchtype.equals("All")) fetchDataAll(dataSnapshot,setYear);
                 if(!(searchtype.equals("All"))) fetchDataMonth(dataSnapshot,setYear,searchtype);
                 if((searchtype.equals("All")) && setYear.equals("All")) fetchData(dataSnapshot);


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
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
        TextView txtMonth=  ((TextView) dialog.findViewById(R.id.txtMonth));
        TextView txtYear=  ((TextView) dialog.findViewById(R.id.txtYear));
        Button btnReset=  ((Button) dialog.findViewById(R.id.btnReset));
        Button btnApply=  ((Button) dialog.findViewById(R.id.btnApply));

        if(!(filter_year.isEmpty())) txtYear.setText(filter_year);
        if(!(filter_month.isEmpty())) txtMonth.setText(filter_month);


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
                txtYear.setText("All");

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

                getItemHistory(currentid,year,month);


                dialog.dismiss();
            }
        });
        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }

    private String setCurrentYear() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        return String.valueOf(year);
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

    }
    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Rented Item Chart");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        //   Tools.setSystemBarColor(this);
        toolbar.getChildAt(0).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                finish();
            }
        });
    }

    private void initComponent(){

        gificon=(GifImageView) findViewById(R.id.gificon);
        gificon.setVisibility(View.VISIBLE);
        btnFilter = findViewById(R.id.btnFilter);
        chart = findViewById(R.id.chart1);
        chart.setUsePercentValues(true);
        chart.getDescription().setEnabled(false);
        txtLabel = findViewById(R.id.txtLabel);
        txttotQty = findViewById(R.id.txttotQty);

        chart.setExtraOffsets(5, 10, 5, 5);

        chart.setDragDecelerationFrictionCoef(0.95f);

      //  tf = Typeface.createFromAsset(getAssets(), "OpenSans-Regular.ttf");

      //  chart.setCenterTextTypeface(Typeface.createFromAsset(getAssets(), "OpenSans-Light.ttf"));
       // chart.setCenterText(generateCenterSpannableText());
        chart.setCenterText("Most Rented Items");

        chart.setExtraOffsets(20.f, 0.f, 20.f, 0.f);

        chart.setDrawHoleEnabled(true);
        chart.setHoleColor(Color.WHITE);

        chart.setTransparentCircleColor(Color.WHITE);
        chart.setTransparentCircleAlpha(110);

        chart.setHoleRadius(28f);
        chart.setTransparentCircleRadius(31f);

        chart.setDrawCenterText(true);

        chart.setRotationAngle(0);
        // enable rotation of the chart by touch
        chart.setRotationEnabled(true);
        chart.setHighlightPerTapEnabled(true);

        // chart.setUnit(" €");
        // chart.setDrawUnitsInChart(true);

        // add a selection listener
        chart.setOnChartValueSelectedListener(this);



        chart.animateY(1400, Easing.EasingOption.EaseInOutQuad);
        // chart.spin(2000, 0, 360);

        Legend l = chart.getLegend();
        l.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
        l.setHorizontalAlignment(Legend.LegendHorizontalAlignment.RIGHT);
        l.setOrientation(Legend.LegendOrientation.VERTICAL);
        l.setDrawInside(true);
        l.setEnabled(true);
    }

    private void setData(int count, float range) {

        ArrayList<PieEntry> entries = new ArrayList<>();

        // NOTE: The order of the entries when being added to the entries array determines their position around the center of
        // the chart.
        for (int i = 0; i < count; i++) {
          //  entries.add(new PieEntry((float) (Math.random() * range) + range / 5, parties[i % parties.length]));
            entries.add(new PieEntry((float) itemQtys.get(i), itemvalues.get(i)));
        }

        PieDataSet dataSet = new PieDataSet(entries, "Rented Items");
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(5f);

        // add a lot of colors

        ArrayList<Integer> colors = new ArrayList<>();

        for (int c : ColorTemplate.VORDIPLOM_COLORS)
            colors.add(c);

        for (int c : ColorTemplate.JOYFUL_COLORS)
            colors.add(c);

        for (int c : ColorTemplate.COLORFUL_COLORS)
            colors.add(c);

        for (int c : ColorTemplate.LIBERTY_COLORS)
            colors.add(c);

        for (int c : ColorTemplate.PASTEL_COLORS)
            colors.add(c);

        colors.add(ColorTemplate.getHoloBlue());

        dataSet.setColors(colors);
        //dataSet.setSelectionShift(0f);


        dataSet.setValueLinePart1OffsetPercentage(80.f);
        dataSet.setValueLinePart1Length(0.2f);
        dataSet.setValueLinePart2Length(0.4f);

        //dataSet.setXValuePosition(PieDataSet.ValuePosition.OUTSIDE_SLICE);
        dataSet.setYValuePosition(PieDataSet.ValuePosition.OUTSIDE_SLICE);

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new PercentFormatter());
        data.setValueTextSize(11f);
        data.setValueTextColor(Color.BLACK);
       // data.setValueTypeface(tf);
        chart.setData(data);

        // undo all highlights
        chart.highlightValues(null);

        chart.invalidate();
    }


    @Override
    protected void saveToGallery() {
        saveToGallery(chart, "ItemPieActivity");
    }


    @Override
    public void onValueSelected(Entry e, Highlight h) {

        if (e == null)
            return;
        Log.i("VAL SELECTED",
                "Value: " + e.getY() + ", xIndex: " + e.getX()
                        + ", DataSet index: " + h.getDataSetIndex());
    }

    @Override
    public void onNothingSelected() {
        Log.i("PieChart", "nothing selected");
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}