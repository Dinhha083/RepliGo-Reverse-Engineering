package com.cerience.reader.pdf;

import android.graphics.Bitmap;
import android.support.v4.media.TransportMediator;
import android.support.v4.view.MotionEventCompat;
import android.support.v4.view.ViewCompat;
import com.cerience.reader.render.EncodedImage;
import com.cerience.reader.render.PDFObserver;
import com.cerience.reader.render.PNGWriter;
import com.google.common.base.Ascii;
import com.google.common.primitives.SignedBytes;
import com.google.common.primitives.UnsignedBytes;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.zip.DeflaterOutputStream;

/* JADX INFO: loaded from: classes.dex */
public class EncImageObj {
    private static final int CMP_QUALITY = 80;
    private static final int RESOLUTION = 300;
    boolean bHasSpecialDecode;
    private boolean bImageMask;
    private boolean bInvert;
    GfxImageColorMap colorMap;
    private float[] colorMatrixArray;
    private EncodedImage encImg;
    private int height;
    public int[] maskColors;
    public int maskHeight;
    PDFStream maskStr;
    public int maskWidth;
    public int minCmpImageScaleFactor;
    public int rotationMirror;
    PDFStream str;
    private int width;

    public EncImageObj(PDFStream strA, int widthA, int heightA, GfxImageColorMap colorMapA, int[] maskColorsA, boolean bImageMaskA, boolean bInvertA, int rotationMirrorA, PDFStream maskStrA, int maskWidthA, int maskHeightA) {
        int numPixComps;
        this.bHasSpecialDecode = false;
        this.str = strA;
        this.width = widthA;
        this.height = heightA;
        this.colorMap = colorMapA;
        if (maskColorsA != null) {
            this.maskColors = (int[]) maskColorsA.clone();
        }
        this.bImageMask = bImageMaskA;
        this.bInvert = bInvertA;
        this.rotationMirror = rotationMirrorA;
        this.maskStr = maskStrA;
        this.maskWidth = maskWidthA;
        this.maskHeight = maskHeightA;
        this.minCmpImageScaleFactor = 1;
        if (this.colorMap != null && (numPixComps = this.colorMap.getNumPixelComps()) == 3) {
            for (int i = 0; i < numPixComps; i++) {
                if (this.colorMap.decodeLow[i] != 0.0d || this.colorMap.decodeRange[i] != 1.0d) {
                    this.bHasSpecialDecode = true;
                    return;
                }
            }
        }
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public float[] getColorMatrixArray() {
        return this.colorMatrixArray;
    }

    public int getBitmapWidth() {
        if (this.encImg == null) {
            return 0;
        }
        return this.encImg.getBitmapWidth();
    }

    public int getBitmapHeight() {
        if (this.encImg == null) {
            return 0;
        }
        return this.encImg.getBitmapHeight();
    }

    public int getCmpImageWidth() {
        if (this.encImg == null) {
            return 0;
        }
        return this.encImg.getCmpImageWidth();
    }

    public int getCmpImageHeight() {
        if (this.encImg == null) {
            return 0;
        }
        return this.encImg.getCmpImageHeight();
    }

    public int getMinCmpImageScaleFactor() {
        return this.minCmpImageScaleFactor;
    }

    public int getSize() {
        if (this.encImg == null) {
            return 0;
        }
        return this.encImg.getSize();
    }

    public Bitmap getBitmap() {
        if (this.encImg == null) {
            return null;
        }
        return this.encImg.getBitmap();
    }

    public void clearEncodedImage() {
        if (this.encImg != null) {
            this.encImg.clearBitmap();
        }
    }

    public EncodedImage getEncodedImage() {
        return this.encImg;
    }

    public void setEncodedImage(EncodedImage encImgA) {
        if (this.encImg != null) {
            this.encImg.clearBitmap();
        }
        this.encImg = encImgA;
    }

    public void adjustBitmapSize(int newScaleA) {
        this.encImg.adjustBitmapSize(newScaleA);
    }

    public boolean equals(PDFStream strA, int widthA, int heightA, GfxImageColorMap colorMapA, int[] maskColorsA, boolean bImageMaskA, boolean bInvertA, int rotationMirrorA, PDFStream maskStrA, int maskWidthA, int maskHeightA) {
        return this.width == widthA && this.height == heightA && Arrays.equals(this.maskColors, maskColorsA) && this.bImageMask == bImageMaskA && this.bInvert == bInvertA && this.rotationMirror == rotationMirrorA && this.maskWidth == maskWidthA && this.maskHeight == maskHeightA;
    }

    public EncodedImage makeEncodedImage(PDFObserver pdfObserver, int userWidth, int userHeight, int minScaleFactorA, int maxScaleFactorA, int startPercent, int stopPercent) {
        EncodedImage encImg = null;
        try {
            if (this.bImageMask) {
                encImg = makeEncodedImageMask(pdfObserver, userWidth, userHeight, minScaleFactorA, maxScaleFactorA, startPercent, stopPercent);
            } else if (this.maskStr != null) {
                encImg = makeEncodedMaskedImage(pdfObserver, userWidth, userHeight, minScaleFactorA, maxScaleFactorA, startPercent, stopPercent);
            } else if (this.str instanceof CCITTFaxStream) {
                encImg = makeEncodedImageFromCCITT(pdfObserver, userWidth, userHeight, false, minScaleFactorA, maxScaleFactorA, startPercent, stopPercent);
            } else if ((this.str instanceof DCTStream) && !this.bHasSpecialDecode) {
                encImg = makeEncodedImageFromDCT(pdfObserver, userWidth, userHeight, minScaleFactorA, maxScaleFactorA, startPercent, stopPercent);
            } else if ((this.str instanceof FlateStream) && ((FlateStream) this.str).pred != null && ((FlateStream) this.str).pred.getPredictorValue() >= 10 && this.colorMap.getNumPixelComps() <= 3 && this.colorMap.getBits() == ((FlateStream) this.str).pred.getBits()) {
                encImg = makeEncodedImageFromFlateWithPred(pdfObserver, userWidth, userHeight, minScaleFactorA, maxScaleFactorA, startPercent, stopPercent);
            } else if (this.str instanceof FastFlateStream) {
                encImg = makeEncodedImageFromFlate(pdfObserver, userWidth, userHeight, minScaleFactorA, maxScaleFactorA, startPercent, stopPercent);
            } else if (this.str instanceof JBIG2Stream) {
                encImg = makeEncodedImageFromJBIG2(pdfObserver, userWidth, userHeight, false, minScaleFactorA, maxScaleFactorA, startPercent, stopPercent);
            } else if (this.str instanceof JPXStream) {
                encImg = makeEncodedImageFromJPX(pdfObserver, userWidth, userHeight, minScaleFactorA, maxScaleFactorA, startPercent, stopPercent);
            } else if (!(this.str instanceof EOFStream)) {
                encImg = makeEncodedImageFromStream(pdfObserver, userWidth, userHeight, minScaleFactorA, maxScaleFactorA, startPercent, stopPercent);
            }
        } catch (Error e) {
        } catch (Exception e2) {
        }
        return encImg;
    }

    public EncodedImage makeEncodedImageMask(PDFObserver pdfObserver, int userWidth, int userHeight, int minScaleFactorA, int maxScaleFactorA, int startPercent, int stopPercent) {
        byte[] pngInBuf;
        int k;
        try {
            if (this.str instanceof CCITTFaxStream) {
                EncodedImage encImg = makeEncodedImageFromCCITT(pdfObserver, userWidth, userHeight, true, minScaleFactorA, maxScaleFactorA, startPercent, stopPercent);
                return encImg;
            }
            if (!(this.str instanceof JBIG2Stream)) {
                if (!(this.str instanceof EOFStream)) {
                    int widthBytes = (this.width + 7) / 8;
                    int imgSize = widthBytes * this.height;
                    boolean bInvertBits = this.bInvert;
                    byte[] encImgData = null;
                    int encImgWidth = this.width;
                    int encImgHeight = this.height;
                    if (this.str instanceof FlateStream) {
                        FlateStream flatStream = (FlateStream) this.str;
                        flatStream.reset();
                        pngInBuf = new byte[imgSize];
                        flatStream.read(pngInBuf, 0, imgSize);
                        flatStream.close();
                    } else if (this.str instanceof JBIG2Stream) {
                        ((JBIG2Stream) this.str).reset(pdfObserver);
                        pngInBuf = new byte[imgSize];
                        this.str.read(pngInBuf, 0, imgSize);
                        this.str.close();
                        bInvertBits = !bInvertBits;
                    } else if (this.str instanceof FileStream) {
                        FileStream fileStr = (FileStream) this.str;
                        fileStr.reset();
                        pngInBuf = fileStr.readFully();
                        fileStr.close();
                        if (pngInBuf.length < imgSize) {
                            pngInBuf = null;
                        }
                    } else {
                        this.str.reset();
                        pngInBuf = new byte[imgSize];
                        int k2 = 0;
                        int i = 0;
                        while (i < this.height) {
                            int j = 0;
                            while (true) {
                                k = k2;
                                if (j >= widthBytes) {
                                    break;
                                }
                                k2 = k + 1;
                                pngInBuf[k] = (byte) this.str.getChar();
                                j++;
                            }
                            i++;
                            k2 = k;
                        }
                        this.str.close();
                    }
                    if (pngInBuf != null) {
                        PNGWriter pngWriter = new PNGWriter(encImgWidth, encImgHeight, 1, 1);
                        ByteArrayOutputStream bos = new ByteArrayOutputStream(1024);
                        DataOutputStream dos = new DataOutputStream(bos);
                        byte[] color = {(byte) this.maskColors[0], (byte) this.maskColors[1], (byte) this.maskColors[2]};
                        pngWriter.writePNG(dos, pngInBuf, imgSize, false, color, null, true, bInvertBits);
                        encImgData = bos.toByteArray();
                    }
                    if (encImgData != null) {
                        EncodedImage encImg2 = new EncodedImage(encImgData, encImgWidth, encImgHeight, minScaleFactorA, maxScaleFactorA, false);
                        return encImg2;
                    }
                }
                return null;
            }
            EncodedImage encImg3 = makeEncodedImageFromJBIG2(pdfObserver, userWidth, userHeight, true, minScaleFactorA, maxScaleFactorA, startPercent, stopPercent);
            return encImg3;
        } catch (IOException e) {
            return null;
        } catch (IllegalArgumentException e2) {
            return null;
        } catch (OutOfMemoryError e3) {
            return null;
        }
    }

    public EncodedImage makeEncodedMaskedImage(PDFObserver pdfObserver, int userWidth, int userHeight, int minScaleFactorA, int maxScaleFactorA, int startPercent, int stopPercent) {
        PDFStream saveMaskStr = this.maskStr;
        this.maskStr = null;
        EncodedImage encImg = makeEncodedImage(pdfObserver, userWidth, userHeight, 1, 1, startPercent, startPercent);
        this.maskStr = saveMaskStr;
        if (encImg.getBitmapWidth() != this.width || this.maskWidth != this.width || this.maskHeight != this.height) {
            return encImg;
        }
        try {
            Bitmap bitmap1 = encImg.getBitmap();
            Bitmap bitmap = Bitmap.createBitmap(this.width, this.height, Bitmap.Config.ARGB_8888);
            int maskWidthBytes = (this.maskWidth + 7) / 8;
            byte[] maskBuf = new byte[maskWidthBytes];
            this.maskStr.reset();
            int[] bitmapLine = new int[this.width + 7];
            for (int y = 0; y < this.height; y++) {
                bitmap1.getPixels(bitmapLine, 0, this.width, 0, y, this.width, 1);
                this.maskStr.read(maskBuf, 0, maskWidthBytes);
                int maskOffset = 0;
                if (!this.bInvert) {
                    int i = 0;
                    int maskOffset2 = 0;
                    while (i < this.width) {
                        int maskOffset3 = maskOffset2 + 1;
                        byte mask = maskBuf[maskOffset2];
                        if (mask != 0) {
                            if ((mask & UnsignedBytes.MAX_POWER_OF_TWO) != 0) {
                                bitmapLine[i] = bitmapLine[i] & ViewCompat.MEASURED_SIZE_MASK;
                            }
                            if ((mask & SignedBytes.MAX_POWER_OF_TWO) != 0) {
                                int i2 = i + 1;
                                bitmapLine[i2] = bitmapLine[i2] & ViewCompat.MEASURED_SIZE_MASK;
                            }
                            if ((mask & 32) != 0) {
                                int i3 = i + 2;
                                bitmapLine[i3] = bitmapLine[i3] & ViewCompat.MEASURED_SIZE_MASK;
                            }
                            if ((mask & Ascii.DLE) != 0) {
                                int i4 = i + 3;
                                bitmapLine[i4] = bitmapLine[i4] & ViewCompat.MEASURED_SIZE_MASK;
                            }
                            if ((mask & 8) != 0) {
                                int i5 = i + 4;
                                bitmapLine[i5] = bitmapLine[i5] & ViewCompat.MEASURED_SIZE_MASK;
                            }
                            if ((mask & 4) != 0) {
                                int i6 = i + 5;
                                bitmapLine[i6] = bitmapLine[i6] & ViewCompat.MEASURED_SIZE_MASK;
                            }
                            if ((mask & 2) != 0) {
                                int i7 = i + 6;
                                bitmapLine[i7] = bitmapLine[i7] & ViewCompat.MEASURED_SIZE_MASK;
                            }
                            if ((mask & 1) != 0) {
                                int i8 = i + 7;
                                bitmapLine[i8] = bitmapLine[i8] & ViewCompat.MEASURED_SIZE_MASK;
                            }
                        }
                        i += 8;
                        maskOffset2 = maskOffset3;
                    }
                } else {
                    int i9 = 0;
                    while (true) {
                        int maskOffset4 = maskOffset;
                        if (i9 >= this.width) {
                            break;
                        }
                        maskOffset = maskOffset4 + 1;
                        byte mask2 = maskBuf[maskOffset4];
                        if (mask2 != 255) {
                            if ((mask2 & UnsignedBytes.MAX_POWER_OF_TWO) == 0) {
                                bitmapLine[i9] = bitmapLine[i9] & ViewCompat.MEASURED_SIZE_MASK;
                            }
                            if ((mask2 & SignedBytes.MAX_POWER_OF_TWO) == 0) {
                                int i10 = i9 + 1;
                                bitmapLine[i10] = bitmapLine[i10] & ViewCompat.MEASURED_SIZE_MASK;
                            }
                            if ((mask2 & 32) == 0) {
                                int i11 = i9 + 2;
                                bitmapLine[i11] = bitmapLine[i11] & ViewCompat.MEASURED_SIZE_MASK;
                            }
                            if ((mask2 & Ascii.DLE) == 0) {
                                int i12 = i9 + 3;
                                bitmapLine[i12] = bitmapLine[i12] & ViewCompat.MEASURED_SIZE_MASK;
                            }
                            if ((mask2 & 8) == 0) {
                                int i13 = i9 + 4;
                                bitmapLine[i13] = bitmapLine[i13] & ViewCompat.MEASURED_SIZE_MASK;
                            }
                            if ((mask2 & 4) == 0) {
                                int i14 = i9 + 5;
                                bitmapLine[i14] = bitmapLine[i14] & ViewCompat.MEASURED_SIZE_MASK;
                            }
                            if ((mask2 & 2) == 0) {
                                int i15 = i9 + 6;
                                bitmapLine[i15] = bitmapLine[i15] & ViewCompat.MEASURED_SIZE_MASK;
                            }
                            if ((mask2 & 1) == 0) {
                                int i16 = i9 + 7;
                                bitmapLine[i16] = bitmapLine[i16] & ViewCompat.MEASURED_SIZE_MASK;
                            }
                        }
                        i9 += 8;
                    }
                }
                bitmap.setPixels(bitmapLine, 0, this.width, 0, y, this.width, 1);
            }
            this.maskStr.close();
            encImg.clearBitmap();
            encImg = null;
            return new EncodedImage(bitmap, Bitmap.CompressFormat.PNG, 100, this.width, this.height, minScaleFactorA, maxScaleFactorA, true);
        } catch (IOException e) {
            return encImg;
        } catch (OutOfMemoryError e2) {
            return encImg;
        } catch (Error e3) {
            return encImg;
        } catch (IllegalArgumentException e4) {
            return encImg;
        }
    }

    public EncodedImage makeEncodedImageFromCCITT(PDFObserver pdfObserver, int userWidth, int userHeight, boolean bMasked, int minScaleFactorA, int maxScaleFactorA, int startPercent, int stopPercent) {
        int curProgress = 0;
        boolean bInvertImage = this.bInvert;
        if (!bMasked && this.colorMap != null) {
            int[][] lookup = this.colorMap.getLookup();
            bInvertImage = lookup[0][0] != 0;
        }
        CCITTFaxStream ccittStr = (CCITTFaxStream) this.str;
        try {
            ccittStr.reset();
            CCITTGrayEncoder encoder = new CCITTGrayEncoder(ccittStr, this.width, this.height, userWidth, userHeight, bInvertImage);
            int encImgWidth = encoder.getGrayWidth();
            int encImgHeight = encoder.getGrayHeight();
            this.minCmpImageScaleFactor = ((this.width + encImgWidth) - 1) / encImgWidth;
            int maskColor = 0;
            if (bMasked) {
                maskColor = (this.maskColors[0] << 16) + (this.maskColors[1] << 8) + this.maskColors[2];
            }
            int[] grayBuf = new int[encImgWidth];
            int[] pixelBuf = new int[encImgWidth];
            int[] grayBufCopy = new int[encImgWidth];
            int[] pixelBufCopy = new int[encImgWidth];
            if (bMasked) {
                Arrays.fill(pixelBufCopy, maskColor);
            } else {
                Arrays.fill(pixelBufCopy, -1);
            }
            Bitmap bitmap = Bitmap.createBitmap(encImgWidth, encImgHeight, Bitmap.Config.ARGB_4444);
            for (int i = 0; i < encImgHeight; i++) {
                System.arraycopy(grayBufCopy, 0, grayBuf, 0, encImgWidth);
                boolean bBlankLine = encoder.getNextLine(grayBuf, 0);
                if (!bBlankLine) {
                    System.arraycopy(pixelBufCopy, 0, pixelBuf, 0, encImgWidth);
                    if (bMasked) {
                        for (int j = 0; j < encImgWidth; j++) {
                            int b = grayBuf[j];
                            if (b != 0) {
                                pixelBuf[j] = pixelBuf[j] | (16777216 * b);
                            }
                        }
                    } else {
                        for (int j2 = 0; j2 < encImgWidth; j2++) {
                            int b2 = grayBuf[j2];
                            if (b2 != 0) {
                                pixelBuf[j2] = (65793 * b2) ^ (-1);
                            }
                        }
                    }
                    bitmap.setPixels(pixelBuf, 0, encImgWidth, 0, i, encImgWidth, 1);
                } else {
                    bitmap.setPixels(pixelBufCopy, 0, encImgWidth, 0, i, encImgWidth, 1);
                }
                if (i % 8 == 0) {
                    curProgress = updateProgress(pdfObserver, i, encImgHeight, curProgress, startPercent, stopPercent);
                    if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                        bitmap.recycle();
                        bitmap = null;
                        break;
                    }
                }
            }
            if (bitmap == null) {
                return null;
            }
            int minScaleFactor = (int) Math.ceil(minScaleFactorA / this.minCmpImageScaleFactor);
            int maxScaleFactor = Math.max(maxScaleFactorA / this.minCmpImageScaleFactor, 1);
            EncodedImage encImg = new EncodedImage(bitmap, Bitmap.CompressFormat.PNG, CMP_QUALITY, encImgWidth, encImgHeight, minScaleFactor, maxScaleFactor, true);
            return encImg;
        } catch (IllegalArgumentException e) {
            return null;
        } catch (OutOfMemoryError e2) {
            return null;
        }
    }

    public EncodedImage makeEncodedImageFromDCT(PDFObserver pdfObserver, int userWidth, int userHeight, int minScaleFactorA, int maxScaleFactorA, int startPercent, int stopPercent) {
        int curProgress = 0;
        int convertStartPercent = startPercent;
        int numPixComps = this.colorMap.getNumPixelComps();
        EncodedImage encImg = null;
        int encImgWidth = this.width;
        int encImgHeight = this.height;
        boolean bCancelled = false;
        boolean bInverted = this.colorMap.decodeRange[0] < 0.0d;
        GfxColorSpace colorSpace = this.colorMap.getColorSpace();
        if (numPixComps == 1 && (bInverted || (colorSpace instanceof GfxSeparationColorSpace) || (colorSpace instanceof GfxDeviceNColorSpace))) {
            this.colorMatrixArray = new float[20];
            boolean bInvertedGray = false;
            if (colorSpace instanceof GfxSeparationColorSpace) {
                if (!bInverted && ((GfxSeparationColorSpace) colorSpace).getName().equals("Black")) {
                    bInvertedGray = true;
                }
            } else if (colorSpace instanceof GfxDeviceNColorSpace) {
                if (!bInverted && ((GfxDeviceNColorSpace) colorSpace).getColorantName(0).equals("Black")) {
                    bInvertedGray = true;
                }
            } else if (bInverted) {
                bInvertedGray = true;
            }
            if (bInvertedGray) {
                this.colorMatrixArray[0] = -1.0f;
                this.colorMatrixArray[4] = 255.0f;
                this.colorMatrixArray[6] = -1.0f;
                this.colorMatrixArray[9] = 255.0f;
                this.colorMatrixArray[12] = -1.0f;
                this.colorMatrixArray[14] = 255.0f;
                this.colorMatrixArray[18] = 1.0f;
            } else {
                byte[] temp = {0};
                GfxRGB rgb = this.colorMap.getRGB(temp);
                int r0 = GfxColor.colToByte(rgb.f89r) & MotionEventCompat.ACTION_MASK;
                int g0 = GfxColor.colToByte(rgb.f88g) & MotionEventCompat.ACTION_MASK;
                int b0 = GfxColor.colToByte(rgb.f87b) & MotionEventCompat.ACTION_MASK;
                temp[0] = -1;
                GfxRGB rgb2 = this.colorMap.getRGB(temp);
                int r1 = GfxColor.colToByte(rgb2.f89r) & MotionEventCompat.ACTION_MASK;
                int g1 = GfxColor.colToByte(rgb2.f88g) & MotionEventCompat.ACTION_MASK;
                int b1 = GfxColor.colToByte(rgb2.f87b) & MotionEventCompat.ACTION_MASK;
                this.colorMatrixArray[0] = (r1 - r0) / 255.0f;
                this.colorMatrixArray[4] = r0;
                this.colorMatrixArray[6] = (g1 - g0) / 255.0f;
                this.colorMatrixArray[9] = g0;
                this.colorMatrixArray[12] = (b1 - b0) / 255.0f;
                this.colorMatrixArray[14] = b0;
                this.colorMatrixArray[18] = 1.0f;
            }
            bInverted = false;
        }
        byte[] encImgData = null;
        try {
            PDFStream pdfStr = this.str.getNextStream();
            if (pdfStr instanceof FileStream) {
                FileStream fileStr = (FileStream) pdfStr;
                fileStr.reset();
                encImgData = fileStr.readFully();
                fileStr.close();
            } else if (pdfStr instanceof FilterStream) {
                int readStopPercent = (startPercent + stopPercent) / 2;
                convertStartPercent = readStopPercent;
                FilterStream filterStr = (FilterStream) pdfStr;
                filterStr.reset();
                ByteArrayOutputStream os = new ByteArrayOutputStream(1024);
                int byteCount = 0;
                int progressCount = 0;
                int totalByteCount = filterStr.getBaseStream().getLength();
                while (true) {
                    int ch = filterStr.getChar();
                    if (ch == -1) {
                        break;
                    }
                    os.write((byte) ch);
                    byteCount++;
                    progressCount++;
                    if (progressCount > 3000) {
                        curProgress = updateProgress(pdfObserver, byteCount, totalByteCount, curProgress, startPercent, readStopPercent);
                        if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                            encImgData = null;
                            bCancelled = true;
                            break;
                        }
                        progressCount = 0;
                    }
                }
                filterStr.close();
                if (!bCancelled) {
                    encImgData = os.toByteArray();
                }
            } else if (pdfStr instanceof MemStream) {
                encImgData = ((MemStream) pdfStr).readFully();
            }
            if (!bCancelled) {
                DCTStream dctStr = new DCTStream(new MemStream(encImgData, 0, encImgData.length, null), -1);
                int scaleFactor = maxScaleFactorA;
                if (numPixComps > 3 || (numPixComps == 3 && (colorSpace instanceof GfxLabColorSpace))) {
                    if (numPixComps == 4) {
                        if (maxScaleFactorA >= 8) {
                            scaleFactor = 8;
                        } else if (maxScaleFactorA >= 4) {
                            scaleFactor = 4;
                        } else if (maxScaleFactorA >= 2) {
                            scaleFactor = 2;
                        }
                        encImgWidth = this.width / scaleFactor;
                        encImgHeight = this.height / scaleFactor;
                        int[] bitmapData = new int[encImgWidth + 1];
                        Bitmap bitmap = Bitmap.createBitmap(encImgWidth, encImgHeight, Bitmap.Config.RGB_565);
                        dctStr.reset();
                        for (int i = 0; i < encImgHeight; i++) {
                            dctStr.readLine(bitmapData, bInverted, scaleFactor);
                            bitmap.setPixels(bitmapData, 0, encImgWidth, 0, i, encImgWidth, 1);
                            if (i % 8 == 0) {
                                curProgress = updateProgress(pdfObserver, i, encImgHeight, curProgress, convertStartPercent, stopPercent);
                                if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                                    bitmap.recycle();
                                    bitmap = null;
                                    encImgData = null;
                                    break;
                                }
                            }
                        }
                        dctStr.close();
                        if (bitmap != null) {
                            int minScaleFactor = (int) Math.ceil(minScaleFactorA / scaleFactor);
                            encImg = new EncodedImage(bitmap, Bitmap.CompressFormat.JPEG, CMP_QUALITY, encImgWidth, encImgHeight, minScaleFactor, 1, true);
                        }
                    } else {
                        encImgWidth = this.width / 1;
                        encImgHeight = this.height / 1;
                        int[] bitmapData2 = new int[encImgWidth + 1];
                        Bitmap bitmap2 = Bitmap.createBitmap(encImgWidth, encImgHeight, Bitmap.Config.RGB_565);
                        dctStr.reset();
                        if (numPixComps == 3) {
                            if (colorSpace instanceof GfxLabColorSpace) {
                                GfxColor color = new GfxColor();
                                int[][] lookup = this.colorMap.getLookup();
                                for (int i2 = 0; i2 < encImgHeight; i2++) {
                                    for (int j = 0; j < encImgWidth; j++) {
                                        color.f70c[0] = lookup[0][dctStr.getChar()];
                                        color.f70c[1] = lookup[1][dctStr.getChar()];
                                        color.f70c[2] = lookup[2][dctStr.getChar()];
                                        GfxRGB rgb3 = colorSpace.getRGB(color);
                                        int r = (byte) (GfxColor.colToByte(rgb3.f89r) & MotionEventCompat.ACTION_MASK);
                                        int g = (byte) (GfxColor.colToByte(rgb3.f88g) & MotionEventCompat.ACTION_MASK);
                                        int b = (byte) (GfxColor.colToByte(rgb3.f87b) & MotionEventCompat.ACTION_MASK);
                                        bitmapData2[j] = (-16777216) + (r << 16) + (g << 8) + b;
                                    }
                                    bitmap2.setPixels(bitmapData2, 0, encImgWidth, 0, i2, encImgWidth, 1);
                                    if (i2 % 8 == 0) {
                                        curProgress = updateProgress(pdfObserver, i2, this.height, curProgress, convertStartPercent, stopPercent);
                                        if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                                            bitmap2 = null;
                                            encImgData = null;
                                            break;
                                        }
                                    }
                                }
                            } else {
                                for (int i3 = 0; i3 < encImgHeight; i3++) {
                                    for (int j2 = 0; j2 < encImgWidth; j2++) {
                                        int r2 = (byte) dctStr.getChar();
                                        int g2 = (byte) dctStr.getChar();
                                        int b2 = (byte) dctStr.getChar();
                                        bitmapData2[j2] = (-16777216) + (r2 << 16) + (g2 << 8) + b2;
                                    }
                                    bitmap2.setPixels(bitmapData2, 0, encImgWidth, 0, i3, encImgWidth, 1);
                                    if (i3 % 8 == 0) {
                                        curProgress = updateProgress(pdfObserver, i3, this.height, curProgress, convertStartPercent, stopPercent);
                                        if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                                            bitmap2 = null;
                                            encImgData = null;
                                            break;
                                        }
                                    }
                                }
                            }
                        } else {
                            encImgData = null;
                        }
                        dctStr.close();
                        if (bitmap2 != null) {
                            encImg = new EncodedImage(bitmap2, Bitmap.CompressFormat.JPEG, CMP_QUALITY, encImgWidth, encImgHeight, 1, 1, true);
                        }
                    }
                } else if (pdfObserver != null && stopPercent > 0) {
                    pdfObserver.pdfUpdate(8, stopPercent);
                }
                if (encImg == null && encImgData != null) {
                    return new EncodedImage(encImgData, encImgWidth, encImgHeight, minScaleFactorA, maxScaleFactorA, true);
                }
            }
            return encImg;
        } catch (OutOfMemoryError e) {
            return encImg;
        }
    }

    public EncodedImage makeEncodedImageFromFlateWithPred(PDFObserver pdfObserver, int userWidth, int userHeight, int minScaleFactorA, int maxScaleFactorA, int startPercent, int stopPercent) {
        byte[] zlibData;
        int bitDepth = this.colorMap.getBits();
        int numPixComps = this.colorMap.getNumPixelComps();
        PDFStream pdfStr = this.str.getNextStream();
        try {
            if (pdfStr instanceof FileStream) {
                FileStream fileStr = (FileStream) pdfStr;
                fileStr.reset();
                zlibData = fileStr.readFully();
                fileStr.close();
            } else if (pdfStr instanceof MemStream) {
                zlibData = ((MemStream) pdfStr).readFully();
            } else {
                ByteArrayOutputStream tos = new ByteArrayOutputStream();
                pdfStr.reset();
                while (true) {
                    int b = pdfStr.getChar();
                    if (b == -1) {
                        break;
                    }
                    tos.write((byte) b);
                }
                pdfStr.close();
                zlibData = tos.toByteArray();
            }
            byte[] palette = null;
            if (numPixComps == 1) {
                int paletteSize = 256;
                if (bitDepth == 4) {
                    paletteSize = 16;
                } else if (bitDepth == 1) {
                    paletteSize = 2;
                }
                if (this.colorMap.getColorSpace() instanceof GfxIndexedColorSpace) {
                    paletteSize = Math.abs((int) this.colorMap.decodeRange[0]) + 1;
                }
                palette = new byte[paletteSize * 3];
                int k = 0;
                byte[] temp = new byte[1];
                int i = 0;
                while (true) {
                    int k2 = k;
                    if (i >= paletteSize) {
                        break;
                    }
                    temp[0] = (byte) i;
                    GfxRGB rgb = this.colorMap.getRGB(temp);
                    int k3 = k2 + 1;
                    palette[k2] = (byte) (GfxColor.colToByte(rgb.f89r) & MotionEventCompat.ACTION_MASK);
                    int k4 = k3 + 1;
                    palette[k3] = (byte) (GfxColor.colToByte(rgb.f88g) & MotionEventCompat.ACTION_MASK);
                    k = k4 + 1;
                    palette[k4] = (byte) (GfxColor.colToByte(rgb.f87b) & MotionEventCompat.ACTION_MASK);
                    i++;
                }
            }
            PNGWriter pngWriter = new PNGWriter(this.width, this.height, bitDepth, numPixComps);
            ByteArrayOutputStream bos = new ByteArrayOutputStream(zlibData.length + 1024);
            DataOutputStream dos = new DataOutputStream(bos);
            pngWriter.writePNG(dos, zlibData, zlibData.length, true, palette, null, false, false);
            byte[] encImgData = bos.toByteArray();
            if (encImgData == null) {
                return null;
            }
            try {
                EncodedImage encImg = new EncodedImage(encImgData, this.width, this.height, minScaleFactorA, maxScaleFactorA, true);
                return encImg;
            } catch (IOException e) {
                return null;
            } catch (OutOfMemoryError e2) {
                return null;
            }
        } catch (IOException e3) {
        } catch (OutOfMemoryError e4) {
        }
    }

    public EncodedImage makeEncodedImageFromFlate(PDFObserver pDFObserver, int i, int i2, int i3, int i4, int i5, int i6) {
        int i7;
        int i8;
        int i9;
        int i10;
        int i11;
        int i12;
        int i13;
        int i14;
        int i15;
        int i16 = 0;
        int i17 = 0;
        int i18 = 0;
        int i19 = 0;
        int i20 = 0;
        int i21 = 0;
        int iUpdateProgress = 0;
        int bits = this.colorMap.getBits();
        int numPixelComps = this.colorMap.getNumPixelComps();
        GfxColorSpace colorSpace = this.colorMap.getColorSpace();
        if (bits == 1 && numPixelComps == 1) {
            return makeBinaryEncodedImageFromStream(pDFObserver, i, i2, i3, i4, i5, i6);
        }
        if (numPixelComps == 4) {
            if (bits == 1) {
                return makeEncodedImageFromCMYKFlate1Bit(pDFObserver, i, i2, i3, i4, i5, i6);
            }
            return makeEncodedImageFromCMYKFlate(pDFObserver, i, i2, i3, i4, i5, i6);
        }
        if (numPixelComps != 1 && numPixelComps != 3) {
            return makeEncodedImageFromStream(pDFObserver, i, i2, i3, i4, i5, i6);
        }
        if (this.maskColors == null && bits == 8 && ((numPixelComps == 3 && colorSpace.getMode() == 2) || (numPixelComps == 1 && colorSpace.getMode() == 0))) {
            return makePNGImageFromFlate(pDFObserver, i, i2, i3, i4, i5, i6);
        }
        int i22 = (((this.width * numPixelComps) * bits) + 7) / 8;
        int i23 = this.width;
        int i24 = this.height;
        try {
            FastFlateStream fastFlateStream = (FastFlateStream) this.str;
            fastFlateStream.reset();
            Bitmap bitmapCreateBitmap = null;
            int iMax = Math.max(i3, i4);
            if (numPixelComps == 1) {
                int iAbs = 1 << bits;
                if (this.colorMap.getColorSpace() instanceof GfxIndexedColorSpace) {
                    iAbs = Math.abs((int) this.colorMap.decodeRange[0]) + 1;
                }
                int[] iArr = new int[iAbs];
                byte[] bArr = new byte[1];
                for (int i25 = 0; i25 < iAbs; i25++) {
                    bArr[0] = (byte) i25;
                    GfxRGB rgb = this.colorMap.getRGB(bArr);
                    int iColToByte = ((GfxColor.colToByte(rgb.f89r) & MotionEventCompat.ACTION_MASK) << 16) + ((GfxColor.colToByte(rgb.f88g) & MotionEventCompat.ACTION_MASK) << 8) + (GfxColor.colToByte(rgb.f87b) & MotionEventCompat.ACTION_MASK);
                    if (this.maskColors == null) {
                        iArr[i25] = (-16777216) + iColToByte;
                    } else if (i25 < this.maskColors[0] || i25 > this.maskColors[1]) {
                        iArr[i25] = (-16777216) + iColToByte;
                    }
                }
                if (bits == 8 || bits == 4 || bits == 2) {
                    i23 = (this.width + (iMax - 1)) / iMax;
                    i24 = (this.height + (iMax - 1)) / iMax;
                    int[] iArr2 = new int[i23];
                    if (this.maskColors == null) {
                        bitmapCreateBitmap = Bitmap.createBitmap(i23, i24, Bitmap.Config.RGB_565);
                    } else {
                        bitmapCreateBitmap = Bitmap.createBitmap(i23, i24, Bitmap.Config.ARGB_4444);
                    }
                    int i26 = 0;
                    byte[] bArr2 = new byte[i22 + 32];
                    int i27 = iMax - 1;
                    for (int i28 = 0; i28 < this.height; i28++) {
                        fastFlateStream.read(bArr2, 0, i22);
                        if (i28 % iMax == 0) {
                            if (bits == 8) {
                                if (fastFlateStream.predictor == 2) {
                                    int i29 = bArr2[0];
                                    int i30 = 0 + 1;
                                    iArr2[0] = iArr[i29 & MotionEventCompat.ACTION_MASK];
                                    int i31 = i27 + 1;
                                    int i32 = 1;
                                    int i33 = 0 + 1;
                                    while (i32 < i23) {
                                        while (true) {
                                            i15 = i33;
                                            if (i15 > i31) {
                                                break;
                                            }
                                            i33 = i15 + 1;
                                            i29 += bArr2[i15];
                                        }
                                        iArr2[i30] = iArr[(i29 == true ? 1 : 0) & 255];
                                        i31 = i15 + i27;
                                        i32++;
                                        i33 = i15;
                                        i30++;
                                    }
                                } else {
                                    int i34 = 0;
                                    int i35 = 0;
                                    int i36 = 0;
                                    while (i34 < i23) {
                                        iArr2[i36] = iArr[bArr2[i35] & MotionEventCompat.ACTION_MASK];
                                        i34++;
                                        i35 = i35 + 1 + i27;
                                        i36++;
                                    }
                                }
                            } else if (bits == 4) {
                                int i37 = 0;
                                boolean z = true;
                                int i38 = 0;
                                int i39 = 0;
                                int i40 = 0;
                                while (i38 < i23) {
                                    if (z) {
                                        i13 = i39 + 1;
                                        i37 = bArr2[i39];
                                        i12 = i40 + 1;
                                        iArr2[i40] = iArr[(i37 >>> 4) & 15];
                                        z = false;
                                    } else {
                                        i12 = i40 + 1;
                                        iArr2[i40] = iArr[i37 & 15];
                                        z = true;
                                        i13 = i39;
                                    }
                                    int i41 = i27;
                                    i39 = i13;
                                    while (i41 > 0) {
                                        if (z) {
                                            i14 = i39 + 1;
                                            i37 = bArr2[i39];
                                        } else {
                                            i14 = i39;
                                        }
                                        z = !z;
                                        i41--;
                                        i39 = i14;
                                    }
                                    i38++;
                                    i40 = i12;
                                }
                            } else if (bits == 2) {
                                int i42 = 0;
                                int i43 = 0;
                                int i44 = 0;
                                int i45 = 0;
                                int i46 = 0;
                                while (i44 < i23) {
                                    switch (i43) {
                                        case 0:
                                            i10 = i45 + 1;
                                            i42 = bArr2[i45];
                                            i9 = i46 + 1;
                                            iArr2[i46] = iArr[(i42 >>> 6) & 3];
                                            i43++;
                                            break;
                                        case 1:
                                            i9 = i46 + 1;
                                            iArr2[i46] = iArr[(i42 >>> 4) & 3];
                                            i43++;
                                            i10 = i45;
                                            break;
                                        case 2:
                                            i9 = i46 + 1;
                                            iArr2[i46] = iArr[(i42 >>> 2) & 3];
                                            i43++;
                                            i10 = i45;
                                            break;
                                        default:
                                            i9 = i46 + 1;
                                            iArr2[i46] = iArr[i42 & 3];
                                            i43 = 0;
                                            i10 = i45;
                                            break;
                                    }
                                    int i47 = i27;
                                    i45 = i10;
                                    while (i47 > 0) {
                                        if (i43 == 0) {
                                            i11 = i45 + 1;
                                            i42 = bArr2[i45];
                                        } else {
                                            i11 = i45;
                                        }
                                        i43 = (i43 + 1) & 3;
                                        i47--;
                                        i45 = i11;
                                    }
                                    i44++;
                                    i46 = i9;
                                }
                            }
                            bitmapCreateBitmap.setPixels(iArr2, 0, i23, 0, i26, i23, 1);
                            i26++;
                        }
                        if (i28 % 8 == 0) {
                            iUpdateProgress = updateProgress(pDFObserver, i28, this.height, iUpdateProgress, i5, i6);
                            if (pDFObserver != null && pDFObserver.pdfCancelled()) {
                                bitmapCreateBitmap.recycle();
                                bitmapCreateBitmap = null;
                            }
                        }
                    }
                }
            } else if (numPixelComps == 3 && bits == 8) {
                i23 = (this.width + (iMax - 1)) / iMax;
                i24 = (this.height + (iMax - 1)) / iMax;
                int[] iArr3 = new int[i23];
                if (this.maskColors == null) {
                    bitmapCreateBitmap = Bitmap.createBitmap(i23, i24, Bitmap.Config.RGB_565);
                } else {
                    bitmapCreateBitmap = Bitmap.createBitmap(i23, i24, Bitmap.Config.ARGB_4444);
                    i16 = this.maskColors[0];
                    i17 = this.maskColors[1];
                    i18 = this.maskColors[2];
                    i19 = this.maskColors[3];
                    i20 = this.maskColors[4];
                    i21 = this.maskColors[5];
                }
                boolean z2 = false;
                if ((colorSpace instanceof GfxDeviceNColorSpace) && (((GfxDeviceNColorSpace) colorSpace).getAlt() instanceof GfxDeviceCMYKColorSpace)) {
                    z2 = true;
                }
                byte[] bArr3 = new byte[i22];
                int i48 = 0;
                int i49 = numPixelComps * (iMax - 1);
                for (int i50 = 0; i50 < this.height; i50++) {
                    int i51 = 0;
                    Arrays.fill(iArr3, 0);
                    fastFlateStream.read(bArr3, 0, i22);
                    if (i50 % iMax == 0) {
                        int i52 = 0;
                        if (this.maskColors == null) {
                            if (fastFlateStream.predictor < 2) {
                                int i53 = 0;
                                int i54 = 0;
                                int i55 = 0;
                                while (i53 < i23) {
                                    int i56 = i54 + 1;
                                    int i57 = (-16777216) | ((bArr3[i54] << Ascii.DLE) & 16711680);
                                    int i58 = i56 + 1;
                                    int i59 = i57 | ((bArr3[i56] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK);
                                    int i60 = i58 + 1;
                                    int i61 = i59 | (bArr3[i58] & UnsignedBytes.MAX_VALUE);
                                    if (z2) {
                                        i61 ^= ViewCompat.MEASURED_SIZE_MASK;
                                    }
                                    iArr3[i55] = i61;
                                    i53++;
                                    i54 = i60 + i49;
                                    i55++;
                                }
                            } else if (fastFlateStream.predictor == 2) {
                                int i62 = 0;
                                int i63 = 0;
                                int i64 = 0;
                                int i65 = 0;
                                int i66 = 0;
                                int i67 = 0;
                                while (i66 < i23) {
                                    while (true) {
                                        i8 = i52;
                                        if (i8 > i65) {
                                            break;
                                        }
                                        int i68 = i8 + 1;
                                        i62 += bArr3[i8];
                                        int i69 = i68 + 1;
                                        i63 += bArr3[i68];
                                        i52 = i69 + 1;
                                        i64 += bArr3[i69];
                                    }
                                    int i70 = (-16777216) | ((i62 << 16) & 16711680) | ((i63 << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | (i64 & MotionEventCompat.ACTION_MASK);
                                    if (z2) {
                                        i70 ^= ViewCompat.MEASURED_SIZE_MASK;
                                    }
                                    iArr3[i67] = i70;
                                    i65 = i8 + i49;
                                    i66++;
                                    i52 = i8;
                                    i67++;
                                }
                            }
                        } else if (fastFlateStream.predictor < 2) {
                            int i71 = 0;
                            int i72 = 0;
                            int i73 = 0;
                            while (i71 < i23) {
                                int i74 = i72 + 1;
                                int i75 = bArr3[i72] & UnsignedBytes.MAX_VALUE;
                                int i76 = i74 + 1;
                                int i77 = bArr3[i74] & UnsignedBytes.MAX_VALUE;
                                int i78 = i76 + 1;
                                int i79 = bArr3[i76] & UnsignedBytes.MAX_VALUE;
                                int i80 = (-16777216) | ((i75 << 16) & 16711680) | ((i77 << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | (i79 & MotionEventCompat.ACTION_MASK);
                                if (i75 >= i16 && i75 <= i17 && i77 >= i18 && i77 <= i19 && i79 >= i20 && i79 <= i21) {
                                    i80 &= ViewCompat.MEASURED_SIZE_MASK;
                                }
                                iArr3[i73] = i80;
                                i71++;
                                i72 = i78 + i49;
                                i73++;
                            }
                        } else if (fastFlateStream.predictor == 2) {
                            int i81 = 0;
                            int i82 = 0;
                            int i83 = 0;
                            int i84 = 0;
                            int i85 = 0;
                            while (true) {
                                int i86 = i51;
                                if (i85 >= i23) {
                                    break;
                                }
                                while (true) {
                                    i7 = i52;
                                    if (i7 > i84) {
                                        break;
                                    }
                                    int i87 = i7 + 1;
                                    i81 += bArr3[i7];
                                    int i88 = i87 + 1;
                                    i82 += bArr3[i87];
                                    i52 = i88 + 1;
                                    i83 += bArr3[i88];
                                }
                                int i89 = (-16777216) | ((i81 << 16) & 16711680) | ((i82 << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | (i83 & MotionEventCompat.ACTION_MASK);
                                if (i81 >= i16 && i81 <= i17 && i82 >= i18 && i82 <= i19 && i83 >= i20 && i83 <= i21) {
                                    i89 &= ViewCompat.MEASURED_SIZE_MASK;
                                }
                                i51 = i86 + 1;
                                iArr3[i86] = i89;
                                i84 = i7 + i49;
                                i85++;
                                i52 = i7;
                            }
                        }
                    }
                    if (i50 % iMax == 0) {
                        bitmapCreateBitmap.setPixels(iArr3, 0, i23, 0, i48, i23, 1);
                        i48++;
                    }
                    if (i50 % 8 == 0) {
                        iUpdateProgress = updateProgress(pDFObserver, i50, this.height, iUpdateProgress, i5, i6);
                        if (pDFObserver != null && pDFObserver.pdfCancelled()) {
                            bitmapCreateBitmap.recycle();
                            bitmapCreateBitmap = null;
                            break;
                        }
                    }
                }
            }
            fastFlateStream.close();
            if (bitmapCreateBitmap == null) {
                return null;
            }
            return new EncodedImage(bitmapCreateBitmap, Bitmap.CompressFormat.PNG, CMP_QUALITY, i23, i24, (int) Math.ceil(i3 / iMax), Math.max(i4 / iMax, 1), true);
        } catch (IOException e) {
            return null;
        } catch (IllegalArgumentException e2) {
            return null;
        } catch (OutOfMemoryError e3) {
            return null;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public EncodedImage makeEncodedImageFromCMYKFlate(PDFObserver pDFObserver, int i, int i2, int i3, int i4, int i5, int i6) {
        Bitmap bitmapCreateBitmap;
        int i7;
        int i8;
        int i9;
        int i10;
        int i11;
        int i12;
        int i13;
        int i14;
        int i15 = 0;
        int i16 = 0;
        int i17 = 0;
        int i18 = 0;
        int i19 = 0;
        int i20 = 0;
        int i21 = 0;
        int i22 = 0;
        int i23 = 0;
        int i24 = 0;
        int i25 = 0;
        int i26 = 0;
        int iUpdateProgress = 0;
        int bits = this.colorMap.getBits();
        int numPixelComps = this.colorMap.getNumPixelComps();
        FastFlateStream fastFlateStream = (FastFlateStream) this.str;
        int i27 = 8;
        int i28 = fastFlateStream.columns;
        int i29 = (((this.width * numPixelComps) * bits) + 7) / 8;
        int i30 = this.width;
        int i31 = this.height;
        try {
            if (fastFlateStream.predictor >= 10) {
                i27 = fastFlateStream.bitsPerComponent;
            }
            int i32 = ((i28 * i27) + 1) / 2;
            int i33 = ((i28 + 1) / 2) + 1;
            int i34 = i33;
            fastFlateStream.reset();
            int iMax = Math.max(i3, i4);
            int i35 = (this.width + (iMax - 1)) / iMax;
            int i36 = (this.height + (iMax - 1)) / iMax;
            int[] iArr = new int[i35];
            if (this.maskColors == null) {
                bitmapCreateBitmap = Bitmap.createBitmap(i35, i36, Bitmap.Config.RGB_565);
            } else {
                bitmapCreateBitmap = Bitmap.createBitmap(i35, i36, Bitmap.Config.ARGB_4444);
                i19 = this.maskColors[0];
                i20 = this.maskColors[1];
                i21 = this.maskColors[2];
                i22 = this.maskColors[3];
                i23 = this.maskColors[4];
                i24 = this.maskColors[5];
                i25 = this.maskColors[6];
                i26 = this.maskColors[7];
            }
            byte[] bArr = new byte[i29 + 16];
            int i37 = 0;
            int i38 = numPixelComps * (iMax - 1);
            for (int i39 = 0; i39 < this.height; i39++) {
                int i40 = 0;
                Arrays.fill(iArr, 0);
                if (this.maskColors == null) {
                    if (fastFlateStream.predictor < 2) {
                        fastFlateStream.read(bArr, 0, i29);
                        if (i39 % iMax == 0) {
                            int i41 = 0;
                            int i42 = 0;
                            int i43 = 0;
                            while (i41 < i35) {
                                int i44 = i42 + 1;
                                int i45 = bArr[i42] & 255;
                                int i46 = i44 + 1;
                                int i47 = bArr[i44] & 255;
                                int i48 = i46 + 1;
                                int i49 = bArr[i46] & 255;
                                int i50 = i48 + 1;
                                int i51 = bArr[i48] & 255;
                                int i52 = (255 - i45) - i51;
                                int i53 = i52 > 0 ? (-16777216) + (i52 << 16) : -16777216;
                                int i54 = (255 - i47) - i51;
                                if (i54 > 0) {
                                    i53 += i54 << 8;
                                }
                                int i55 = (255 - i49) - i51;
                                if (i55 > 0) {
                                    i53 += i55;
                                }
                                iArr[i43] = i53;
                                i41++;
                                i42 = i50 + i38;
                                i43++;
                            }
                        }
                    } else if (fastFlateStream.predictor == 2) {
                        fastFlateStream.read(bArr, 0, i29);
                        if (i39 % iMax == 0) {
                            int i56 = 0;
                            int i57 = 0;
                            int i58 = 0;
                            int i59 = 0;
                            int i60 = 0;
                            int i61 = 0;
                            int i62 = 0;
                            int i63 = 0;
                            while (i62 < i35) {
                                int i64 = i56;
                                while (i64 <= i61) {
                                    int i65 = i64 + 1;
                                    i57 += bArr[i64];
                                    int i66 = i65 + 1;
                                    i58 += bArr[i65];
                                    int i67 = i66 + 1;
                                    i59 += bArr[i66];
                                    i64 = i67 + 1;
                                    i60 += bArr[i67];
                                }
                                int i68 = i57 & MotionEventCompat.ACTION_MASK;
                                int i69 = i58 & MotionEventCompat.ACTION_MASK;
                                int i70 = i59 & MotionEventCompat.ACTION_MASK;
                                int i71 = i60 & MotionEventCompat.ACTION_MASK;
                                int i72 = (255 - i68) - i71;
                                int i73 = i72 > 0 ? (-16777216) + (i72 << 16) : -16777216;
                                int i74 = (255 - i69) - i71;
                                if (i74 > 0) {
                                    i73 += i74 << 8;
                                }
                                int i75 = (255 - i70) - i71;
                                if (i75 > 0) {
                                    i73 += i75;
                                }
                                iArr[i63] = i73;
                                i61 = i64 + i38;
                                i62++;
                                i56 = i64;
                                i63++;
                            }
                        }
                    } else {
                        int i76 = i29 + 1;
                        if (i27 == 4) {
                            i76 = i29 + 2;
                        } else if (i27 == 1) {
                            i76 = ((((i28 * 4) + 7) / 8) + 1) * 8;
                        }
                        if (i27 != 1 || i28 % 2 != 1) {
                            fastFlateStream.read(bArr, 0, i76);
                            if (i39 % iMax == 0) {
                                int i77 = 0 + 1;
                                int i78 = i32 + 1;
                                int i79 = 0;
                                int i80 = 0;
                                int i81 = 0;
                                int i82 = 0;
                                int i83 = i77;
                                int i84 = 0;
                                int i85 = 0;
                                while (i84 < i35) {
                                    if (i27 == 8) {
                                        int i86 = i77;
                                        while (i86 <= i83) {
                                            int i87 = i86 + 1;
                                            i79 += bArr[i86];
                                            int i88 = i87 + 1;
                                            i80 += bArr[i87];
                                            int i89 = i88 + 1;
                                            i81 += bArr[i88];
                                            i86 = i89 + 1;
                                            i82 += bArr[i89];
                                        }
                                        i77 = i86;
                                    } else if (i27 == 4) {
                                        while (i77 <= i83) {
                                            if (i77 == i78) {
                                                int i90 = i77 + 1;
                                                i78 = i90 + i32;
                                                i82 = 0;
                                                i81 = 0;
                                                i10 = i90;
                                            } else {
                                                i10 = i77;
                                            }
                                            int i91 = i10 + 1;
                                            i79 = i81 + bArr[i10];
                                            int i92 = i91 + 1;
                                            i80 = i82 + bArr[i91];
                                            if (i92 == i78) {
                                                int i93 = i92 + 1;
                                                i78 = i93 + i32;
                                                int i94 = i93 + 1;
                                                i81 = bArr[i93];
                                                i77 = i94 + 1;
                                                i82 = bArr[i94];
                                            } else {
                                                int i95 = i92 + 1;
                                                i81 = i79 + bArr[i92];
                                                i82 = i80 + bArr[i95];
                                                i77 = i95 + 1;
                                            }
                                        }
                                    } else {
                                        int i96 = i77;
                                        while (i96 <= i83) {
                                            if (i96 == i78) {
                                                int i97 = i96 + 1;
                                                i78 = i97 + i32;
                                                i7 = i97 + 1;
                                                i79 = bArr[i97];
                                            } else {
                                                i79 = i82 + bArr[i96];
                                                i7 = i96 + 1;
                                            }
                                            if (i7 == i78) {
                                                int i98 = i7 + 1;
                                                i78 = i98 + i32;
                                                i8 = i98 + 1;
                                                i80 = bArr[i98];
                                            } else {
                                                i80 = i79 + bArr[i7];
                                                i8 = i7 + 1;
                                            }
                                            if (i8 == i78) {
                                                int i99 = i8 + 1;
                                                i78 = i99 + i32;
                                                i9 = i99 + 1;
                                                i81 = bArr[i99];
                                            } else {
                                                i81 = i80 + bArr[i8];
                                                i9 = i8 + 1;
                                            }
                                            if (i9 == i78) {
                                                int i100 = i9 + 1;
                                                i78 = i100 + i32;
                                                i96 = i100 + 1;
                                                i82 = bArr[i100];
                                            } else {
                                                i82 = i81 + bArr[i9];
                                                i96 = i9 + 1;
                                            }
                                        }
                                        i77 = i96;
                                    }
                                    int i101 = (i79 == true ? 1 : 0) & MotionEventCompat.ACTION_MASK;
                                    int i102 = (i80 == true ? 1 : 0) & MotionEventCompat.ACTION_MASK;
                                    int i103 = (i81 == true ? 1 : 0) & MotionEventCompat.ACTION_MASK;
                                    int i104 = (i82 == true ? 1 : 0) & MotionEventCompat.ACTION_MASK;
                                    int i105 = (255 - i101) - i104;
                                    int i106 = i105 > 0 ? (-16777216) + (i105 << 16) : -16777216;
                                    int i107 = (255 - i102) - i104;
                                    if (i107 > 0) {
                                        i106 += i107 << 8;
                                    }
                                    int i108 = (255 - i103) - i104;
                                    if (i108 > 0) {
                                        i106 += i108;
                                    }
                                    iArr[i85] = i106;
                                    i83 = i77 + i38;
                                    i84++;
                                    i85++;
                                }
                            }
                        } else {
                            boolean z = i39 % iMax == 0;
                            int i109 = i34;
                            int i110 = 0;
                            int i111 = 0;
                            while (i110 < i35) {
                                int i112 = i34;
                                while (i112 <= i109) {
                                    if (i112 == i33) {
                                        fastFlateStream.read(bArr, 0, i33);
                                        i109 -= i33 - 1;
                                        i12 = 1 + 1;
                                        i15 = bArr[1];
                                    } else {
                                        i15 = (i18 == true ? 1 : 0) + bArr[i112];
                                        i12 = i112 + 1;
                                    }
                                    if (i12 == i33) {
                                        fastFlateStream.read(bArr, 0, i33);
                                        i109 -= i33 - 1;
                                        i13 = 1 + 1;
                                        i16 = bArr[1];
                                    } else {
                                        i16 = (i15 == true ? 1 : 0) + bArr[i12];
                                        i13 = i12 + 1;
                                    }
                                    if (i13 == i33) {
                                        fastFlateStream.read(bArr, 0, i33);
                                        i109 -= i33 - 1;
                                        i14 = 1 + 1;
                                        i17 = bArr[1];
                                    } else {
                                        i17 = (i16 == true ? 1 : 0) + bArr[i13];
                                        i14 = i13 + 1;
                                    }
                                    if (i14 == i33) {
                                        fastFlateStream.read(bArr, 0, i33);
                                        i109 -= i33 - 1;
                                        i112 = 1 + 1;
                                        i18 = bArr[1];
                                    } else {
                                        i18 = (i17 == true ? 1 : 0) + bArr[i14];
                                        i112 = i14 + 1;
                                    }
                                }
                                if (z) {
                                    int i113 = ((i15 == true ? 1 : 0) == true ? 1 : 0) & MotionEventCompat.ACTION_MASK;
                                    int i114 = ((i16 == true ? 1 : 0) == true ? 1 : 0) & MotionEventCompat.ACTION_MASK;
                                    int i115 = ((i17 == true ? 1 : 0) == true ? 1 : 0) & MotionEventCompat.ACTION_MASK;
                                    int i116 = ((i18 == true ? 1 : 0) == true ? 1 : 0) & MotionEventCompat.ACTION_MASK;
                                    int i117 = (255 - i113) - i116;
                                    int i118 = i117 > 0 ? (-16777216) + (i117 << 16) : -16777216;
                                    int i119 = (255 - i114) - i116;
                                    if (i119 > 0) {
                                        i118 += i119 << 8;
                                    }
                                    int i120 = (255 - i115) - i116;
                                    if (i120 > 0) {
                                        i118 += i120;
                                    }
                                    i11 = i111 + 1;
                                    iArr[i111] = i118;
                                } else {
                                    i11 = i111;
                                }
                                i109 = i112 + i38;
                                i110++;
                                i111 = i11;
                                i34 = i112;
                            }
                        }
                    }
                } else if (fastFlateStream.predictor < 2) {
                    fastFlateStream.read(bArr, 0, i29);
                    if (i39 % iMax == 0) {
                        int i121 = 0;
                        int i122 = 0;
                        int i123 = 0;
                        while (i121 < i35) {
                            int i124 = i122 + 1;
                            int i125 = bArr[i122] & 255;
                            int i126 = i124 + 1;
                            int i127 = bArr[i124] & 255;
                            int i128 = i126 + 1;
                            int i129 = bArr[i126] & 255;
                            int i130 = i128 + 1;
                            int i131 = bArr[i128] & 255;
                            int i132 = (255 - i125) - i131;
                            int i133 = i132 > 0 ? (-16777216) + (i132 << 16) : -16777216;
                            int i134 = (255 - i127) - i131;
                            if (i134 > 0) {
                                i133 += i134 << 8;
                            }
                            int i135 = (255 - i129) - i131;
                            if (i135 > 0) {
                                i133 += i135;
                            }
                            if (i125 >= i19 && i125 <= i20 && i127 >= i21 && i127 <= i22 && i129 >= i23 && i129 <= i24 && i131 >= i25 && i131 <= i26) {
                                i133 &= ViewCompat.MEASURED_SIZE_MASK;
                            }
                            iArr[i123] = i133;
                            i121++;
                            i122 = i130 + i38;
                            i123++;
                        }
                    }
                } else if (fastFlateStream.predictor == 2) {
                    fastFlateStream.read(bArr, 0, i29);
                    if (i39 % iMax == 0) {
                        int i136 = 0;
                        int i137 = 0;
                        int i138 = 0;
                        int i139 = 0;
                        int i140 = 0;
                        int i141 = 0;
                        int i142 = 0;
                        while (true) {
                            int i143 = i40;
                            if (i142 >= i35) {
                                break;
                            }
                            int i144 = i136;
                            while (i144 <= i141) {
                                int i145 = i144 + 1;
                                i137 += bArr[i144];
                                int i146 = i145 + 1;
                                i138 += bArr[i145];
                                int i147 = i146 + 1;
                                i139 += bArr[i146];
                                i144 = i147 + 1;
                                i140 += bArr[i147];
                            }
                            int i148 = i137 & MotionEventCompat.ACTION_MASK;
                            int i149 = i138 & MotionEventCompat.ACTION_MASK;
                            int i150 = i139 & MotionEventCompat.ACTION_MASK;
                            int i151 = i140 & MotionEventCompat.ACTION_MASK;
                            int i152 = (255 - i148) - i151;
                            int i153 = i152 > 0 ? (-16777216) + (i152 << 16) : -16777216;
                            int i154 = (255 - i149) - i151;
                            if (i154 > 0) {
                                i153 += i154 << 8;
                            }
                            int i155 = (255 - i150) - i151;
                            if (i155 > 0) {
                                i153 += i155;
                            }
                            if (i148 >= i19 && i148 <= i20 && i149 >= i21 && i149 <= i22 && i150 >= i23 && i150 <= i24 && i151 >= i25 && i151 <= i26) {
                                i153 &= ViewCompat.MEASURED_SIZE_MASK;
                            }
                            i40 = i143 + 1;
                            iArr[i143] = i153;
                            i141 = i144 + i38;
                            i142++;
                            i136 = i144;
                        }
                    }
                }
                if (i39 % iMax == 0) {
                    bitmapCreateBitmap.setPixels(iArr, 0, i35, 0, i37, i35, 1);
                    i37++;
                }
                if (i39 % 8 == 0) {
                    iUpdateProgress = updateProgress(pDFObserver, i39, this.height, iUpdateProgress, i5, i6);
                    if (pDFObserver != null && pDFObserver.pdfCancelled()) {
                        bitmapCreateBitmap.recycle();
                        bitmapCreateBitmap = null;
                        break;
                    }
                }
            }
            fastFlateStream.close();
            if (bitmapCreateBitmap == null) {
                return null;
            }
            return new EncodedImage(bitmapCreateBitmap, Bitmap.CompressFormat.PNG, CMP_QUALITY, i35, i36, (int) Math.ceil(i3 / iMax), Math.max(i4 / iMax, 1), true);
        } catch (IOException e) {
            return null;
        } catch (IllegalArgumentException e2) {
            return null;
        } catch (OutOfMemoryError e3) {
            return null;
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:142:?, code lost:
    
        return null;
     */
    /* JADX WARN: Code restructure failed: missing block: B:143:?, code lost:
    
        return null;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public com.cerience.reader.render.EncodedImage makeEncodedImageFromCMYKFlate1Bit(com.cerience.reader.render.PDFObserver r47, int r48, int r49, int r50, int r51, int r52, int r53) {
        /*
            Method dump skipped, instruction units count: 517
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.cerience.reader.pdf.EncImageObj.makeEncodedImageFromCMYKFlate1Bit(com.cerience.reader.render.PDFObserver, int, int, int, int, int, int):com.cerience.reader.render.EncodedImage");
    }

    public EncodedImage makeEncodedImageFromJBIG2(PDFObserver pdfObserver, int userWidth, int userHeight, boolean bMasked, int minScaleFactorA, int maxScaleFactorA, int startPercent, int stopPercent) {
        int curProgress = 0;
        int encImgWidth = 0;
        int encImgHeight = 0;
        JBIG2Stream jbig2Stream = (JBIG2Stream) this.str;
        try {
            int horDPI = (this.width * 300) / userWidth;
            int scaleFactor = 2;
            if (horDPI > 320) {
                scaleFactor = 4;
            } else if (horDPI > 210) {
                scaleFactor = 3;
            }
            boolean bDone = false;
            while (!bDone) {
                encImgWidth = (this.width + (scaleFactor - 1)) / scaleFactor;
                encImgHeight = (this.height + (scaleFactor - 1)) / scaleFactor;
                if (scaleFactor < 4 && encImgWidth * encImgHeight > 2500000) {
                    scaleFactor++;
                } else {
                    bDone = true;
                }
            }
            this.minCmpImageScaleFactor = ((this.width + encImgWidth) - 1) / encImgWidth;
            int maskColor = 0;
            if (bMasked) {
                maskColor = (this.maskColors[0] << 16) + (this.maskColors[1] << 8) + this.maskColors[2];
            }
            boolean blackIs1 = false;
            if (this.colorMap != null && (((this.colorMap.getColorSpace() instanceof GfxIndexedColorSpace) || (this.colorMap.getColorSpace() instanceof GfxDeviceGrayColorSpace)) && this.colorMap.getLookup()[0][0] != 0)) {
                blackIs1 = 0 == 0;
            }
            boolean blackIs2 = !blackIs1;
            byte[] grayBuf = new byte[encImgWidth];
            int[] pixelBuf = new int[encImgWidth];
            int[] pixelBufCopy = new int[encImgWidth];
            if (bMasked) {
                Arrays.fill(pixelBufCopy, maskColor);
            } else if (blackIs2) {
                Arrays.fill(pixelBufCopy, -1);
            } else {
                Arrays.fill(pixelBufCopy, -16777216);
            }
            byte[] encImgData = new byte[(encImgWidth * encImgHeight) + 8];
            if (jbig2Stream.readImage(encImgData, 0, this.width, this.height, scaleFactor, pdfObserver, startPercent, stopPercent) == -1) {
                encImgData = null;
            }
            Bitmap bitmap = Bitmap.createBitmap(encImgWidth, encImgHeight, Bitmap.Config.ARGB_4444);
            for (int i = 0; i < encImgHeight; i++) {
                System.arraycopy(encImgData, i * encImgWidth, grayBuf, 0, encImgWidth);
                System.arraycopy(pixelBufCopy, 0, pixelBuf, 0, encImgWidth);
                if (bMasked) {
                    for (int j = 0; j < encImgWidth; j++) {
                        int b = grayBuf[j];
                        if (b != 0) {
                            pixelBuf[j] = pixelBuf[j] | (16777216 * b);
                        }
                    }
                } else if (blackIs2) {
                    for (int j2 = 0; j2 < encImgWidth; j2++) {
                        int b2 = grayBuf[j2];
                        if (b2 != 0) {
                            pixelBuf[j2] = ((b2 & MotionEventCompat.ACTION_MASK) * 65793) ^ (-1);
                        }
                    }
                } else {
                    for (int j3 = 0; j3 < encImgWidth; j3++) {
                        int b3 = grayBuf[j3];
                        if (b3 != 0) {
                            pixelBuf[j3] = ((b3 & MotionEventCompat.ACTION_MASK) * 65793) | (-16777216);
                        }
                    }
                }
                bitmap.setPixels(pixelBuf, 0, encImgWidth, 0, i, encImgWidth, 1);
                if (i % 8 == 0) {
                    curProgress = updateProgress(pdfObserver, i, encImgHeight, curProgress, startPercent, stopPercent);
                    if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                        bitmap.recycle();
                        bitmap = null;
                        break;
                    }
                }
            }
            if (bitmap == null) {
                return null;
            }
            int minScaleFactor = (int) Math.ceil(minScaleFactorA / this.minCmpImageScaleFactor);
            int maxScaleFactor = Math.max(maxScaleFactorA / this.minCmpImageScaleFactor, 1);
            EncodedImage encImg = new EncodedImage(bitmap, Bitmap.CompressFormat.PNG, CMP_QUALITY, encImgWidth, encImgHeight, minScaleFactor, maxScaleFactor, true);
            return encImg;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public EncodedImage makeEncodedImageFromJPX(PDFObserver pdfObserver, int userWidth, int userHeight, int minScaleFactorA, int maxScaleFactorA, int startPercent, int stopPercent) {
        EncodedImage encImg;
        int[] lookup = null;
        int curProgress = 0;
        int i = this.width;
        int i2 = this.height;
        int scaleFactor = maxScaleFactorA;
        if (scaleFactor >= 8) {
            scaleFactor = 8;
        } else if (scaleFactor >= 4) {
            scaleFactor = 4;
        } else if (scaleFactor >= 2) {
            scaleFactor = 2;
        }
        JPXStream jpxStr = (JPXStream) this.str;
        try {
            int bitDepth = this.colorMap.getBits();
            int numPixComps = this.colorMap.getNumPixelComps();
            boolean bIndexed = false;
            if (numPixComps == 1) {
                int lookupSize = 1 << bitDepth;
                if (this.colorMap.getColorSpace() instanceof GfxIndexedColorSpace) {
                    bIndexed = true;
                    lookupSize = Math.abs((int) this.colorMap.decodeRange[0]) + 1;
                }
                lookup = new int[lookupSize];
                byte[] temp = new byte[1];
                for (int i3 = 0; i3 < lookupSize; i3++) {
                    temp[0] = (byte) i3;
                    GfxRGB rgb = this.colorMap.getRGB(temp);
                    int lookupValue = (GfxColor.colToByte(rgb.f89r) & MotionEventCompat.ACTION_MASK) << 16;
                    lookup[i3] = lookupValue + ((GfxColor.colToByte(rgb.f88g) & MotionEventCompat.ACTION_MASK) << 8) + (GfxColor.colToByte(rgb.f87b) & MotionEventCompat.ACTION_MASK);
                }
            }
            if (bIndexed) {
                scaleFactor = 1;
            }
            int scaleFactor2 = jpxStr.reset(scaleFactor, bIndexed, pdfObserver);
            if (bIndexed) {
                scaleFactor2 = minScaleFactorA;
            }
            this.minCmpImageScaleFactor = jpxStr.getMinScaleFactor();
            int encImgWidth = (this.width + (scaleFactor2 - 1)) / scaleFactor2;
            int encImgHeight = (this.height + (scaleFactor2 - 1)) / scaleFactor2;
            int[] bitmapData = new int[this.width];
            Bitmap bitmap = Bitmap.createBitmap(encImgWidth, encImgHeight, Bitmap.Config.RGB_565);
            int lineNumber = 0;
            for (int i4 = 0; i4 < encImgHeight; i4++) {
                if (!jpxStr.readLine(bitmapData, pdfObserver)) {
                    int i5 = lineNumber + 1;
                    bitmap.recycle();
                    bitmap = null;
                    break;
                }
                if (jpxStr.nComps >= 3) {
                    bitmap.setPixels(bitmapData, 0, encImgWidth, 0, i4, encImgWidth, 1);
                } else if (jpxStr.nComps == 1) {
                    if (!bIndexed || scaleFactor2 == 1) {
                        for (int j = 0; j < encImgWidth; j++) {
                            bitmapData[j] = lookup[bitmapData[j] & MotionEventCompat.ACTION_MASK] - 16777216;
                        }
                        bitmap.setPixels(bitmapData, 0, encImgWidth, 0, i4, encImgWidth, 1);
                    } else {
                        int k = 0;
                        for (int j2 = 0; j2 < encImgWidth; j2++) {
                            bitmapData[j2] = lookup[bitmapData[k] & MotionEventCompat.ACTION_MASK] - 16777216;
                            k += scaleFactor2;
                        }
                        bitmap.setPixels(bitmapData, 0, encImgWidth, 0, i4, encImgWidth, 1);
                        for (int j3 = 0; j3 < scaleFactor2 - 1 && lineNumber < this.height; j3++) {
                            if (!jpxStr.readLine(bitmapData, pdfObserver)) {
                                lineNumber++;
                                bitmap.recycle();
                                bitmap = null;
                                break;
                            }
                        }
                    }
                }
                if (i4 % 8 == 0) {
                    curProgress = updateProgress(pdfObserver, i4, encImgHeight, curProgress, startPercent, stopPercent);
                    if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                        bitmap.recycle();
                        bitmap = null;
                        break;
                    }
                }
            }
            jpxStr.close();
            jpxStr = null;
            if (bitmap != null) {
                int minScaleFactor = (int) Math.ceil(minScaleFactorA / scaleFactor2);
                encImg = new EncodedImage(bitmap, Bitmap.CompressFormat.JPEG, CMP_QUALITY, encImgWidth, encImgHeight, minScaleFactor, 1, true);
            } else {
                encImg = null;
            }
        } catch (Error e) {
            if (jpxStr != null) {
                return null;
            }
            return null;
        } catch (Exception e2) {
            if (jpxStr != null) {
                return null;
            }
            return null;
        } finally {
            if (jpxStr != null) {
                jpxStr.close();
            }
        }
    }

    public EncodedImage makeEncodedImageFromStream(PDFObserver pdfObserver, int userWidth, int userHeight, int minScaleFactorA, int maxScaleFactorA, int startPercent, int stopPercent) {
        byte[] pngInBuf;
        int k;
        EncodedImage encImg = null;
        int bitDepth = this.colorMap.getBits();
        int numPixComps = this.colorMap.getNumPixelComps();
        if (bitDepth == 1 && numPixComps == 1) {
            encImg = makeBinaryEncodedImageFromStream(pdfObserver, userWidth, userHeight, minScaleFactorA, maxScaleFactorA, startPercent, stopPercent);
        } else if (!(this.str instanceof FlateStream) || ((FlateStream) this.str).pred == null || ((FlateStream) this.str).pred.getPredictorValue() <= 1) {
            if (numPixComps == 1) {
                encImg = makeOneCompImageFromStream(pdfObserver, userWidth, userHeight, minScaleFactorA, maxScaleFactorA, startPercent, stopPercent);
            } else if (numPixComps == 3) {
                encImg = makeThreeCompImageFromStream(pdfObserver, userWidth, userHeight, minScaleFactorA, maxScaleFactorA, startPercent, stopPercent);
            } else if (numPixComps == 4) {
                encImg = makeFourCompImageFromStream(pdfObserver, userWidth, userHeight, minScaleFactorA, maxScaleFactorA, startPercent, stopPercent);
            }
        } else {
            int curProgress = 0;
            int widthBytes = (((this.width * numPixComps) * bitDepth) + 7) / 8;
            int imgSize = widthBytes * this.height;
            if (imgSize > 6291456) {
                return null;
            }
            try {
                pngInBuf = new byte[imgSize];
                this.str.reset();
                int k2 = 0;
                int i = 0;
                while (i < this.height) {
                    int j = 0;
                    while (true) {
                        k = k2;
                        if (j >= widthBytes) {
                            break;
                        }
                        k2 = k + 1;
                        pngInBuf[k] = (byte) this.str.getChar();
                        j++;
                    }
                    if (i % 8 == 0) {
                        curProgress = updateProgress(pdfObserver, i, this.height, curProgress, startPercent, stopPercent);
                        if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                            pngInBuf = null;
                            break;
                        }
                    }
                    i++;
                    k2 = k;
                }
                this.str.close();
            } catch (IllegalArgumentException e) {
                pngInBuf = null;
            } catch (OutOfMemoryError e2) {
                pngInBuf = null;
            }
            if (pngInBuf != null) {
                try {
                    PNGWriter pngWriter = new PNGWriter(this.width, this.height, bitDepth, numPixComps);
                    ByteArrayOutputStream bos = new ByteArrayOutputStream(1024);
                    byte[] palette = null;
                    if (numPixComps == 1) {
                        int paletteSize = 256;
                        if (bitDepth == 4) {
                            paletteSize = 16;
                        } else if (bitDepth == 1) {
                            paletteSize = 2;
                        }
                        if (this.colorMap.getColorSpace() instanceof GfxIndexedColorSpace) {
                            paletteSize = Math.abs((int) this.colorMap.decodeRange[0]) + 1;
                        }
                        palette = new byte[paletteSize * 3];
                        int k3 = 0;
                        byte[] temp = new byte[1];
                        int i2 = 0;
                        while (true) {
                            int k4 = k3;
                            if (i2 >= paletteSize) {
                                break;
                            }
                            temp[0] = (byte) i2;
                            GfxRGB rgb = this.colorMap.getRGB(temp);
                            int k5 = k4 + 1;
                            palette[k4] = (byte) (GfxColor.colToByte(rgb.f89r) & MotionEventCompat.ACTION_MASK);
                            int k6 = k5 + 1;
                            palette[k5] = (byte) (GfxColor.colToByte(rgb.f88g) & MotionEventCompat.ACTION_MASK);
                            k3 = k6 + 1;
                            palette[k6] = (byte) (GfxColor.colToByte(rgb.f87b) & MotionEventCompat.ACTION_MASK);
                            i2++;
                        }
                    }
                    DataOutputStream dos = new DataOutputStream(bos);
                    pngWriter.writePNG(dos, pngInBuf, pngInBuf.length, false, palette, null, false, false);
                    byte[] encImgData = bos.toByteArray();
                    try {
                        encImg = new EncodedImage(encImgData, this.width, this.height, minScaleFactorA, maxScaleFactorA, false);
                    } catch (IOException e3) {
                        encImg = null;
                    } catch (IllegalArgumentException e4) {
                        encImg = null;
                    } catch (OutOfMemoryError e5) {
                        encImg = null;
                    }
                } catch (IOException e6) {
                } catch (IllegalArgumentException e7) {
                } catch (OutOfMemoryError e8) {
                }
            }
        }
        return encImg;
    }

    public EncodedImage makeBinaryEncodedImageFromStream(PDFObserver pdfObserver, int userWidth, int userHeight, int minScaleFactorA, int maxScaleFactorA, int startPercent, int stopPercent) {
        int xyResRatio;
        int curProgress = 0;
        int widthBytes = (this.width + 7) / 8;
        try {
            if (this.str instanceof JBIG2Stream) {
                ((JBIG2Stream) this.str).reset(pdfObserver);
            } else {
                this.str.reset();
            }
            int horDPI = (this.width * 300) / userWidth;
            int denom = (this.height * 100) / userHeight;
            if (denom > 0) {
                xyResRatio = (((this.width * 100) / userWidth) * 100) / denom;
            } else {
                xyResRatio = 100;
            }
            int horScaleFactor = 2;
            int vertScaleFactor = 2;
            if (horDPI > 320) {
                horScaleFactor = 4;
                vertScaleFactor = 4;
            } else if (horDPI > 210) {
                horScaleFactor = 3;
                vertScaleFactor = 3;
            }
            if (horScaleFactor == 2 && xyResRatio > 150) {
                vertScaleFactor = 1;
            }
            if (horScaleFactor > maxScaleFactorA) {
                horScaleFactor = maxScaleFactorA;
            }
            if (vertScaleFactor > maxScaleFactorA) {
                vertScaleFactor = maxScaleFactorA;
            }
            int encImgWidth = (this.width + (horScaleFactor - 1)) / horScaleFactor;
            int encImgHeight = (this.height + (vertScaleFactor - 1)) / vertScaleFactor;
            this.minCmpImageScaleFactor = ((this.width + encImgWidth) - 1) / encImgWidth;
            int[] imageData = new int[encImgWidth + 7];
            byte endMask = (byte) (MotionEventCompat.ACTION_MASK << ((this.width & 7) == 0 ? 0 : 8 - (this.width & 7)));
            int[] bitmapData = new int[encImgWidth + 7];
            Bitmap bitmap = Bitmap.createBitmap(encImgWidth, encImgHeight, Bitmap.Config.RGB_565);
            boolean blackIs1 = this.colorMap.decodeLow[0] != 0.0d;
            boolean blackAndWhiteImage = true;
            int b0 = 0;
            int g0 = 0;
            int r0 = 0;
            int b1 = MotionEventCompat.ACTION_MASK;
            int g1 = 255;
            int r1 = 255;
            if (this.colorMap.getColorSpace() instanceof GfxIndexedColorSpace) {
                byte[] temp = {0};
                GfxRGB rgb = this.colorMap.getRGB(temp);
                r0 = GfxColor.colToByte(rgb.f89r) & MotionEventCompat.ACTION_MASK;
                g0 = GfxColor.colToByte(rgb.f88g) & MotionEventCompat.ACTION_MASK;
                b0 = GfxColor.colToByte(rgb.f87b) & MotionEventCompat.ACTION_MASK;
                temp[0] = 1;
                GfxRGB rgb2 = this.colorMap.getRGB(temp);
                r1 = GfxColor.colToByte(rgb2.f89r) & MotionEventCompat.ACTION_MASK;
                g1 = GfxColor.colToByte(rgb2.f88g) & MotionEventCompat.ACTION_MASK;
                b1 = GfxColor.colToByte(rgb2.f87b) & MotionEventCompat.ACTION_MASK;
                int c0 = (-16777216) + (r0 << 16) + (g0 << 8) + b0;
                int c1 = (-16777216) + (r1 << 16) + (g1 << 8) + b1;
                if ((c0 != -16777216 || c1 != -1) && (c0 != -1 || c1 != -16777216)) {
                    blackAndWhiteImage = false;
                }
            }
            if (blackAndWhiteImage && (r1 < r0 || g1 < g0 || b1 < b0)) {
                int temp2 = r1;
                r1 = r0;
                r0 = temp2;
                int temp3 = g1;
                g1 = g0;
                g0 = temp3;
                int temp4 = b1;
                b1 = b0;
                b0 = temp4;
            }
            int rDiff = r1 - r0;
            int gDiff = g1 - g0;
            int bDiff = b1 - b0;
            int[] lookup = new int[256];
            if (vertScaleFactor != 1 || horScaleFactor != 2) {
                if (blackAndWhiteImage) {
                    for (int i = 0; i < 252; i++) {
                        int r2 = r0 + (((255 - i) * rDiff) / MotionEventCompat.ACTION_MASK);
                        int g2 = g0 + (((255 - i) * gDiff) / MotionEventCompat.ACTION_MASK);
                        int b2 = b0 + (((255 - i) * bDiff) / MotionEventCompat.ACTION_MASK);
                        lookup[i] = (-16777216) + (r2 << 16) + (g2 << 8) + b2;
                    }
                    int i2 = (-16777216) + (r0 << 16) + (g0 << 8) + b0;
                    lookup[255] = i2;
                    lookup[254] = i2;
                    lookup[253] = i2;
                    lookup[252] = i2;
                } else {
                    for (int i3 = 0; i3 < 252; i3++) {
                        int r3 = r0 + ((rDiff * i3) / MotionEventCompat.ACTION_MASK);
                        int g3 = g0 + ((gDiff * i3) / MotionEventCompat.ACTION_MASK);
                        int b3 = b0 + ((bDiff * i3) / MotionEventCompat.ACTION_MASK);
                        lookup[i3] = (-16777216) + (r3 << 16) + (g3 << 8) + b3;
                    }
                    int i4 = (-16777216) + (r1 << 16) + (g1 << 8) + b1;
                    lookup[255] = i4;
                    lookup[254] = i4;
                    lookup[253] = i4;
                    lookup[252] = i4;
                }
            } else {
                lookup[0] = (-16777216) + (r1 << 16) + (g1 << 8) + b1;
                for (int i5 = 1; i5 < 128; i5++) {
                    int r4 = r0 + ((((127 - i5) * 2) * rDiff) / MotionEventCompat.ACTION_MASK);
                    int g4 = g0 + ((((127 - i5) * 2) * gDiff) / MotionEventCompat.ACTION_MASK);
                    int b4 = b0 + ((((127 - i5) * 2) * bDiff) / MotionEventCompat.ACTION_MASK);
                    lookup[i5] = (-16777216) + (r4 << 16) + (g4 << 8) + b4;
                }
            }
            if (this.str instanceof JBIG2Stream) {
                blackIs1 = !blackIs1;
            }
            byte[] lineBuf = new byte[widthBytes];
            int linesToProcess = this.height;
            if (this.height % vertScaleFactor != 0) {
                linesToProcess += vertScaleFactor - (this.height % vertScaleFactor);
            }
            int encImgRow = 0;
            for (int i6 = 0; i6 < linesToProcess; i6++) {
                if (i6 < this.height) {
                    this.str.read(lineBuf, 0, widthBytes);
                    if (endMask != 0) {
                        if ((lineBuf[widthBytes - 1] & endMask) == 0) {
                            int i7 = widthBytes - 1;
                            lineBuf[i7] = (byte) (lineBuf[i7] & endMask);
                        } else if ((lineBuf[widthBytes - 1] & endMask) == (endMask ^ (-1))) {
                            int i8 = widthBytes - 1;
                            lineBuf[i8] = (byte) (lineBuf[i8] | (endMask ^ (-1)));
                        }
                    }
                }
                int k = 0;
                if (horScaleFactor == 1) {
                    Arrays.fill(bitmapData, -1);
                    if (blackIs1) {
                        for (int j = 0; j < widthBytes; j++) {
                            byte b = lineBuf[j];
                            if (b != 0) {
                                if ((b & UnsignedBytes.MAX_POWER_OF_TWO) != 0) {
                                    bitmapData[k] = -16777216;
                                }
                                if ((b & SignedBytes.MAX_POWER_OF_TWO) != 0) {
                                    bitmapData[k + 1] = -16777216;
                                }
                                if ((b & 32) != 0) {
                                    bitmapData[k + 2] = -16777216;
                                }
                                if ((b & Ascii.DLE) != 0) {
                                    bitmapData[k + 3] = -16777216;
                                }
                                if ((b & 8) != 0) {
                                    bitmapData[k + 4] = -16777216;
                                }
                                if ((b & 4) != 0) {
                                    bitmapData[k + 5] = -16777216;
                                }
                                if ((b & 2) != 0) {
                                    bitmapData[k + 6] = -16777216;
                                }
                                if ((b & 1) != 0) {
                                    bitmapData[k + 7] = -16777216;
                                }
                            }
                            k += 8;
                        }
                    } else {
                        for (int j2 = 0; j2 < widthBytes; j2++) {
                            byte b5 = lineBuf[j2];
                            if (b5 != -1) {
                                if ((b5 & UnsignedBytes.MAX_POWER_OF_TWO) == 0) {
                                    bitmapData[k] = -16777216;
                                }
                                if ((b5 & SignedBytes.MAX_POWER_OF_TWO) == 0) {
                                    bitmapData[k + 1] = -16777216;
                                }
                                if ((b5 & 32) == 0) {
                                    bitmapData[k + 2] = -16777216;
                                }
                                if ((b5 & Ascii.DLE) == 0) {
                                    bitmapData[k + 3] = -16777216;
                                }
                                if ((b5 & 8) == 0) {
                                    bitmapData[k + 4] = -16777216;
                                }
                                if ((b5 & 4) == 0) {
                                    bitmapData[k + 5] = -16777216;
                                }
                                if ((b5 & 2) == 0) {
                                    bitmapData[k + 6] = -16777216;
                                }
                                if ((b5 & 1) == 0) {
                                    bitmapData[k + 7] = -16777216;
                                }
                            }
                            k += 8;
                        }
                    }
                    if (!blackAndWhiteImage) {
                        for (int k2 = 0; k2 < encImgWidth; k2++) {
                            bitmapData[k2] = lookup[bitmapData[k2] & MotionEventCompat.ACTION_MASK];
                        }
                    }
                    bitmap.setPixels(bitmapData, 0, encImgWidth, 0, encImgRow, encImgWidth, 1);
                    encImgRow++;
                } else {
                    if (horScaleFactor == 2) {
                        if (blackIs1) {
                            for (int j3 = 0; j3 < widthBytes; j3++) {
                                byte b6 = lineBuf[j3];
                                if (b6 != 0) {
                                    if ((b6 & UnsignedBytes.MAX_POWER_OF_TWO) != 0) {
                                        imageData[k] = imageData[k] + 64;
                                    }
                                    if ((b6 & SignedBytes.MAX_POWER_OF_TWO) != 0) {
                                        imageData[k] = imageData[k] + 63;
                                    }
                                    int k3 = k + 1;
                                    if ((b6 & 32) != 0) {
                                        imageData[k3] = imageData[k3] + 64;
                                    }
                                    if ((b6 & Ascii.DLE) != 0) {
                                        imageData[k3] = imageData[k3] + 63;
                                    }
                                    int k4 = k3 + 1;
                                    if ((b6 & 8) != 0) {
                                        imageData[k4] = imageData[k4] + 64;
                                    }
                                    if ((b6 & 4) != 0) {
                                        imageData[k4] = imageData[k4] + 63;
                                    }
                                    int k5 = k4 + 1;
                                    if ((b6 & 2) != 0) {
                                        imageData[k5] = imageData[k5] + 64;
                                    }
                                    if ((b6 & 1) != 0) {
                                        imageData[k5] = imageData[k5] + 63;
                                    }
                                    k = k5 + 1;
                                } else {
                                    k += 4;
                                }
                            }
                        } else {
                            for (int j4 = 0; j4 < widthBytes; j4++) {
                                byte b7 = lineBuf[j4];
                                if (b7 != -1) {
                                    if ((b7 & UnsignedBytes.MAX_POWER_OF_TWO) == 0) {
                                        imageData[k] = imageData[k] + 64;
                                    }
                                    if ((b7 & SignedBytes.MAX_POWER_OF_TWO) == 0) {
                                        imageData[k] = imageData[k] + 63;
                                    }
                                    int k6 = k + 1;
                                    if ((b7 & 32) == 0) {
                                        imageData[k6] = imageData[k6] + 64;
                                    }
                                    if ((b7 & Ascii.DLE) == 0) {
                                        imageData[k6] = imageData[k6] + 63;
                                    }
                                    int k7 = k6 + 1;
                                    if ((b7 & 8) == 0) {
                                        imageData[k7] = imageData[k7] + 64;
                                    }
                                    if ((b7 & 4) == 0) {
                                        imageData[k7] = imageData[k7] + 63;
                                    }
                                    int k8 = k7 + 1;
                                    if ((b7 & 2) == 0) {
                                        imageData[k8] = imageData[k8] + 64;
                                    }
                                    if ((b7 & 1) == 0) {
                                        imageData[k8] = imageData[k8] + 63;
                                    }
                                    k = k8 + 1;
                                } else {
                                    k += 4;
                                }
                            }
                        }
                    } else if (horScaleFactor == 3) {
                        int bitPos = 0;
                        if (blackIs1) {
                            for (int j5 = 0; j5 < widthBytes; j5++) {
                                byte b8 = lineBuf[j5];
                                if (b8 != 0) {
                                    if ((b8 & UnsignedBytes.MAX_POWER_OF_TWO) != 0) {
                                        imageData[k] = imageData[k] + 28;
                                    }
                                    if (bitPos == 1) {
                                        k++;
                                    }
                                    if ((b8 & SignedBytes.MAX_POWER_OF_TWO) != 0) {
                                        imageData[k] = imageData[k] + 28;
                                    }
                                    if (bitPos == 2) {
                                        k++;
                                    }
                                    if ((b8 & 32) != 0) {
                                        imageData[k] = imageData[k] + 28;
                                    }
                                    if (bitPos == 0) {
                                        k++;
                                    }
                                    if ((b8 & Ascii.DLE) != 0) {
                                        imageData[k] = imageData[k] + 28;
                                    }
                                    if (bitPos == 1) {
                                        k++;
                                    }
                                    if ((b8 & 8) != 0) {
                                        imageData[k] = imageData[k] + 28;
                                    }
                                    if (bitPos == 2) {
                                        k++;
                                    }
                                    if ((b8 & 4) != 0) {
                                        imageData[k] = imageData[k] + 28;
                                    }
                                    if (bitPos == 0) {
                                        k++;
                                    }
                                    if ((b8 & 2) != 0) {
                                        imageData[k] = imageData[k] + 28;
                                    }
                                    if (bitPos == 1) {
                                        k++;
                                    }
                                    if ((b8 & 1) != 0) {
                                        imageData[k] = imageData[k] + 28;
                                    }
                                    if (bitPos == 2) {
                                        k++;
                                    }
                                } else {
                                    k = bitPos == 0 ? k + 2 : k + 3;
                                }
                                bitPos++;
                                if (bitPos == 3) {
                                    bitPos = 0;
                                }
                            }
                        } else {
                            for (int j6 = 0; j6 < widthBytes; j6++) {
                                byte b9 = lineBuf[j6];
                                if (b9 != -1) {
                                    if ((b9 & UnsignedBytes.MAX_POWER_OF_TWO) == 0) {
                                        imageData[k] = imageData[k] + 28;
                                    }
                                    if (bitPos == 1) {
                                        k++;
                                    }
                                    if ((b9 & SignedBytes.MAX_POWER_OF_TWO) == 0) {
                                        imageData[k] = imageData[k] + 28;
                                    }
                                    if (bitPos == 2) {
                                        k++;
                                    }
                                    if ((b9 & 32) == 0) {
                                        imageData[k] = imageData[k] + 28;
                                    }
                                    if (bitPos == 0) {
                                        k++;
                                    }
                                    if ((b9 & Ascii.DLE) == 0) {
                                        imageData[k] = imageData[k] + 28;
                                    }
                                    if (bitPos == 1) {
                                        k++;
                                    }
                                    if ((b9 & 8) == 0) {
                                        imageData[k] = imageData[k] + 28;
                                    }
                                    if (bitPos == 2) {
                                        k++;
                                    }
                                    if ((b9 & 4) == 0) {
                                        imageData[k] = imageData[k] + 28;
                                    }
                                    if (bitPos == 0) {
                                        k++;
                                    }
                                    if ((b9 & 2) == 0) {
                                        imageData[k] = imageData[k] + 28;
                                    }
                                    if (bitPos == 1) {
                                        k++;
                                    }
                                    if ((b9 & 1) == 0) {
                                        imageData[k] = imageData[k] + 28;
                                    }
                                    if (bitPos == 2) {
                                        k++;
                                    }
                                } else {
                                    k = bitPos == 0 ? k + 2 : k + 3;
                                }
                                bitPos++;
                                if (bitPos == 3) {
                                    bitPos = 0;
                                }
                            }
                        }
                    } else if (horScaleFactor == 4) {
                        if (blackIs1) {
                            for (int j7 = 0; j7 < widthBytes; j7++) {
                                byte b10 = lineBuf[j7];
                                if (b10 != 0) {
                                    if ((b10 & UnsignedBytes.MAX_POWER_OF_TWO) != 0) {
                                        imageData[k] = imageData[k] + 16;
                                    }
                                    if ((b10 & SignedBytes.MAX_POWER_OF_TWO) != 0) {
                                        imageData[k] = imageData[k] + 16;
                                    }
                                    if ((b10 & 32) != 0) {
                                        imageData[k] = imageData[k] + 16;
                                    }
                                    if ((b10 & Ascii.DLE) != 0) {
                                        imageData[k] = imageData[k] + 15;
                                    }
                                    int k9 = k + 1;
                                    if ((b10 & 8) != 0) {
                                        imageData[k9] = imageData[k9] + 16;
                                    }
                                    if ((b10 & 4) != 0) {
                                        imageData[k9] = imageData[k9] + 16;
                                    }
                                    if ((b10 & 2) != 0) {
                                        imageData[k9] = imageData[k9] + 16;
                                    }
                                    if ((b10 & 1) != 0) {
                                        imageData[k9] = imageData[k9] + 15;
                                    }
                                    k = k9 + 1;
                                } else {
                                    k += 2;
                                }
                            }
                        } else {
                            for (int j8 = 0; j8 < widthBytes; j8++) {
                                byte b11 = lineBuf[j8];
                                if (b11 != -1) {
                                    if ((b11 & UnsignedBytes.MAX_POWER_OF_TWO) == 0) {
                                        imageData[k] = imageData[k] + 16;
                                    }
                                    if ((b11 & SignedBytes.MAX_POWER_OF_TWO) == 0) {
                                        imageData[k] = imageData[k] + 16;
                                    }
                                    if ((b11 & 32) == 0) {
                                        imageData[k] = imageData[k] + 16;
                                    }
                                    if ((b11 & Ascii.DLE) == 0) {
                                        imageData[k] = imageData[k] + 15;
                                    }
                                    int k10 = k + 1;
                                    if ((b11 & 8) == 0) {
                                        imageData[k10] = imageData[k10] + 16;
                                    }
                                    if ((b11 & 4) == 0) {
                                        imageData[k10] = imageData[k10] + 16;
                                    }
                                    if ((b11 & 2) == 0) {
                                        imageData[k10] = imageData[k10] + 16;
                                    }
                                    if ((b11 & 1) == 0) {
                                        imageData[k10] = imageData[k10] + 15;
                                    }
                                    k = k10 + 1;
                                } else {
                                    k += 2;
                                }
                            }
                        }
                    }
                    if (i6 % vertScaleFactor == vertScaleFactor - 1) {
                        for (int k11 = 0; k11 < encImgWidth; k11++) {
                            bitmapData[k11] = lookup[imageData[k11]];
                        }
                        bitmap.setPixels(bitmapData, 0, encImgWidth, 0, encImgRow, encImgWidth, 1);
                        encImgRow++;
                        Arrays.fill(imageData, 0);
                    }
                }
                if (i6 % 8 == 0) {
                    curProgress = updateProgress(pdfObserver, i6, this.height, curProgress, startPercent, stopPercent);
                    if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                        bitmap.recycle();
                        bitmap = null;
                        break;
                    }
                }
            }
            this.str.close();
            if (bitmap == null) {
                return null;
            }
            int minScaleFactor = (int) Math.ceil(minScaleFactorA / horScaleFactor);
            int maxScaleFactor = Math.max(maxScaleFactorA / horScaleFactor, 1);
            EncodedImage encImg = new EncodedImage(bitmap, Bitmap.CompressFormat.PNG, CMP_QUALITY, encImgWidth, encImgHeight, minScaleFactor, maxScaleFactor, true);
            return encImg;
        } catch (IOException e) {
            return null;
        } catch (IllegalArgumentException e2) {
            return null;
        } catch (OutOfMemoryError e3) {
            return null;
        }
    }

    public EncodedImage makeOneCompImageFromStream(PDFObserver pdfObserver, int userWidth, int userHeight, int minScaleFactorA, int maxScaleFactorA, int startPercent, int stopPercent) {
        int k;
        int n;
        int n2;
        int k2;
        int n3;
        int n4;
        int curProgress = 0;
        int bitDepth = this.colorMap.getBits();
        int numPixComps = this.colorMap.getNumPixelComps();
        int widthBytes = (((this.width * numPixComps) * bitDepth) + 7) / 8;
        int encImgWidth = this.width;
        int encImgHeight = this.height;
        try {
            this.str.reset();
            Bitmap bitmap = null;
            int scaleFactor = Math.max(minScaleFactorA, maxScaleFactorA);
            int lookupSize = 1 << bitDepth;
            if (this.colorMap.getColorSpace() instanceof GfxIndexedColorSpace) {
                lookupSize = Math.abs((int) this.colorMap.decodeRange[0]) + 1;
            }
            int[] lookup = new int[lookupSize];
            if (bitDepth <= 8) {
                byte[] temp = new byte[1];
                for (int i = 0; i < lookupSize; i++) {
                    temp[0] = (byte) i;
                    GfxRGB rgb = this.colorMap.getRGB(temp);
                    int lookupValue = (GfxColor.colToByte(rgb.f89r) & MotionEventCompat.ACTION_MASK) << 16;
                    lookup[i] = lookupValue + ((GfxColor.colToByte(rgb.f88g) & MotionEventCompat.ACTION_MASK) << 8) + (GfxColor.colToByte(rgb.f87b) & MotionEventCompat.ACTION_MASK);
                }
            } else if (bitDepth == 16) {
                for (int i2 = 0; i2 < lookupSize; i2++) {
                    int temp2 = i2 >> 8;
                    lookup[i2] = (temp2 << 16) + (temp2 << 8) + temp2;
                }
            }
            if (bitDepth == 8 || bitDepth == 16 || bitDepth == 4 || bitDepth == 2) {
                encImgWidth = (this.width + (scaleFactor - 1)) / scaleFactor;
                encImgHeight = (this.height + (scaleFactor - 1)) / scaleFactor;
                int[] bitmapData = new int[encImgWidth];
                bitmap = Bitmap.createBitmap(encImgWidth, encImgHeight, Bitmap.Config.RGB_565);
                int encImgRow = 0;
                byte[] lineBuf = new byte[widthBytes + 1];
                int pixelsToSkip = scaleFactor - 1;
                for (int i3 = 0; i3 < this.height; i3++) {
                    this.str.read(lineBuf, 0, widthBytes);
                    if (i3 % scaleFactor == 0) {
                        if (bitDepth == 8) {
                            int j = 0;
                            int n5 = 0;
                            int k3 = 0;
                            while (j < encImgWidth) {
                                bitmapData[k3] = lookup[lineBuf[n5] & UnsignedBytes.MAX_VALUE] - 16777216;
                                j++;
                                n5 = n5 + 1 + pixelsToSkip;
                                k3++;
                            }
                        } else if (bitDepth == 16) {
                            int j2 = 0;
                            int n6 = 0;
                            int k4 = 0;
                            while (j2 < encImgWidth) {
                                int n7 = n6 + 1;
                                bitmapData[k4] = lookup[((lineBuf[n6] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) + (lineBuf[n7] & UnsignedBytes.MAX_VALUE)] - 16777216;
                                j2++;
                                n6 = n7 + 1 + (pixelsToSkip * 2);
                                k4++;
                            }
                        } else if (bitDepth == 4) {
                            int buf = 0;
                            boolean highByte = true;
                            int j3 = 0;
                            int n8 = 0;
                            int k5 = 0;
                            while (j3 < encImgWidth) {
                                if (highByte) {
                                    n3 = n8 + 1;
                                    buf = lineBuf[n8];
                                    k2 = k5 + 1;
                                    bitmapData[k5] = lookup[(buf >>> 4) & 15] - 16777216;
                                    highByte = false;
                                } else {
                                    k2 = k5 + 1;
                                    bitmapData[k5] = lookup[buf & 15] - 16777216;
                                    highByte = true;
                                    n3 = n8;
                                }
                                int m = pixelsToSkip;
                                n8 = n3;
                                while (m > 0) {
                                    if (highByte) {
                                        n4 = n8 + 1;
                                        buf = lineBuf[n8];
                                    } else {
                                        n4 = n8;
                                    }
                                    highByte = !highByte;
                                    m--;
                                    n8 = n4;
                                }
                                j3++;
                                k5 = k2;
                            }
                        } else if (bitDepth == 2) {
                            int buf2 = 0;
                            int pixNum = 0;
                            int j4 = 0;
                            int n9 = 0;
                            int k6 = 0;
                            while (j4 < encImgWidth) {
                                switch (pixNum) {
                                    case 0:
                                        n = n9 + 1;
                                        buf2 = lineBuf[n9];
                                        k = k6 + 1;
                                        bitmapData[k6] = lookup[(buf2 >>> 6) & 3] - 16777216;
                                        pixNum++;
                                        break;
                                    case 1:
                                        k = k6 + 1;
                                        bitmapData[k6] = lookup[(buf2 >>> 4) & 3] - 16777216;
                                        pixNum++;
                                        n = n9;
                                        break;
                                    case 2:
                                        k = k6 + 1;
                                        bitmapData[k6] = lookup[(buf2 >>> 2) & 3] - 16777216;
                                        pixNum++;
                                        n = n9;
                                        break;
                                    default:
                                        k = k6 + 1;
                                        bitmapData[k6] = lookup[buf2 & 3] - 16777216;
                                        pixNum = 0;
                                        n = n9;
                                        break;
                                }
                                int m2 = pixelsToSkip;
                                n9 = n;
                                while (m2 > 0) {
                                    if (pixNum == 0) {
                                        n2 = n9 + 1;
                                        buf2 = lineBuf[n9];
                                    } else {
                                        n2 = n9;
                                    }
                                    pixNum = (pixNum + 1) & 3;
                                    m2--;
                                    n9 = n2;
                                }
                                j4++;
                                k6 = k;
                            }
                        }
                        bitmap.setPixels(bitmapData, 0, encImgWidth, 0, encImgRow, encImgWidth, 1);
                        encImgRow++;
                    }
                    if (i3 % 8 == 0) {
                        curProgress = updateProgress(pdfObserver, i3, this.height, curProgress, startPercent, stopPercent);
                        if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                            bitmap.recycle();
                            bitmap = null;
                        }
                    }
                }
            }
            this.str.close();
            if (bitmap == null) {
                return null;
            }
            int minScaleFactor = (int) Math.ceil(minScaleFactorA / scaleFactor);
            int maxScaleFactor = Math.max(maxScaleFactorA / scaleFactor, 1);
            EncodedImage encImg = new EncodedImage(bitmap, Bitmap.CompressFormat.PNG, CMP_QUALITY, encImgWidth, encImgHeight, minScaleFactor, maxScaleFactor, true);
            return encImg;
        } catch (IOException e) {
            return null;
        } catch (IllegalArgumentException e2) {
            return null;
        } catch (OutOfMemoryError e3) {
            return null;
        }
    }

    public EncodedImage makeThreeCompImageFromStream(PDFObserver pdfObserver, int userWidth, int userHeight, int minScaleFactorA, int maxScaleFactorA, int startPercent, int stopPercent) {
        Bitmap bitmap;
        int maskColors0 = 0;
        int maskColors1 = 0;
        int maskColors2 = 0;
        int maskColors3 = 0;
        int maskColors4 = 0;
        int maskColors5 = 0;
        int curProgress = 0;
        int bitDepth = this.colorMap.getBits();
        int numPixComps = this.colorMap.getNumPixelComps();
        float rLow = 0.0f;
        float gLow = 0.0f;
        float bLow = 0.0f;
        float rRange = 1.0f;
        float gRange = 1.0f;
        float bRange = 1.0f;
        boolean bDecode = false;
        if (this.bHasSpecialDecode) {
            rLow = (float) this.colorMap.decodeLow[0];
            gLow = (float) this.colorMap.decodeLow[1];
            bLow = (float) this.colorMap.decodeLow[2];
            rRange = (float) this.colorMap.decodeRange[0];
            gRange = (float) this.colorMap.decodeRange[1];
            bRange = (float) this.colorMap.decodeRange[2];
            bDecode = true;
        }
        try {
            this.str.reset();
            int scaleFactor = Math.max(minScaleFactorA, maxScaleFactorA);
            int widthBytes = (((this.width * numPixComps) * bitDepth) + 7) / 8;
            int encImgWidth = (this.width + (scaleFactor - 1)) / scaleFactor;
            int encImgHeight = (this.height + (scaleFactor - 1)) / scaleFactor;
            int[] bitmapData = new int[encImgWidth];
            if (this.maskColors == null) {
                bitmap = Bitmap.createBitmap(encImgWidth, encImgHeight, Bitmap.Config.RGB_565);
            } else {
                bitmap = Bitmap.createBitmap(encImgWidth, encImgHeight, Bitmap.Config.ARGB_4444);
                maskColors0 = this.maskColors[0];
                maskColors1 = this.maskColors[1];
                maskColors2 = this.maskColors[2];
                maskColors3 = this.maskColors[3];
                maskColors4 = this.maskColors[4];
                maskColors5 = this.maskColors[5];
            }
            boolean bInvert = false;
            GfxColorSpace colorSpace = this.colorMap.getColorSpace();
            if ((colorSpace instanceof GfxDeviceNColorSpace) && (((GfxDeviceNColorSpace) colorSpace).getAlt() instanceof GfxDeviceCMYKColorSpace)) {
                bInvert = true;
            }
            byte[] lineBuf = new byte[widthBytes];
            int encImgRow = 0;
            int bytesToSkip = numPixComps * (scaleFactor - 1);
            for (int i = 0; i < this.height; i++) {
                int k = 0;
                Arrays.fill(bitmapData, 0);
                this.str.read(lineBuf, 0, widthBytes);
                if (i % scaleFactor == 0) {
                    int n = 0;
                    if (this.maskColors == null) {
                        if (bDecode) {
                            int j = 0;
                            int n2 = 0;
                            int k2 = 0;
                            while (j < encImgWidth) {
                                int data = -16777216;
                                int n3 = n2 + 1;
                                float out = ((lineBuf[n2] & UnsignedBytes.MAX_VALUE) * rRange) + rLow;
                                if (out > 255.0f) {
                                    data = (-16777216) | 16711680;
                                } else if (out > 0.0f) {
                                    data = (-16777216) | ((((byte) out) << Ascii.DLE) & 16711680);
                                }
                                int n4 = n3 + 1;
                                float out2 = ((lineBuf[n3] & UnsignedBytes.MAX_VALUE) * gRange) + gLow;
                                if (out2 > 255.0f) {
                                    data |= MotionEventCompat.ACTION_POINTER_INDEX_MASK;
                                } else if (out2 > 0.0f) {
                                    data |= (((byte) out2) << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK;
                                }
                                int n5 = n4 + 1;
                                float out3 = ((lineBuf[n4] & UnsignedBytes.MAX_VALUE) * bRange) + bLow;
                                if (out3 > 255.0f) {
                                    data |= MotionEventCompat.ACTION_MASK;
                                } else if (out3 > 0.0f) {
                                    data |= ((byte) out3) & UnsignedBytes.MAX_VALUE;
                                }
                                bitmapData[k2] = data;
                                j++;
                                n2 = n5 + bytesToSkip;
                                k2++;
                            }
                        } else {
                            int j2 = 0;
                            int n6 = 0;
                            int k3 = 0;
                            while (j2 < encImgWidth) {
                                int n7 = n6 + 1;
                                int data2 = (-16777216) | ((lineBuf[n6] << Ascii.DLE) & 16711680);
                                int n8 = n7 + 1;
                                int data3 = data2 | ((lineBuf[n7] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK);
                                int n9 = n8 + 1;
                                int data4 = data3 | (lineBuf[n8] & UnsignedBytes.MAX_VALUE);
                                if (bInvert) {
                                    data4 ^= ViewCompat.MEASURED_SIZE_MASK;
                                }
                                bitmapData[k3] = data4;
                                j2++;
                                n6 = n9 + bytesToSkip;
                                k3++;
                            }
                        }
                    } else {
                        int j3 = 0;
                        while (true) {
                            int n10 = n;
                            int k4 = k;
                            if (j3 >= encImgWidth) {
                                break;
                            }
                            int n11 = n10 + 1;
                            int pR = lineBuf[n10] & UnsignedBytes.MAX_VALUE;
                            int n12 = n11 + 1;
                            int pG = lineBuf[n11] & UnsignedBytes.MAX_VALUE;
                            int n13 = n12 + 1;
                            int pB = lineBuf[n12] & UnsignedBytes.MAX_VALUE;
                            int data5 = (-16777216) | ((pR << 16) & 16711680) | ((pG << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | (pB & MotionEventCompat.ACTION_MASK);
                            if (pR >= maskColors0 && pR <= maskColors1 && pG >= maskColors2 && pG <= maskColors3 && pB >= maskColors4 && pB <= maskColors5) {
                                data5 &= ViewCompat.MEASURED_SIZE_MASK;
                            }
                            k = k4 + 1;
                            bitmapData[k4] = data5;
                            n = n13 + bytesToSkip;
                            j3++;
                        }
                    }
                }
                if (i % scaleFactor == 0) {
                    bitmap.setPixels(bitmapData, 0, encImgWidth, 0, encImgRow, encImgWidth, 1);
                    encImgRow++;
                }
                if (i % 8 == 0) {
                    curProgress = updateProgress(pdfObserver, i, this.height, curProgress, startPercent, stopPercent);
                    if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                        bitmap.recycle();
                        bitmap = null;
                        break;
                    }
                }
            }
            this.str.close();
            if (bitmap == null) {
                return null;
            }
            int minScaleFactor = (int) Math.ceil(minScaleFactorA / scaleFactor);
            int maxScaleFactor = Math.max(maxScaleFactorA / scaleFactor, 1);
            EncodedImage encImg = new EncodedImage(bitmap, Bitmap.CompressFormat.PNG, CMP_QUALITY, encImgWidth, encImgHeight, minScaleFactor, maxScaleFactor, true);
            return encImg;
        } catch (IOException e) {
            return null;
        } catch (IllegalArgumentException e2) {
            return null;
        } catch (OutOfMemoryError e3) {
            return null;
        }
    }

    public EncodedImage makeFourCompImageFromStream(PDFObserver pdfObserver, int userWidth, int userHeight, int minScaleFactorA, int maxScaleFactorA, int startPercent, int stopPercent) {
        Bitmap bitmap;
        int maskColors0 = 0;
        int maskColors1 = 0;
        int maskColors2 = 0;
        int maskColors3 = 0;
        int maskColors4 = 0;
        int maskColors5 = 0;
        int maskColors6 = 0;
        int maskColors7 = 0;
        int curProgress = 0;
        int bitDepth = this.colorMap.getBits();
        int numPixComps = this.colorMap.getNumPixelComps();
        try {
            this.str.reset();
            int scaleFactor = Math.max(minScaleFactorA, maxScaleFactorA);
            int encImgWidth = (this.width + (scaleFactor - 1)) / scaleFactor;
            int encImgHeight = (this.height + (scaleFactor - 1)) / scaleFactor;
            int widthBytes = (((this.width * numPixComps) * bitDepth) + 7) / 8;
            int[] bitmapData = new int[encImgWidth];
            if (this.maskColors == null) {
                bitmap = Bitmap.createBitmap(encImgWidth, encImgHeight, Bitmap.Config.RGB_565);
            } else {
                bitmap = Bitmap.createBitmap(encImgWidth, encImgHeight, Bitmap.Config.ARGB_4444);
                maskColors0 = this.maskColors[0];
                maskColors1 = this.maskColors[1];
                maskColors2 = this.maskColors[2];
                maskColors3 = this.maskColors[3];
                maskColors4 = this.maskColors[4];
                maskColors5 = this.maskColors[5];
                maskColors6 = this.maskColors[6];
                maskColors7 = this.maskColors[7];
            }
            byte[] lineBuf = new byte[widthBytes + 16];
            int encImgRow = 0;
            int bytesToSkip = numPixComps * (scaleFactor - 1);
            for (int i = 0; i < this.height; i++) {
                int k = 0;
                Arrays.fill(bitmapData, 0);
                if (this.maskColors == null) {
                    this.str.read(lineBuf, 0, widthBytes);
                    if (i % scaleFactor == 0) {
                        int j = 0;
                        int n = 0;
                        int k2 = 0;
                        while (j < encImgWidth) {
                            int n2 = n + 1;
                            int pR = lineBuf[n] & UnsignedBytes.MAX_VALUE;
                            int n3 = n2 + 1;
                            int pG = lineBuf[n2] & UnsignedBytes.MAX_VALUE;
                            int n4 = n3 + 1;
                            int pB = lineBuf[n3] & UnsignedBytes.MAX_VALUE;
                            int n5 = n4 + 1;
                            int pK = lineBuf[n4] & UnsignedBytes.MAX_VALUE;
                            int pX = (255 - pR) - pK;
                            int data = pX > 0 ? (-16777216) + (pX << 16) : -16777216;
                            int pX2 = (255 - pG) - pK;
                            if (pX2 > 0) {
                                data += pX2 << 8;
                            }
                            int pX3 = (255 - pB) - pK;
                            if (pX3 > 0) {
                                data += pX3;
                            }
                            bitmapData[k2] = data;
                            j++;
                            n = n5 + bytesToSkip;
                            k2++;
                        }
                    }
                } else {
                    this.str.read(lineBuf, 0, widthBytes);
                    if (i % scaleFactor == 0) {
                        int n6 = 0;
                        int j2 = 0;
                        while (true) {
                            int n7 = n6;
                            int k3 = k;
                            if (j2 >= encImgWidth) {
                                break;
                            }
                            int n8 = n7 + 1;
                            int pR2 = lineBuf[n7] & UnsignedBytes.MAX_VALUE;
                            int n9 = n8 + 1;
                            int pG2 = lineBuf[n8] & UnsignedBytes.MAX_VALUE;
                            int n10 = n9 + 1;
                            int pB2 = lineBuf[n9] & UnsignedBytes.MAX_VALUE;
                            int n11 = n10 + 1;
                            int pK2 = lineBuf[n10] & UnsignedBytes.MAX_VALUE;
                            int pX4 = (255 - pR2) - pK2;
                            int data2 = pX4 > 0 ? (-16777216) + (pX4 << 16) : -16777216;
                            int pX5 = (255 - pG2) - pK2;
                            if (pX5 > 0) {
                                data2 += pX5 << 8;
                            }
                            int pX6 = (255 - pB2) - pK2;
                            if (pX6 > 0) {
                                data2 += pX6;
                            }
                            if (pR2 >= maskColors0 && pR2 <= maskColors1 && pG2 >= maskColors2 && pG2 <= maskColors3 && pB2 >= maskColors4 && pB2 <= maskColors5 && pK2 >= maskColors6 && pK2 <= maskColors7) {
                                data2 &= ViewCompat.MEASURED_SIZE_MASK;
                            }
                            k = k3 + 1;
                            bitmapData[k3] = data2;
                            n6 = n11 + bytesToSkip;
                            j2++;
                        }
                    }
                }
                if (i % scaleFactor == 0) {
                    bitmap.setPixels(bitmapData, 0, encImgWidth, 0, encImgRow, encImgWidth, 1);
                    encImgRow++;
                }
                if (i % 8 == 0) {
                    curProgress = updateProgress(pdfObserver, i, this.height, curProgress, startPercent, stopPercent);
                    if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                        bitmap.recycle();
                        bitmap = null;
                        break;
                    }
                }
            }
            this.str.close();
            if (bitmap == null) {
                return null;
            }
            int minScaleFactor = (int) Math.ceil(minScaleFactorA / scaleFactor);
            int maxScaleFactor = Math.max(maxScaleFactorA / scaleFactor, 1);
            EncodedImage encImg = new EncodedImage(bitmap, Bitmap.CompressFormat.PNG, CMP_QUALITY, encImgWidth, encImgHeight, minScaleFactor, maxScaleFactor, true);
            return encImg;
        } catch (IOException e) {
            return null;
        } catch (IllegalArgumentException e2) {
            return null;
        } catch (OutOfMemoryError e3) {
            return null;
        }
    }

    public EncodedImage makePNGImageFromFlate(PDFObserver pdfObserver, int userWidth, int userHeight, int minScaleFactorA, int maxScaleFactorA, int startPercent, int stopPercent) {
        int n;
        int n2;
        int n3;
        float rLow = 0.0f;
        float gLow = 0.0f;
        float bLow = 0.0f;
        float rRange = 1.0f;
        float gRange = 1.0f;
        float bRange = 1.0f;
        try {
            int numPixComps = this.colorMap.getNumPixelComps();
            if (this.bHasSpecialDecode) {
                rLow = (float) this.colorMap.decodeLow[0];
                gLow = (float) this.colorMap.decodeLow[1];
                bLow = (float) this.colorMap.decodeLow[2];
                rRange = (float) this.colorMap.decodeRange[0];
                gRange = (float) this.colorMap.decodeRange[1];
                bRange = (float) this.colorMap.decodeRange[2];
            }
            FastFlateStream flateStream = (FastFlateStream) this.str;
            flateStream.reset();
            int widthBytes = this.width * numPixComps;
            byte[] lineBuf = new byte[widthBytes + 2];
            ByteArrayOutputStream deflaterbos = new ByteArrayOutputStream(this.str.getBaseStream().getLength() + (this.height * 2));
            DeflaterOutputStream deflaterdos = new DeflaterOutputStream(deflaterbos);
            for (int i = 0; i < this.height; i++) {
                flateStream.read(lineBuf, 1, widthBytes);
                if (this.bHasSpecialDecode) {
                    int j = 0;
                    int n4 = 1;
                    while (j < this.width) {
                        float out = ((lineBuf[n4] & UnsignedBytes.MAX_VALUE) * rRange) + rLow;
                        if (out > 255.0f) {
                            lineBuf[n4] = -1;
                            n = n4 + 1;
                        } else if (out < 0.0f) {
                            lineBuf[n4] = 0;
                            n = n4 + 1;
                        } else {
                            lineBuf[n4] = (byte) (((int) out) & MotionEventCompat.ACTION_MASK);
                            n = n4 + 1;
                        }
                        float out2 = ((lineBuf[n] & UnsignedBytes.MAX_VALUE) * gRange) + gLow;
                        if (out2 > 255.0f) {
                            lineBuf[n] = -1;
                            n2 = n + 1;
                        } else if (out2 < 0.0f) {
                            lineBuf[n] = 0;
                            n2 = n + 1;
                        } else {
                            lineBuf[n] = (byte) (((int) out2) & MotionEventCompat.ACTION_MASK);
                            n2 = n + 1;
                        }
                        float out3 = ((lineBuf[n2] & UnsignedBytes.MAX_VALUE) * bRange) + bLow;
                        if (out3 > 255.0f) {
                            n3 = n2 + 1;
                            lineBuf[n2] = -1;
                        } else if (out3 < 0.0f) {
                            n3 = n2 + 1;
                            lineBuf[n2] = 0;
                        } else {
                            n3 = n2 + 1;
                            lineBuf[n2] = (byte) (((int) out3) & MotionEventCompat.ACTION_MASK);
                        }
                        j++;
                        n4 = n3;
                    }
                }
                deflaterdos.write(lineBuf, 0, widthBytes + 1);
            }
            deflaterdos.finish();
            deflaterdos.close();
            flateStream.close();
            int bitDepth = this.colorMap.getBits();
            byte[] palette = null;
            int paletteSize = 256;
            if (bitDepth == 4) {
                paletteSize = 16;
            } else if (bitDepth == 1) {
                paletteSize = 2;
            }
            if (this.colorMap.getColorSpace() instanceof GfxIndexedColorSpace) {
                paletteSize = Math.abs((int) this.colorMap.decodeRange[0]) + 1;
            }
            if (numPixComps == 1) {
                palette = new byte[paletteSize * 3];
                byte[] temp = new byte[numPixComps];
                int i2 = 0;
                int k = 0;
                while (i2 < paletteSize) {
                    for (int j2 = 0; j2 < numPixComps; j2++) {
                        temp[j2] = (byte) i2;
                    }
                    GfxRGB rgb = this.colorMap.getRGB(temp);
                    int k2 = k + 1;
                    palette[k] = (byte) (GfxColor.colToByte(rgb.f89r) & MotionEventCompat.ACTION_MASK);
                    int k3 = k2 + 1;
                    palette[k2] = (byte) (GfxColor.colToByte(rgb.f88g) & MotionEventCompat.ACTION_MASK);
                    palette[k3] = (byte) (GfxColor.colToByte(rgb.f87b) & MotionEventCompat.ACTION_MASK);
                    i2++;
                    k = k3 + 1;
                }
            }
            byte[] zlibData = deflaterbos.toByteArray();
            PNGWriter pngWriter = new PNGWriter(this.width, this.height, 8, numPixComps);
            ByteArrayOutputStream bos = new ByteArrayOutputStream(zlibData.length + 1024);
            DataOutputStream dos = new DataOutputStream(bos);
            pngWriter.writePNG(dos, zlibData, zlibData.length, true, palette, null, false, false);
            byte[] encImgData = bos.toByteArray();
            if (encImgData == null) {
                return null;
            }
            EncodedImage encImg = new EncodedImage(encImgData, this.width, this.height, minScaleFactorA, maxScaleFactorA, true);
            return encImg;
        } catch (IOException e) {
            return null;
        } catch (OutOfMemoryError e2) {
            return null;
        }
    }

    public static void downsampleBinaryLineToGray(byte[] inputBuf, int inputOffset, int width, byte[] imgData, int imgDataOffset, int horScaleFactor, boolean blackIs1) {
        int widthBytes = (width + 7) / 8;
        int k = imgDataOffset;
        if (horScaleFactor == 2) {
            if (blackIs1) {
                for (int j = 0; j < widthBytes; j++) {
                    byte b = inputBuf[j + inputOffset];
                    if (b != 0) {
                        if ((b & UnsignedBytes.MAX_POWER_OF_TWO) != 0) {
                            imgData[k] = (byte) (imgData[k] + SignedBytes.MAX_POWER_OF_TWO);
                        }
                        if ((b & SignedBytes.MAX_POWER_OF_TWO) != 0) {
                            imgData[k] = (byte) (imgData[k] + 63);
                        }
                        int k2 = k + 1;
                        if ((b & 32) != 0) {
                            imgData[k2] = (byte) (imgData[k2] + SignedBytes.MAX_POWER_OF_TWO);
                        }
                        if ((b & Ascii.DLE) != 0) {
                            imgData[k2] = (byte) (imgData[k2] + 63);
                        }
                        int k3 = k2 + 1;
                        if ((b & 8) != 0) {
                            imgData[k3] = (byte) (imgData[k3] + SignedBytes.MAX_POWER_OF_TWO);
                        }
                        if ((b & 4) != 0) {
                            imgData[k3] = (byte) (imgData[k3] + 63);
                        }
                        int k4 = k3 + 1;
                        if ((b & 2) != 0) {
                            imgData[k4] = (byte) (imgData[k4] + SignedBytes.MAX_POWER_OF_TWO);
                        }
                        if ((b & 1) != 0) {
                            imgData[k4] = (byte) (imgData[k4] + 63);
                        }
                        k = k4 + 1;
                    } else {
                        k += 4;
                    }
                }
                return;
            }
            for (int j2 = 0; j2 < widthBytes; j2++) {
                byte b2 = inputBuf[j2 + inputOffset];
                if (b2 != -1) {
                    if ((b2 & UnsignedBytes.MAX_POWER_OF_TWO) == 0) {
                        imgData[k] = (byte) (imgData[k] + SignedBytes.MAX_POWER_OF_TWO);
                    }
                    if ((b2 & SignedBytes.MAX_POWER_OF_TWO) == 0) {
                        imgData[k] = (byte) (imgData[k] + 63);
                    }
                    int k5 = k + 1;
                    if ((b2 & 32) == 0) {
                        imgData[k5] = (byte) (imgData[k5] + SignedBytes.MAX_POWER_OF_TWO);
                    }
                    if ((b2 & Ascii.DLE) == 0) {
                        imgData[k5] = (byte) (imgData[k5] + 63);
                    }
                    int k6 = k5 + 1;
                    if ((b2 & 8) == 0) {
                        imgData[k6] = (byte) (imgData[k6] + SignedBytes.MAX_POWER_OF_TWO);
                    }
                    if ((b2 & 4) == 0) {
                        imgData[k6] = (byte) (imgData[k6] + 63);
                    }
                    int k7 = k6 + 1;
                    if ((b2 & 2) == 0) {
                        imgData[k7] = (byte) (imgData[k7] + SignedBytes.MAX_POWER_OF_TWO);
                    }
                    if ((b2 & 1) == 0) {
                        imgData[k7] = (byte) (imgData[k7] + 63);
                    }
                    k = k7 + 1;
                } else {
                    k += 4;
                }
            }
            return;
        }
        if (horScaleFactor == 3) {
            int bitPos = 0;
            if (blackIs1) {
                for (int j3 = 0; j3 < widthBytes; j3++) {
                    byte b3 = inputBuf[j3 + inputOffset];
                    if (b3 != 0) {
                        if ((b3 & UnsignedBytes.MAX_POWER_OF_TWO) != 0) {
                            imgData[k] = (byte) (imgData[k] + Ascii.f1124FS);
                        }
                        if (bitPos == 1) {
                            k++;
                        }
                        if ((b3 & SignedBytes.MAX_POWER_OF_TWO) != 0) {
                            imgData[k] = (byte) (imgData[k] + Ascii.f1124FS);
                        }
                        if (bitPos == 2) {
                            k++;
                        }
                        if ((b3 & 32) != 0) {
                            imgData[k] = (byte) (imgData[k] + Ascii.f1124FS);
                        }
                        if (bitPos == 0) {
                            k++;
                        }
                        if ((b3 & Ascii.DLE) != 0) {
                            imgData[k] = (byte) (imgData[k] + Ascii.f1124FS);
                        }
                        if (bitPos == 1) {
                            k++;
                        }
                        if ((b3 & 8) != 0) {
                            imgData[k] = (byte) (imgData[k] + Ascii.f1124FS);
                        }
                        if (bitPos == 2) {
                            k++;
                        }
                        if ((b3 & 4) != 0) {
                            imgData[k] = (byte) (imgData[k] + Ascii.f1124FS);
                        }
                        if (bitPos == 0) {
                            k++;
                        }
                        if ((b3 & 2) != 0) {
                            imgData[k] = (byte) (imgData[k] + Ascii.f1124FS);
                        }
                        if (bitPos == 1) {
                            k++;
                        }
                        if ((b3 & 1) != 0) {
                            imgData[k] = (byte) (imgData[k] + Ascii.f1124FS);
                        }
                        if (bitPos == 2) {
                            k++;
                        }
                    } else {
                        k = bitPos == 0 ? k + 2 : k + 3;
                    }
                    bitPos++;
                    if (bitPos == 3) {
                        bitPos = 0;
                    }
                }
                return;
            }
            for (int j4 = 0; j4 < widthBytes; j4++) {
                byte b4 = inputBuf[j4 + inputOffset];
                if (b4 != -1) {
                    if ((b4 & UnsignedBytes.MAX_POWER_OF_TWO) == 0) {
                        imgData[k] = (byte) (imgData[k] + Ascii.f1124FS);
                    }
                    if (bitPos == 1) {
                        k++;
                    }
                    if ((b4 & SignedBytes.MAX_POWER_OF_TWO) == 0) {
                        imgData[k] = (byte) (imgData[k] + Ascii.f1124FS);
                    }
                    if (bitPos == 2) {
                        k++;
                    }
                    if ((b4 & 32) == 0) {
                        imgData[k] = (byte) (imgData[k] + Ascii.f1124FS);
                    }
                    if (bitPos == 0) {
                        k++;
                    }
                    if ((b4 & Ascii.DLE) == 0) {
                        imgData[k] = (byte) (imgData[k] + Ascii.f1124FS);
                    }
                    if (bitPos == 1) {
                        k++;
                    }
                    if ((b4 & 8) == 0) {
                        imgData[k] = (byte) (imgData[k] + Ascii.f1124FS);
                    }
                    if (bitPos == 2) {
                        k++;
                    }
                    if ((b4 & 4) == 0) {
                        imgData[k] = (byte) (imgData[k] + Ascii.f1124FS);
                    }
                    if (bitPos == 0) {
                        k++;
                    }
                    if ((b4 & 2) == 0) {
                        imgData[k] = (byte) (imgData[k] + Ascii.f1124FS);
                    }
                    if (bitPos == 1) {
                        k++;
                    }
                    if ((b4 & 1) == 0) {
                        imgData[k] = (byte) (imgData[k] + Ascii.f1124FS);
                    }
                    if (bitPos == 2) {
                        k++;
                    }
                } else {
                    k = bitPos == 0 ? k + 2 : k + 3;
                }
                bitPos++;
                if (bitPos == 3) {
                    bitPos = 0;
                }
            }
            return;
        }
        if (horScaleFactor == 4) {
            if (blackIs1) {
                for (int j5 = 0; j5 < widthBytes; j5++) {
                    byte b5 = inputBuf[j5 + inputOffset];
                    if (b5 != 0) {
                        if ((b5 & UnsignedBytes.MAX_POWER_OF_TWO) != 0) {
                            imgData[k] = (byte) (imgData[k] + Ascii.DLE);
                        }
                        if ((b5 & SignedBytes.MAX_POWER_OF_TWO) != 0) {
                            imgData[k] = (byte) (imgData[k] + Ascii.DLE);
                        }
                        if ((b5 & 32) != 0) {
                            imgData[k] = (byte) (imgData[k] + Ascii.DLE);
                        }
                        if ((b5 & Ascii.DLE) != 0) {
                            imgData[k] = (byte) (imgData[k] + Ascii.f1130SI);
                        }
                        int k8 = k + 1;
                        if ((b5 & 8) != 0) {
                            imgData[k8] = (byte) (imgData[k8] + Ascii.DLE);
                        }
                        if ((b5 & 4) != 0) {
                            imgData[k8] = (byte) (imgData[k8] + Ascii.DLE);
                        }
                        if ((b5 & 2) != 0) {
                            imgData[k8] = (byte) (imgData[k8] + Ascii.DLE);
                        }
                        if ((b5 & 1) != 0) {
                            imgData[k8] = (byte) (imgData[k8] + Ascii.f1130SI);
                        }
                        k = k8 + 1;
                    } else {
                        k += 2;
                    }
                }
                return;
            }
            for (int j6 = 0; j6 < widthBytes; j6++) {
                byte b6 = inputBuf[j6 + inputOffset];
                if (b6 != -1) {
                    if ((b6 & UnsignedBytes.MAX_POWER_OF_TWO) == 0) {
                        imgData[k] = (byte) (imgData[k] + Ascii.DLE);
                    }
                    if ((b6 & SignedBytes.MAX_POWER_OF_TWO) == 0) {
                        imgData[k] = (byte) (imgData[k] + Ascii.DLE);
                    }
                    if ((b6 & 32) == 0) {
                        imgData[k] = (byte) (imgData[k] + Ascii.DLE);
                    }
                    if ((b6 & Ascii.DLE) == 0) {
                        imgData[k] = (byte) (imgData[k] + Ascii.f1130SI);
                    }
                    int k9 = k + 1;
                    if ((b6 & 8) == 0) {
                        imgData[k9] = (byte) (imgData[k9] + Ascii.DLE);
                    }
                    if ((b6 & 4) == 0) {
                        imgData[k9] = (byte) (imgData[k9] + Ascii.DLE);
                    }
                    if ((b6 & 2) == 0) {
                        imgData[k9] = (byte) (imgData[k9] + Ascii.DLE);
                    }
                    if ((b6 & 1) == 0) {
                        imgData[k9] = (byte) (imgData[k9] + Ascii.f1130SI);
                    }
                    k = k9 + 1;
                } else {
                    k += 2;
                }
            }
        }
    }

    public static int updateProgress(PDFObserver pdfObserver, int count, int totalCount, int curProgress, int startPercent, int stopPercent) {
        int newProgress;
        if (pdfObserver != null && stopPercent > 0 && (newProgress = ((stopPercent - startPercent) * count) / totalCount) != curProgress) {
            pdfObserver.pdfUpdate(8, startPercent + newProgress);
            return newProgress;
        }
        return curProgress;
    }

    public boolean makeGrayImageFromCCITT(CCITTFaxStream ccittStr, int width, int height, int horScaleFactor, int vertScaleFactor, byte[] outputBuffer, int offset, boolean bInvert, PDFObserver pdfObserver, int startPercent, int stopPercent) {
        boolean bCancelled = false;
        int numberRuns = 0;
        int curProgress = 0;
        ccittStr.reset();
        int startRun = ccittStr.getBlackIs1() ? 0 : 1;
        if (bInvert) {
            startRun = startRun == 0 ? 1 : 0;
        }
        short[] buf = new short[width + 2];
        int encImgWidth = ((horScaleFactor - 1) + width) / horScaleFactor;
        int linesToProcess = height;
        if (height % vertScaleFactor != 0) {
            linesToProcess += vertScaleFactor - (height % vertScaleFactor);
        }
        for (int i = 0; i < linesToProcess; i++) {
            if (i < height) {
                numberRuns = ccittStr.readRunLine(buf);
            }
            int j = startRun;
            if (horScaleFactor == 2) {
                while (j < numberRuns - 1) {
                    short s = buf[j];
                    short s2 = buf[j + 1];
                    for (int k = s; k < s2; k++) {
                        int i2 = (k / 2) + offset;
                        outputBuffer[i2] = (byte) (outputBuffer[i2] + 63);
                    }
                    j += 2;
                }
            } else if (horScaleFactor == 3) {
                while (j < numberRuns - 1) {
                    short s3 = buf[j];
                    short s4 = buf[j + 1];
                    for (int k2 = s3; k2 < s4; k2++) {
                        int i3 = (k2 / 3) + offset;
                        outputBuffer[i3] = (byte) (outputBuffer[i3] + Ascii.f1124FS);
                    }
                    j += 2;
                }
            } else if (horScaleFactor == 4) {
                while (j < numberRuns - 1) {
                    short s5 = buf[j];
                    short s6 = buf[j + 1];
                    for (int k3 = s5; k3 < s6; k3++) {
                        int i4 = (k3 / 4) + offset;
                        outputBuffer[i4] = (byte) (outputBuffer[i4] + Ascii.f1130SI);
                    }
                    j += 2;
                }
            }
            if (i % vertScaleFactor == vertScaleFactor - 1) {
                offset += encImgWidth;
            }
            if (i % 8 == 0) {
                curProgress = updateProgress(pdfObserver, i, height, curProgress, startPercent, stopPercent);
                if (pdfObserver != null && pdfObserver.pdfCancelled()) {
                    bCancelled = true;
                    break;
                }
            }
        }
        this.str.close();
        return bCancelled;
    }

    private static final class CCITTGrayEncoder {
        short[] buf;
        CCITTFaxStream ccittStr;
        int currentLine = 0;
        int encImgHeight;
        int encImgWidth;
        int height;
        int horScaleFactor;
        int startRun;
        int vertScaleFactor;
        int width;

        public CCITTGrayEncoder(CCITTFaxStream ccittStrA, int widthA, int heightA, int userWidthA, int userHeightA, boolean bInvertA) {
            int xyResRatio;
            this.horScaleFactor = 2;
            this.vertScaleFactor = 2;
            this.ccittStr = ccittStrA;
            this.width = widthA;
            this.height = heightA;
            this.buf = new short[this.width + 2];
            this.startRun = this.ccittStr.getBlackIs1() ? 0 : 1;
            if (bInvertA) {
                this.startRun = this.startRun == 0 ? 1 : 0;
            }
            int horDPI = (this.width * 300) / userWidthA;
            int denom = (this.height * 100) / userHeightA;
            if (denom > 0) {
                xyResRatio = (((this.width * 100) / userWidthA) * 100) / denom;
            } else {
                xyResRatio = 100;
            }
            if ((this.width * this.height) / 16 > 4000000) {
                this.horScaleFactor = 8;
                this.vertScaleFactor = 8;
            } else if (horDPI > 440) {
                this.horScaleFactor = 4;
                this.vertScaleFactor = 4;
            } else if (horDPI > 320) {
                this.horScaleFactor = 3;
                this.vertScaleFactor = 3;
            }
            if (this.horScaleFactor == 2 && xyResRatio > 150) {
                this.vertScaleFactor = 1;
            }
            if (userWidthA < 100 && userHeightA < 100 && horDPI < 600) {
                this.vertScaleFactor = 1;
                this.horScaleFactor = 1;
            }
            this.encImgWidth = (this.width + (this.horScaleFactor - 1)) / this.horScaleFactor;
            this.encImgHeight = (this.height + (this.vertScaleFactor - 1)) / this.vertScaleFactor;
        }

        public int getGrayWidth() {
            return this.encImgWidth;
        }

        public int getGrayHeight() {
            return this.encImgHeight;
        }

        public boolean getNextLine(int[] outputBuffer, int offset) {
            boolean bBlankLine = true;
            int numberRuns = 0;
            for (int i = 0; i < this.vertScaleFactor; i++) {
                if (this.currentLine < this.height) {
                    numberRuns = this.ccittStr.readRunLine(this.buf);
                    if (this.startRun < numberRuns - 1) {
                        bBlankLine = false;
                    }
                }
                int j = this.startRun;
                if (this.horScaleFactor == 1) {
                    while (j < numberRuns - 1) {
                        short s = this.buf[j];
                        short s2 = this.buf[j + 1];
                        for (int k = s; k < s2; k++) {
                            outputBuffer[offset + k] = 255;
                        }
                        j += 2;
                    }
                } else if (this.horScaleFactor == 2) {
                    if (this.vertScaleFactor == 1) {
                        while (j < numberRuns - 1) {
                            short s3 = this.buf[j];
                            short s4 = this.buf[j + 1];
                            for (int k2 = s3; k2 < s4; k2++) {
                                int i2 = (k2 / 2) + offset;
                                outputBuffer[i2] = outputBuffer[i2] + TransportMediator.KEYCODE_MEDIA_PAUSE;
                            }
                            j += 2;
                        }
                    } else {
                        while (j < numberRuns - 1) {
                            short s5 = this.buf[j];
                            short s6 = this.buf[j + 1];
                            for (int k3 = s5; k3 < s6; k3++) {
                                int i3 = (k3 / 2) + offset;
                                outputBuffer[i3] = outputBuffer[i3] + 63;
                            }
                            j += 2;
                        }
                    }
                } else if (this.horScaleFactor == 3) {
                    while (j < numberRuns - 1) {
                        short s7 = this.buf[j];
                        short s8 = this.buf[j + 1];
                        for (int k4 = s7; k4 < s8; k4++) {
                            int i4 = (k4 / 3) + offset;
                            outputBuffer[i4] = outputBuffer[i4] + 28;
                        }
                        j += 2;
                    }
                } else if (this.horScaleFactor == 4) {
                    while (j < numberRuns - 1) {
                        short s9 = this.buf[j];
                        short s10 = this.buf[j + 1];
                        for (int k5 = s9; k5 < s10; k5++) {
                            int i5 = (k5 / 4) + offset;
                            outputBuffer[i5] = outputBuffer[i5] + 15;
                        }
                        j += 2;
                    }
                } else if (this.horScaleFactor == 8) {
                    while (j < numberRuns - 1) {
                        short s11 = this.buf[j];
                        short s12 = this.buf[j + 1];
                        if (i < 7) {
                            for (int k6 = s11; k6 < s12; k6++) {
                                int i6 = (k6 / 8) + offset;
                                outputBuffer[i6] = outputBuffer[i6] + 4;
                            }
                        } else {
                            for (int k7 = s11; k7 < s12; k7++) {
                                int i7 = (k7 / 8) + offset;
                                outputBuffer[i7] = outputBuffer[i7] + 3;
                            }
                        }
                        j += 2;
                    }
                }
                this.currentLine++;
            }
            return bBlankLine;
        }
    }
}
