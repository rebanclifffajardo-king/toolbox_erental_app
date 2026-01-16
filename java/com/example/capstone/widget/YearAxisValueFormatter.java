package com.example.capstone.widget;

import com.github.mikephil.charting.charts.BarLineChartBase;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.formatter.IAxisValueFormatter;

/**
 * Created by philipp on 02/06/16.
 */
public class YearAxisValueFormatter implements IAxisValueFormatter
{



    private final BarLineChartBase<?> chart;

    public YearAxisValueFormatter(BarLineChartBase<?> chart) {
        this.chart = chart;
    }

    @Override
    public String getFormattedValue(float value, AxisBase axis) {


        String yearName = String.valueOf(value);
        return yearName;

    }

}
