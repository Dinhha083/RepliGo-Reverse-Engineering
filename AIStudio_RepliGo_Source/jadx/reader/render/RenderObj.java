package com.cerience.reader.render;

import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.support.v4.view.MotionEventCompat;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public abstract class RenderObj {
    public static final char RO_CLIPSIMAGE = 2;
    public static final char RO_LINECAPROUND = 16;
    public static final char RO_LINECAPSQUARE = ' ';
    public static final char RO_LINEJOINBEVEL = 128;
    public static final char RO_LINEJOINROUND = '@';
    public static final char RO_NOANTIALIAS = 1;
    public static final char RO_NONMARKINGFILL = 4;
    public static final char RO_NONMARKINGSTROKE = '\b';
    public int color;
    protected ExtraParms extraParms;
    public XYRect userBBox;
    public XYRect userClipBox;
    protected Path[] userClipPaths;

    protected class ExtraParms {
        public char flags;
        public int groupNum;
        public float[] pathEffectArray;
        public float pathEffectStart;
        protected Vector<RenderObj> softMaskObjs;
        public XYDimension tileSize;
        public char blendMode = 0;
        protected char fillOpacity = 255;
        protected char strokeOpacity = 255;

        public ExtraParms() {
        }
    }

    public RenderObj(XYRect bboxA, int colorA, XYRect clipBoxA, Path[] clipPathsA, Vector<RenderObj> softMaskObjsA) {
        this.userBBox = bboxA;
        this.color = colorA;
        this.userClipBox = clipBoxA;
        this.userClipPaths = clipPathsA;
        if (softMaskObjsA != null) {
            setSoftMaskObjs(softMaskObjsA);
        }
    }

    public RectF calcDevBBox(XYRect userBBoxA, RenderComps renderComps) {
        float scale = renderComps.scaleNumerator / renderComps.scaleDenominator;
        return new RectF((userBBoxA.f166x * scale) + renderComps.translateX, (userBBoxA.f167y * scale) + renderComps.translateY, ((userBBoxA.f166x + userBBoxA.width) * scale) + renderComps.translateX, ((userBBoxA.f167y + userBBoxA.height) * scale) + renderComps.translateY);
    }

    public int getObjSize() {
        int size = 16 + 4;
        if (this.userBBox != null) {
            size += 24;
        }
        if (this.userClipBox != null) {
            size += 24;
        }
        if (this.extraParms != null) {
            int size2 = size + 12;
            if (this.extraParms.pathEffectArray != null) {
                size2 += (this.extraParms.pathEffectArray.length * 4) + 16;
            }
            if (this.extraParms.softMaskObjs != null) {
                size2 += 16;
            }
            if (this.extraParms.tileSize != null) {
                return size2 + 24;
            }
            return size2;
        }
        return size;
    }

    public void setUserClipBox(XYRect userClipBoxA) {
        this.userClipBox = userClipBoxA;
    }

    public void setUserClipPaths(Path[] userClipPathsA) {
        this.userClipPaths = userClipPathsA;
    }

    public XYRect getUserClipBox() {
        return this.userClipBox;
    }

    public Path[] getUserClipPaths() {
        return this.userClipPaths;
    }

    public boolean getFlag(char flagA) {
        return (this.extraParms == null || (this.extraParms.flags & flagA) == 0) ? false : true;
    }

    public void setFlag(char flagA) {
        if (this.extraParms == null) {
            this.extraParms = new ExtraParms();
        }
        ExtraParms extraParms = this.extraParms;
        extraParms.flags = (char) (extraParms.flags | flagA);
    }

    public void clearFlag(char flagA) {
        if (this.extraParms == null) {
            this.extraParms = new ExtraParms();
        }
        ExtraParms extraParms = this.extraParms;
        extraParms.flags = (char) (extraParms.flags & (flagA ^ (-1)));
    }

    public boolean hasTransparency() {
        if (this.extraParms == null) {
            return false;
        }
        return this.extraParms.fillOpacity < 255 || this.extraParms.strokeOpacity < 255;
    }

    public void setFillOpacity(double fillOpacityA) {
        if (fillOpacityA != 1.0d || this.extraParms != null) {
            if (this.extraParms == null) {
                this.extraParms = new ExtraParms();
            }
            this.extraParms.fillOpacity = (char) (255.0d * fillOpacityA);
        }
    }

    public void setStrokeOpacity(double strokeOpacityA) {
        if (strokeOpacityA != 1.0d || this.extraParms != null) {
            if (this.extraParms == null) {
                this.extraParms = new ExtraParms();
            }
            this.extraParms.strokeOpacity = (char) (255.0d * strokeOpacityA);
        }
    }

    public int getBlendMode() {
        if (this.extraParms == null) {
            return 0;
        }
        return this.extraParms.blendMode;
    }

    public void setBlendMode(int blendModeA) {
        if (blendModeA != 0 || this.extraParms != null) {
            if (this.extraParms == null) {
                this.extraParms = new ExtraParms();
            }
            this.extraParms.blendMode = (char) blendModeA;
        }
    }

    public void setNoAntialiasMode(boolean bNoAntiAlias) {
        if (bNoAntiAlias || this.extraParms != null) {
            if (bNoAntiAlias) {
                setFlag((char) 1);
            } else {
                clearFlag((char) 1);
            }
        }
    }

    public void setPathEffect(float[] pathEffectArrayA, float pathEffectStartA) {
        if (this.extraParms == null) {
            this.extraParms = new ExtraParms();
        }
        int len = pathEffectArrayA.length;
        this.extraParms.pathEffectArray = new float[len];
        System.arraycopy(pathEffectArrayA, 0, this.extraParms.pathEffectArray, 0, len);
        this.extraParms.pathEffectStart = pathEffectStartA;
    }

    public void setSoftMaskObjs(Vector<RenderObj> softMaskObjsA) {
        if (this.extraParms == null) {
            this.extraParms = new ExtraParms();
        }
        this.extraParms.softMaskObjs = softMaskObjsA;
    }

    public Vector<RenderObj> getSoftMaskObjs() {
        if (this.extraParms == null) {
            return null;
        }
        return this.extraParms.softMaskObjs;
    }

    public ImageObj getSoftMaskImageObj() {
        if (this.extraParms == null || this.extraParms.softMaskObjs == null || !(this.extraParms.softMaskObjs.elementAt(0) instanceof ImageObj)) {
            return null;
        }
        return (ImageObj) this.extraParms.softMaskObjs.elementAt(0);
    }

    public void setLineCap(int lineCap) {
        if (this.extraParms == null) {
            this.extraParms = new ExtraParms();
        }
        if (lineCap == 0) {
            clearFlag(RO_LINECAPROUND);
            clearFlag(RO_LINECAPSQUARE);
        } else if (lineCap == 1) {
            setFlag(RO_LINECAPROUND);
            clearFlag(RO_LINECAPSQUARE);
        } else if (lineCap == 2) {
            clearFlag(RO_LINECAPROUND);
            setFlag(RO_LINECAPSQUARE);
        }
    }

    public void setLineJoin(int lineJoin) {
        if (this.extraParms == null) {
            this.extraParms = new ExtraParms();
        }
        if (lineJoin == 0) {
            clearFlag(RO_LINEJOINROUND);
            clearFlag(RO_LINEJOINBEVEL);
        } else if (lineJoin == 1) {
            setFlag(RO_LINEJOINROUND);
            clearFlag(RO_LINEJOINBEVEL);
        } else if (lineJoin == 2) {
            clearFlag(RO_LINEJOINROUND);
            setFlag(RO_LINEJOINBEVEL);
        }
    }

    public XYDimension getTileSize() {
        if (this.extraParms == null) {
            return null;
        }
        return this.extraParms.tileSize;
    }

    public void setTileSize(int width, int height) {
        if (this.extraParms == null) {
            this.extraParms = new ExtraParms();
        }
        this.extraParms.tileSize = new XYDimension(width, height);
    }

    public void clearBitmaps() {
        if (this.extraParms != null && this.extraParms.softMaskObjs != null) {
            int numObjs = this.extraParms.softMaskObjs.size();
            for (int i = 0; i < numObjs; i++) {
                RenderObj ro = this.extraParms.softMaskObjs.elementAt(i);
                if (ro instanceof ImageObj) {
                    ImageObj io = (ImageObj) ro;
                    if (io.encImgObj != null) {
                        io.encImgObj.clearEncodedImage();
                        io.encImgObj.setEncodedImage(null);
                    }
                }
            }
        }
    }

    public int getGroupNum() {
        if (this.extraParms == null) {
            return 0;
        }
        return this.extraParms.groupNum;
    }

    public void setGroupNum(int num) {
        if (this.extraParms == null) {
            this.extraParms = new ExtraParms();
        }
        this.extraParms.groupNum = num;
    }

    protected void setPaintExtraParms(Paint p, RenderComps renderComps) {
        if ((this.extraParms.flags & 1) != 0) {
            p.setAntiAlias(false);
        }
        if ((this.extraParms.flags & '0') != 0) {
            if (getFlag(RO_LINECAPROUND)) {
                p.setStrokeCap(Paint.Cap.ROUND);
            } else if (getFlag(RO_LINECAPSQUARE)) {
                p.setStrokeCap(Paint.Cap.SQUARE);
            }
        }
        if ((this.extraParms.flags & 192) != 0) {
            if (getFlag(RO_LINEJOINROUND)) {
                p.setStrokeJoin(Paint.Join.ROUND);
            } else if (getFlag(RO_LINEJOINBEVEL)) {
                p.setStrokeJoin(Paint.Join.BEVEL);
            }
        }
        if (this.extraParms.blendMode != 0 && this.extraParms.fillOpacity == 255 && this.extraParms.strokeOpacity == 255) {
            PorterDuff.Mode mode = PorterDuff.Mode.DST;
            if (this.extraParms.blendMode == 1) {
                mode = PorterDuff.Mode.MULTIPLY;
            } else if (this.extraParms.blendMode == 2) {
                mode = PorterDuff.Mode.SCREEN;
            } else if (this.extraParms.blendMode == 4) {
                mode = PorterDuff.Mode.DARKEN;
            } else if (this.extraParms.blendMode == 5) {
                mode = PorterDuff.Mode.LIGHTEN;
            } else if (this.extraParms.blendMode == '\n') {
                mode = PorterDuff.Mode.SRC_OVER;
                p.setColor(invertColor(this.color) | (-16777216));
            } else if (this.extraParms.blendMode == 15) {
                mode = PorterDuff.Mode.MULTIPLY;
            }
            p.setXfermode(new PorterDuffXfermode(mode));
        }
        if (this.extraParms.pathEffectArray != null) {
            int len = this.extraParms.pathEffectArray.length;
            float[] intervals = new float[Math.max(len, 2)];
            float scale = renderComps.scaleNumerator / renderComps.scaleDenominator;
            for (int i = 0; i < len; i++) {
                intervals[i] = this.extraParms.pathEffectArray[i] * scale;
            }
            if (len == 1) {
                intervals[1] = intervals[0];
            }
            DashPathEffect pe = new DashPathEffect(intervals, this.extraParms.pathEffectStart * scale);
            p.setPathEffect(pe);
        }
    }

    public void render(RenderComps renderComps) {
    }

    private int invertColor(int color) {
        int red = (color >> 16) & MotionEventCompat.ACTION_MASK;
        int green = (color >> 8) & MotionEventCompat.ACTION_MASK;
        int blue = color & MotionEventCompat.ACTION_MASK;
        return ((255 - red) << 16) | ((255 - green) << 8) | (255 - blue);
    }
}
