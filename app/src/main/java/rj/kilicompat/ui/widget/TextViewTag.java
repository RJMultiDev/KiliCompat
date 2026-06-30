package rj.kilicompat.ui.widget;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.widget.TextView;

/** 标签 chip 样式 */
public class TextViewTag extends TextView {

    public TextViewTag(Context context) {
        this(context, null);
    }

    public TextViewTag(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public TextViewTag(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setBackgroundResource(rj.kilicompat.R.drawable.bg_tag);
        setTextColor(0xFFFFFFFF);
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        setTypeface(Typeface.DEFAULT);
        int padH = (int) (10 * getResources().getDisplayMetrics().density);
        int padV = (int) (4 * getResources().getDisplayMetrics().density);
        setPadding(padH, padV, padH, padV);
    }
}
