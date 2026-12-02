package com.cerience.reader.render;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.ByteArrayOutputStream;

/* JADX INFO: loaded from: classes.dex */
public class EncodedImage {
    Bitmap bitmap;
    int bitmapHeight;
    int bitmapWidth;
    byte[] cmpImage;
    int cmpImageHeight;
    int cmpImageWidth;
    int minInSampleSize = 0;
    private ColorMode colorMode = new ColorMode();

    public EncodedImage(Bitmap bitmapA, Bitmap.CompressFormat cmpFormatA, int cmpQuality, int widthA, int heightA, int minScaleFactorA, int maxScaleFactorA, boolean bRecyclableBitmap) {
        if (bitmapA != null) {
            ByteArrayOutputStream os = new ByteArrayOutputStream();
            if (bitmapA.compress(cmpFormatA, cmpQuality, os)) {
                if (bRecyclableBitmap) {
                    bitmapA.recycle();
                }
                this.cmpImage = os.toByteArray();
                this.cmpImageWidth = widthA;
                this.cmpImageHeight = heightA;
                makePurgeableBitmap(minScaleFactorA, maxScaleFactorA);
            }
        }
    }

    public EncodedImage(byte[] cmpImageA, int widthA, int heightA, int minScaleFactorA, int maxScaleFactorA, boolean bCompressedA) {
        if (!bCompressedA) {
            makeBitmap(cmpImageA, 0, cmpImageA.length, 1, 1, false);
            ByteArrayOutputStream os = new ByteArrayOutputStream();
            if (this.bitmap.compress(Bitmap.CompressFormat.PNG, 80, os)) {
                this.cmpImage = os.toByteArray();
                this.cmpImageWidth = this.bitmap.getWidth();
                this.cmpImageHeight = this.bitmap.getHeight();
                synchronized (this.bitmap) {
                    this.bitmap.recycle();
                    this.bitmap = null;
                }
            }
        } else {
            this.cmpImage = cmpImageA;
            this.cmpImageWidth = widthA;
            this.cmpImageHeight = heightA;
        }
        makePurgeableBitmap(minScaleFactorA, maxScaleFactorA);
    }

    public Bitmap getBitmap() {
        return this.bitmap;
    }

    public void clearBitmap() {
        if (this.bitmap != null) {
            synchronized (this.bitmap) {
                this.bitmap.recycle();
                this.bitmap = null;
            }
        }
        this.cmpImage = null;
    }

    public int getBitmapWidth() {
        return this.bitmapWidth;
    }

    public int getBitmapHeight() {
        return this.bitmapHeight;
    }

    public int getCmpImageWidth() {
        return this.cmpImageWidth;
    }

    public int getCmpImageHeight() {
        return this.cmpImageHeight;
    }

    public int getSize() {
        if (this.cmpImage == null) {
            return 0;
        }
        return this.cmpImage.length;
    }

    public ColorMode getColorMode() {
        return this.colorMode;
    }

    public void setColorMode(ColorMode colorModeA) {
        this.colorMode = colorModeA;
    }

    public void adjustBitmapSize(int newScaleA) {
        makePurgeableBitmap(newScaleA, newScaleA);
    }

    void makePurgeableBitmap(int minScaleFactorA, int maxScaleFactorA) {
        if (this.cmpImage != null) {
            if (this.bitmap == null || maxScaleFactorA > this.minInSampleSize) {
                Bitmap oldBitmap = this.bitmap;
                makeBitmap(this.cmpImage, 0, this.cmpImage.length, minScaleFactorA, maxScaleFactorA, true);
                if (oldBitmap != null) {
                    synchronized (oldBitmap) {
                        oldBitmap.recycle();
                    }
                }
            }
        }
    }

    public void makeBitmap(byte[] dataA, int offsetA, int lengthA, int minScaleFactorA, int maxScaleFactorA, boolean bPurgeableA) {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inDither = true;
        opts.inPreferredConfig = Bitmap.Config.RGB_565;
        opts.inSampleSize = Math.max(minScaleFactorA, maxScaleFactorA);
        if (opts.inSampleSize >= 25) {
            opts.inSampleSize = 24;
        }
        this.bitmap = null;
        boolean bRetry = true;
        int maxImageSize = 2500000;
        while (bRetry && opts.inSampleSize < 25) {
            bRetry = false;
            try {
                opts.inJustDecodeBounds = true;
                boolean done = false;
                while (!done) {
                    BitmapFactory.decodeByteArray(dataA, offsetA, lengthA, opts);
                    int imageSize = opts.outWidth * opts.outHeight;
                    if (imageSize > maxImageSize) {
                        opts.inSampleSize++;
                        this.minInSampleSize = opts.inSampleSize;
                    } else {
                        done = true;
                    }
                }
                if (bPurgeableA) {
                    opts.inInputShareable = true;
                    opts.inPurgeable = true;
                }
                opts.inJustDecodeBounds = false;
                this.bitmap = BitmapFactory.decodeByteArray(dataA, offsetA, lengthA, opts);
                this.bitmapWidth = opts.outWidth;
                this.bitmapHeight = opts.outHeight;
            } catch (Exception e) {
            } catch (OutOfMemoryError e2) {
                bRetry = true;
                maxImageSize /= 2;
            }
        }
    }
}
