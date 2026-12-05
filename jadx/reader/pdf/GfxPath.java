package com.cerience.reader.pdf;

import android.graphics.Matrix;
import android.graphics.Path;
import android.graphics.RectF;
import com.cerience.reader.render.XYRect;

/* JADX INFO: loaded from: classes.dex */
class GfxPath implements Cloneable {
    static final int PATHCLOSE = 4;
    static final int PATHCURVETO = 3;
    static final int PATHLINETO = 2;
    static final int PATHMOVETO = 1;
    private int type;
    private boolean justMoved = false;
    private Path path = new Path();
    public RectF rectF = new RectF();
    private float lastY = 0.0f;
    private float lastX = 0.0f;
    private float firstY = 0.0f;
    private float firstX = 0.0f;
    private boolean bLastLineHor = false;
    private boolean bFinalized = false;
    private int numSegments = 0;
    private boolean bIsRect = true;
    private boolean bClosed = true;

    GfxPath() {
        this.type = 0;
        this.type = 0;
    }

    public Object clone() {
        GfxPath p = new GfxPath();
        p.justMoved = this.justMoved;
        p.path.set(this.path);
        p.rectF.set(this.rectF);
        p.firstX = this.firstX;
        p.firstY = this.firstY;
        p.lastX = this.lastX;
        p.lastY = this.lastY;
        p.bLastLineHor = this.bLastLineHor;
        p.bFinalized = this.bFinalized;
        p.numSegments = this.numSegments;
        p.bIsRect = this.bIsRect;
        p.bClosed = this.bClosed;
        p.type = this.type;
        return p;
    }

    void clear() {
        this.justMoved = false;
        this.lastY = 0.0f;
        this.lastX = 0.0f;
        this.firstY = 0.0f;
        this.firstX = 0.0f;
        this.path.rewind();
        this.lastY = 0.0f;
        this.lastX = 0.0f;
        this.firstY = 0.0f;
        this.firstX = 0.0f;
        this.bLastLineHor = false;
        this.bFinalized = false;
        this.numSegments = 0;
        this.bIsRect = true;
        this.bClosed = true;
        this.type = 0;
    }

    boolean isCurPt() {
        return this.numSegments > 0 || this.justMoved;
    }

    boolean isPath() {
        return this.numSegments > 0;
    }

    Path getPath() {
        return this.path;
    }

    XYRect getBBox(float[] float_ctmA, float lineWidthA) {
        float halfLineWidth;
        finalize(float_ctmA);
        XYRect bbox = new XYRect();
        if (lineWidthA > 2.0f) {
            halfLineWidth = lineWidthA / 2.0f;
        } else {
            halfLineWidth = lineWidthA;
        }
        bbox.f166x = (int) (this.rectF.left - halfLineWidth);
        bbox.f167y = (int) (this.rectF.top - halfLineWidth);
        bbox.width = (int) (((this.rectF.right + halfLineWidth) + 0.9999f) - bbox.f166x);
        if (bbox.width <= 0) {
            bbox.width = 1;
        }
        bbox.height = (int) (((this.rectF.bottom + halfLineWidth) + 0.9999f) - bbox.f167y);
        if (bbox.height <= 0) {
            bbox.height = 1;
        }
        return bbox;
    }

    Path getNativePath(float[] float_ctmA) {
        finalize(float_ctmA);
        Path newPath = new Path(this.path);
        return newPath;
    }

    float getLastX() {
        return this.lastX;
    }

    float getLastY() {
        return this.lastY;
    }

    public int getNumSegments() {
        return this.numSegments;
    }

    public boolean isRect() {
        return this.bIsRect;
    }

    public boolean isClosed() {
        return this.bClosed;
    }

    public int getType() {
        return this.type;
    }

    public void setType(int typeA) {
        this.type = typeA;
        if ((this.type & 1) != 0) {
            if ((this.type & 4) != 0) {
                this.path.setFillType(Path.FillType.EVEN_ODD);
            } else {
                this.path.setFillType(Path.FillType.WINDING);
            }
        }
    }

    void moveTo(float x, float y) {
        this.justMoved = true;
        this.lastX = x;
        this.firstX = x;
        this.lastY = y;
        this.firstY = y;
    }

    void lineTo(float x, float y) {
        if (this.justMoved) {
            this.path.moveTo(this.firstX, this.firstY);
        }
        this.path.lineTo(x, y);
        if (this.bIsRect) {
            if (this.numSegments >= 4) {
                this.bIsRect = false;
            } else if (x == this.lastX) {
                if (this.numSegments > 0) {
                    if (this.bLastLineHor) {
                        this.bIsRect = false;
                    } else if (this.numSegments == 3 && (x != this.firstX || y != this.firstY)) {
                        this.bIsRect = false;
                    }
                }
                this.bLastLineHor = true;
            } else if (y != this.lastY) {
                this.bIsRect = false;
            } else {
                if (this.numSegments > 0) {
                    if (!this.bLastLineHor) {
                        this.bIsRect = false;
                    } else if (this.numSegments == 3 && (x != this.firstX || y != this.firstY)) {
                        this.bIsRect = false;
                    }
                }
                this.bLastLineHor = false;
            }
        }
        this.numSegments++;
        this.justMoved = false;
        this.lastX = x;
        this.lastY = y;
    }

    void curveTo(float x1, float y1, float x2, float y2, float x3, float y3) {
        if (this.justMoved) {
            this.path.moveTo(this.firstX, this.firstY);
        }
        this.path.cubicTo(x1, y1, x2, y2, x3, y3);
        this.bIsRect = false;
        this.numSegments += 3;
        this.justMoved = false;
        this.lastX = x3;
        this.lastY = y3;
    }

    void close() {
        if (this.justMoved && this.numSegments == 0) {
            this.path.moveTo(this.firstX, this.firstY);
        }
        this.path.close();
        if (this.numSegments < 3) {
            this.bIsRect = false;
        }
        this.justMoved = false;
        this.lastX = this.firstX;
        this.lastY = this.firstY;
    }

    public void finalize(float[] float_ctmA) {
        if (!this.bFinalized) {
            float[] values = {float_ctmA[0], float_ctmA[2], float_ctmA[4], float_ctmA[1], float_ctmA[3], float_ctmA[5], 0.0f, 0.0f, 1.0f};
            Matrix matrix = new Matrix();
            matrix.setValues(values);
            this.path.transform(matrix);
            this.path.computeBounds(this.rectF, false);
            if (this.rectF.bottom < this.rectF.top) {
                float temp = this.rectF.bottom;
                this.rectF.bottom = this.rectF.top;
                this.rectF.top = temp;
            }
            if (this.rectF.right < this.rectF.left) {
                float temp2 = this.rectF.right;
                this.rectF.right = this.rectF.left;
                this.rectF.left = temp2;
            }
            if (float_ctmA[1] != 0.0f || float_ctmA[2] != 0.0f) {
                this.bIsRect = false;
            }
            this.bFinalized = true;
        }
    }
}
