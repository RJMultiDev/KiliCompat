package rj.kilicompat.ui.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.List;

/**
 * 流式标签布局（手写，不依赖外部库）
 * 设计参考 BiliTerminal 类似控件
 */
public class TagFlowLayout extends ViewGroup {

    private final int horizontalSpacing;
    private final int verticalSpacing;
    private final List<Line> lines = new ArrayList<>();

    public TagFlowLayout(Context context) {
        this(context, null);
    }

    public TagFlowLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public TagFlowLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        horizontalSpacing = dp(context, 6);
        verticalSpacing = dp(context, 6);
    }

    private static int dp(Context ctx, float v) {
        return (int) (v * ctx.getResources().getDisplayMetrics().density);
    }

    public void setTags(List<String> tagNames) {
        removeAllViews();
        if (tagNames == null) return;
        for (String name : tagNames) {
            TextViewTag t = new TextViewTag(getContext());
            t.setText(name);
            addView(t);
        }
        requestLayout();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);
        int widthMode = MeasureSpec.getMode(widthMeasureSpec);
        int maxW = widthMode == MeasureSpec.UNSPECIFIED ? Integer.MAX_VALUE : widthSize - getPaddingLeft() - getPaddingRight();

        lines.clear();
        Line current = new Line();
        lines.add(current);
        int contentW = 0;

        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE) continue;
            measureChild(child, widthMeasureSpec, heightMeasureSpec);
            int cw = child.getMeasuredWidth();
            if (current.lineWidth + cw > maxW && current.lineWidth > 0) {
                current = new Line();
                lines.add(current);
            }
            current.children.add(child);
            current.lineWidth += cw + horizontalSpacing;
            contentW = Math.max(contentW, current.lineWidth);
        }

        int totalH = getPaddingTop() + getPaddingBottom();
        for (Line l : lines) totalH += l.lineHeight + verticalSpacing;
        if (!lines.isEmpty()) totalH -= verticalSpacing;
        int measuredW = (widthMode == MeasureSpec.EXACTLY) ? widthSize : (contentW + getPaddingLeft() + getPaddingRight());
        setMeasuredDimension(measuredW, resolveSize(totalH, heightMeasureSpec));
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int bb) {
        int paddingL = getPaddingLeft();
        int paddingT = getPaddingTop();
        int x = paddingL;
        int y = paddingT;
        for (Line line : lines) {
            int maxH = 0;
            x = paddingL;
            for (View child : line.children) {
                int cw = child.getMeasuredWidth();
                int ch = child.getMeasuredHeight();
                child.layout(x, y, x + cw, y + ch);
                x += cw + horizontalSpacing;
                maxH = Math.max(maxH, ch);
            }
            line.lineHeight = maxH;
            y += maxH + verticalSpacing;
        }
    }

    private static class Line {
        final List<View> children = new ArrayList<>();
        int lineWidth;
        int lineHeight;
    }
}
