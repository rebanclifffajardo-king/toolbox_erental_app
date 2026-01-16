package com.example.capstone.myaccount;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatRatingBar;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import com.example.capstone.R;
import com.example.capstone.model.GraphSale;
import com.example.capstone.model.Request;
import com.example.capstone.model.ShopProduct;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
import com.example.capstone.widget.DayAxisValueFormatter;
import com.example.capstone.widget.MyAxisValueFormatter;
import com.example.capstone.widget.XYMarkerView;
import com.example.capstone.widget.XYMarkerViewYear;
import com.example.capstone.widget.YearAxisValueFormatter;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.formatter.IAxisValueFormatter;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet;
import com.github.mikephil.charting.interfaces.datasets.IDataSet;
import com.github.mikephil.charting.listener.OnChartValueSelectedListener;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.example.capstone.myaccount.DemoBase;
import com.github.mikephil.charting.utils.MPPointF;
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
import java.util.stream.Collectors;

import pl.droidsonroids.gif.GifImageView;

public class SalesActivity extends DemoBase implements
        OnChartValueSelectedListener {
    private GifImageView gificon;
    private BarChart chart,chart1;
    private TextView txtLabel,txttotSale;
    private Button btnFilter;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();
    private double over_total;
    private double[] monthstotal = new double[12];

    private List<String> optYear = new ArrayList<String>();
    private List<Double> yeartotal = new ArrayList<Double>();
    List<GraphSale> optYear_list = new ArrayList<>();
    private String filter_year="",filter_type="";
    private int selitem=0,selyear=0;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales);
        initToolbar();
        txtLabel = findViewById(R.id.txtLabel);
        txttotSale = findViewById(R.id.txttotSale);
        initComponent();
        getItemHistory(currentid,setCurrentYear(),"Monthly");
   //    initComponentYearly(2);
    //  getItemHistory(currentid,setCurrentYear(),"Yearly");
    }
    private void showChoiceDialog(int arrayObj,final TextView tvItem, View lnYear,int selitem) {
        String[]  array_values= getResources().getStringArray(arrayObj);
        final AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCancelable(true);
        builder.setTitle("Select Display Type");
        builder.setSingleChoiceItems(array_values, selitem, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                String selected = array_values[which];
                tvItem.setText(selected);
                if(selected.equals("Yearly")) lnYear.setVisibility(View.GONE);
                if(selected.equals("Monthly")) lnYear.setVisibility(View.VISIBLE);
            }
        });
        builder.show();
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
     private void showFilterDialog() {


        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.dialog_filter_graph);
        dialog.setCancelable(false);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

        ImageButton bt_close= ((ImageButton) dialog.findViewById(R.id.bt_close));
        View lnYear= ((View) dialog.findViewById(R.id.lnYear));
        EditText txtDisplay=  ((EditText) dialog.findViewById(R.id.txtDisplay));
        EditText txtValue=  ((EditText) dialog.findViewById(R.id.txtValue));
        TextView txtvalLabel=  ((TextView) dialog.findViewById(R.id.txtvalLabel));
        Button btnReset=  ((Button) dialog.findViewById(R.id.btnReset));
        Button btnApply=  ((Button) dialog.findViewById(R.id.btnApply));


        if(!(filter_year.isEmpty())){
            txtValue.setText(filter_year);
        }
        if(!(filter_type.isEmpty())){
            txtDisplay.setText(filter_type);
            if(filter_type.equals("Yearly")){
                lnYear.setVisibility(View.GONE);
                selitem=1;
            }
            else {
                lnYear.setVisibility(View.VISIBLE);
                selitem=0;
            }
        }

        Collections.sort(optYear);
        String[] yearArr = optYear.toArray(new String[optYear.size()]);




        txtDisplay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showChoiceDialog(R.array.display_filter,txtDisplay,lnYear,selitem);
            }
        });
        txtValue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showYearDialog(yearArr,txtValue,selyear);
               // showSpinnerYear(spinner_option,optYear, txtValue);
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
                txtDisplay.setText("Monthly");
                txtValue.setText(setCurrentYear());
                lnYear.setVisibility(View.VISIBLE);
            }
        });
        btnApply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                    String displaytype = txtDisplay.getText().toString();
                    String yeartype = txtValue.getText().toString();
                      gificon.setVisibility(View.VISIBLE);
                        filter_year = yeartype;
                        filter_type = displaytype;

                    if(displaytype.equals("Monthly")) getItemHistory(currentid,yeartype,"Monthly");
                   if(displaytype.equals("Yearly")) {
                       getItemHistory(currentid,setCurrentYear(),"Yearly");
                     //  getItemHistory(currentid,yeartype,"Yearly");
                   }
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
    private void fetchDataperMonth(DataSnapshot dataSnapshot,String setYear){
       // Log.e("FATAL_values:","SEARCHING BY MONTH OF "+setYear +"---------");
        txtLabel.setText("Monthly Sales as of "+setYear);
        over_total =0;
        optYear.clear();
        monthstotal = new double[12];
        for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

            String key = (String) childSnapShot.getKey();
            double total = parseDouble((Number) childSnapShot.child("total").getValue());
            String rent_date= (String) childSnapShot.child("rent_date").getValue();
            String month = changeDateFormatMonth(rent_date);
            String year = changeDateFormatYear(rent_date);
            //Log.e("FATAL_values:","month ->"+month);
            if(year.equals(setYear)){
                assignTotalMonth(month,total);
                over_total = over_total+total;
            }


            if (!(optYear.contains(year))){
                optYear.add(year);
              //  Log.e("FATAL_values:","year add:->"+year);
            }



        }

        if( dataSnapshot.getChildrenCount()>0){

            initComponent();
            Log.e("FATAL_values:","setYear ->"+setYear);
            setData(12, (float) over_total,setYear);
         //   Log.e("FATAL_values:","overall total:->"+over_total);
            txttotSale.setText("₱ "+  String.format("%.2f", (over_total)));
            chart.invalidate();

            ViewAnimation.fadeOut(gificon);
            gificon.setVisibility(View.GONE);

            btnFilter.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showFilterDialog();
                }
            });

        }else{
            ViewAnimation.fadeOut(gificon);
            gificon.setVisibility(View.GONE);
        }
    }
    private void fetchDataperYear(DataSnapshot dataSnapshot){
       //  Log.e("FATAL_values:","SEARCHING BY YEAR---------");
        optYear_list.clear();
        txtLabel.setText("Yearly Sales");
        over_total =0;
        yeartotal.clear();
        optYear.clear();
        for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

            String key = (String) childSnapShot.getKey();
            double total = parseDouble((Number) childSnapShot.child("total").getValue());
            String rent_date= (String) childSnapShot.child("rent_date").getValue();
            String month = changeDateFormatMonth(rent_date);
            String year = changeDateFormatYear(rent_date);
            //Log.e("FATAL_values:","month ->"+month);

            if (!(optYear.contains(year))){
                optYear.add(year);
                yeartotal.add(0.0);
              //  Log.e("FATAL_values:","year add:->"+year);

                GraphSale obj = new GraphSale();
                obj.year = year;
                obj.total = 0.0;

                optYear_list.add(obj);

            }
            assignTotalYears(year,total);


        }

        if( dataSnapshot.getChildrenCount()>0){
         //   Log.e("FATAL_values:","optYear_list.size():->"+optYear_list.size());
         //   Log.e("FATAL_values:","optYear.size():->"+optYear.size());
             initComponentYearly(optYear_list.size());
            setDataYearly(optYear.size(), (float) over_total);
         //   Log.e("FATAL_values:","overall total:->"+over_total);
            txttotSale.setText("₱ "+  String.format("%.2f", (over_total)));
            chart1.invalidate();
            ViewAnimation.fadeOut(gificon);
            gificon.setVisibility(View.GONE);



        }else{
            ViewAnimation.fadeOut(gificon);
            gificon.setVisibility(View.GONE);
        }
    }

    private void getItemHistory(String id,String setYear,String searchtype){

        Query root = FirebaseDatabase.getInstance().getReference().child("item_history").orderByChild("ownerid").equalTo(id);
        root.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if(searchtype.equals("Monthly"))   fetchDataperMonth( dataSnapshot,setYear);
                if(searchtype.equals("Yearly"))     fetchDataperYear( dataSnapshot);


            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    private void assignTotalMonth(String month, double total){
        if(month.equals("Jan")) monthstotal[0] = monthstotal[0] + total;
        if(month.equals("Feb")) monthstotal[1] = monthstotal[1] + total;
        if(month.equals("Mar")) monthstotal[2] = monthstotal[2] + total;
        if(month.equals("Apr")) monthstotal[3] = monthstotal[3] + total;
        if(month.equals("May")) monthstotal[4] = monthstotal[4] + total;
        if(month.equals("Jun")) monthstotal[5] = monthstotal[5] + total;
        if(month.equals("Jul")) monthstotal[6] = monthstotal[6] + total;
        if(month.equals("Aug")) monthstotal[7] = monthstotal[7] + total;
        if(month.equals("Sep")) monthstotal[8] = monthstotal[8] + total;
        if(month.equals("Oct")) monthstotal[9] = monthstotal[9] + total;
        if(month.equals("Nov")) monthstotal[10] = monthstotal[10] + total;
        if(month.equals("Dec")) monthstotal[11] = monthstotal[11] + total;


    }
    private void assignTotalYears(String year, double total){

        for (GraphSale row : optYear_list) {
         //   Log.e("FATAL_values:"," row->"+row.year);
            if (row.year.contains(year)) {
                row.total = row.total + total;
             //   Log.e("FATAL_values:","found position of:"+year);
              //  Log.e("FATAL_values:","new total:"+row.total);
            }
        }
        over_total = over_total+total;
       // Log.e("FATAL_values:","over_total: ->"+over_total);
        /*
        if (optYear.contains(year)){
            int position = optYear.indexOf(year);
            Log.e("FATAL_values:"," position :"+year+ " ->"+position);
            double tmpTotal = yeartotal.get(position) + total;
            yeartotal.set( position, tmpTotal );
            Log.e("FATAL_values:","total ->"+total);
            Log.e("FATAL_values:","updating qty value of:"+year+ " ->"+tmpTotal);
        }
        over_total = over_total+total;
        Log.e("FATAL_values:","over_total: ->"+over_total);

         */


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
        SimpleDateFormat postFormater = new SimpleDateFormat("MMM");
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


    private void initToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Sales Graph");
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
        chart1 = findViewById(R.id.chart2);
        txtLabel = findViewById(R.id.txtLabel);
        txttotSale = findViewById(R.id.txttotSale);
        chart1.setVisibility(View.GONE);
        chart.setVisibility(View.VISIBLE);

        chart.setOnChartValueSelectedListener(this);
        chart.setDrawBorders(true);
        chart.setDrawBarShadow(false);
        chart.setDrawValueAboveBar(true);

        chart.getDescription().setEnabled(false);

        // if more than 60 entries are displayed in the chart, no values will be
        // drawn
        chart.setMaxVisibleValueCount(60);

        // scaling can now only be done on x- and y-axis separately
        chart.setPinchZoom(true);

        chart.setDrawGridBackground(false);
        // chart.setDrawYLabels(false);

        IAxisValueFormatter xAxisFormatter = new DayAxisValueFormatter(chart);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTypeface(tfLight);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f); // only intervals of 1 day
        xAxis.setLabelCount(7);
        xAxis.setValueFormatter(xAxisFormatter);

        IAxisValueFormatter custom = new MyAxisValueFormatter();

        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setTypeface(tfLight);
        leftAxis.setLabelCount(8, false);
        leftAxis.setValueFormatter(custom);
        leftAxis.setPosition(YAxis.YAxisLabelPosition.OUTSIDE_CHART);
        leftAxis.setSpaceTop(15f);
        leftAxis.setAxisMinimum(0f); // this replaces setStartAtZero(true)
/*
        YAxis rightAxis = chart.getAxisRight();
        rightAxis.setDrawGridLines(false);
        rightAxis.setTypeface(tfLight);
        rightAxis.setLabelCount(8, false);
        rightAxis.setValueFormatter(custom);
        rightAxis.setSpaceTop(15f);
        rightAxis.setAxisMinimum(0f); // this replaces setStartAtZero(true)

 */
        chart.getAxisRight().setEnabled(false);

        Legend l = chart.getLegend();
        l.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        l.setHorizontalAlignment(Legend.LegendHorizontalAlignment.LEFT);
        l.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        l.setDrawInside(false);
        l.setForm(Legend.LegendForm.SQUARE);
        l.setFormSize(9f);
        l.setTextSize(11f);
        l.setXEntrySpace(4f);

        XYMarkerView mv = new XYMarkerView(this, xAxisFormatter);
        mv.setChartView(chart); // For bounds control
        chart.setMarker(mv); // Set the marker to the chart


        chart.animateY(1500);
        chart.setVisibleXRangeMaximum(8); // allow 5 values to be displayed
        chart.moveViewToX(1);// set the left edge of the chart to x-index 1

        // chart.setDrawLegend(false);
    }
    private void initComponentYearly(int count){
        sortList();

        gificon=(GifImageView) findViewById(R.id.gificon);
        gificon.setVisibility(View.VISIBLE);
        btnFilter = findViewById(R.id.btnFilter);
        chart = findViewById(R.id.chart1);
        chart1 = findViewById(R.id.chart2);
        txtLabel = findViewById(R.id.txtLabel);
        txttotSale = findViewById(R.id.txttotSale);
        chart1.setVisibility(View.VISIBLE);
        chart.setVisibility(View.GONE);
        chart1.getDescription().setEnabled(false);

        // if more than 60 entries are displayed in the chart, no values will be
        // drawn
        chart1.setMaxVisibleValueCount(count);

        // scaling can now only be done on x- and y-axis separately
        chart1.setPinchZoom(false);

        chart1.setDrawBarShadow(false);
        chart1.setDrawGridBackground(false);


        IAxisValueFormatter xAxisFormatter = new YearAxisValueFormatter(chart1);
        XAxis xAxis = chart1.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTypeface(tfLight);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f); // only intervals of 1 day
        xAxis.setLabelCount(count);
        xAxis.setValueFormatter(xAxisFormatter);

        xAxis.setValueFormatter(new IAxisValueFormatter() {
            @Override
            public String getFormattedValue(float value, AxisBase axis) {
                //Log.e("FATAL_values:","getFormattedValue value: ->"+(int)value);
                    GraphSale p = optYear_list.get((int) value);
                    return p.year;

            }
        });



        IAxisValueFormatter custom = new MyAxisValueFormatter();

        YAxis leftAxis = chart1.getAxisLeft();
        leftAxis.setTypeface(tfLight);
        leftAxis.setLabelCount(8, false);
        leftAxis.setValueFormatter(custom);
        leftAxis.setPosition(YAxis.YAxisLabelPosition.OUTSIDE_CHART);
        leftAxis.setSpaceTop(15f);
        leftAxis.setAxisMinimum(0f); // this replaces setStartAtZero(true)

        chart1.getAxisRight().setEnabled(false);

        Legend l = chart1.getLegend();
        l.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        l.setHorizontalAlignment(Legend.LegendHorizontalAlignment.LEFT);
        l.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        l.setDrawInside(false);
        l.setForm(Legend.LegendForm.SQUARE);
        l.setFormSize(9f);
        l.setTextSize(11f);
        l.setXEntrySpace(4f);

        XYMarkerViewYear mv = new XYMarkerViewYear(this, xAxisFormatter);
        mv.setChartView(chart); // For bounds control
        chart1.setMarker(mv); // Set the marker to the chart

        chart1.animateY(1500);

        chart1.getLegend().setEnabled(true);




    }
    private void sortList(){
        Collections.sort(optYear_list, new Comparator<GraphSale>() {
            @Override
            public int compare(GraphSale u1, GraphSale u2) {
                return u1.year.compareTo(u2.year);
            }
        });
        for(GraphSale mod : optYear_list){
          //  Log.e("FATAL_values:","SORTED year: ->"+mod.year);

        }
    }
    private void setDataYearly(int count, float range) {


        ArrayList<BarEntry> values = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            GraphSale p = optYear_list.get(i);
            String yearString =p.year;
            double yearTot =p.total;
            // String yearString =optYear.get(i);
          //   double yearTot =yeartotal.get(i);
             float val = (float)(yearTot);
             float year = Float.parseFloat(yearString);
         //   Log.e("FATAL_values:","val year "+year+": ->"+val);
          //  values.add(new BarEntry(i+1f, val));
            values.add(new BarEntry(i, val));
        }

/*
        ArrayList<BarEntry> values = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            float multi = (count + 1);
            float val = (float) (Math.random() * multi) + multi / 3;
            values.add(new BarEntry(i, val));
        }
 */
        BarDataSet set1;

        if (chart1.getData() != null &&
                chart1.getData().getDataSetCount() > 0) {
            set1 = (BarDataSet) chart1.getData().getDataSetByIndex(0);
            set1.setValues(values);
            chart1.getData().notifyDataChanged();
            chart1.notifyDataSetChanged();
        } else {
            set1 = new BarDataSet(values, "Yearly Sales");
            set1.setColors(ColorTemplate.VORDIPLOM_COLORS);
            set1.setDrawValues(false);

            ArrayList<IBarDataSet> dataSets = new ArrayList<>();
            dataSets.add(set1);

            BarData data = new BarData(dataSets);
            chart1.setData(data);
            chart1.setFitBars(true);
        }
        for (IBarDataSet set : chart1.getData().getDataSets())
            ((BarDataSet)set).setBarBorderWidth(set.getBarBorderWidth() == 1.f ? 0.f : 1.f);

        chart1.invalidate();
    }
    private void setData(int count, float range,String setyear) {


        ArrayList<BarEntry> values = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            float val = (float) (monthstotal[i]);
          //    Log.e("FATAL_values:","val month:->"+val);
              values.add(new BarEntry(i+1f, val));
        }
/*
        for (int i = (int) start; i < start + count; i++) {
            float val = (float) (Math.random() * (range + 1));
      //      Log.e("FATAL_values:"," ->"+val);
            if (Math.random() * 100 < 25) {
                values.add(new BarEntry(i, val, getResources().getDrawable(R.drawable.star)));
            } else {
                values.add(new BarEntry(i, val));
            }
        }

 */

        BarDataSet set1;

        if (chart.getData() != null &&
                chart.getData().getDataSetCount() > 0) {
            set1 = new BarDataSet(values, "Monthly Sales");
            set1 = (BarDataSet) chart.getData().getDataSetByIndex(0);
            set1.setValues(values);
            chart.getData().notifyDataChanged();
            chart.notifyDataSetChanged();

        } else {
            set1 = new BarDataSet(values, "Monthly Sales");
            set1.setColors(ColorTemplate.VORDIPLOM_COLORS);
            set1.setDrawIcons(false);


            ArrayList<IBarDataSet> dataSets = new ArrayList<>();
            dataSets.add(set1);

            BarData data = new BarData(dataSets);
            data.setValueTextSize(10f);
            data.setValueTypeface(tfLight);
            data.setBarWidth(0.9f);


            chart.setData(data);
            for (IBarDataSet set : chart.getData().getDataSets())
                ((BarDataSet)set).setBarBorderWidth(set.getBarBorderWidth() == 1.f ? 0.f : 1.f);
            chart.invalidate();
        }
    }
    public double parseDouble(Number number){
        double val =0;
        if(number!=null) val= number.doubleValue();
        return val;

    }
    @Override
    protected void saveToGallery() {
        saveToGallery(chart, "SalesActivity");
    }



    private final RectF onValueSelectedRectF = new RectF();

    @Override
    public void onValueSelected(Entry e, Highlight h) {

        if (e == null)
            return;

        RectF bounds = onValueSelectedRectF;
        chart.getBarBounds((BarEntry) e, bounds);
        MPPointF position = chart.getPosition(e, YAxis.AxisDependency.LEFT);

        Log.i("bounds", bounds.toString());
        Log.i("position", position.toString());

        Log.i("x-index",
                "low: " + chart.getLowestVisibleX() + ", high: "
                        + chart.getHighestVisibleX());

        MPPointF.recycleInstance(position);
    }

    @Override
    public void onNothingSelected() { }

    @Override
    public void onBackPressed() {
        finish();
    }

}
