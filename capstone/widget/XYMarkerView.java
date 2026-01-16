
package com.example.capstone.widget;

import android.annotation.SuppressLint;
import android.content.Context;
import android.widget.TextView;

import com.example.capstone.R;
import com.github.mikephil.charting.components.MarkerView;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.formatter.IAxisValueFormatter;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.utils.MPPointF;


import java.text.DecimalFormat;

/**
 * Custom implementation of the MarkerView.
 *
 * @author Philipp Jahoda
 */
@SuppressLint("ViewConstructor")
public class XYMarkerView extends MarkerView {

    private final TextView tvContent;
    private final IAxisValueFormatter xAxisValueFormatter;

    private final DecimalFormat format;

    public XYMarkerView(Context context, IAxisValueFormatter xAxisValueFormatter) {
        super(context, R.layout.custom_marker_view);

        this.xAxisValueFormatter = xAxisValueFormatter;
        tvContent = findViewById(R.id.tvContent);
        format = new DecimalFormat("###.00");
    }

    // runs every time the MarkerView is redrawn, can be used to update the
    // content (user-interface)
    @Override
    public void refreshContent(Entry e, Highlight highlight) {

        tvContent.setText(String.format("Month of  %s, Total Sales: %s", convertFullMonth( xAxisValueFormatter.getFormattedValue(e.getX(), null))," ₱ "+ format.format(e.getY())));

        super.refreshContent(e, highlight);
    }

    @Override
    public MPPointF getOffset() {
        return new MPPointF(-(getWidth() / 2), -getHeight());
    }
    public String convertFullMonth(String val){
        String month="";
        if(val.equals("Jan")) month="January";
        if(val.equals("Feb")) month="February";
        if(val.equals("Mar")) month="March";
        if(val.equals("Apr")) month="April";
        if(val.equals("May")) month="May";
        if(val.equals("Jun")) month="June";
        if(val.equals("Jul")) month="July";
        if(val.equals("Aug")) month="August";
        if(val.equals("Sep")) month="September";
        if(val.equals("Oct")) month="October";
        if(val.equals("Nov")) month="November";
        if(val.equals("Dec")) month="December";
        return month;
    }
}
