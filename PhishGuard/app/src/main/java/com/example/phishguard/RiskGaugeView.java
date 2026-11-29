package com.example.phishguard;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class RiskGaugeView extends View {

    private int percentage = 0;
    private int ringColor = Color.parseColor("#39FF14");
    private final Paint bgPaint = new Paint();
    private final Paint fgPaint = new Paint();
    private final Paint textPaint = new Paint();

    public RiskGaugeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        bgPaint.setColor(Color.parseColor("#1C2530"));
        bgPaint.setStyle(Paint.Style.STROKE);
        bgPaint.setStrokeWidth(18f);
        bgPaint.setAntiAlias(true);

        fgPaint.setStyle(Paint.Style.STROKE);
        fgPaint.setStrokeWidth(18f);
        fgPaint.setStrokeCap(Paint.Cap.ROUND);
        fgPaint.setAntiAlias(true);

        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(48f);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setAntiAlias(true);
        textPaint.setFakeBoldText(true);
    }

    public void setValue(int percent, boolean isDanger) {
        this.percentage = percent;
        this.ringColor = isDanger ? Color.parseColor("#FF3B5C") : Color.parseColor("#39FF14");
        fgPaint.setColor(ringColor);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float strokeWidth = 18f;
        RectF rect = new RectF(strokeWidth, strokeWidth, getWidth() - strokeWidth, getHeight() - strokeWidth);

        canvas.drawArc(rect, 0, 360, false, bgPaint);
        float sweep = (percentage / 100f) * 360f;
        canvas.drawArc(rect, -90, sweep, false, fgPaint);

        canvas.drawText(percentage + "%", getWidth() / 2f, getHeight() / 2f + 16f, textPaint);
    }
}