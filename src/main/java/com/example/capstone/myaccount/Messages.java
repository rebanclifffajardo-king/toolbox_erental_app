package com.example.capstone.myaccount;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ActionMode;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.SearchManager;
import android.content.Context;
import android.content.Intent;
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
import com.example.capstone.ToolItemDetails;
import com.example.capstone.adapter.AdapterGridShopProductCard;
import com.example.capstone.adapter.AdapterListInbox;
import com.example.capstone.data.DataGenerator;
import com.example.capstone.model.Inbox;
import com.example.capstone.model.Notif;
import com.example.capstone.model.OrderList;
import com.example.capstone.model.ShopProduct;
import com.example.capstone.utils.Tools;
import com.example.capstone.utils.ViewAnimation;
import com.example.capstone.widget.LineItemDecoration;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import pl.droidsonroids.gif.GifImageView;

public class Messages extends AppCompatActivity {
    private View parent_view;
    private RecyclerView recyclerView;
    private AdapterListInbox mAdapter;
    private ActionModeCallback actionModeCallback;
    private ActionMode actionMode;
    private Toolbar toolbar;
    private GifImageView gificon;
    private ImageView imgEmpty;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String currentid =mAuth.getCurrentUser().getUid();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);
        initToolbar();
        initComponent();
        getMessagesData(getApplicationContext());
      //  Toast.makeText(this, "Long press for multi selection", Toast.LENGTH_SHORT).show();
    }






    private void initToolbar() {
          toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Messages");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Tools.setSystemBarColor(this);
        toolbar.getChildAt(0).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                finish();
            }
        });
    }
    private void getMessagesData(Context ctx) {
        List<Inbox> items =new ArrayList<Inbox>();
          mAdapter = new AdapterListInbox(ctx, items);
        recyclerView.setAdapter(mAdapter);
         DatabaseReference database = FirebaseDatabase.getInstance().getReference().child("messages").child(currentid);
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                items.clear();
                mAdapter = new AdapterListInbox(ctx, items);
                recyclerView.setAdapter(mAdapter);
                if(dataSnapshot.getChildrenCount()==0) imgEmpty.setVisibility(View.VISIBLE);
                if(dataSnapshot.getChildrenCount()>0) imgEmpty.setVisibility(View.GONE);
                for(DataSnapshot childSnapShot : dataSnapshot.getChildren()) {

                    String key = (String) childSnapShot.getKey();
                    String img = (String) childSnapShot.child("img").getValue();
                    String name = (String) childSnapShot.child("name").getValue();
                    String date = (String) childSnapShot.child("date").getValue();
                    String time = (String) childSnapShot.child("time").getValue();
                    String status = (String) childSnapShot.child("status").getValue();
                    String message = (String) childSnapShot.child("message").getValue();
                    String sender_id = (String) childSnapShot.child("sender_id").getValue();
                    String receiver_id = (String) childSnapShot.child("receiver_id").getValue();

                    Inbox obj = new Inbox();

                    obj.from = name;
                    obj.message = message;
                    obj.date = date;
                    obj.time = time;
                    obj.imgUrl = img;
                    obj.status = status;
                    obj.key = key;
                    obj.key_receiver = receiver_id;
                    obj.sender_id = sender_id;

                    items.add(obj);


                }
                mAdapter = new AdapterListInbox(ctx, items);
                recyclerView.setAdapter(mAdapter);
                mAdapter.notifyDataSetChanged();
                /*
                mAdapter.setOnItemClickListener(new AdapterListInbox.OnItemClickListener() {
                    @Override
                    public void onItemClick(View view, Inbox obj, int pos) {
                        Intent intent= new Intent(ctx, MessagesList.class);
                        intent.putExtra("key_receiver", obj.sender_id);
                        intent.putExtra("from", obj.from);
                        intent.putExtra("status", obj.status);
                        intent.putExtra("img", obj.imgUrl);
                        startActivity(intent);
                    }
                });

                 */


                ViewAnimation.fadeOut(gificon);
                gificon.setVisibility(View.GONE);

                mAdapter.setOnClickListener(new AdapterListInbox.OnClickListener() {
                    @Override
                    public void onItemClick(View view, Inbox obj, int pos) {

                        if (mAdapter.getSelectedItemCount() > 0) {
                            enableActionMode(pos);
                        } else {
                            // read the inbox which removes bold from the row
                            /*
                             Inbox inbox = mAdapter.getItem(pos);
                           Toast.makeText(getApplicationContext(), "Read: " + inbox.from, Toast.LENGTH_SHORT).show();

                             */
                            Intent intent= new Intent(ctx, MessagesList.class);
                            intent.putExtra("key_receiver", obj.sender_id);
                            intent.putExtra("from", obj.from);
                            intent.putExtra("status", obj.status);
                            intent.putExtra("img", obj.imgUrl);
                            startActivity(intent);
                        }
                    }

                    @Override
                    public void onItemLongClick(View view, Inbox obj, int pos) {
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
    private void initComponent() {
        gificon=(GifImageView) findViewById(R.id.gificon);
        gificon.setVisibility(View.VISIBLE);
        recyclerView = (RecyclerView) findViewById(R.id.recyclerView);
        imgEmpty=(ImageView) findViewById(R.id.imgEmpty);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(new LineItemDecoration(this, LinearLayout.VERTICAL));
        recyclerView.setHasFixedSize(true);
/*
        List<Inbox> items = DataGenerator.getInboxData(this);

        //set data and list adapter
        mAdapter = new AdapterListInbox(this, items);
        recyclerView.setAdapter(mAdapter);
        mAdapter.setOnClickListener(new AdapterListInbox.OnClickListener() {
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
            Tools.setSystemBarColor(Messages.this, R.color.blue_grey_700);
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
           // Tools.setSystemBarColor(Messages.this, R.color.red_600);
        }
    }
    private void deleteItemMsg(String key,String sender_id){
        DatabaseReference root= FirebaseDatabase.getInstance().getReference().child("messages").child(currentid).child(key);
        root.removeValue();

        DatabaseReference root1= FirebaseDatabase.getInstance().getReference().child("messages_specific").child(currentid+"_"+sender_id);
        root1.removeValue();
    }
    private void deleteInboxes() {
        List<Integer> selectedItemPositions = mAdapter.getSelectedItems();
        for (int i = selectedItemPositions.size() - 1; i >= 0; i--) {
            Inbox inbox =  mAdapter.getItem(i);
            Log.d("Delete_Inbox:","Deleting: " +    inbox.key);
            mAdapter.removeData(selectedItemPositions.get(i));
            deleteItemMsg(inbox.key,inbox.sender_id);
        }
        mAdapter.notifyDataSetChanged();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        /*
        getMenuInflater().inflate(R.menu.menu_search_setting, menu);
        return true;

         */
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_search,menu);


        SearchManager searchManager = (SearchManager) getSystemService(Context.SEARCH_SERVICE);
        SearchView searchView = (SearchView) menu.findItem(R.id.action_search)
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
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    public void onBackPressed() {
        finish();
    }
}