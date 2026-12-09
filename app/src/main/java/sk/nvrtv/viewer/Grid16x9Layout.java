package sk.nvrtv.viewer;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

/** Mriežka 2x2, každá bunka má pomer strán 16:9 a celá mriežka je vycentrovaná. */
public class Grid16x9Layout extends ViewGroup {
    private final int gap;

    public Grid16x9Layout(Context context, int gapPx) {
        super(context);
        this.gap = gapPx;
    }

    private int cellW, cellH;

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        int h = MeasureSpec.getSize(heightSpec);
        int maxW = (w - gap) / 2;
        int maxH = (h - gap) / 2;
        cellW = Math.min(maxW, maxH * 16 / 9);
        cellH = cellW * 9 / 16;
        int cw = MeasureSpec.makeMeasureSpec(cellW, MeasureSpec.EXACTLY);
        int ch = MeasureSpec.makeMeasureSpec(cellH, MeasureSpec.EXACTLY);
        for (int i = 0; i < getChildCount(); i++) {
            getChildAt(i).measure(cw, ch);
        }
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int w = r - l;
        int h = b - t;
        int left0 = (w - (cellW * 2 + gap)) / 2;
        int top0 = (h - (cellH * 2 + gap)) / 2;
        for (int i = 0; i < getChildCount(); i++) {
            View c = getChildAt(i);
            int col = i % 2;
            int row = i / 2;
            int x = left0 + col * (cellW + gap);
            int y = top0 + row * (cellH + gap);
            c.layout(x, y, x + cellW, y + cellH);
        }
    }
}
