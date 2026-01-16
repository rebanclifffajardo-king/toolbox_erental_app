package com.example.capstone.fragment;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import com.example.capstone.R;
import com.example.capstone.model.FilterTool;
import com.google.android.material.slider.RangeSlider;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FragmentFilterShop extends DialogFragment {
   public CallbackResult callbackResult;
    private View root_view;
    private int request_code = 0;
    private RangeSlider distSlider;
    private Button btnApply,btnReset;
    private ImageButton bt_close;
    private TextView distance_min,distance_max;
    private EditText txtRating;
    ArrayList<String> selectedRating =new ArrayList<>();
    private int distance_min_val,distance_max_val;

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

    public FragmentFilterShop() {
        // Required empty public constructor
    }
private void initComponent(){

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
  private void resetValues() {

        distance_min.setText("0 km");
        distance_max.setText("60 km");
        distSlider.setValues(0.0f,60.0f);
        presetData();
    }
    private void presetData() {
        selectedRating = new ArrayList<>();
        selectedRating.add("All");

        distance_min_val=0;
        distance_max_val=60;

    }
    private void sendDataResult() {
        FilterTool selectedvalues = new FilterTool();
        selectedvalues.rating = selectedRating.toArray(new String[selectedRating.size()]);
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
        if(type.equals("Item Ratings")) selectedRating = selectedValues;

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        root_view= inflater.inflate(R.layout.fragment_filter_shop, container, false);
        distSlider = (RangeSlider) root_view.findViewById(R.id.distSlider);
        distance_min = (TextView) root_view.findViewById(R.id.distance_min);
        distance_max = (TextView) root_view.findViewById(R.id.distance_max);
        txtRating = (EditText) root_view.findViewById(R.id.txtRating);
        btnApply = (Button) root_view.findViewById(R.id.btnApply);
        btnReset = (Button) root_view.findViewById(R.id.btnReset);
        bt_close = (ImageButton) root_view.findViewById(R.id.bt_close);

        presetData();
        initComponent();


        return root_view;
    }
}