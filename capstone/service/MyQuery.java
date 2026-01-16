package com.example.capstone.service;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class MyQuery {

    public MyQuery() {
    }
    public void updateStatus(String currentid,String status){
        Query rootmembers = FirebaseDatabase.getInstance().getReference().child("shops").orderByChild("userid").equalTo(currentid);
        rootmembers.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    String key = (String) childSnapShot.getKey();
                    updateOnline(key,status);
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });
    }
    public void updateOnline(String shopid,String status){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("shops");
        root = root.child(shopid);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("status", status);
        root.updateChildren(map);
    }
    public void updateLog(String currentid,String status){
        DatabaseReference root = FirebaseDatabase.getInstance().getReference().child("online");
        root = root.child(currentid);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("date", setCurrentDate());
        map.put("time", setCurrentTime());
        map.put("time1", setCurrentTime1());
        map.put("status", status);
        root.updateChildren(map);


    }
    public boolean haveNetworkConnection(Context ctx) {
        boolean haveConnectedWifi = false;
        boolean haveConnectedMobile = false;

        ConnectivityManager cm = (ConnectivityManager)  ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo[] netInfo = cm.getAllNetworkInfo();
        for (NetworkInfo ni : netInfo) {
            if (ni.getTypeName().equalsIgnoreCase("WIFI"))
                if (ni.isConnected())
                    haveConnectedWifi = true;
            if (ni.getTypeName().equalsIgnoreCase("MOBILE"))
                if (ni.isConnected())
                    haveConnectedMobile = true;
        }
        return haveConnectedWifi || haveConnectedMobile;
    }
    public String dateTimeDiff(String olddate,String oldtime){
        String output = "offline";
        try{

            SimpleDateFormat dates = new SimpleDateFormat("MM/dd/yyyy hh:mm");

            Date date1 = dates.parse(olddate+" "+oldtime);
            Date date2 = dates.parse(setCurrentDate()+" "+setCurrentTime1());

           long secondsInMilli = 1000;
            long minutesInMilli = secondsInMilli * 60;
            long hoursInMilli = minutesInMilli * 60;
            long daysInMilli = hoursInMilli * 24;

            long difference = date2.getTime() - date1.getTime();

            long elapsedDays = difference / daysInMilli;
            difference = difference % daysInMilli;

            long elapsedHours = difference / hoursInMilli;
            difference = difference % hoursInMilli;

            long elapsedMinutes = difference / minutesInMilli;
            difference = difference % minutesInMilli;


            Log.e("Time_Result", "elapsedDays: " + elapsedDays+" days");
            Log.e("Time_Result", "elapsedHours: " + elapsedHours+" hours");
            Log.e("Time_Result", "elapsedMinutes: " + elapsedMinutes+" minutes");


            if(elapsedDays>0) output = "Active "+elapsedDays+" "+grammar("days",elapsedDays) + " ago";
            else if(elapsedHours>0) output = "Active "+elapsedHours+" "+grammar("hours",elapsedHours) + " ago";
            else if(elapsedMinutes>0) output = "Active "+elapsedMinutes+" "+grammar("mins",elapsedMinutes) + " ago";




        }catch (Exception exception) {
            Log.e("DIDN'T WORK", "exception " + exception);
        }


        return output;
    }

    public double parseDouble(Number number){
        double val =0;
        if(number!=null) val= number.doubleValue();
        return val;

    }
    public String grammar(String type,long value) {
        String output=type;
        if(type.equals("days") && value==1)  output="day";
        if(type.equals("hours") && value==1)  output="hour";
        if(type.equals("mins") && value==1)  output="minute";
           return output;
    }
    public String setCurrentDate() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);
        String toDay = (new StringBuilder().append(pad(month + 1)).append("/").append(pad(day)).append("/").append(year)).toString();
        return toDay;
    }
    public String setCurrentTime() {
        final Calendar c = Calendar.getInstance();
        int hour =  c.get(Calendar.HOUR_OF_DAY);
        int minute =  c.get(Calendar.MINUTE);
        String time=(new StringBuilder().append(convert2digits(convert12hr(hour))).append(":").append(convert2digits(minute))).append(" ").append(checkAMPM(hour)).toString();
        return time;
    }
    public String setCurrentTime1() {
        final Calendar c = Calendar.getInstance();
        int hour =  c.get(Calendar.HOUR_OF_DAY);
        int minute =  c.get(Calendar.MINUTE);
        String time=(new StringBuilder().append(hour).append(":").append(minute)).toString();
        return time;
    }
    public static String pad(int date) {
        if (date >= 10)
            return String.valueOf(date);
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("0").append(String.valueOf(date));
        return stringBuilder.toString();
    }
    public int convert12hr(int hour) {
        return (hour > 12) ? (hour - 12) : ((hour == 0) ? 12 : hour);
    }
    public String convert2digits(int date) {
        if (date < 10) {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("0").append(date);
            return stringBuilder.toString();
        }
        return String.valueOf(date);
    }
    public String checkAMPM(int time) {
        return (time < 12) ? "AM" : "PM";
    }

}
