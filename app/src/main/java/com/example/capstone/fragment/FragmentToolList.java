package com.example.capstone.fragment;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.capstone.ListItem;
import com.example.capstone.R;
import com.example.capstone.ToolItemDetails;
import com.example.capstone.adapter.AdapterGridShopCategory;
import com.example.capstone.data.DataGenerator;
import com.example.capstone.model.ShopCategory;
import com.example.capstone.utils.Tools;
import com.example.capstone.widget.SpacingItemDecoration;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;


public class FragmentToolList extends Fragment {
    private View parent_view;

    private RecyclerView recyclerView;
    private AdapterGridShopCategory mAdapter;

    public FragmentToolList() {
        // Required empty public constructor
    }


    public static FragmentToolList newInstance() {
        FragmentToolList fragment = new FragmentToolList();
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        final View root =  inflater.inflate(R.layout.fragment_tool_list, container, false);
        recyclerView = (RecyclerView) root.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 2));
        recyclerView.addItemDecoration(new SpacingItemDecoration(2, Tools.dpToPx(getActivity(), 8), true));
        recyclerView.setHasFixedSize(true);
        recyclerView.setNestedScrollingEnabled(false);

        //List<ShopCategory> items = DataGenerator.getShoppingCategory(this);
        List<ShopCategory> items = DataGenerator.getToolCategory(getActivity());

        //set data and list adapter
        mAdapter = new AdapterGridShopCategory(getActivity(), items);
        recyclerView.setAdapter(mAdapter);

        // on item list clicked
        mAdapter.setOnItemClickListener(new AdapterGridShopCategory.OnItemClickListener() {
            @Override
            public void onItemClick(View view, ShopCategory obj, int position) {
      //    Snackbar.make(parent_view, "Item " + obj.title + " clicked", Snackbar.LENGTH_SHORT).show();


               // Toast.makeText(getActivity(), "Item " + obj.title + " clicked", Toast.LENGTH_SHORT).show();
            }
        });


        return root;
    }
}