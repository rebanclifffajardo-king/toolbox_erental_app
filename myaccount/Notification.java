package com.example.capstone.myaccount;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ActionMode;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.SearchManager;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.example.capstone.R;
import com.example.capstone.adapter.AdapterListInbox;
import com.example.capstone.adapter.AdapterListNotification;
import com.example.capstone.data.DataGenerator;
import com.example.capstone.model.Inbox;
import com.example.capstone.model.Notif;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
import com.example.capstone.widget.LineItemDecoration;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import pl.droidsonroids.gif.GifImageView;

public class Notification extends AppCompatActivity {
 private View parent_view;

    private RecyclerView recyclerView;
    private AdapterListNotification mAdapter;
    private ActionModeCallback actionModeCallback;
    private ActionMode actionMode;
    private Toolbar toolbar;
    private GifImageView gificon;
    private ImageView toolImg;
    private ImageView imgEmpty;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);
        initToolbar();
        initComponent();

        getNotifData(getApplicationContext());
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
    private void getNotifData(Context ctx) {
        List<Notif> items =new ArrayList<Notif>();
        mAdapter = new AdapterListNotification(ctx, items);
        recyclerView.setAdapter(mAdapter);
        DatabaseReference database = FirebaseDatabase.getInstance().getReference().child("notification").child(currentid);
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter = new AdapterListNotification(ctx, items);
                recyclerView.setAdapter(mAdapter);
                if(dataSnapshot.getChildrenCount()==0) imgEmpty.setVisibility(View.VISIBLE);
                if(dataSnapshot.getChildrenCount()>0) imgEmpty.setVisibility(View.GONE);
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

                    String key = (String) childSnapShot.getKey();
                    String img = (String) childSnapShot.child("img").getValue();
                    String description = (String) childSnapShot.child("description").getValue();
                    String date = (String) childSnapShot.child("date").getValue();
                    String time = (String) childSnapShot.child("time").getValue();
                    String title = (String) childSnapShot.child("title").getValue();
                  //  Toast.makeText(getApplicationContext(), key, Toast.LENGTH_SHORT).show();

                   Notif obj = new Notif();

                    obj.date = changeDateFormat(date) ;
                    obj.description = description;
                    obj.img = img;
                    obj.time = time;
                    obj.title = title;
                    obj.key = key;

                    items.add(obj);


                }
                mAdapter = new AdapterListNotification(ctx, items);
                recyclerView.setAdapter(mAdapter);
                mAdapter.notifyDataSetChanged();

                ViewAnimation.fadeOut(gificon);
                gificon.setVisibility(View.GONE);
                mAdapter.setOnClickListener(new AdapterListNotification.OnClickListener() {
                    @Override
                    public void onItemClick(View view, Notif obj, int pos) {
                        if (mAdapter.getSelectedItemCount() > 0) {
                            enableActionMode(pos);
                        } else {
                            // read the inbox which removes bold from the row
                             Notif notif = mAdapter.getItem(pos);
                       //    Toast.makeText(getApplicationContext(), "Read: " + notif.title, Toast.LENGTH_SHORT).show();

                        }
                    }

                    @Override
                    public void onItemLongClick(View view, Notif obj, int pos) {
                        enableActionMode(pos);
                        getSupportActionBar().hide();
                    }
                });
                actionModeCallback = new ActionModeCallback();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }

        });

    }





    private void initToolbar() {
          toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Notification");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Tools.setSystemBarColor(this);
        toolbar.getChildAt(0).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                finish();
            }
        });
    }
      private void initComponent() {
          gificon=(GifImageView) findViewById(R.id.gificon);
          gificon.setVisibility(View.VISIBLE);
        recyclerView = (RecyclerView) findViewById(R.id.recyclerView);
          imgEmpty=(ImageView) findViewById(R.id.imgEmpty);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(new LineItemDecoration(this, LinearLayout.VERTICAL));
        recyclerView.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager =new LinearLayoutManager(this);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        recyclerView.setLayoutManager(linearLayoutManager);



/*
        List<Inbox> items = DataGenerator.getNotifdata(this);

        //set data and list adapter
        mAdapter = new AdapterListNotification(this, items);
        recyclerView.setAdapter(mAdapter);
        mAdapter.setOnClickListener(new AdapterListNotification.OnClickListener() {
            @Override
            public void onItemClick(View view, Inbox obj, int pos) {
                if (mAdapter.getSelectedItemCount() > 0) {
                    enableActionMode(pos);
                } else {
                    // read the inbox which removes bold from the row
                    Inbox inbox = mAdapter.getItem(pos);
                    Toast.makeText(getApplicationContext(), "Read: " + inbox.from, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onItemLongClick(View view, Inbox obj, int pos) {
                enableActionMode(pos);
            }
        });

        actionModeCallback = new ActionModeCallback();
*/
    }

    private void enableActionMode(int position) {
        if (actionMode == null) {
            actionMode = startSupportActionMode(actionModeCallback);
        }
        toggleSelection(position);
    }

    private void toggleSelection(int position) {
        mAdapter.toggleSelection(position);
        int count = mAdapter.getSelectedItemCount();

        if (count == 0) {
            actionMode.finish();
            getSupportActionBar().show();
        } else {

            actionMode.setTitle(String.valueOf(count));
            actionMode.invalidate();
        }
    }

    private class ActionModeCallback implements ActionMode.Callback {
        @Override
        public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            Tools.setSystemBarColor(Notification.this, R.color.blue_grey_700);
            mode.getMenuInflater().inflate(R.menu.menu_delete, menu);
            return true;
        }

        @Override
        public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
            return false;
        }

        @Override
        public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            int id = item.getItemId();
            if (id == R.id.action_delete) {
                deleteInboxes();
                mode.finish();
                return true;
            }
            return false;
        }

        @Override
        public void onDestroyActionMode(ActionMode mode) {
            mAdapter.clearSelections();
            actionMode = null;
            getSupportActionBar().show();
         //   Tools.setSystemBarColor(Notification.this, R.color.red_600);
        }
    }
    private void deleteItemNotif(String key){
        DatabaseReference root= FirebaseDatabase.getInstance().getReference().child("notification").child(currentid).child(key);
        root.removeValue();
    }

    private void deleteInboxes() {
        List<Integer> selectedItemPositions = mAdapter.getSelectedItems();
        for (int i = selectedItemPositions.size() - 1; i >= 0; i--) {
               Notif notif =  mAdapter.getItem(i);
                Log.d("Delete_Notif:","Deleting: " +    notif.key);
                mAdapter.removeData(selectedItemPositions.get(i));
                deleteItemNotif(notif.key);

        }
        mAdapter.notifyDataSetChanged();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        /*
        getMenuInflater().inflate(R.menu.menu_search_setting, menu);
        return true;

         */

        // Inflate the menu; this adds items to the action bar if it is present.
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_search,menu);


        SearchManager searchManager = (SearchManager) getSystemService(Context.SEARCH_SERVICE);
        SearchView  searchView = (SearchView) menu.findItem(R.id.action_search)
                .getActionView();
        searchView.setSearchableInfo(searchManager
                .getSearchableInfo(getComponentName()));
        searchView.setMaxWidth(Integer.MAX_VALUE);


        // listening to search query text change
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // filter recycler view when query submitted
                //    Toast.makeText(AllStudentActivity.this,"query: "+query , Toast.LENGTH_SHORT).show();
               mAdapter.getFilter().filter(query);

                return false;
            }

            @Override
            public boolean onQueryTextChange(String query) {
                // filter recycler view when text is changed
                // Toast.makeText(AllStudentActivity.this,"query: "+query , Toast.LENGTH_SHORT).show();
                mAdapter.getFilter().filter(query);

                return false;
            }
        });



        return true;

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        } else {
            Toast.makeText(getApplicationContext(), item.getTitle(), Toast.LENGTH_SHORT).show();
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        finish();
    }

}