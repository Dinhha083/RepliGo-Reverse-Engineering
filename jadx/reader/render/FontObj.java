package com.cerience.reader.render;

import com.cerience.reader.pdf.GfxFont;
import java.util.zip.CRC32;

/* JADX INFO: loaded from: classes.dex */
public class FontObj {
    public static final int FONTOBJ_BOLD = 1;
    public static final int FONTOBJ_FILL = 16;
    public static final int FONTOBJ_FILL_STROKE = 48;
    public static final int FONTOBJ_FIXED = 8;
    public static final int FONTOBJ_ITALIC = 2;
    public static final int FONTOBJ_SERIF = 4;
    public static final int FONTOBJ_STROKE = 32;
    public boolean bUseSystemFont;
    public int[] baseTransform = new int[6];
    public int color;
    public int fontSize;
    public GfxFont gfxFont;
    public int hashCode;
    public int rotation;
    public int strokeColor;
    public float strokeWidth;
    public int style;

    public FontObj(int fontSizeA, int colorA, boolean bFilledA, boolean bStrokedA, int strokeColorA, float strokeWidthA, int AA, int BA, int CA, int DA, int rotationA, GfxFont gfxFontA, int hashCodeA) {
        this.fontSize = fontSizeA;
        this.color = colorA;
        this.strokeColor = strokeColorA;
        this.strokeWidth = strokeWidthA;
        this.baseTransform[0] = AA;
        this.baseTransform[1] = BA;
        this.baseTransform[2] = CA;
        this.baseTransform[3] = DA;
        this.rotation = rotationA;
        this.gfxFont = gfxFontA;
        this.hashCode = hashCodeA;
        if (this.gfxFont.isBold()) {
            this.style |= 1;
        }
        if (this.gfxFont.isItalic()) {
            this.style |= 2;
        }
        if (this.gfxFont.isSerif()) {
            this.style |= 4;
        }
        if (this.gfxFont.isFixedWidth()) {
            this.style |= 8;
        }
        if (bFilledA) {
            this.style |= 16;
        }
        if (bStrokedA) {
            this.style |= 32;
        }
        if (this.gfxFont.getFontSrc() == 4) {
            this.bUseSystemFont = true;
        }
    }

    public static int makeHashCode(int fontSize, int color, boolean bFilled, boolean bStroked, int strokeColor, float strokeWidth, int A, int B, int C, int D, int rotation, GfxFont gfxFont) {
        CRC32 crcEngine = new CRC32();
        byte[] buf = new byte[32];
        if (gfxFont.isBold()) {
            buf[0] = 1;
        }
        if (gfxFont.isItalic()) {
            buf[1] = 1;
        }
        if (gfxFont.isSerif()) {
            buf[2] = 1;
        }
        if (gfxFont.isFixedWidth()) {
            buf[3] = 1;
        }
        buf[4] = (byte) fontSize;
        buf[5] = (byte) (fontSize >> 8);
        buf[6] = (byte) A;
        buf[7] = (byte) (A >> 8);
        buf[8] = (byte) B;
        buf[9] = (byte) (B >> 8);
        buf[10] = (byte) C;
        buf[11] = (byte) (C >> 8);
        buf[12] = (byte) D;
        buf[13] = (byte) (D >> 8);
        buf[14] = (byte) color;
        buf[15] = (byte) (color >> 8);
        buf[16] = (byte) (color >> 16);
        buf[17] = (byte) (color >> 24);
        buf[18] = (byte) gfxFont.hashCode();
        buf[19] = (byte) (gfxFont.hashCode() >> 8);
        buf[20] = (byte) (gfxFont.hashCode() >> 16);
        buf[21] = (byte) (gfxFont.hashCode() >> 24);
        if (bFilled) {
            buf[22] = 1;
        }
        if (bStroked) {
            buf[23] = 1;
        }
        buf[24] = (byte) strokeColor;
        buf[25] = (byte) (strokeColor >> 8);
        buf[26] = (byte) (strokeColor >> 16);
        buf[27] = (byte) (strokeColor >> 24);
        int temp = (int) (100.0f * strokeWidth);
        buf[28] = (byte) temp;
        buf[29] = (byte) (temp >> 8);
        buf[30] = (byte) (temp >> 16);
        buf[31] = (byte) (temp >> 24);
        crcEngine.update(buf);
        int crc = (int) crcEngine.getValue();
        return crc;
    }

    public void clearGlyphCache() {
        this.gfxFont.clearGlyphCache();
    }

    public int getFontSize() {
        return this.fontSize;
    }
}
