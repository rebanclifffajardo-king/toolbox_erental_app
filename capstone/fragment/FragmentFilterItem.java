package com.example.capstone.fragment;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.capstone.R;
import com.example.capstone.model.FilterTool;
import com.example.capstone.model.Inbox;
import com.example.capstone.utils.Tools;
import com.google.android.material.slider.RangeSlider;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class FragmentFilterItem extends DialogFragment {
    public CallbackResult callbackResult;
    private View root_view;
    private boolean byCategory=false;
    private boolean nodistance=false;
    private String subcategory;
    private int request_code = 0;
    private RangeSlider priceSlider,distSlider;
    private Button btnApply,btnReset;
    private ImageButton bt_close;
    private TextView price_min, price_max,distance_min,distance_max,distLabel;
    private EditText txtDeliveryMode,txtBrand,txtRating,txtCondition,txtCategory;
    ArrayList<String> selectedBrands =new ArrayList<>();
    ArrayList<String> selectedMOD =new ArrayList<>();
    ArrayList<String> selectedCondition =new ArrayList<>();
    ArrayList<String> selectedRating =new ArrayList<>();
    ArrayList<String> selectedCategory =new ArrayList<>();
    private int price_min_val,price_max_val,distance_min_val,distance_max_val;
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        return dialog;
    }

 public void setOnCallbackResult(final CallbackResult callbackResult) {
        this.callbackResult = callbackResult;
    }

    public FragmentFilterItem() {
        // Required empty public constructor
    }
    public FragmentFilterItem(boolean byCategory,String subcategory) {
        this.byCategory = byCategory;
        this.subcategory = subcategory;
    }

    public FragmentFilterItem(boolean nodistance) {
        this.nodistance = nodistance;
    }
    public FragmentFilterItem(boolean byCategory,String subcategory,boolean nodistance) {
        this.byCategory = byCategory;
        this.subcategory = subcategory;
        this.nodistance = nodistance;
    }


    public void setRequestCode(int request_code) {
        this.request_code = request_code;
    }

    public interface CallbackResult {
        void sendResult(int requestCode, Object obj);
    }
    public int parseInt(Number number){
        int val =0;
        if(number!=null) val= number.intValue();
        return val;

    }
private void initComponent(){
        priceSlider.addOnChangeListener(new RangeSlider.OnChangeListener() {
            @Override
            public void onValueChange(@NonNull RangeSlider slider, float value, boolean fromUser) {
                List<Float> values = slider.getValues();

                   Number min = Collections.min(values);
                   Number max = Collections.max(values);
                   price_min.setText("₱ " + String.valueOf(parseInt(min)));
                   price_max.setText("₱ " + String.valueOf(parseInt(max)));
                   price_min_val = parseInt(min);
                   price_max_val = parseInt(max);

            }
        });
     distSlider.addOnChangeListener(new RangeSlider.OnChangeListener() {
        @Override
        public void onValueChange(@NonNull RangeSlider slider, float value, boolean fromUser) {
            List<Float> values = slider.getValues();

                    Number min = Collections.min(values);
                    Number max = Collections.max(values);
                    distance_min.setText(String.valueOf(parseInt(min))+" km");
                    distance_max.setText(String.valueOf(parseInt(max))+" km");
                    distance_min_val = parseInt(min);
                    distance_max_val = parseInt(max);

        }
    });

    txtDeliveryMode.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            showChoiceDialog(R.array.tool_delivery_filter,txtDeliveryMode,"Mode of Delivery");
        }
    });
  txtBrand.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            showChoiceDialog(R.array.tool_brand_filter,txtBrand,"Item Brands");
        }
    });
    txtCategory.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if(byCategory){
                showChoiceDialog(getTitleArr(subcategory),txtCategory,"Category");
            }else{
                showChoiceDialog(R.array.tools_category_filter,txtCategory,"Category");
            }

        }
    });
  txtCondition.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            showChoiceDialog(R.array.tool_condition_filter,txtCondition,"Item Conditions");
        }
    });
  txtRating.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            showChoiceDialog(R.array.tool_rating_filter,txtRating,"Item Ratings");
        }
    });
    btnApply.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            sendDataResult();
            dismiss();
        }
    });
    btnReset.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            resetValues();
        }
    });
    bt_close.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            dismiss();
        }
    });

}
    private int getTitleArr(String category) {
      int title_arr=  R.array.cat_list_automotive;
        if(category.equals("Automotive")){
            title_arr = R.array.cat_list_automotive;

        }else if(category.equals("Power Tools")){
            title_arr =  R.array.cat_list_power_tools ;

        }else if(category.equals("Hand Tools")){
            title_arr = R.array.cat_list_handtools ;

        }else if(category.equals("Tools Storage")){
            title_arr = R.array.cat_list_tool_storage;

        }else if(category.equals("Power Tool Accessories")){
            title_arr = R.array.cat_list_pt_accessories;

        }else if(category.equals("Air Compressors")){
            title_arr = R.array.cat_list_compressors;

        }else if(category.equals("Wood Working")){
            title_arr = R.array.cat_list_woodworking;

        }else if(category.equals("Wet/Dry Vaccuums")){
            title_arr = R.array.cat_list_vacuum;

        }else if(category.equals("Welding and Soldering")){
            title_arr = R.array.cat_list_weldering;

        }else if(category.equals("Electrical Tools")){
            title_arr =R.array.cat_list_electrical;

        }else if(category.equals("Workwear and Safety Gear")){
            title_arr =R.array.cat_list_gear;

        }else if(category.equals("Others")){
            title_arr = R.array.cat_list_others;

        }else{
            title_arr = R.array.cat_list_handtools;

        }
        return title_arr;
    }
    private void resetValues() {

        price_min.setText("₱ 1");
        price_max.setText("₱ 1000");
        distance_min.setText("0 km");
        distance_max.setText("60 km");

        priceSlider.setValues(1.0f,1000.0f);
        distSlider.setValues(0.0f,60.0f);

        presetData();
    }
    private void presetData() {
        selectedBrands = new ArrayList<>();
        selectedCondition = new ArrayList<>();
        selectedCondition = new ArrayList<>();
        selectedRating = new ArrayList<>();
        selectedCategory = new ArrayList<>();

        selectedBrands.add("All");
        selectedMOD.add("All");
        selectedCondition.add("All");
        selectedRating.add("All");
        selectedCategory.add("All");

        price_min_val=1;
        price_max_val=1000;
        distance_min_val=0;
        distance_max_val=60;

    }
    private void sendDataResult() {
        FilterTool selectedvalues = new FilterTool();
        selectedvalues.brand = selectedBrands.toArray(new String[selectedBrands.size()]);
        selectedvalues.modeofdelivery = selectedMOD.toArray(new String[selectedMOD.size()]);
        selectedvalues.condition = selectedCondition.toArray(new String[selectedCondition.size()]);
        selectedvalues.rating = selectedRating.toArray(new String[selectedRating.size()]);
        selectedvalues.category = selectedCategory.toArray(new String[selectedCategory.size()]);
        selectedvalues.price_min = price_min_val;
        selectedvalues.price_max = price_max_val;
        selectedvalues.distance_min = distance_min_val;
        selectedvalues.distance_max = distance_max_val;

        if (callbackResult != null) {
            callbackResult.sendResult(request_code, selectedvalues);
        }
    }

    private void showChoiceDialog(int arrayObj,final TextView tvItem,String label) {
        ArrayList<Integer> mUserItems = new ArrayList<>();
        ArrayList<String> selectedValues = new ArrayList<>();
       String[]  array_values= getResources().getStringArray(arrayObj);
        boolean[] checkedItems = new boolean[array_values.length];

        final AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setCancelable(true);
        builder.setTitle("Select "+label);
        builder.setMultiChoiceItems(arrayObj, checkedItems, new DialogInterface.OnMultiChoiceClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int position, boolean isChecked) {
                if(isChecked){
                    mUserItems.add(position);
                }else{
                    mUserItems.remove((Integer.valueOf(position)));
                }
            }
        });
        builder.setCancelable(false);
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int which) {
                String item = "";

                for (int i = 0; i < mUserItems.size(); i++) {
                    String selected =array_values[mUserItems.get(i)];
                    if(selected.equals("All")) {
                        item = "All";
                        selectedValues.add(item);
                        break;
                    }else {
                        selectedValues.add(array_values[mUserItems.get(i)]);
                        item = item + array_values[mUserItems.get(i)];
                        if (i != mUserItems.size() - 1) {
                            item = item + ", ";
                        }
                    }
                }
                if(item.equals("")){
                    item="All";
                    selectedValues.add(item);
                }
                setSelectedChoices( label,  selectedValues);
                tvItem.setText(item);

            }
        });
        builder.show();
    }
    private void setSelectedChoices(String type,  ArrayList<String> selectedValues){
        if(type.equals("Item Brands")) selectedBrands = selectedValues;
        if(type.equals("Mode of Delivery")) selectedMOD = selectedValues;
        if(type.equals("Item Conditions")) selectedCondition = selectedValues;
        if(type.equals("Item Ratings")) selectedRating = selectedValues;
        if(type.equals("Category")) selectedCategory = selectedValues;

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        root_view= inflater.inflate(R.layout.fragment_filter_item, container, false);
        priceSlider = (RangeSlider) root_view.findViewById(R.id.priceSlider);
        distSlider = (RangeSlider) root_view.findViewById(R.id.distSlider);
        price_min = (TextView) root_view.findViewById(R.id.price_min);
        price_max = (TextView) root_view.findViewById(R.id.price_max);
        distance_min = (TextView) root_view.findViewById(R.id.distance_min);
        distance_max = (TextView) root_view.findViewById(R.id.distance_max);
        distLabel = (TextView) root_view.findViewById(R.id.distLabel);
        txtDeliveryMode = (EditText) root_view.findViewById(R.id.txtDeliveryMode);
        txtBrand = (EditText) root_view.findViewById(R.id.txtBrand);
        txtRating = (EditText) root_view.findViewById(R.id.txtRating);
        txtCondition = (EditText) root_view.findViewById(R.id.txtCondition);
        txtCategory = (EditText) root_view.findViewById(R.id.txtCategory);
        btnApply = (Button) root_view.findViewById(R.id.btnApply);
        btnReset = (Button) root_view.findViewById(R.id.btnReset);
        bt_close = (ImageButton) root_view.findViewById(R.id.bt_close);

        if(nodistance) hideDistanceSlider();



        presetData();
        initComponent();


        return root_view;
    }
    private void hideDistanceSlider(){
        distSlider.setVisibility(View.GONE);
        distance_min.setVisibility(View.GONE);
        distance_max.setVisibility(View.GONE);
        distLabel.setVisibility(View.GONE);
    }
}