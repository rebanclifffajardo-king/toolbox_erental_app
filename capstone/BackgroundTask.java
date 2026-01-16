package com.example.capstone;

import android.content.Context;
import android.os.AsyncTask;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;

public class BackgroundTask extends AsyncTask<String, Void, String> {
    Context ctx;
    String emailTo;
    String htmlcontent;
    //ProgressDialog loading;
    String name;
    String password;
    String userid;
    String subjectTitle;

    BackgroundTask(Context context) {
        this.ctx = context;
    }

    @Override
    protected String doInBackground(String... params) {
        String method = params[0];

        if(method.equals("email")) {
            emailTo = params[1];
            htmlcontent = params[2];
            subjectTitle = params[3];
            name = params[4];
            try {
                URL url = new URL("http://microlendingbuddy.online/sendgrid/sendemailnotif.php");
                HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
                httpURLConnection.setRequestMethod("POST");
                httpURLConnection.setDoOutput(true);
                httpURLConnection.setDoInput(true);
                OutputStream outputStream = httpURLConnection.getOutputStream();
                BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(outputStream, "UTF-8"));
                String post_data = URLEncoder.encode("emailTo", "UTF-8") + "=" + URLEncoder.encode(emailTo, "UTF-8") + "&"
                        + URLEncoder.encode("htmlcontent", "UTF-8") + "=" + URLEncoder.encode(htmlcontent, "UTF-8") + "&"
                        + URLEncoder.encode("subjectTitle", "UTF-8") + "=" + URLEncoder.encode(subjectTitle, "UTF-8") + "&"
                        + URLEncoder.encode("name", "UTF-8") + "=" + URLEncoder.encode(name, "UTF-8");
                bufferedWriter.write(post_data);
                bufferedWriter.flush();
                bufferedWriter.close();
                outputStream.close();
                InputStream inputStream = httpURLConnection.getInputStream();
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, "iso-8859-1"));
                StringBuilder stringBuilder = new StringBuilder();
                String result = "";
                String line = "";
                while ((line = bufferedReader.readLine()) != null) {
                    result += line;
                }
                bufferedReader.close();
                inputStream.close();
                httpURLConnection.disconnect();
                return result;

            } catch (MalformedURLException e) {
                e.printStackTrace();


            } catch (IOException e) {
                e.printStackTrace();

            }
        }
        if(method.equals("create")) {
            emailTo = params[1];
            htmlcontent = params[2];
            subjectTitle = params[3];
            name = params[4];
            userid = params[5];
            try {
                URL url = new URL("http://microlendingbuddy.online/sendgrid/sendemailnotiftool.php");
                HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
                httpURLConnection.setRequestMethod("POST");
                httpURLConnection.setDoOutput(true);
                httpURLConnection.setDoInput(true);
                OutputStream outputStream = httpURLConnection.getOutputStream();
                BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(outputStream, "UTF-8"));
                String post_data = URLEncoder.encode("emailTo", "UTF-8") + "=" + URLEncoder.encode(emailTo, "UTF-8") + "&"
                        + URLEncoder.encode("htmlcontent", "UTF-8") + "=" + URLEncoder.encode(htmlcontent, "UTF-8") + "&"
                        + URLEncoder.encode("subjectTitle", "UTF-8") + "=" + URLEncoder.encode(subjectTitle, "UTF-8") + "&"
                        + URLEncoder.encode("name", "UTF-8") + "=" + URLEncoder.encode(name, "UTF-8") + "&"
                        + URLEncoder.encode("userid", "UTF-8") + "=" + URLEncoder.encode(userid, "UTF-8");
                bufferedWriter.write(post_data);
                bufferedWriter.flush();
                bufferedWriter.close();
                outputStream.close();
                InputStream inputStream = httpURLConnection.getInputStream();
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, "iso-8859-1"));
                StringBuilder stringBuilder = new StringBuilder();
                String result = "";
                String line = "";
                while ((line = bufferedReader.readLine()) != null) {
                    result += line;
                }
                bufferedReader.close();
                inputStream.close();
                httpURLConnection.disconnect();
                return result;

            } catch (MalformedURLException e) {
                e.printStackTrace();


            } catch (IOException e) {
                e.printStackTrace();

            }
        }
        return null;
    }
    @Override
    protected void onPostExecute(String result) {
        //loading.dismiss();
    }
    @Override
    protected void onPreExecute() {
        // loading = ProgressDialog.show(ctx, "Checking connection", "Loading..", true, true);
        super.onPreExecute();
    }
    @Override
    protected void onProgressUpdate(Void... paramVarArgs) {
        super.onProgressUpdate(paramVarArgs);
    }
}


