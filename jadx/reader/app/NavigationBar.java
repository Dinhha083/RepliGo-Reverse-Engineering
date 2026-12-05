package com.cerience.reader.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Build;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import com.cerience.reader.render.ColorMode;
import com.cerience.reader.render.RenderComps;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.XYDimension;
import com.cerience.reader.render.XYRect;
import java.util.Hashtable;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class NavigationBar extends View {
    private int curPageNum;
    private OnNavigationBarChangeListener listener;
    private Rect margins;
    private RenderView renderView;
    private Hashtable<Integer, Thumbnail> thumbCache;
    private int thumbHeightEnlarged;
    private int thumbHeightNormal;
    private int thumbSpacing;
    private int thumbWidthEnlarged;
    private int thumbWidthNormal;

    public interface OnNavigationBarChangeListener {
        void onNavigationBarChanged(NavigationBar navigationBar, int i, boolean z);
    }

    public NavigationBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.margins = new Rect();
        this.thumbCache = new Hashtable<>();
        if (Build.VERSION.SDK_INT >= 11) {
            setLayerType(1, null);
        }
    }

    private int calcIndent() {
        return (this.thumbWidthEnlarged - this.thumbWidthNormal) / 2;
    }

    private int calcLayout(Rect rect, int indent) {
        if (this.renderView == null) {
            return 0;
        }
        rect.left = this.margins.left + indent;
        rect.top = (getHeight() - this.thumbHeightNormal) / 2;
        rect.right = (getWidth() - this.margins.right) - indent;
        rect.bottom = rect.top + this.thumbHeightNormal;
        int numPages = this.renderView.getNumPages();
        int thumbCount = Math.min(rect.width() / (this.thumbWidthNormal + this.thumbSpacing), numPages);
        int actualWidth = ((this.thumbWidthNormal + this.thumbSpacing) * thumbCount) - this.thumbSpacing;
        int dx = (rect.width() - actualWidth) / 2;
        rect.left += dx;
        rect.right -= dx;
        return thumbCount;
    }

    private int calcPageHit(MotionEvent event) {
        if (this.renderView == null) {
            return this.curPageNum;
        }
        Rect layout = new Rect();
        int indent = calcIndent();
        calcLayout(layout, indent);
        int numPages = this.renderView.getNumPages();
        float x = event.getX();
        if (x <= layout.left) {
            return 1;
        }
        if (x >= layout.right) {
            return numPages;
        }
        return Math.round(((x - layout.left) * (numPages - 1)) / layout.width()) + 1;
    }

    private void drawAnnotations(Canvas canvas, Rect rect, int pageNum) {
        RenderState rs = this.renderView.getRenderState();
        Vector<RenderObj> annotObjs = rs.pdfRender.getAnnotList().getRenderObjs(pageNum);
        int numObjs = annotObjs.size();
        if (numObjs != 0) {
            Paint paint = new Paint();
            RenderComps renderComps = new RenderComps(canvas, paint, null);
            XYRect dummyRect = new XYRect(0, 0, 10000, 10000);
            XYRect userRect = rs.f22rc.getUserRect(pageNum, false);
            renderComps.setParms(rect.width(), userRect.width, 0, 0, dummyRect, new ColorMode());
            canvas.translate(rect.left, rect.top);
            for (int i = 0; i < numObjs; i++) {
                RenderObj ro = annotObjs.elementAt(i);
                ro.render(renderComps);
            }
            canvas.translate(-rect.left, -rect.top);
        }
    }

    private void drawThumbnail(Canvas canvas, Paint paint, Rect rect, int pageNum, boolean normal) {
        if (this.renderView != null) {
            RenderState rs = this.renderView.getRenderState();
            Thumbnail thumb = this.thumbCache.get(Integer.valueOf(pageNum));
            if (thumb == null) {
                XYDimension dim = rs.pdfRender.getPageDimensions(pageNum, 72, 72);
                thumb = new Thumbnail(dim.width, dim.height);
                this.thumbCache.put(Integer.valueOf(pageNum), thumb);
            }
            float scale = Math.min(rect.width() / thumb.width, rect.height() / thumb.height);
            float scaledWidth = thumb.width * scale;
            float scaledHeight = thumb.height * scale;
            RectF scaledRect = new RectF(rect.left, rect.top, rect.left + scaledWidth, rect.top + scaledHeight);
            scaledRect.offset((rect.width() - scaledWidth) / 2.0f, (rect.height() - scaledHeight) / 2.0f);
            boolean drawn = false;
            Bitmap bitmap = rs.pdfRender.getThumbnailBitmap(pageNum);
            if (bitmap != null) {
                RectF srcRect = new RectF(0.0f, 0.0f, bitmap.getWidth(), bitmap.getHeight());
                Matrix matrix = new Matrix();
                matrix.setRectToRect(srcRect, scaledRect, Matrix.ScaleToFit.FILL);
                paint.setFilterBitmap(true);
                synchronized (bitmap) {
                    if (!bitmap.isRecycled()) {
                        canvas.drawBitmap(bitmap, matrix, paint);
                        drawAnnotations(canvas, rect, pageNum);
                        drawn = true;
                    }
                }
            }
            if (!drawn) {
                paint.setColor(ColorMode.NIGHT_FORE_COLOR);
                paint.setStyle(Paint.Style.FILL);
                canvas.drawRect(scaledRect, paint);
            }
            paint.setColor(normal ? ColorMode.NIGHT_FORE_COLOR : -12303292);
            paint.setStyle(Paint.Style.STROKE);
            canvas.drawRect(scaledRect, paint);
        }
    }

    public void init(RenderView rv) {
        this.renderView = rv;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        RenderState rs;
        int pageNum;
        if (this.renderView != null && (rs = this.renderView.getRenderState()) != null && rs.docLoaded && rs.pdfRender != null) {
            Rect layout = new Rect();
            int indent = calcIndent();
            int numPages = this.renderView.getNumPages();
            int thumbCount = calcLayout(layout, indent);
            int[] visibleThumbnails = null;
            if (rs.pdfRender.getThumbnailArrayCount() != thumbCount) {
                visibleThumbnails = new int[thumbCount];
            }
            Paint p = new Paint();
            p.setAntiAlias(true);
            Rect r = new Rect(layout.left, layout.top, layout.left + this.thumbWidthNormal, layout.top + this.thumbHeightNormal);
            for (int thumbNum = 1; thumbNum <= thumbCount; thumbNum++) {
                if (thumbNum == 1) {
                    pageNum = 1;
                } else {
                    pageNum = Math.round((thumbNum * numPages) / thumbCount);
                }
                drawThumbnail(canvas, p, r, pageNum, true);
                r.offset(this.thumbWidthNormal + this.thumbSpacing, 0);
                if (visibleThumbnails != null) {
                    visibleThumbnails[thumbNum - 1] = pageNum;
                }
            }
            int enlargedWidth = layout.width() + (indent * 2);
            int x = layout.left - indent;
            if (this.curPageNum > 1) {
                x += ((this.curPageNum - 1) * (enlargedWidth - this.thumbWidthEnlarged)) / (numPages - 1);
            }
            int y = (getHeight() - this.thumbHeightEnlarged) / 2;
            r.set(x, y, this.thumbWidthEnlarged + x, this.thumbHeightEnlarged + y);
            drawThumbnail(canvas, p, r, this.curPageNum, false);
            if (visibleThumbnails != null) {
                rs.pdfRender.setThumbnailArray(visibleThumbnails);
            }
        }
    }

    @Override // android.view.View
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        if (this.renderView != null) {
            Rect rect = this.margins;
            Rect rect2 = this.margins;
            int iCalcScaledPixelSize = Utils.calcScaledPixelSize(getContext(), 10);
            rect2.right = iCalcScaledPixelSize;
            rect.left = iCalcScaledPixelSize;
            Rect rect3 = this.margins;
            Rect rect4 = this.margins;
            int iCalcScaledPixelSize2 = Utils.calcScaledPixelSize(getContext(), 6);
            rect4.bottom = iCalcScaledPixelSize2;
            rect3.top = iCalcScaledPixelSize2;
            this.thumbHeightEnlarged = (h - this.margins.top) - this.margins.bottom;
            this.thumbWidthEnlarged = (this.thumbHeightEnlarged * 85) / 110;
            this.thumbHeightNormal = (this.thumbHeightEnlarged * 3) / 4;
            this.thumbWidthNormal = (this.thumbWidthEnlarged * 3) / 4;
            this.thumbSpacing = (this.thumbWidthEnlarged - this.thumbWidthNormal) / 2;
            RenderState rs = this.renderView.getRenderState();
            rs.pdfRender.setThumbnailBitmapSize(4096);
            super.onSizeChanged(w, h, oldw, oldh);
        }
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case 0:
            case 1:
            case 2:
                int pageHit = calcPageHit(event);
                if (pageHit != this.curPageNum) {
                    this.curPageNum = pageHit;
                    postInvalidate();
                    if (this.listener != null) {
                        this.listener.onNavigationBarChanged(this, pageHit, true);
                    }
                    break;
                }
            default:
                return true;
        }
    }

    public void setCurPageNum(int pageNum) {
        this.curPageNum = pageNum;
    }

    public void setOnNavigationBarChangeListener(OnNavigationBarChangeListener listener) {
        this.listener = listener;
    }

    private class Thumbnail {
        public int height;
        public int width;

        public Thumbnail(int width, int height) {
            this.width = width;
            this.height = height;
        }
    }
}
