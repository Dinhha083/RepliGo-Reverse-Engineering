package com.cerience.reader.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.support.v4.internal.view.SupportMenu;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.TableLayout;
import android.widget.TableRow;
import com.cerience.reader.render.ColorMode;

/* JADX INFO: loaded from: classes.dex */
public class ColorPickerDialog extends AlertDialog {
    private static int[] colors = {-16777216, -5619712, -12566528, -16760832, -16760747, -16777088, -12566358, -12566464, -8388608, -43776, -8355840, -16733696, -16744320, -16776961, -11184726, -8355712, SupportMenu.CATEGORY_MASK, -22016, -5587200, -12539307, -12533825, -12560897, -8388480, -5592406, -65281, -16640, -256, -16711936, -16711681, -16728065, -5619627, -4210753, -21825, -16470, -86, -4194369, -4194305, -5586945, -4216065, -1};
    private int colorSize;
    private int initialColor;
    private OnColorChangeListener listener;
    private int selectedColor;
    private TableLayout tableLayout;

    public interface OnColorChangeListener {
        void onColorChange(int i);
    }

    protected ColorPickerDialog(Context context, String title, int initialColorA, boolean allowNoColor, OnColorChangeListener listenerA) {
        int i;
        super(context);
        this.selectedColor = initialColorA;
        this.initialColor = initialColorA;
        this.listener = listenerA;
        DisplayMetrics metrics = new DisplayMetrics();
        ((Activity) context).getWindowManager().getDefaultDisplay().getMetrics(metrics);
        this.colorSize = Math.min(metrics.widthPixels, metrics.heightPixels) / 10;
        setTitle(title);
        this.tableLayout = new TableLayout(context);
        this.tableLayout.setGravity(17);
        this.tableLayout.setPadding(0, 0, 0, 0);
        int i2 = 0;
        int row = 1;
        while (row <= 5) {
            new TableRow(context);
            TableRow tableRow = new TableRow(context);
            tableRow.setLayoutParams(new ViewGroup.LayoutParams(-2, -2));
            tableRow.setPadding(0, 0, 0, 0);
            int col = 1;
            while (true) {
                i = i2;
                if (col > 8) {
                    break;
                }
                i2 = i + 1;
                tableRow.addView(new ColorButton(context, colors[i]));
                col++;
            }
            this.tableLayout.addView(tableRow);
            row++;
            i2 = i;
        }
        if (allowNoColor) {
            TableRow tableRow2 = new TableRow(context);
            tableRow2.setLayoutParams(new ViewGroup.LayoutParams(-2, -2));
            tableRow2.setPadding(0, 0, 0, 0);
            tableRow2.addView(new NoColorButton(context));
            this.tableLayout.addView(tableRow2);
        }
        ScrollView sv = new ScrollView(context);
        sv.addView(this.tableLayout);
        setView(sv);
        setCanceledOnTouchOutside(true);
    }

    void onColorSelected() {
        if (this.listener != null && this.selectedColor != this.initialColor) {
            this.listener.onColorChange(this.selectedColor);
        }
        dismiss();
    }

    private class ColorButton extends View {
        protected int color;

        public ColorButton(Context context, int color) {
            super(context);
            this.color = color;
            setFocusable(true);
            setFocusableInTouchMode(true);
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            Paint p = new Paint();
            p.setAntiAlias(true);
            RectF r = new RectF(0.0f, 0.0f, getWidth(), getHeight());
            r.inset(6.0f, 6.0f);
            if (this.color == ColorPickerDialog.this.selectedColor) {
                p.setColor(-26368);
                p.setStrokeWidth(8.0f);
                p.setStyle(Paint.Style.STROKE);
                canvas.drawRoundRect(r, 5.0f, 5.0f, p);
            }
            p.setColor(this.color);
            p.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(r, 5.0f, 5.0f, p);
            p.setColor(-1);
            p.setStrokeWidth(2.0f);
            p.setStyle(Paint.Style.STROKE);
            canvas.drawRoundRect(r, 5.0f, 5.0f, p);
            if (hasFocus()) {
                p.setColor(-13312);
                p.setStrokeWidth(2.0f);
                p.setStyle(Paint.Style.STROKE);
                canvas.drawRoundRect(r, 5.0f, 5.0f, p);
            }
        }

        @Override // android.view.View
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(ColorPickerDialog.this.colorSize, ColorPickerDialog.this.colorSize);
        }

        @Override // android.view.View
        public boolean onTrackballEvent(MotionEvent event) {
            if (event.getAction() == 0) {
                select();
            }
            return super.onTrackballEvent(event);
        }

        @Override // android.view.View
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() == 1) {
                select();
                return true;
            }
            if (event.getAction() != 0) {
                return super.onTouchEvent(event);
            }
            return true;
        }

        private void select() {
            ColorPickerDialog.this.selectedColor = this.color;
            requestFocus();
            ColorPickerDialog.this.tableLayout.invalidate();
            ColorPickerDialog.this.onColorSelected();
        }
    }

    private class NoColorButton extends ColorButton {
        NoColorButton(Context context) {
            super(context, 0);
        }

        @Override // com.cerience.reader.app.ColorPickerDialog.ColorButton, android.view.View
        protected void onDraw(Canvas canvas) {
            Paint p = new Paint();
            p.setAntiAlias(true);
            RectF r = new RectF(0.0f, 0.0f, getWidth(), getHeight());
            r.inset(6.0f, 6.0f);
            p.setColor(-16777216);
            p.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(r, 5.0f, 5.0f, p);
            if (this.color == ColorPickerDialog.this.selectedColor) {
                p.setColor(-26368);
                p.setStrokeWidth(8.0f);
                p.setStyle(Paint.Style.STROKE);
                canvas.drawRoundRect(r, 5.0f, 5.0f, p);
            }
            p.setColor(ColorMode.NIGHT_FORE_COLOR);
            p.setStrokeWidth(2.0f);
            p.setStyle(Paint.Style.STROKE);
            canvas.drawRoundRect(r, 5.0f, 5.0f, p);
            p.setColor(-1);
            p.setStyle(Paint.Style.FILL);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(ColorPickerDialog.this.colorSize / 2);
            int textDy = Math.round(((-p.ascent()) - p.descent()) / 2.0f) + 1;
            canvas.drawText("No Color", r.centerX(), r.centerY() + textDy, p);
            float right = getWidth() - 6;
            RectF iconR = new RectF(right - ColorPickerDialog.this.colorSize, 0.0f, right, getHeight());
            iconR.inset(6.0f, 12.0f);
            p.setColor(-1);
            p.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(iconR, 5.0f, 5.0f, p);
            p.setColor(SupportMenu.CATEGORY_MASK);
            p.setStrokeWidth(3.0f);
            p.setStyle(Paint.Style.STROKE);
            canvas.drawLine(iconR.left + 1.5f, iconR.bottom - 1.5f, iconR.right - 1.5f, 1.5f + iconR.top, p);
            if (hasFocus()) {
                p.setColor(-13312);
                p.setStrokeWidth(2.0f);
                canvas.drawRoundRect(r, 5.0f, 5.0f, p);
            }
        }

        @Override // com.cerience.reader.app.ColorPickerDialog.ColorButton, android.view.View
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(ColorPickerDialog.this.colorSize * 8, ColorPickerDialog.this.colorSize + 12);
        }
    }
}
