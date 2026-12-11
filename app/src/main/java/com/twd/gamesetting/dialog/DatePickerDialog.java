package com.twd.gamesetting.dialog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.DatePicker;
import android.widget.NumberPicker;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.twd.gamesetting.R;
import com.twd.gamesetting.interfaces.DateSelectedInterface;
import com.twd.gamesetting.utils.DateTimeUtils;

import java.util.Calendar;
import java.util.Locale;

import android.text.format.DateFormat;

public class DatePickerDialog extends Dialog implements View.OnFocusChangeListener {

    String selectDate;
    private DatePicker datePicker;
    private Context mContext;
    private final static String TAG = "DatePickerDialog";
    private DateSelectedInterface dateSelectedInterface;
    private String[] chineseMonths = {"一月", "二月", "三月", "四月", "五月", "六月",
            "七月", "八月", "九月", "十月", "十一月", "十二月"};
    private String[] englishMonths = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
    private String[] currentMonthDisplayValues; // 当前语言对应的月份数组

    public DatePickerDialog(@NonNull Context context, DateSelectedInterface dateSelectedInterface) {
        super(context);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        mContext = context;
        this.dateSelectedInterface = dateSelectedInterface;
        initMonthDisplayValues();
    }

    private void initMonthDisplayValues() {
        Locale currentLocale = mContext.getResources().getConfiguration().locale;
        if (Locale.CHINESE.getLanguage().equals(currentLocale.getLanguage())) {
            currentMonthDisplayValues = chineseMonths;
        } else {
            currentMonthDisplayValues = englishMonths;
        }
        Log.i(TAG, "initMonthDisplayValues: 当前语言=" + currentLocale.getLanguage()
                + " | 月份显示数组=" + (currentMonthDisplayValues == chineseMonths ? "中文" : "英文"));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_date_picker);
        if (getWindow() != null) {
            getWindow().setLayout((int) (mContext.getResources().getDisplayMetrics().widthPixels * 0.5), ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        datePicker = findViewById(R.id.datePicker);
        datePicker.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
        datePicker.setFocusable(false); // 父控件不抢占焦点

        // 设置最早可选日期为2010年1月1日
        Calendar calendarMin = Calendar.getInstance();
        calendarMin.set(2010, Calendar.JANUARY, 1);
        datePicker.setMinDate(calendarMin.getTimeInMillis());

        // 设置最晚可选日期为2070年12月31日
        Calendar calendarMax = Calendar.getInstance();
        calendarMax.set(2070, Calendar.DECEMBER, 31);
        datePicker.setMaxDate(calendarMax.getTimeInMillis());

        // 获取DatePicker的年、月、日NumberPicker
        NumberPicker yearPicker = null;
        NumberPicker monthPicker = null;
        NumberPicker dayPicker = null;
        try {
            ViewGroup firstChild = (ViewGroup) datePicker.getChildAt(0);
            ViewGroup secondChild = (ViewGroup) firstChild.getChildAt(0);
            NumberPicker yearPickerTmp = (NumberPicker) secondChild.getChildAt(0);
            NumberPicker monthPickerTmp = (NumberPicker) secondChild.getChildAt(1);
            NumberPicker dayPickerTmp = (NumberPicker) secondChild.getChildAt(2);

            String pattern;
            try {
                java.text.DateFormat df = DateFormat.getDateFormat(mContext);
                pattern = ((java.text.SimpleDateFormat) df).toPattern();
            } catch (Exception e) {
                pattern = "yyyyMMdd";
                Log.e(TAG, "读取日期模板失败", e);
            }

            // 根据日期模板自动调整顺序
            if (pattern.startsWith("M")) {
                monthPicker = yearPickerTmp;
                dayPicker = monthPickerTmp;
                yearPicker = dayPickerTmp;
            } else if (pattern.startsWith("d")) {
                dayPicker = yearPickerTmp;
                monthPicker = monthPickerTmp;
                yearPicker = dayPickerTmp;
            } else {
                yearPicker = yearPickerTmp;
                monthPicker = monthPickerTmp;
                dayPicker = dayPickerTmp;
            }

            // 固定月份选择器的显示值
            if (monthPicker != null) {
                monthPicker.setDisplayedValues(null);
                monthPicker.setDisplayedValues(currentMonthDisplayValues);
                monthPicker.setMinValue(0);
                monthPicker.setMaxValue(11);
                monthPicker.setWrapSelectorWheel(true);
                monthPicker.setValue(datePicker.getMonth());
                monthPicker.invalidate();
                NumberPicker finalMonthPicker1 = monthPicker;
                monthPicker.post(() -> finalMonthPicker1.setDisplayedValues(currentMonthDisplayValues));
            }
        } catch (Exception e) {
            Log.e(TAG, "获取NumberPicker失败", e);
        }

        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        NumberPicker finalMonthPicker = monthPicker;
        datePicker.init(year, month, day, (view, year1, monthOfYear, dayOfMonth) -> {
            selectDate = formatDateByLocale(year1, monthOfYear, dayOfMonth);
            if (finalMonthPicker != null) {
                finalMonthPicker.setDisplayedValues(currentMonthDisplayValues);
            }
        });

        selectDate = formatDateByLocale(year, month, day);

        // ===== 按钮初始化与联动逻辑 =====
        TextView btnCancel = findViewById(R.id.btn_cancel);
        TextView btnConfirm = findViewById(R.id.btn_confirm);

        btnCancel.setNextFocusRightId(R.id.btn_confirm);
        btnConfirm.setNextFocusLeftId(R.id.btn_cancel);
        btnCancel.setNextFocusUpId(R.id.datePicker);
        btnConfirm.setNextFocusUpId(R.id.datePicker);

        View.OnFocusChangeListener buttonFocusListener = (v, hasFocus) -> {
            v.setSelected(hasFocus);
        };
        btnCancel.setOnFocusChangeListener(buttonFocusListener);
        btnConfirm.setOnFocusChangeListener(buttonFocusListener);

        btnCancel.setOnClickListener(v -> {
            btnCancel.setSelected(true);
            btnConfirm.setSelected(false);
            dismiss();
        });

        btnConfirm.setOnClickListener(v -> {
            btnConfirm.setSelected(true);
            btnCancel.setSelected(false);
            if (dateSelectedInterface != null) {
                dateSelectedInterface.onDateSelected(selectDate);
            }
            dismiss();
        });

        // 默认聚焦到确认按钮
        btnConfirm.requestFocus();
        btnConfirm.setSelected(true);
        btnCancel.setSelected(false);

        // 给表盘加上背景高亮监听（物理按键聚焦表盘时用）
        if (yearPicker != null) yearPicker.setOnFocusChangeListener(this);
        if (monthPicker != null) monthPicker.setOnFocusChangeListener(this);
        if (dayPicker != null) dayPicker.setOnFocusChangeListener(this);
    }

    @Override
    public void onFocusChange(View v, boolean hasFocus) {
        if (hasFocus) {
            Log.i(TAG, "onFocusChange: 日期聚焦获取焦点");
            v.setBackgroundResource(R.drawable.dialog_item_background);
        } else {
            v.setBackgroundResource(0);
        }
    }

    private String formatDateByLocale(int year, int monthOfYear, int dayOfMonth) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, monthOfYear, dayOfMonth);
        java.text.DateFormat df = DateFormat.getDateFormat(mContext);
        return df.format(cal.getTime());
    }
}