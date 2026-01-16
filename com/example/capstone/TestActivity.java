package com.example.capstone;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.capstone.fragment.FragmentFilterItem;
import com.example.capstone.receiver.MyReceiver;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class TestActivity extends AppCompatActivity {
    IntentFilter intentFilter;
    Button btnShow;
    public static final int DIALOG_QUEST_CODE = 300;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);

        Log.i("ShopRating", "SHOP A" );
        Log.i("ShopRating", "Shop Name: King Tool Shop " );
        Log.i("ShopRating", "Shop Address: Apokon, Tagum City " );
        Log.i("ShopRating", "-----------------------------" );
        Log.i("ShopRating", "Star Rating: 5" );
        Log.i("ShopRating", "Total No. of Reviews: 20" );
        Log.i("ShopRating", "-----------------------------" );
        Log.i("ShopRating", "Star Rating: 4" );
        Log.i("ShopRating", "Total No. of Reviews: 15" );
        Log.i("ShopRating", "-----------------------------" );
        Log.i("ShopRating", "Star Rating: 3" );
        Log.i("ShopRating", "Total No. of Reviews: 8" );
        Log.i("ShopRating", "-----------------------------" );
        Log.i("ShopRating", "Star Rating: 2" );
        Log.i("ShopRating", "Total No. of Reviews: 5" );
        Log.i("ShopRating", "-----------------------------" );
        Log.i("ShopRating", "Star Rating: 1" );
        Log.i("ShopRating", "Total No. of Reviews: 2" );
        Log.i("ShopRating", "-----------------------------" );
        Log.i("ShopRating", "Star Rating: 0" );
        Log.i("ShopRating", "Total No. of Reviews: 0" );
        Log.i("ShopRating", "-----------------------------" );
        Log.i("ShopRating", "Total Reviews: 50" );
        Log.i("ShopRating", "Average: 3.92" );
        Log.i("ShopRating", "Rating Average (Rounded): 4" );

        /*
        btnShow = findViewById(R.id.btnShow);
        btnShow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateItem();
            }
        });
        /*
      checkDateChanged();
     registerReceiver(receiver, intentFilter);
        testDate();

         */
    }
     private void updateItem(){
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentFilterItem newFragment = new FragmentFilterItem();
        newFragment.setRequestCode(DIALOG_QUEST_CODE);
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        transaction.add(android.R.id.content, newFragment).addToBackStack(null).commit();
        newFragment.setOnCallbackResult(new FragmentFilterItem.CallbackResult() {
            @Override
            public void sendResult(int requestCode, Object obj) {
                if (requestCode == DIALOG_QUEST_CODE) {
                    // displayDataResult((Event) obj);
                }
            }
        });
    }


/*
    private void testDate(){
        String date = "02/14/2021";
        /*
        Log.d("MyDate_", "date: "+date);
        String newdate = formatDate(date);
        Log.d("MyDate_", "newdate: "+newdate);
*/
    /*
        try{
            String startdate = "02/14/2021";
            String enddate = "02/16/2021";
            SimpleDateFormat dates = new SimpleDateFormat("MM/dd/yyyy");
            //Setting dates
            Date date1 =dates.parse(startdate);
            Date date2=dates.parse(enddate);
            //Comparing dates
            long difference = Math.abs(date1.getTime() - date2.getTime());
            long differenceDates = difference / (24 * 60 * 60 * 1000);

            //Convert long to String
            String dayDifference = Long.toString(differenceDates);
            Log.d("MyDate_", "dayDifference: "+dayDifference);

        }catch (Exception exception) {
            Log.e("DIDN'T WORK", "exception " + exception);
        }



    }
    public String formatDate(String date_) {

        DateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy");
        DateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy");
        String inputDateStr=date_;
        Date date = null;
        try {
            date = inputFormat.parse(inputDateStr);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        String outputDateStr = outputFormat.format(date);




        return outputDateStr;
    }

    private void checkDateChanged(){

        intentFilter = new IntentFilter();
        intentFilter.addAction(Intent.ACTION_DATE_CHANGED);
        intentFilter.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        intentFilter.addAction(Intent.ACTION_TIME_CHANGED);
        intentFilter.addAction(Intent.ACTION_TIME_TICK);
    }
    @Override
    protected void onResume() {
        super.onResume();
        registerReceiver(receiver, intentFilter);

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        unregisterReceiver(receiver);
    }
    private final MyReceiver receiver = new MyReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
           // Toast.makeText(context, intent.getAction(), Toast.LENGTH_LONG).show();
            if(intent.getAction().equals("android.intent.action.TIME_SET"))
                Log.d("MyAction_", intent.getAction().toString());
            /*
            switch (intent.getAction()){
                case Intent.ACTION_TIME_CHANGED:
                case Intent.ACTION_TIMEZONE_CHANGED:
                case Intent.ACTION_DATE_CHANGED:
                case Intent.ACTION_BOOT_COMPLETED:
                    Log.d("MyAction_", intent.getAction().toString());


            }

        }
    };
*/
}