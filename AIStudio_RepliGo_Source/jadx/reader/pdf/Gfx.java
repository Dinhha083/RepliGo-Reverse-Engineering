package com.cerience.reader.pdf;

import android.graphics.Bitmap;
import android.graphics.Path;
import android.support.v4.view.ViewCompat;
import com.cerience.reader.app.Account;
import com.cerience.reader.render.EncodedImage;
import com.cerience.reader.render.ImageObj;
import com.cerience.reader.render.MarkObj;
import com.cerience.reader.render.PathObj;
import com.cerience.reader.render.RenderComps;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.TextObj;
import com.cerience.reader.render.XYRect;
import com.google.android.gms.location.LocationRequest;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Array;
import java.util.Enumeration;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class Gfx {
    public static final int SCALE = 100;
    private static final int TEXTBUFFERSIZE = 1000;
    private static final int axialMaxSplits = 256;
    private static final int clipEO = 2;
    private static final int clipNone = 0;
    private static final int clipNormal = 1;
    private static final int functionMaxDepth = 5;
    private static final int gouraudMaxDepth = 5;
    private static final int maxArgs = 33;
    private static final int patchMaxDepth = 5;
    private static final int radialMaxSplits = 64;
    private static final int resProgAmount = 15;
    private float[] baseMatrix;
    private int clip;
    private boolean fontChanged;
    private int formDepth;
    private GfxFontChar gfxFontChar;
    private char[] glyphBuffer;
    private int ignoreUndef;
    private OutputDev out;
    private Parser parser;
    private GfxResources res;
    private GfxState state;
    private boolean subPage;
    private char[] textBuffer;
    private float[] xPtsBuffer;
    private XRef xref;
    private static final int functionColorDelta = GfxColor.dblToCol(0.015625d);
    private static final int axialColorDelta = GfxColor.dblToCol(0.015625d);
    private static final int radialColorDelta = GfxColor.dblToCol(0.015625d);
    private static final int gouraudColorDelta = GfxColor.dblToCol(0.015625d);
    private static final int patchColorDelta = GfxColor.dblToCol(0.015625d);

    Gfx(XRef xrefA, OutputDev outA, int pageNum, PDFDict resDict, int hDPI, int vDPI, PDFRectangle box, PDFRectangle cropBox, int rotate) {
        this.baseMatrix = new float[6];
        this.textBuffer = new char[1000];
        this.glyphBuffer = new char[1000];
        this.xPtsBuffer = new float[1000];
        this.gfxFontChar = new GfxFontChar();
        this.xref = xrefA;
        this.out = outA;
        this.subPage = false;
        this.res = new GfxResources(this.xref, resDict, null, this.out, 0, 15);
        this.state = new GfxState(hDPI, vDPI, box, rotate, this.out.upsideDown());
        this.fontChanged = false;
        this.clip = 0;
        this.ignoreUndef = 0;
        this.out.startPage(pageNum, this.state);
        this.out.setDefaultCTM(this.state.getfloatCTM());
        int[] tempCTM = this.state.getCTM();
        this.out.updateCTM(this.state, tempCTM[0], tempCTM[1], tempCTM[2], tempCTM[3], tempCTM[4], tempCTM[5]);
        this.out.updateAll(this.state);
        for (int i = 0; i < 6; i++) {
            this.baseMatrix[i] = this.state.getfloatCTM()[i];
        }
        this.formDepth = 0;
        if (cropBox != null) {
            this.state.moveTo(cropBox.f149x1 / 100, cropBox.f151y1 / 100);
            this.state.lineTo(cropBox.f150x2 / 100, cropBox.f151y1 / 100);
            this.state.lineTo(cropBox.f150x2 / 100, cropBox.f152y2 / 100);
            this.state.lineTo(cropBox.f149x1 / 100, cropBox.f152y2 / 100);
            this.state.closePath();
            this.state.clip();
            this.out.clip(this.state);
            this.state.clearPath();
        }
    }

    Gfx(XRef xrefA, OutputDev outA, PDFDict resDict, PDFRectangle box, PDFRectangle cropBox) {
        this.baseMatrix = new float[6];
        this.textBuffer = new char[1000];
        this.glyphBuffer = new char[1000];
        this.xPtsBuffer = new float[1000];
        this.gfxFontChar = new GfxFontChar();
        this.xref = xrefA;
        this.subPage = true;
        this.res = new GfxResources(this.xref, resDict, null, null, 0, 0);
        this.out = outA;
        if (!this.out.cancelled()) {
            this.state = new GfxState(72, 72, box, 0, false);
            this.fontChanged = false;
            this.clip = 0;
            this.ignoreUndef = 0;
            for (int i = 0; i < 6; i++) {
                this.baseMatrix[i] = this.state.getfloatCTM()[i];
            }
            this.formDepth = 0;
            if (cropBox != null) {
                this.state.moveTo(cropBox.f149x1 / 100, cropBox.f151y1 / 100);
                this.state.lineTo(cropBox.f150x2 / 100, cropBox.f151y1 / 100);
                this.state.lineTo(cropBox.f150x2 / 100, cropBox.f152y2 / 100);
                this.state.lineTo(cropBox.f149x1 / 100, cropBox.f152y2 / 100);
                this.state.closePath();
                this.state.clip();
                this.out.clip(this.state);
                this.state.clearPath();
            }
        }
    }

    void display(Object obj) {
        display(obj, true);
    }

    void display(Object obj, boolean topLevel) {
        if (obj instanceof PDFArray) {
            PDFArray array = (PDFArray) obj;
            for (int i = 0; i < array.getLength(); i++) {
                if (!(array.get(i) instanceof PDFStream)) {
                    PDFError.error(-1, "Weird page contents");
                    return;
                }
            }
        } else if (!(obj instanceof PDFStream)) {
            PDFError.error(-1, "Weird page contents");
            return;
        }
        this.parser = new Parser(this.xref, new Lexer(this.xref, obj), false);
        m2go(topLevel);
        this.parser.close();
        this.parser = null;
    }

    void done() {
        while (this.state.hasSaves()) {
            restoreState();
        }
        if (!this.subPage) {
            this.out.endPage();
        }
    }

    /* JADX INFO: renamed from: go */
    private void m2go(boolean topLevel) {
        int size;
        RenderComps renderComps;
        PDFObject[] args = new PDFObject[maxArgs];
        for (int i = 0; i < maxArgs; i++) {
            args[i] = new PDFObject();
        }
        int numArgs = 0;
        this.parser.getObj(args[0]);
        RenderOutputDev renderOut = (RenderOutputDev) this.out;
        CpdfRender pdfRender = renderOut.pdfRender;
        int pageNum = 0;
        int numPages = 0;
        boolean drawWithBitmap = false;
        boolean useBitmapForProgress = false;
        if (pdfRender != null) {
            pageNum = pdfRender.getLoadingPageNum();
            numPages = pdfRender.getCachedNumPages();
            drawWithBitmap = pdfRender.getDrawWithBitmap(pageNum);
            useBitmapForProgress = pdfRender.getUseBitmapForProgress();
        }
        if (topLevel) {
            if (!pdfRender.isFocusPage(pageNum) && drawWithBitmap) {
                renderOut.clearObjs();
                pdfRender.setLoadPageCancelled(pageNum);
                return;
            }
            if (pdfRender.isFocusPage(pageNum) && !drawWithBitmap && !pdfRender.isBitmapCacheEnabled() && (renderComps = pdfRender.getPageBitmapObj().getRenderComps()) != null) {
                renderComps.recycleObjs();
            }
            if (drawWithBitmap || (pdfRender.isFocusPage(pageNum) && !pdfRender.isLoadingTextOnly() && useBitmapForProgress)) {
                pdfRender.getPageBitmapObj().adjustBitmapSize(pageNum, drawWithBitmap ? pdfRender.getPageBitmapSize() : pdfRender.getPreviewBitmapSize(), renderOut.getPageWidth(), renderOut.getPageHeight(), pdfRender.getColorMode());
            }
        }
        int progressCount = 0;
        int prevProgress = 0;
        for (PDFObject pdfObj = args[0]; pdfObj.type != 12; pdfObj = args[numArgs]) {
            if (pdfObj.type == 5) {
                execOp((String) pdfObj.obj, args, numArgs);
                numArgs = 0;
                progressCount++;
                if (progressCount % 20 != 0) {
                    continue;
                } else if (!this.out.cancelled()) {
                    if (topLevel) {
                        int progress = ((this.parser.getProgress() * 85) / 100) + 15;
                        if (progress >= prevProgress + 3) {
                            prevProgress = progress;
                            this.out.updateProgress(6, Math.min(100, progress));
                        }
                        if (numPages > 1 && progressCount > 20000 && progressCount % 100 == 0 && !drawWithBitmap && (size = renderOut.getObjsSize()) > 2000000 && pdfRender != null && !pdfRender.optimizeCache(size)) {
                            renderOut.clearObjs();
                            pdfRender.setLoadPageCancelled(pageNum);
                            return;
                        } else if (renderOut.getObjs().size() - renderOut.getNumObjsRendered() > 50) {
                            this.out.dump();
                        }
                    } else {
                        continue;
                    }
                } else {
                    return;
                }
            } else if (numArgs < maxArgs) {
                numArgs++;
            } else {
                PDFError.error(getPos(), "Too many args in content stream");
            }
            this.parser.getObj(args[numArgs], null, 0, 0, 0, 0);
        }
        if (numArgs > 0) {
            PDFError.error(getPos(), "Leftover args in content stream");
        }
        ((RenderOutputDev) this.out).finalizeLoadingObjs();
        this.out.dump();
        if (pdfRender == null || !pdfRender.isFocusPage(pageNum)) {
            return;
        }
        if (drawWithBitmap || useBitmapForProgress) {
            pdfRender.getPageBitmapObj().setFinished(true);
        }
    }

    private void execOp(String name, PDFObject[] args, int numArgs) {
        int ch = name.charAt(0);
        switch (name.length()) {
            case 1:
                switch (ch) {
                    case 34:
                        opMoveSetShowText(args, numArgs);
                        break;
                    case 39:
                        if (numArgs == 1 && args[0].type == 6) {
                            opMoveShowText(args, numArgs);
                            break;
                        }
                        break;
                    case 66:
                        opFillStroke(args, numArgs);
                        break;
                    case 71:
                        if (numArgs == 1) {
                            if (args[0].type == 1 || args[0].type == 2) {
                                opSetStrokeGray(args, numArgs);
                            }
                        }
                        break;
                    case 74:
                        if (numArgs == 1 && args[0].type == 1) {
                            opSetLineCap(args, numArgs);
                            break;
                        }
                        break;
                    case 75:
                        opSetStrokeCMYKColor(args, numArgs);
                        break;
                    case 77:
                        if (numArgs == 1) {
                            if (args[0].type == 1 || args[0].type == 2) {
                                opSetMiterLimit(args, numArgs);
                            }
                        }
                        break;
                    case 81:
                        opRestore(args, numArgs);
                        break;
                    case 83:
                        opStroke(args, numArgs);
                        break;
                    case 87:
                        opClip(args, numArgs);
                        break;
                    case 98:
                        opCloseFillStroke(args, numArgs);
                        break;
                    case 99:
                        opCurveTo(args, numArgs);
                        break;
                    case 100:
                        if (numArgs == 2 && args[0].type == 7) {
                            if (args[1].type == 1 || args[1].type == 2) {
                                opSetDash(args, numArgs);
                            }
                            break;
                        }
                        break;
                    case LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY /* 102 */:
                        opFill(args, numArgs);
                        break;
                    case 103:
                        if (numArgs == 1) {
                            if (args[0].type == 1 || args[0].type == 2) {
                                opSetFillGray(args, numArgs);
                            }
                        }
                        break;
                    case 104:
                        opClosePath(args, numArgs);
                        break;
                    case LocationRequest.PRIORITY_NO_POWER /* 105 */:
                        if (numArgs == 1) {
                            if (args[0].type == 1 || args[0].type == 2) {
                                opSetFlat(args, numArgs);
                            }
                        }
                        break;
                    case 106:
                        if (numArgs == 1) {
                            if (args[0].type == 1 || args[0].type == 2) {
                                opSetLineJoin(args, numArgs);
                            }
                        }
                        break;
                    case 107:
                        opSetFillCMYKColor(args, numArgs);
                        break;
                    case 108:
                        if (numArgs == 2) {
                            if (args[0].type == 1 || args[0].type == 2) {
                                if (args[1].type == 1 || args[1].type == 2) {
                                    opLineTo(args, numArgs);
                                }
                            }
                        }
                        break;
                    case 109:
                        if (numArgs == 2) {
                            if (args[0].type == 1 || args[0].type == 2) {
                                if (args[1].type == 1 || args[1].type == 2) {
                                    opMoveTo(args, numArgs);
                                }
                            }
                        }
                        break;
                    case 110:
                        opEndPath(args, numArgs);
                        break;
                    case 113:
                        opSave(args, numArgs);
                        break;
                    case 115:
                        opCloseStroke(args, numArgs);
                        break;
                    case 118:
                        opCurveTo1(args, numArgs);
                        break;
                    case 119:
                        if (numArgs == 1) {
                            if (args[0].type == 1 || args[0].type == 2) {
                                opSetLineWidth(args, numArgs);
                            }
                        }
                        break;
                    case 121:
                        opCurveTo2(args, numArgs);
                        break;
                }
                break;
            case 2:
                int ch1 = name.charAt(1);
                switch (ch) {
                    case 66:
                        if (ch1 == 84) {
                            opBeginText(args, numArgs);
                        } else if (ch1 == 42) {
                            opEOFillStroke(args, numArgs);
                        } else if (ch1 == 73) {
                            opBeginImage(args, numArgs);
                        } else if (ch1 == 88) {
                            opBeginIgnoreUndef(args, numArgs);
                        }
                        break;
                    case 67:
                        if (ch1 == 83 && numArgs == 1 && args[0].type == 4) {
                            opSetStrokeColorSpace(args, numArgs);
                            break;
                        }
                        break;
                    case 68:
                        if (ch1 == 111) {
                            if (numArgs == 1 && args[0].type == 4) {
                                opXObject(args, numArgs);
                                break;
                            }
                        } else if (ch1 == 80 && numArgs == 1 && args[0].type == 4) {
                            opMarkPoint(args, numArgs);
                            break;
                        }
                        break;
                    case 69:
                        if (ch1 == 84) {
                            opEndText(args, numArgs);
                        } else if (ch1 == 73) {
                            opEndImage(args, numArgs);
                        } else if (ch1 == 88) {
                            opEndIgnoreUndef(args, numArgs);
                        }
                        break;
                    case 73:
                        if (ch1 == 68) {
                            opImageData(args, numArgs);
                        }
                        break;
                    case 77:
                        if (ch1 == 80) {
                            opMarkPoint(args, numArgs);
                        }
                        break;
                    case 82:
                        if (ch1 == 71) {
                            opSetStrokeRGBColor(args, numArgs);
                        }
                        break;
                    case 83:
                        if (ch1 == 67) {
                            opSetStrokeColor(args, numArgs);
                        }
                        break;
                    case 84:
                        switch (ch1) {
                            case 42:
                                opTextNextLine(args, numArgs);
                                break;
                            case 68:
                                if (numArgs == 2) {
                                    if (args[0].type == 1 || args[0].type == 2) {
                                        if (args[1].type == 1 || args[1].type == 2) {
                                            opTextMoveSet(args, numArgs);
                                        }
                                    }
                                }
                                break;
                            case 74:
                                if (numArgs == 1 && args[0].type == 7) {
                                    opShowSpaceText(args, numArgs);
                                    break;
                                }
                                break;
                            case 76:
                                if (numArgs == 1) {
                                    if (args[0].type == 1 || args[0].type == 2) {
                                        opSetTextLeading(args, numArgs);
                                    }
                                }
                                break;
                            case 99:
                                if (numArgs == 1) {
                                    if (args[0].type == 1 || args[0].type == 2) {
                                        opSetCharSpacing(args, numArgs);
                                    }
                                }
                                break;
                            case 100:
                                if (numArgs == 2) {
                                    if (args[0].type == 1 || args[0].type == 2) {
                                        if (args[1].type == 1 || args[1].type == 2) {
                                            opTextMove(args, numArgs);
                                        }
                                    }
                                }
                                break;
                            case LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY /* 102 */:
                                if (numArgs == 2 && args[0].type == 4) {
                                    if (args[1].type == 1 || args[1].type == 2) {
                                        opSetFont(args, numArgs);
                                    }
                                    break;
                                }
                                break;
                            case 106:
                                if (numArgs == 1 && args[0].type == 6) {
                                    opShowText(args, numArgs);
                                    break;
                                }
                                break;
                            case 109:
                                opSetTextMatrix(args, numArgs);
                                break;
                            case 114:
                                if (numArgs == 1 && args[0].type == 1) {
                                    opSetTextRender(args, numArgs);
                                    break;
                                }
                                break;
                            case 115:
                                if (numArgs == 1) {
                                    if (args[0].type == 1 || args[0].type == 2) {
                                        opSetTextRise(args, numArgs);
                                    }
                                }
                                break;
                            case 119:
                                if (numArgs == 1) {
                                    if (args[0].type == 1 || args[0].type == 2) {
                                        opSetWordSpacing(args, numArgs);
                                    }
                                }
                                break;
                            case 122:
                                if (numArgs == 1) {
                                    if (args[0].type == 1 || args[0].type == 2) {
                                        opSetHorizScaling(args, numArgs);
                                    }
                                }
                                break;
                        }
                        break;
                    case 87:
                        if (ch1 == 42) {
                            opEOClip(args, numArgs);
                        }
                        break;
                    case 98:
                        if (ch1 == 42) {
                            opCloseEOFillStroke(args, numArgs);
                        }
                        break;
                    case 99:
                        if (ch1 == 109) {
                            opConcat(args, numArgs);
                            break;
                        } else if (ch1 == 115 && numArgs == 1 && args[0].type == 4) {
                            opSetFillColorSpace(args, numArgs);
                            break;
                        }
                        break;
                    case 100:
                        if (ch1 == 48) {
                            if (numArgs == 2) {
                                if (args[0].type == 1 || args[0].type == 2) {
                                    if (args[1].type == 1 || args[1].type == 2) {
                                        opSetCharWidth(args, numArgs);
                                    }
                                }
                            }
                        } else if (ch1 == 49) {
                            opSetCacheDevice(args, numArgs);
                        }
                        break;
                    case LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY /* 102 */:
                        if (ch1 == 42) {
                            opEOFill(args, numArgs);
                        }
                        break;
                    case 103:
                        if (ch1 == 115 && numArgs == 1 && args[0].type == 4) {
                            opSetExtGState(args, numArgs);
                            break;
                        }
                        break;
                    case 114:
                        if (ch1 == 101) {
                            opRectangle(args, numArgs);
                            break;
                        } else if (ch1 == 103) {
                            opSetFillRGBColor(args, numArgs);
                            break;
                        } else if (ch1 == 105 && numArgs == 1 && args[0].type == 4) {
                            opSetRenderingIntent(args, numArgs);
                            break;
                        }
                        break;
                    case 115:
                        if (ch1 == 99) {
                            opSetFillColor(args, numArgs);
                            break;
                        } else if (ch1 == 104 && numArgs == 1 && args[0].type == 4) {
                            opShFill(args, numArgs);
                            break;
                        }
                        break;
                }
                break;
            case 3:
                int ch2 = name.charAt(1);
                int ch3 = name.charAt(2);
                switch (ch) {
                    case 66:
                        if (ch2 == 68 && ch3 == 67) {
                            if (numArgs != 1 || args[0].type == 4) {
                            }
                        } else if (ch2 == 77) {
                        }
                        break;
                    case 69:
                        if (ch2 == 77) {
                        }
                        break;
                    case 83:
                        if (ch2 == 67 && ch3 == 78) {
                            opSetStrokeColorN(args, numArgs);
                            break;
                        }
                        break;
                    case 115:
                        if (ch2 == 99 && ch3 == 110) {
                            opSetFillColorN(args, numArgs);
                            break;
                        }
                        break;
                }
                break;
        }
    }

    private int getPos() {
        if (this.parser == null) {
            return -1;
        }
        return this.parser.getPos();
    }

    private void opSave(PDFObject[] args, int numArgs) {
        saveState();
    }

    private void opRestore(PDFObject[] args, int numArgs) {
        restoreState();
    }

    private void opConcat(PDFObject[] args, int numArgs) {
        float a11 = args[0].floatValue();
        float a12 = args[1].floatValue();
        float a21 = args[2].floatValue();
        float a22 = args[3].floatValue();
        float a31 = args[4].floatValue();
        float a32 = args[5].floatValue();
        this.state.concatCTM(a11, a12, a21, a22, a31, a32);
        this.out.updateCTM(this.state, a11, a12, a21, a22, a31, a32);
        this.fontChanged = true;
    }

    private void opSetDash(PDFObject[] args, int numArgs) {
        float[] dash;
        PDFArray a = (PDFArray) args[0].obj;
        int length = a.getLength();
        if (length == 0) {
            dash = null;
        } else {
            dash = new float[length];
            for (int i = 0; i < length; i++) {
                Object obj = a.get(i);
                if (obj instanceof Number) {
                    dash[i] = ((Number) obj).floatValue() * 100.0f;
                } else {
                    dash[i] = 0.0f;
                    PDFError.error(-1, "Bad dash array element");
                }
            }
        }
        this.state.setLineDash(dash, args[1].floatValue() * 100.0f);
        this.out.updateLineDash(this.state);
    }

    private void opSetFlat(PDFObject[] args, int numArgs) {
        this.state.setFlatness(args[0].intValue());
        this.out.updateFlatness(this.state);
    }

    private void opSetLineJoin(PDFObject[] args, int numArgs) {
        this.state.setLineJoin(args[0].intValue());
        this.out.updateLineJoin(this.state);
    }

    private void opSetLineCap(PDFObject[] args, int numArgs) {
        this.state.setLineCap(args[0].intValue());
        this.out.updateLineCap(this.state);
    }

    private void opSetMiterLimit(PDFObject[] args, int numArgs) {
        this.state.setMiterLimit(args[0].floatValue());
        this.out.updateMiterLimit(this.state);
    }

    private void opSetLineWidth(PDFObject[] args, int numArgs) {
        this.state.setLineWidth(args[0].floatNum * 100.0f);
        this.out.updateLineWidth(this.state);
    }

    private void opSetExtGState(PDFObject[] args, int numArgs) {
        boolean alpha;
        Function[] funcs = new Function[4];
        Object obj1 = this.res.lookupGState((String) args[0].obj);
        if (obj1 != null) {
            if (!(obj1 instanceof PDFDict)) {
                PDFError.error(getPos(), "ExtGState '" + ((String) args[0].obj) + "' is wrong type");
                return;
            }
            PDFDict dict = (PDFDict) obj1;
            Object obj2 = dict.lookup("/BM");
            if (obj2 != null) {
                Integer mode = this.state.parseBlendMode(obj2);
                if (mode != null) {
                    this.state.setBlendMode(mode.intValue());
                    this.out.updateBlendMode(this.state);
                } else {
                    PDFError.error(getPos(), "Invalid blend mode in ExtGState");
                }
            }
            Object obj3 = dict.lookup("/ca");
            if (obj3 instanceof Number) {
                this.state.setFillOpacity(((Number) obj3).floatValue());
                this.out.updateFillOpacity(this.state);
            }
            Object obj4 = dict.lookup("/CA");
            if (obj4 instanceof Number) {
                this.state.setStrokeOpacity(((Number) obj4).floatValue());
                this.out.updateStrokeOpacity(this.state);
            }
            Object obj5 = dict.lookup("/LW");
            if (obj5 instanceof Number) {
                this.state.setLineWidth(((Number) obj5).floatValue() * 100.0f);
                this.out.updateLineWidth(this.state);
            }
            Object obj6 = dict.lookup("/LJ");
            if (obj6 instanceof Number) {
                this.state.setLineJoin(((Number) obj6).intValue());
                this.out.updateLineJoin(this.state);
            }
            Object obj7 = dict.lookup("/LC");
            if (obj7 instanceof Number) {
                this.state.setLineCap(((Number) obj7).intValue());
                this.out.updateLineCap(this.state);
            }
            Object obj8 = dict.lookup("/SA");
            if (obj8 instanceof Boolean) {
                this.state.setStrokeAdjust(((Boolean) obj8).booleanValue());
                this.out.updateStrokeAdjust(this.state);
            }
            Object obj9 = dict.lookup("/op");
            boolean haveFillOP = obj9 instanceof Boolean;
            if (haveFillOP) {
                this.state.setFillOverprint(((Boolean) obj9).booleanValue());
                this.out.updateFillOverprint(this.state);
            }
            Object obj10 = dict.lookup("/OP");
            if (obj10 instanceof Boolean) {
                this.state.setStrokeOverprint(((Boolean) obj10).booleanValue());
                this.out.updateStrokeOverprint(this.state);
                if (!haveFillOP) {
                    this.state.setFillOverprint(((Boolean) obj10).booleanValue());
                    this.out.updateFillOverprint(this.state);
                }
            }
            Object obj11 = dict.lookup("/TR2");
            if (obj11 == null) {
                obj11 = dict.lookup("/TR");
            }
            if (obj11 == "/Default" || obj11 == "/Identity") {
                funcs[3] = null;
                funcs[2] = null;
                funcs[1] = null;
                funcs[0] = null;
                this.state.setTransfer(funcs);
                this.out.updateTransfer(this.state);
            } else if ((obj11 instanceof PDFArray) && ((PDFArray) obj11).getLength() == 4) {
                int i = 0;
                while (i < 4) {
                    funcs[i] = Function.parse(((PDFArray) obj11).get(i));
                    if (funcs[i] == null) {
                        break;
                    } else {
                        i++;
                    }
                }
                if (i == 4) {
                    this.state.setTransfer(funcs);
                    this.out.updateTransfer(this.state);
                }
            } else if (((obj11 instanceof String) && ((String) obj11).startsWith(Account.DIR_ROOT)) || (obj11 instanceof PDFDict) || (obj11 instanceof PDFStream)) {
                Function function = Function.parse(obj11);
                funcs[0] = function;
                if (function != null) {
                    funcs[3] = null;
                    funcs[2] = null;
                    funcs[1] = null;
                    this.state.setTransfer(funcs);
                    this.out.updateTransfer(this.state);
                }
            } else if (obj11 != null) {
                PDFError.error(getPos(), "Invalid transfer function in ExtGState");
            }
            Object obj12 = dict.lookup("/SMask");
            if (obj12 != null) {
                if (obj12 == "/None") {
                    this.out.clearSoftMask(this.state);
                    return;
                }
                if (obj12 instanceof PDFDict) {
                    if (((PDFDict) obj12).lookup("/S") == "/Alpha") {
                        alpha = true;
                    } else {
                        alpha = false;
                    }
                    funcs[0] = null;
                    Object obj13 = ((PDFDict) obj12).lookup("/TR");
                    if (obj13 != null) {
                        funcs[0] = Function.parse(obj13);
                        if (funcs[0].getInputSize() != 1 || funcs[0].getOutputSize() != 1) {
                            PDFError.error(getPos(), "Invalid transfer function in soft mask in ExtGState");
                            funcs[0] = null;
                        }
                    }
                    GfxColor backdropColor = new GfxColor();
                    Object obj14 = ((PDFDict) obj12).lookup("/BC");
                    boolean haveBackdropColor = obj14 instanceof PDFArray;
                    if (haveBackdropColor) {
                        for (int i2 = 0; i2 < 32; i2++) {
                            backdropColor.f70c[i2] = 0;
                        }
                        for (int i3 = 0; i3 < ((PDFArray) obj14).getLength() && i3 < 32; i3++) {
                            Object obj15 = ((PDFArray) obj14).get(i3);
                            if (obj15 instanceof Number) {
                                backdropColor.f70c[i3] = GfxColor.dblToCol(((Number) obj15).doubleValue());
                            }
                        }
                    }
                    Object obj16 = ((PDFDict) obj12).lookup("/G");
                    if (obj16 instanceof PDFStream) {
                        Object obj17 = ((PDFStream) obj16).getDict().lookup("/Group");
                        if (obj17 instanceof PDFDict) {
                            GfxColorSpace blendingColorSpace = null;
                            boolean knockout = false;
                            boolean zBooleanValue = false;
                            Object obj18 = ((PDFDict) obj17).lookup("/CS");
                            if (obj18 != null) {
                                blendingColorSpace = GfxColorSpace.parse(obj18);
                            }
                            Object obj19 = ((PDFDict) obj17).lookup("/I");
                            if (obj19 instanceof Boolean) {
                                zBooleanValue = ((Boolean) obj19).booleanValue();
                            }
                            Object obj20 = ((PDFDict) obj17).lookup("/K");
                            if (obj20 instanceof Boolean) {
                                knockout = ((Boolean) obj20).booleanValue();
                            }
                            if (!haveBackdropColor) {
                                if (blendingColorSpace != null) {
                                    backdropColor = blendingColorSpace.getDefaultColor();
                                } else {
                                    for (int i4 = 0; i4 < 32; i4++) {
                                        backdropColor.f70c[i4] = 0;
                                    }
                                }
                            }
                            doSoftMask(obj16, alpha, blendingColorSpace, zBooleanValue, knockout, funcs[0], backdropColor);
                            return;
                        }
                        PDFError.error(getPos(), "Invalid soft mask in ExtGState - missing group");
                        return;
                    }
                    PDFError.error(getPos(), "Invalid soft mask in ExtGState - missing group");
                    return;
                }
                if (obj12 != null) {
                    PDFError.error(getPos(), "Invalid soft mask in ExtGState");
                }
            }
        }
    }

    private void doSoftMask(Object str, boolean alpha, GfxColorSpace blendingColorSpace, boolean isolated, boolean knockout, Function transferFunc, GfxColor backdropColor) {
        float[] m = new float[6];
        float[] bbox = new float[4];
        if (this.formDepth <= 20) {
            PDFDict dict = ((PDFStream) str).getDict();
            Object obj1 = dict.lookup("/FormType");
            if (obj1 != null && (!(obj1 instanceof Integer) || ((Integer) obj1).intValue() != 1)) {
                PDFError.error(getPos(), "Unknown form type");
            }
            Object obj2 = dict.lookup("/BBox");
            if (!(obj2 instanceof PDFArray)) {
                PDFError.error(getPos(), "Bad form bounding box");
                return;
            }
            for (int i = 0; i < 4; i++) {
                Object obj3 = ((PDFArray) obj2).get(i);
                if (obj3 instanceof Number) {
                    bbox[i] = ((Number) obj3).floatValue();
                }
            }
            Object obj4 = dict.lookup("/Matrix");
            if (obj4 instanceof PDFArray) {
                for (int i2 = 0; i2 < 6; i2++) {
                    Object obj5 = ((PDFArray) obj4).get(i2);
                    if (obj5 instanceof Number) {
                        m[i2] = ((Number) obj5).floatValue();
                    }
                }
            } else {
                m[0] = 1.0f;
                m[1] = 0.0f;
                m[2] = 0.0f;
                m[3] = 1.0f;
                m[4] = 0.0f;
                m[5] = 0.0f;
            }
            Object obj6 = dict.lookup("/Resources");
            PDFDict resDict = obj6 instanceof PDFDict ? (PDFDict) obj6 : null;
            this.formDepth++;
            doForm1((PDFStream) str, resDict, m, bbox, true, true, blendingColorSpace, isolated, knockout, alpha, transferFunc, backdropColor);
            this.formDepth--;
        }
    }

    private void opSetRenderingIntent(PDFObject[] args, int numArgs) {
    }

    private void opSetFillGray(PDFObject[] args, int numArgs) {
        this.state.setFillPattern(null);
        this.state.setFillColorSpace(new GfxDeviceGrayColorSpace());
        this.out.updateFillColorSpace(this.state);
        GfxColor color = new GfxColor();
        color.f70c[0] = GfxColor.dblToCol(args[0].doubleValue());
        this.state.setFillColor(color);
        this.out.updateFillColor(this.state);
    }

    private void opSetStrokeGray(PDFObject[] args, int numArgs) {
        this.state.setStrokePattern(null);
        this.state.setStrokeColorSpace(new GfxDeviceGrayColorSpace());
        this.out.updateStrokeColorSpace(this.state);
        GfxColor color = new GfxColor();
        color.f70c[0] = GfxColor.dblToCol(args[0].doubleValue());
        this.state.setStrokeColor(color);
        this.out.updateStrokeColor(this.state);
    }

    private void opSetFillCMYKColor(PDFObject[] args, int numArgs) {
        this.state.setFillPattern(null);
        this.state.setFillColorSpace(new GfxDeviceCMYKColorSpace());
        this.out.updateFillColorSpace(this.state);
        GfxColor color = new GfxColor();
        for (int i = 0; i < 4; i++) {
            color.f70c[i] = GfxColor.dblToCol(args[i].doubleValue());
        }
        this.state.setFillColor(color);
        this.out.updateFillColor(this.state);
    }

    private void opSetStrokeCMYKColor(PDFObject[] args, int numArgs) {
        this.state.setStrokePattern(null);
        this.state.setStrokeColorSpace(new GfxDeviceCMYKColorSpace());
        this.out.updateStrokeColorSpace(this.state);
        GfxColor color = new GfxColor();
        for (int i = 0; i < 4; i++) {
            color.f70c[i] = GfxColor.dblToCol(args[i].doubleValue());
        }
        this.state.setStrokeColor(color);
        this.out.updateStrokeColor(this.state);
    }

    private void opSetFillRGBColor(PDFObject[] args, int numArgs) {
        this.state.setFillPattern(null);
        this.state.setFillColorSpace(new GfxDeviceRGBColorSpace());
        this.out.updateFillColorSpace(this.state);
        GfxColor color = new GfxColor();
        for (int i = 0; i < 3; i++) {
            color.f70c[i] = GfxColor.dblToCol(args[i].doubleValue());
        }
        this.state.setFillColor(color);
        this.out.updateFillColor(this.state);
    }

    private void opSetStrokeRGBColor(PDFObject[] args, int numArgs) {
        this.state.setStrokePattern(null);
        this.state.setStrokeColorSpace(new GfxDeviceRGBColorSpace());
        this.out.updateStrokeColorSpace(this.state);
        GfxColor color = new GfxColor();
        for (int i = 0; i < 3; i++) {
            color.f70c[i] = GfxColor.dblToCol(args[i].doubleValue());
        }
        this.state.setStrokeColor(color);
        this.out.updateStrokeColor(this.state);
    }

    private void opSetFillColorSpace(PDFObject[] args, int numArgs) {
        GfxColorSpace colorSpace;
        this.state.setFillPattern(null);
        Object obj = this.res.lookupColorSpaceNF((String) args[0].obj);
        if (obj == null) {
            colorSpace = this.res.getColorSpaceViaNameCache(args[0].obj);
        } else if (obj instanceof PDFRef) {
            colorSpace = this.res.getColorSpaceViaRefCache((PDFRef) obj);
        } else {
            colorSpace = GfxColorSpace.parse(obj);
        }
        if (colorSpace != null) {
            this.state.setFillColorSpace(colorSpace);
            this.out.updateFillColorSpace(this.state);
            GfxColor color = colorSpace.getDefaultColor();
            this.state.setFillColor(color);
            this.out.updateFillColor(this.state);
            return;
        }
        PDFError.error(getPos(), "Bad color space (fill)");
    }

    private void opSetStrokeColorSpace(PDFObject[] args, int numArgs) {
        GfxColorSpace colorSpace;
        this.state.setStrokePattern(null);
        Object obj = this.res.lookupColorSpaceNF((String) args[0].obj);
        if (obj == null) {
            colorSpace = this.res.getColorSpaceViaNameCache(args[0].obj);
        } else if (obj instanceof PDFRef) {
            colorSpace = this.res.getColorSpaceViaRefCache((PDFRef) obj);
        } else {
            colorSpace = GfxColorSpace.parse(obj);
        }
        if (colorSpace != null) {
            this.state.setStrokeColorSpace(colorSpace);
            this.out.updateStrokeColorSpace(this.state);
            GfxColor color = colorSpace.getDefaultColor();
            this.state.setStrokeColor(color);
            this.out.updateStrokeColor(this.state);
            return;
        }
        PDFError.error(getPos(), "Bad color space (fill)");
    }

    private void opSetFillColor(PDFObject[] args, int numArgs) {
        if (numArgs != this.state.getFillColorSpace().getNComps()) {
            PDFError.error(getPos(), "Incorrect number of arguments in 'sc' command");
            return;
        }
        this.state.setFillPattern(null);
        GfxColor color = new GfxColor();
        for (int i = 0; i < numArgs; i++) {
            color.f70c[i] = GfxColor.dblToCol(args[i].doubleValue());
        }
        this.state.setFillColor(color);
        this.out.updateFillColor(this.state);
    }

    private void opSetStrokeColor(PDFObject[] args, int numArgs) {
        if (numArgs != this.state.getStrokeColorSpace().getNComps()) {
            PDFError.error(getPos(), "Incorrect number of arguments in 'SC' command");
            return;
        }
        this.state.setStrokePattern(null);
        GfxColor color = new GfxColor();
        for (int i = 0; i < numArgs; i++) {
            color.f70c[i] = GfxColor.dblToCol(args[i].doubleValue());
        }
        this.state.setStrokeColor(color);
        this.out.updateStrokeColor(this.state);
    }

    private void opSetFillColorN(PDFObject[] args, int numArgs) {
        GfxPattern pattern;
        GfxColor color = new GfxColor();
        if (this.state.getFillColorSpace().getMode() == 10) {
            if (numArgs > 1) {
                if (((GfxPatternColorSpace) this.state.getFillColorSpace()).getUnder() == null || numArgs - 1 != ((GfxPatternColorSpace) this.state.getFillColorSpace()).getUnder().getNComps()) {
                    PDFError.error(getPos(), "Incorrect number of arguments in 'scn' command");
                    return;
                }
                for (int i = 0; i < numArgs - 1 && i < 32; i++) {
                    if (args[i].isNumber()) {
                        color.f70c[i] = GfxColor.dblToCol(args[i].doubleValue());
                    }
                }
                this.state.setFillColor(color);
                this.out.updateFillColor(this.state);
            }
            if (args[numArgs - 1].type == 4 && (pattern = this.res.lookupPattern((String) args[numArgs - 1].obj)) != null) {
                this.state.setFillPattern(pattern);
                return;
            }
            return;
        }
        if (numArgs != this.state.getFillColorSpace().getNComps()) {
            PDFError.error(getPos(), "Incorrect number of arguments in 'scn' command");
            return;
        }
        this.state.setFillPattern(null);
        for (int i2 = 0; i2 < numArgs && i2 < 32; i2++) {
            if (args[i2].isNumber()) {
                color.f70c[i2] = GfxColor.dblToCol(args[i2].doubleValue());
            }
        }
        this.state.setFillColor(color);
        this.out.updateFillColor(this.state);
    }

    private void opSetStrokeColorN(PDFObject[] args, int numArgs) {
        GfxPattern pattern;
        GfxColor color = new GfxColor();
        if (this.state.getStrokeColorSpace().getMode() == 10) {
            if (numArgs > 1) {
                if (((GfxPatternColorSpace) this.state.getStrokeColorSpace()).getUnder() == null || numArgs - 1 != ((GfxPatternColorSpace) this.state.getStrokeColorSpace()).getUnder().getNComps()) {
                    PDFError.error(getPos(), "Incorrect number of arguments in 'SCN' command");
                    return;
                }
                for (int i = 0; i < numArgs - 1 && i < 32; i++) {
                    if (args[i].isNumber()) {
                        color.f70c[i] = GfxColor.dblToCol(args[i].doubleValue());
                    }
                }
                this.state.setStrokeColor(color);
                this.out.updateStrokeColor(this.state);
            }
            if (args[numArgs - 1].type == 4 && (pattern = this.res.lookupPattern((String) args[numArgs - 1].obj)) != null) {
                this.state.setStrokePattern(pattern);
                return;
            }
            return;
        }
        if (numArgs != this.state.getStrokeColorSpace().getNComps()) {
            PDFError.error(getPos(), "Incorrect number of arguments in 'SCN' command");
            return;
        }
        this.state.setStrokePattern(null);
        for (int i2 = 0; i2 < numArgs && i2 < 32; i2++) {
            if (args[i2].isNumber()) {
                color.f70c[i2] = GfxColor.dblToCol(args[i2].doubleValue());
            }
        }
        this.state.setStrokeColor(color);
        this.out.updateStrokeColor(this.state);
    }

    private void opMoveTo(PDFObject[] args, int numArgs) {
        this.state.moveTo(args[0].floatNum, args[1].floatNum);
    }

    private void opLineTo(PDFObject[] args, int numArgs) {
        if (!this.state.isCurPt()) {
            PDFError.error(getPos(), "No current point in lineto");
        } else {
            this.state.lineTo(args[0].floatNum, args[1].floatNum);
        }
    }

    private void opCurveTo(PDFObject[] args, int numArgs) {
        if (!this.state.isCurPt()) {
            PDFError.error(getPos(), "No current point in curveto");
            return;
        }
        float x1 = args[0].floatNum;
        float y1 = args[1].floatNum;
        float x2 = args[2].floatNum;
        float y2 = args[3].floatNum;
        float x3 = args[4].floatNum;
        float y3 = args[5].floatNum;
        this.state.curveTo(x1, y1, x2, y2, x3, y3);
    }

    private void opCurveTo1(PDFObject[] args, int numArgs) {
        if (!this.state.isCurPt()) {
            PDFError.error(getPos(), "No current point in curveto1");
            return;
        }
        float x1 = this.state.getCurX();
        float y1 = this.state.getCurY();
        float x2 = args[0].floatNum;
        float y2 = args[1].floatNum;
        float x3 = args[2].floatNum;
        float y3 = args[3].floatNum;
        this.state.curveTo(x1, y1, x2, y2, x3, y3);
    }

    private void opCurveTo2(PDFObject[] args, int numArgs) {
        if (!this.state.isCurPt()) {
            PDFError.error(getPos(), "No current point in curveto2");
            return;
        }
        float x1 = args[0].floatNum;
        float y1 = args[1].floatNum;
        float x2 = args[2].floatNum;
        float y2 = args[3].floatNum;
        this.state.curveTo(x1, y1, x2, y2, x2, y2);
    }

    private void opRectangle(PDFObject[] args, int numArgs) {
        float x = args[0].floatValue();
        float y = args[1].floatValue();
        float w = args[2].floatValue();
        float h = args[3].floatValue();
        this.state.moveTo(x, y);
        this.state.lineTo(x + w, y);
        this.state.lineTo(x + w, y + h);
        this.state.lineTo(x, y + h);
        this.state.closePath();
    }

    private void opClosePath(PDFObject[] args, int numArgs) {
        if (!this.state.isPath()) {
            PDFError.error(getPos(), "No current point in closepath");
        } else {
            this.state.closePath();
        }
    }

    private void opEndPath(PDFObject[] args, int numArgs) {
        doEndPath();
    }

    private void opStroke(PDFObject[] args, int numArgs) {
        if (this.state.isCurPt()) {
            if (this.state.isPath()) {
                if (this.state.getStrokeColorSpace().getMode() == 10) {
                    this.out.stroke(this.state, new GfxRGB(0, 0, 0));
                } else {
                    this.out.stroke(this.state);
                }
            }
            doEndPath();
        }
    }

    private void opCloseStroke(PDFObject[] args, int numArgs) {
        if (this.state.isCurPt()) {
            if (this.state.isPath()) {
                this.state.closePath();
                if (this.state.getStrokeColorSpace().getMode() == 10) {
                    doPatternStroke();
                } else {
                    this.out.stroke(this.state);
                }
            }
            doEndPath();
        }
    }

    private void opFill(PDFObject[] args, int numArgs) {
        if (this.state.isCurPt()) {
            if (this.state.isPath()) {
                this.state.closePath();
                if (this.state.getFillColorSpace().getMode() == 10) {
                    doPatternFill(false);
                } else {
                    this.out.fill(this.state, true);
                }
            }
            doEndPath();
        }
    }

    private void opEOFill(PDFObject[] args, int numArgs) {
        if (this.state.isCurPt()) {
            if (this.state.isPath()) {
                this.state.closePath();
                if (this.state.getFillColorSpace().getMode() == 10) {
                    doPatternFill(true);
                } else {
                    this.out.eoFill(this.state, true);
                }
            }
            doEndPath();
        }
    }

    private void opFillStroke(PDFObject[] args, int numArgs) {
        if (this.state.isCurPt()) {
            if (this.state.isPath()) {
                boolean bFillPattern = this.state.getFillColorSpace().getMode() == 10;
                boolean bStrokePattern = this.state.getStrokeColorSpace().getMode() == 10;
                GfxRGB fillRGB = this.state.getFillRGB();
                GfxRGB strokeRGB = this.state.getStrokeRGB();
                if (!bFillPattern && !bStrokePattern && fillRGB.f89r == strokeRGB.f89r && fillRGB.f88g == strokeRGB.f88g && fillRGB.f87b == strokeRGB.f87b) {
                    this.out.fillStroke(this.state, true);
                } else {
                    if (bFillPattern) {
                        doPatternFill(false);
                    } else {
                        this.out.fill(this.state, true);
                    }
                    if (bStrokePattern) {
                        doPatternStroke();
                    } else {
                        this.out.stroke(this.state);
                    }
                }
            }
            doEndPath();
        }
    }

    private void opCloseFillStroke(PDFObject[] args, int numArgs) {
        if (this.state.isCurPt()) {
            if (this.state.isPath()) {
                this.state.closePath();
                boolean bFillPattern = this.state.getFillColorSpace().getMode() == 10;
                boolean bStrokePattern = this.state.getStrokeColorSpace().getMode() == 10;
                GfxRGB fillRGB = this.state.getFillRGB();
                GfxRGB strokeRGB = this.state.getStrokeRGB();
                if (!bFillPattern && !bStrokePattern && fillRGB.f89r == strokeRGB.f89r && fillRGB.f88g == strokeRGB.f88g && fillRGB.f87b == strokeRGB.f87b) {
                    this.out.fillStroke(this.state, true);
                } else {
                    if (bFillPattern) {
                        doPatternFill(false);
                    } else {
                        this.out.fill(this.state, true);
                    }
                    if (bStrokePattern) {
                        doPatternStroke();
                    } else {
                        this.out.stroke(this.state);
                    }
                }
            }
            doEndPath();
        }
    }

    private void opEOFillStroke(PDFObject[] args, int numArgs) {
        if (this.state.isCurPt()) {
            if (this.state.isPath()) {
                boolean bFillPattern = this.state.getFillColorSpace().getMode() == 10;
                boolean bStrokePattern = this.state.getStrokeColorSpace().getMode() == 10;
                GfxRGB fillRGB = this.state.getFillRGB();
                GfxRGB strokeRGB = this.state.getStrokeRGB();
                if (!bFillPattern && !bStrokePattern && fillRGB.f89r == strokeRGB.f89r && fillRGB.f88g == strokeRGB.f88g && fillRGB.f87b == strokeRGB.f87b) {
                    this.out.eoFillStroke(this.state, true);
                } else {
                    if (this.state.getFillColorSpace().getMode() == 10) {
                        doPatternFill(true);
                    } else {
                        this.out.eoFill(this.state, true);
                    }
                    if (this.state.getStrokeColorSpace().getMode() == 10) {
                        doPatternStroke();
                    } else {
                        this.out.stroke(this.state);
                    }
                }
            }
            doEndPath();
        }
    }

    private void opCloseEOFillStroke(PDFObject[] args, int numArgs) {
        if (this.state.isCurPt()) {
            if (this.state.isPath()) {
                this.state.closePath();
                boolean bFillPattern = this.state.getFillColorSpace().getMode() == 10;
                boolean bStrokePattern = this.state.getStrokeColorSpace().getMode() == 10;
                GfxRGB fillRGB = this.state.getFillRGB();
                GfxRGB strokeRGB = this.state.getStrokeRGB();
                if (!bFillPattern && !bStrokePattern && fillRGB.f89r == strokeRGB.f89r && fillRGB.f88g == strokeRGB.f88g && fillRGB.f87b == strokeRGB.f87b) {
                    this.out.eoFillStroke(this.state, true);
                } else {
                    if (this.state.getFillColorSpace().getMode() == 10) {
                        doPatternFill(true);
                    } else {
                        this.out.eoFill(this.state, true);
                    }
                    if (this.state.getStrokeColorSpace().getMode() == 10) {
                        doPatternStroke();
                    } else {
                        this.out.stroke(this.state);
                    }
                }
            }
            doEndPath();
        }
    }

    private void doPatternFill(boolean eoFill) {
        GfxPattern pattern;
        if (this.out.needNonText() && (pattern = this.state.getFillPattern()) != null) {
            switch (pattern.getType()) {
                case 1:
                    doTilingPatternFill((GfxTilingPattern) pattern, false, eoFill);
                    break;
                case 2:
                    doShadingPatternFill((GfxShadingPattern) pattern, false, eoFill);
                    break;
                default:
                    PDFError.error(getPos(), "Unimplemented pattern type (" + pattern.getType() + ") in fill");
                    break;
            }
        }
    }

    void doPatternStroke() {
        GfxPattern pattern;
        if (this.out.needNonText() && (pattern = this.state.getStrokePattern()) != null) {
            switch (pattern.getType()) {
                case 1:
                    doTilingPatternFill((GfxTilingPattern) pattern, true, false);
                    break;
                case 2:
                    doShadingPatternFill((GfxShadingPattern) pattern, true, false);
                    break;
                default:
                    PDFError.error(getPos(), "Unimplemented pattern type (" + pattern.getType() + ") in stroke");
                    break;
            }
        }
    }

    void doTilingPatternFill(GfxTilingPattern tPat, boolean stroke, boolean eoFill) {
        XYRect newClipBox;
        GfxColorSpace cs;
        float[] m = new float[6];
        float[] ictm = new float[6];
        float[] m1 = new float[6];
        float[] pbm = new float[6];
        float[] imb = new float[6];
        GfxPatternColorSpace patCS = (GfxPatternColorSpace) (stroke ? this.state.getStrokeColorSpace() : this.state.getFillColorSpace());
        float[] ctm = this.state.getfloatCTM();
        float[] btm = this.baseMatrix;
        float[] ptm = tPat.getMatrix();
        float det = 1.0f / ((ctm[0] * ctm[3]) - (ctm[1] * ctm[2]));
        ictm[0] = ctm[3] * det;
        ictm[1] = (-ctm[1]) * det;
        ictm[2] = (-ctm[2]) * det;
        ictm[3] = ctm[0] * det;
        ictm[4] = ((ctm[2] * ctm[5]) - (ctm[3] * ctm[4])) * det;
        ictm[5] = ((ctm[1] * ctm[4]) - (ctm[0] * ctm[5])) * det;
        m1[0] = (ptm[0] * btm[0]) + (ptm[1] * btm[2]);
        m1[1] = (ptm[0] * btm[1]) + (ptm[1] * btm[3]);
        m1[2] = (ptm[2] * btm[0]) + (ptm[3] * btm[2]);
        m1[3] = (ptm[2] * btm[1]) + (ptm[3] * btm[3]);
        m1[4] = (ptm[4] * btm[0]) + (ptm[5] * btm[2]) + btm[4];
        m1[5] = (ptm[4] * btm[1]) + (ptm[5] * btm[3]) + btm[5];
        m[0] = (m1[0] * ictm[0]) + (m1[1] * ictm[2]);
        m[1] = (m1[0] * ictm[1]) + (m1[1] * ictm[3]);
        m[2] = (m1[2] * ictm[0]) + (m1[3] * ictm[2]);
        m[3] = (m1[2] * ictm[1]) + (m1[3] * ictm[3]);
        m[4] = (m1[4] * ictm[0]) + (m1[5] * ictm[2]) + ictm[4];
        m[5] = (m1[4] * ictm[1]) + (m1[5] * ictm[3]) + ictm[5];
        float det2 = 1.0f / ((m1[0] * m1[3]) - (m1[1] * m1[2]));
        imb[0] = m1[3] * det2;
        imb[1] = (-m1[1]) * det2;
        imb[2] = (-m1[2]) * det2;
        imb[3] = m1[0] * det2;
        imb[4] = ((m1[2] * m1[5]) - (m1[3] * m1[4])) * det2;
        imb[5] = ((m1[1] * m1[4]) - (m1[0] * m1[5])) * det2;
        GfxPath savedPath = (GfxPath) this.state.getPath().clone();
        saveState();
        if (tPat.getPaintType() == 2 && (cs = patCS.getUnder()) != null) {
            this.state.setFillColorSpace(cs);
            this.out.updateFillColorSpace(this.state);
            this.state.setStrokeColorSpace(cs);
            this.out.updateStrokeColorSpace(this.state);
            this.state.setStrokeColor(this.state.getFillColor());
        } else {
            this.state.setFillColorSpace(new GfxDeviceGrayColorSpace());
            this.out.updateFillColorSpace(this.state);
            this.state.setStrokeColorSpace(new GfxDeviceGrayColorSpace());
            this.out.updateStrokeColorSpace(this.state);
        }
        this.state.setFillPattern(null);
        this.out.updateFillColor(this.state);
        this.state.setStrokePattern(null);
        this.out.updateStrokeColor(this.state);
        if (!stroke) {
            this.state.setLineWidth(0.0f);
            this.out.updateLineWidth(this.state);
        }
        if (stroke) {
            this.state.clipToStrokePath();
            this.out.clipToStrokePath(this.state);
        } else {
            this.state.clip();
            if (eoFill) {
                this.out.eoClip(this.state);
            } else {
                this.out.clip(this.state);
            }
        }
        this.state.clearPath();
        GfxBBox cbb = this.state.getClipBBox();
        if (cbb.xMin > cbb.xMax || cbb.yMin > cbb.yMax) {
            restoreState();
            this.state.setPath(savedPath);
            return;
        }
        float xMax = (cbb.xMin * imb[0]) + (cbb.yMin * imb[2]) + imb[4];
        float xMin = xMax;
        float yMax = (cbb.xMin * imb[1]) + (cbb.yMin * imb[3]) + imb[5];
        float yMin = yMax;
        float x1 = (cbb.xMin * imb[0]) + (cbb.yMax * imb[2]) + imb[4];
        float y1 = (cbb.xMin * imb[1]) + (cbb.yMax * imb[3]) + imb[5];
        if (x1 < xMin) {
            xMin = x1;
        } else if (x1 > xMax) {
            xMax = x1;
        }
        if (y1 < yMin) {
            yMin = y1;
        } else if (y1 > yMax) {
            yMax = y1;
        }
        float x2 = (cbb.xMax * imb[0]) + (cbb.yMin * imb[2]) + imb[4];
        float y2 = (cbb.xMax * imb[1]) + (cbb.yMin * imb[3]) + imb[5];
        if (x2 < xMin) {
            xMin = x2;
        } else if (x2 > xMax) {
            xMax = x2;
        }
        if (y2 < yMin) {
            yMin = y2;
        } else if (y2 > yMax) {
            yMax = y2;
        }
        float x3 = (cbb.xMax * imb[0]) + (cbb.yMax * imb[2]) + imb[4];
        float y3 = (cbb.xMax * imb[1]) + (cbb.yMax * imb[3]) + imb[5];
        if (x3 < xMin) {
            xMin = x3;
        } else if (x3 > xMax) {
            xMax = x3;
        }
        if (y3 < yMin) {
            yMin = y3;
        } else if (y3 > yMax) {
            yMax = y3;
        }
        float xstep = Math.abs(tPat.getXStep());
        float ystep = Math.abs(tPat.getYStep());
        float xErrorTolerance = (float) (((double) xstep) * 0.015d);
        float yErrorTolerance = (float) (((double) ystep) * 0.015d);
        int xi0 = (int) Math.ceil(((xMin - tPat.getBBox()[2]) + xErrorTolerance) / xstep);
        int xi1 = ((int) Math.floor(((xMax - tPat.getBBox()[0]) - xErrorTolerance) / xstep)) + 1;
        int yi0 = (int) Math.ceil(((yMin - tPat.getBBox()[3]) + yErrorTolerance) / ystep);
        int yi1 = ((int) Math.floor(((yMax - tPat.getBBox()[1]) - yErrorTolerance) / ystep)) + 1;
        for (int i = 0; i < 6; i++) {
            pbm[i] = m1[i];
        }
        for (int i2 = 0; i2 < 4; i2++) {
            m1[i2] = m[i2];
        }
        int numberTiles = (xi1 - xi0) * (yi1 - yi0);
        if (numberTiles > 25) {
            RenderOutputDev renderOut = (RenderOutputDev) this.out;
            renderOut.finalizeLoadingObjs();
            Vector<RenderObj> originalObjs = renderOut.getLoadingObjs();
            Vector<RenderObj> patternObjs = new Vector<>(5);
            renderOut.setLoadingObjs(patternObjs);
            XYRect largeClipBox = new XYRect(-100000, -100000, 200000, 200000);
            XYRect originalClipBox = renderOut.getClipBox(largeClipBox);
            renderOut.setClipBox(largeClipBox);
            Path[] originalClipPaths = renderOut.getClipPaths();
            renderOut.setClipPaths(null);
            m1[4] = m[4];
            m1[5] = m[5];
            doForm1(tPat.getContentStream(), tPat.getResDict(), m1, tPat.getBBox(), false, false, null, false, false, false, null, null);
            renderOut.finalizeLoadingObjs();
            renderOut.setLoadingObjs(originalObjs);
            renderOut.setClipBox(originalClipBox);
            renderOut.setClipPaths(originalClipPaths);
            for (int yi = yi0; yi < yi1; yi++) {
                for (int xi = xi0; xi < xi1; xi++) {
                    float x = xi * xstep;
                    float y = yi * ystep;
                    int dx = (int) ((pbm[0] * x) + (pbm[2] * y));
                    int dy = (int) ((pbm[1] * x) + (pbm[3] * y));
                    Enumeration<RenderObj> en = patternObjs.elements();
                    while (en.hasMoreElements()) {
                        RenderObj ro = en.nextElement();
                        XYRect newUserBBox = new XYRect(ro.userBBox);
                        newUserBBox.translate(dx, dy);
                        if (ro.userClipBox != null) {
                            XYRect newClipBox2 = new XYRect(ro.userClipBox);
                            newClipBox2.translate(dx, dy);
                            newClipBox = renderOut.getClipBox(newClipBox2);
                        } else {
                            newClipBox = renderOut.getClipBox(newUserBBox);
                        }
                        Path[] newClipPaths = null;
                        if (ro.getUserClipPaths() != null) {
                            Path[] paths = ro.getUserClipPaths();
                            int numPaths = paths.length;
                            newClipPaths = new Path[numPaths];
                            for (int pathCount = 0; pathCount < numPaths; pathCount++) {
                                newClipPaths[pathCount] = new Path(paths[pathCount]);
                                newClipPaths[pathCount].offset(dx, dy);
                            }
                        } else if (originalClipPaths != null) {
                            newClipPaths = originalClipPaths;
                        }
                        if (ro instanceof TextObj) {
                            TextObj to = (TextObj) ro;
                            TextObj textObj = new TextObj(newUserBBox, to.fontObj);
                            textObj.setUserClipBox(newClipBox);
                            textObj.setUserClipPaths(newClipPaths);
                            int size = to.textArraySize * 2;
                            textObj.direction = to.direction;
                            textObj.wMode = to.wMode;
                            textObj.text = to.text;
                            textObj.glyphBuf = to.glyphBuf;
                            int[] xyUserPts = new int[size];
                            textObj.xyUserPts = xyUserPts;
                            for (int k = 0; k < size; k += 2) {
                                textObj.xyUserPts[k] = to.xyUserPts[k] + dx;
                                textObj.xyUserPts[k + 1] = to.xyUserPts[k + 1] + dy;
                            }
                            textObj.textArraySize = to.textArraySize;
                            textObj.glyphArraySize = to.glyphArraySize;
                            textObj.arrayCapacity = to.arrayCapacity;
                            renderOut.addLoadingObj(textObj);
                        } else if (ro instanceof PathObj) {
                            PathObj po = (PathObj) ro;
                            Path newPath = new Path(po.userPath);
                            newPath.offset(dx, dy);
                            PathObj newPathObj = new PathObj(newUserBBox, po.color, po.userLineWidth, newPath, po.pathFlags, po.numSegments, newClipBox, newClipPaths, null);
                            renderOut.addLoadingObj(newPathObj);
                        } else if (ro instanceof ImageObj) {
                            ImageObj io = (ImageObj) ro;
                            int[] newTransform = new int[6];
                            ImageObj imageObj = new ImageObj(newUserBBox, io.ulx + dx, io.uly + dy, io.encImgObj, newTransform, newClipBox, newClipPaths, io.getSoftMaskObjs());
                            for (int i3 = 0; i3 < 6; i3++) {
                                imageObj.transform[i3] = (int) io.transform[i3];
                            }
                            imageObj.flags = io.flags;
                            renderOut.addLoadingObj(imageObj);
                        }
                    }
                }
            }
        } else {
            for (int yi2 = yi0; yi2 < yi1; yi2++) {
                for (int xi2 = xi0; xi2 < xi1; xi2++) {
                    float x4 = xi2 * xstep;
                    float y4 = yi2 * ystep;
                    m1[4] = (m[0] * x4) + (m[2] * y4) + m[4];
                    m1[5] = (m[1] * x4) + (m[3] * y4) + m[5];
                    doForm1(tPat.getContentStream(), tPat.getResDict(), m1, tPat.getBBox(), false, false, null, false, false, false, null, null);
                }
            }
        }
        restoreState();
        this.state.setPath(savedPath);
    }

    void doShadingPatternFill(GfxShadingPattern sPat, boolean stroke, boolean eoFill) {
        float[] m = new float[6];
        float[] ictm = new float[6];
        float[] m1 = new float[6];
        GfxShading shading = sPat.getShading();
        GfxPath savedPath = (GfxPath) this.state.getPath().clone();
        saveState();
        if (shading.getHasBBox()) {
            GfxBBox bbox = shading.getBBox();
            this.state.moveTo(bbox.xMin, bbox.yMin);
            this.state.lineTo(bbox.xMax, bbox.yMin);
            this.state.lineTo(bbox.xMax, bbox.yMax);
            this.state.lineTo(bbox.xMin, bbox.yMax);
            this.state.closePath();
            this.state.clip();
            this.out.clip(this.state);
            this.state.setPath((GfxPath) savedPath.clone());
        }
        if (stroke) {
            this.state.clipToStrokePath();
            this.out.clipToStrokePath(this.state);
        } else {
            this.state.clip();
            if (eoFill) {
                this.out.eoClip(this.state);
            } else {
                this.out.clip(this.state);
            }
        }
        this.state.setFillColorSpace(shading.getColorSpace());
        this.out.updateFillColorSpace(this.state);
        if (shading.getHasBackground()) {
            this.state.setFillColor(shading.getBackground());
            this.out.updateFillColor(this.state);
            this.out.fill(this.state, true);
        }
        this.state.clearPath();
        float[] ctm = this.state.getfloatCTM();
        float[] btm = this.baseMatrix;
        float[] ptm = sPat.getMatrix();
        float det = 1.0f / ((ctm[0] * ctm[3]) - (ctm[1] * ctm[2]));
        ictm[0] = ctm[3] * det;
        ictm[1] = (-ctm[1]) * det;
        ictm[2] = (-ctm[2]) * det;
        ictm[3] = ctm[0] * det;
        ictm[4] = ((ctm[2] * ctm[5]) - (ctm[3] * ctm[4])) * det;
        ictm[5] = ((ctm[1] * ctm[4]) - (ctm[0] * ctm[5])) * det;
        m1[0] = (ptm[0] * btm[0]) + (ptm[1] * btm[2]);
        m1[1] = (ptm[0] * btm[1]) + (ptm[1] * btm[3]);
        m1[2] = (ptm[2] * btm[0]) + (ptm[3] * btm[2]);
        m1[3] = (ptm[2] * btm[1]) + (ptm[3] * btm[3]);
        m1[4] = (ptm[4] * btm[0]) + (ptm[5] * btm[2]) + btm[4];
        m1[5] = (ptm[4] * btm[1]) + (ptm[5] * btm[3]) + btm[5];
        m[0] = (m1[0] * ictm[0]) + (m1[1] * ictm[2]);
        m[1] = (m1[0] * ictm[1]) + (m1[1] * ictm[3]);
        m[2] = (m1[2] * ictm[0]) + (m1[3] * ictm[2]);
        m[3] = (m1[2] * ictm[1]) + (m1[3] * ictm[3]);
        m[4] = (m1[4] * ictm[0]) + (m1[5] * ictm[2]) + ictm[4];
        m[5] = (m1[4] * ictm[1]) + (m1[5] * ictm[3]) + ictm[5];
        this.state.concatCTM(m[0], m[1], m[2], m[3], m[4], m[5]);
        this.out.updateCTM(this.state, m[0], m[1], m[2], m[3], m[4], m[5]);
        switch (shading.getType()) {
            case 1:
                doFunctionShFill((GfxFunctionShading) shading);
                break;
            case 2:
                doAxialShFill((GfxAxialShading) shading);
                break;
            case 3:
                doRadialShFill((GfxRadialShading) shading);
                break;
            case 4:
            case 5:
                doGouraudTriangleShFill((GfxGouraudTriangleShading) shading);
                break;
            case 6:
            case 7:
                doPatchMeshShFill((GfxPatchMeshShading) shading);
                break;
        }
        restoreState();
        this.state.setPath(savedPath);
    }

    private void opShFill(PDFObject[] args, int numArgs) {
        GfxShading shading;
        if (this.out.needNonText() && (shading = this.res.lookupShading((String) args[0].obj)) != null) {
            GfxPath savedPath = (GfxPath) this.state.getPath().clone();
            saveState();
            if (shading.getHasBBox()) {
                GfxBBox sbb = shading.getBBox();
                this.state.moveTo(sbb.xMin, sbb.yMin);
                this.state.lineTo(sbb.xMax, sbb.yMin);
                this.state.lineTo(sbb.xMax, sbb.yMax);
                this.state.lineTo(sbb.xMin, sbb.yMax);
                this.state.closePath();
                this.state.clip();
                this.out.clip(this.state);
                this.state.clearPath();
            }
            this.state.setFillColorSpace(shading.getColorSpace());
            this.out.updateFillColorSpace(this.state);
            switch (shading.getType()) {
                case 1:
                    doFunctionShFill((GfxFunctionShading) shading);
                    break;
                case 2:
                    doAxialShFill((GfxAxialShading) shading);
                    break;
                case 3:
                    doRadialShFill((GfxRadialShading) shading);
                    break;
                case 4:
                case 5:
                    doGouraudTriangleShFill((GfxGouraudTriangleShading) shading);
                    break;
                case 6:
                case 7:
                    doPatchMeshShFill((GfxPatchMeshShading) shading);
                    break;
            }
            restoreState();
            this.state.setPath(savedPath);
        }
    }

    private void doFunctionShFill(GfxFunctionShading shading) {
        GfxColor[] colors = new GfxColor[4];
        if (!this.out.useShadedFills() || !this.out.functionShadedFill(this.state, shading)) {
            float x0 = shading.getDomainX0();
            float y0 = shading.getDomainY0();
            float x1 = shading.getDomainX1();
            float y1 = shading.getDomainY1();
            float[] ctm = this.state.getfloatCTM();
            float det = 1.0f / ((ctm[0] * ctm[3]) - (ctm[1] * ctm[2]));
            float[] ictm = {ctm[3] * det, (-ctm[1]) * det, (-ctm[2]) * det, ctm[0] * det, ((ctm[2] * ctm[5]) - (ctm[3] * ctm[4])) * det, ((ctm[1] * ctm[4]) - (ctm[0] * ctm[5])) * det};
            GfxBBox cbb = this.state.getClipBBox();
            float xMax = (cbb.xMin * ictm[0]) + (cbb.yMin * ictm[2]) + ictm[4];
            float xMin = xMax;
            float yMax = (cbb.xMin * ictm[1]) + (cbb.yMin * ictm[3]) + ictm[5];
            float yMin = yMax;
            float xx = (cbb.xMin * ictm[0]) + (cbb.yMax * ictm[2]) + ictm[4];
            float yy = (cbb.xMin * ictm[1]) + (cbb.yMax * ictm[3]) + ictm[5];
            if (xx < xMin) {
                xMin = xx;
            } else if (xx > xMax) {
                xMax = xx;
            }
            if (yy < yMin) {
                yMin = yy;
            } else if (yy > yMax) {
                yMax = yy;
            }
            float xx2 = (cbb.xMax * ictm[0]) + (cbb.yMin * ictm[2]) + ictm[4];
            float yy2 = (cbb.xMax * ictm[1]) + (cbb.yMin * ictm[3]) + ictm[5];
            if (xx2 < xMin) {
                xMin = xx2;
            } else if (xx2 > xMax) {
                xMax = xx2;
            }
            if (yy2 < yMin) {
                yMin = yy2;
            } else if (yy2 > yMax) {
                yMax = yy2;
            }
            float xx3 = (cbb.xMax * ictm[0]) + (cbb.yMax * ictm[2]) + ictm[4];
            float yy3 = (cbb.xMax * ictm[1]) + (cbb.yMax * ictm[3]) + ictm[5];
            if (xx3 < xMin) {
                xMin = xx3;
            } else if (xx3 > xMax) {
                xMax = xx3;
            }
            if (yy3 < yMin) {
                yMin = yy3;
            } else if (yy3 > yMax) {
                yMax = yy3;
            }
            if (x0 < xMin) {
                x0 = xMin;
            }
            if (x1 > xMax) {
                x1 = xMax;
            }
            if (y0 < yMin) {
                y0 = yMin;
            }
            if (y1 > yMax) {
                y1 = yMax;
            }
            colors[0] = shading.getColor(x0, y0);
            colors[1] = shading.getColor(x0, y1);
            colors[2] = shading.getColor(x1, y0);
            colors[3] = shading.getColor(x1, y1);
            doFunctionShFill1(shading, x0, y0, x1, y1, colors, 0);
        }
    }

    private void doFunctionShFill1(GfxFunctionShading shading, float x0, float y0, float x1, float y1, GfxColor[] colors, int depth) {
        GfxColor[] colors2 = new GfxColor[4];
        int nComps = shading.getColorSpace().getNComps();
        float[] matrix = shading.getMatrix();
        int i = 0;
        while (i < 4) {
            int j = 0;
            while (j < nComps && Math.abs(colors[i].f70c[j] - colors[(i + 1) & 3].f70c[j]) <= functionColorDelta) {
                j++;
            }
            if (j < nComps) {
                break;
            } else {
                i++;
            }
        }
        float xM = (x0 + x1) / 2.0f;
        float yM = (y0 + y1) / 2.0f;
        if ((i == 4 && depth > 0) || depth == 5) {
            GfxColor fillColor = shading.getColor(xM, yM);
            this.state.setFillColor(fillColor);
            this.out.updateFillColor(this.state);
            this.state.moveTo((matrix[0] * x0) + (matrix[2] * y0) + matrix[4], (matrix[1] * x0) + (matrix[3] * y0) + matrix[5]);
            this.state.lineTo((matrix[0] * x1) + (matrix[2] * y0) + matrix[4], (matrix[1] * x1) + (matrix[3] * y0) + matrix[5]);
            this.state.lineTo((matrix[0] * x1) + (matrix[2] * y1) + matrix[4], (matrix[1] * x1) + (matrix[3] * y1) + matrix[5]);
            this.state.lineTo((matrix[0] * x0) + (matrix[2] * y1) + matrix[4], (matrix[1] * x0) + (matrix[3] * y1) + matrix[5]);
            this.state.closePath();
            this.out.fill(this.state, true);
            this.state.clearPath();
            return;
        }
        GfxColor color0M = shading.getColor(x0, yM);
        GfxColor color1M = shading.getColor(x1, yM);
        GfxColor colorM0 = shading.getColor(xM, y0);
        GfxColor colorM1 = shading.getColor(xM, y1);
        GfxColor colorMM = shading.getColor(xM, yM);
        colors2[0] = colors[0];
        colors2[1] = color0M;
        colors2[2] = colorM0;
        colors2[3] = colorMM;
        doFunctionShFill1(shading, x0, y0, xM, yM, colors2, depth + 1);
        colors2[0] = color0M;
        colors2[1] = colors[1];
        colors2[2] = colorMM;
        colors2[3] = colorM1;
        doFunctionShFill1(shading, x0, yM, xM, y1, colors2, depth + 1);
        colors2[0] = colorM0;
        colors2[1] = colorMM;
        colors2[2] = colors[2];
        colors2[3] = color1M;
        doFunctionShFill1(shading, xM, y0, x1, yM, colors2, depth + 1);
        colors2[0] = colorMM;
        colors2[1] = colorM1;
        colors2[2] = color1M;
        colors2[3] = colors[3];
        doFunctionShFill1(shading, xM, yM, x1, y1, colors2, depth + 1);
    }

    private void doAxialShFill(GfxAxialShading shading) {
        float tMax;
        float tMin;
        float tt;
        float sMin;
        float sMax;
        float sMin2;
        float sMax2;
        float tt2;
        float[] fArr = new float[4];
        float[] ta = new float[257];
        int[] next = new int[257];
        if (!this.out.useShadedFills() || !this.out.axialShadedFill(this.state, shading)) {
            GfxBBox cbb = this.state.getUserClipBBox();
            float x0 = shading.getCoordX0();
            float y0 = shading.getCoordY0();
            float x1 = shading.getCoordX1();
            float y1 = shading.getCoordY1();
            float dx = x1 - x0;
            float dy = y1 - y0;
            boolean dxdyZero = ((double) Math.abs(dx)) < 0.01d && ((double) Math.abs(dy)) < 0.01d;
            boolean horiz = Math.abs(dy) < Math.abs(dx);
            if (dxdyZero) {
                tMax = 0.0f;
                tMin = 0.0f;
            } else {
                float mul = 1.0f / ((dx * dx) + (dy * dy));
                tMax = (((cbb.xMin - x0) * dx) + ((cbb.yMin - y0) * dy)) * mul;
                tMin = tMax;
                float t = (((cbb.xMin - x0) * dx) + ((cbb.yMax - y0) * dy)) * mul;
                if (t < tMin) {
                    tMin = t;
                } else if (t > tMax) {
                    tMax = t;
                }
                float t2 = (((cbb.xMax - x0) * dx) + ((cbb.yMin - y0) * dy)) * mul;
                if (t2 < tMin) {
                    tMin = t2;
                } else if (t2 > tMax) {
                    tMax = t2;
                }
                float t3 = (((cbb.xMax - x0) * dx) + ((cbb.yMax - y0) * dy)) * mul;
                if (t3 < tMin) {
                    tMin = t3;
                } else if (t3 > tMax) {
                    tMax = t3;
                }
                if (tMin < 0.0f && !shading.getExtend0()) {
                    tMin = 0.0f;
                }
                if (tMax > 1.0f && !shading.getExtend1()) {
                    tMax = 1.0f;
                }
            }
            float t0 = shading.getDomain0();
            float t1 = shading.getDomain1();
            int nComps = shading.getColorSpace().getNComps();
            ta[0] = tMin;
            next[0] = 256;
            ta[256] = tMax;
            if (tMin < 0.0f) {
                tt = t0;
            } else if (tMin > 1.0f) {
                tt = t1;
            } else {
                tt = t0 + ((t1 - t0) * tMin);
            }
            GfxColor color0 = shading.getColor(tt);
            float tx = x0 + (tMin * dx);
            float ty = y0 + (tMin * dy);
            if (dxdyZero) {
                sMax = 0.0f;
                sMin = 0.0f;
            } else {
                if (horiz) {
                    sMin = (cbb.yMin - ty) / dx;
                    sMax = (cbb.yMax - ty) / dx;
                } else {
                    sMin = (cbb.xMin - tx) / (-dy);
                    sMax = (cbb.xMax - tx) / (-dy);
                }
                if (sMin > sMax) {
                    float tmp = sMin;
                    sMin = sMax;
                    sMax = tmp;
                }
            }
            float ux0 = tx - (sMin * dy);
            float uy0 = ty + (sMin * dx);
            float vx0 = tx - (sMax * dy);
            float vy0 = ty + (sMax * dx);
            GfxColor color1 = null;
            for (int i = 0; i < 256; i = next[i]) {
                int j = next[i];
                while (j > i + 1) {
                    if (ta[j] < 0.0f) {
                        tt2 = t0;
                    } else if (ta[j] > 1.0f) {
                        tt2 = t1;
                    } else {
                        tt2 = t0 + ((t1 - t0) * ta[j]);
                    }
                    if (j - i <= 64) {
                        color1 = shading.getColor(tt2);
                        int k = 0;
                        while (k < nComps && Math.abs(color1.f70c[k] - color0.f70c[k]) <= axialColorDelta) {
                            k++;
                        }
                        if (k == nComps) {
                            break;
                        }
                    }
                    int k2 = (i + j) / 2;
                    ta[k2] = 0.5f * (ta[i] + ta[j]);
                    next[i] = k2;
                    next[k2] = j;
                    j = k2;
                }
                for (int k3 = 0; k3 < nComps; k3++) {
                    color0.f70c[k3] = (color0.f70c[k3] + color1.f70c[k3]) / 2;
                }
                float tx2 = x0 + (ta[j] * dx);
                float ty2 = y0 + (ta[j] * dy);
                if (dxdyZero) {
                    sMax2 = 0.0f;
                    sMin2 = 0.0f;
                } else {
                    if (horiz) {
                        sMin2 = (cbb.yMin - ty2) / dx;
                        sMax2 = (cbb.yMax - ty2) / dx;
                    } else {
                        sMin2 = (cbb.xMin - tx2) / (-dy);
                        sMax2 = (cbb.xMax - tx2) / (-dy);
                    }
                    if (sMin2 > sMax2) {
                        float tmp2 = sMin2;
                        sMin2 = sMax2;
                        sMax2 = tmp2;
                    }
                }
                float ux1 = tx2 - (sMin2 * dy);
                float uy1 = ty2 + (sMin2 * dx);
                float vx1 = tx2 - (sMax2 * dy);
                float vy1 = ty2 + (sMax2 * dx);
                this.state.setFillColor(color0);
                this.out.updateFillColor(this.state);
                this.state.moveTo(ux0, uy0);
                this.state.lineTo(vx0, vy0);
                this.state.lineTo(vx1, vy1);
                this.state.lineTo(ux1, uy1);
                this.state.closePath();
                this.out.fill(this.state, false);
                this.state.clearPath();
                ux0 = ux1;
                uy0 = uy1;
                vx0 = vx1;
                vy0 = vy1;
                color0 = color1;
            }
        }
    }

    private void doRadialShFill(GfxRadialShading shading) {
        float sz;
        boolean enclosed;
        float theta;
        float alpha;
        float sMin;
        float sMax;
        float t;
        int n;
        GfxColor colorA;
        float ta;
        float ra;
        float xa;
        float ya;
        float ta2;
        float ra2;
        float xa2;
        float ya2;
        GfxColor colorB;
        if (!this.out.useShadedFills() || !this.out.radialShadedFill(this.state, shading)) {
            float x0 = shading.getCoordX0();
            float y0 = shading.getCoordY0();
            float r0 = shading.getCoordR0();
            float x1 = shading.getCoordX1();
            float y1 = shading.getCoordY1();
            float r1 = shading.getCoordR1();
            float t0 = shading.getDomain0();
            float t1 = shading.getDomain1();
            int nComps = shading.getColorSpace().getNComps();
            if (x0 == x1 && y0 == y1) {
                enclosed = true;
                theta = 0.0f;
                sz = 0.0f;
            } else if (r0 == r1) {
                enclosed = false;
                theta = 0.0f;
                sz = 0.0f;
            } else {
                sz = (-r0) / (r1 - r0);
                float xz = x0 + ((x1 - x0) * sz);
                float yz = y0 + ((y1 - y0) * sz);
                enclosed = ((xz - x0) * (xz - x0)) + ((yz - y0) * (yz - y0)) <= r0 * r0;
                theta = (float) Math.asin(((double) r0) / Math.sqrt(((x0 - xz) * (x0 - xz)) + ((y0 - yz) * (y0 - yz))));
                if (r0 > r1) {
                    theta = -theta;
                }
            }
            if (enclosed) {
                alpha = 0.0f;
            } else {
                alpha = (float) Math.atan2(y1 - y0, x1 - x0);
            }
            GfxBBox cbb = this.state.getUserClipBBox();
            if (enclosed) {
                sMin = 0.0f;
                sMax = 1.0f;
            } else {
                sMin = 1.0f;
                sMax = 0.0f;
                if ((x1 + r1) - (x0 + r0) != 0.0f) {
                    float sa = (cbb.xMin - (x0 + r0)) / ((x1 + r1) - (x0 + r0));
                    if (sa < 1.0f) {
                        sMin = sa;
                    } else if (sa > 0.0f) {
                        sMax = sa;
                    }
                }
                if ((x1 - r1) - (x0 - r0) != 0.0f) {
                    float sa2 = (cbb.xMax - (x0 - r0)) / ((x1 - r1) - (x0 - r0));
                    if (sa2 < sMin) {
                        sMin = sa2;
                    } else if (sa2 > sMax) {
                        sMax = sa2;
                    }
                }
                if ((y1 + r1) - (y0 + r0) != 0.0f) {
                    float sa3 = (cbb.yMin - (y0 + r0)) / ((y1 + r1) - (y0 + r0));
                    if (sa3 < sMin) {
                        sMin = sa3;
                    } else if (sa3 > sMax) {
                        sMax = sa3;
                    }
                }
                if ((y1 - r1) - (y0 - r0) != 0.0f) {
                    float sa4 = (cbb.yMax - (y0 - r0)) / ((y1 - r1) - (y0 - r0));
                    if (sa4 < sMin) {
                        sMin = sa4;
                    } else if (sa4 > sMax) {
                        sMax = sa4;
                    }
                }
                if (r0 < r1) {
                    if (sMin < sz) {
                        sMin = sz;
                    }
                } else if (r0 > r1 && sMax > sz) {
                    sMax = sz;
                }
                if (!shading.getExtend0() && sMin < 0.0f) {
                    sMin = 0.0f;
                }
                if (!shading.getExtend1() && sMax > 1.0f) {
                    sMax = 1.0f;
                }
            }
            float[] ctm = this.state.getfloatCTM();
            float t2 = Math.abs(ctm[0]);
            if (Math.abs(ctm[1]) > t2) {
                t2 = Math.abs(ctm[1]);
            }
            if (Math.abs(ctm[2]) > t2) {
                t2 = Math.abs(ctm[2]);
            }
            if (Math.abs(ctm[3]) > t2) {
                t2 = Math.abs(ctm[3]);
            }
            if (r0 > r1) {
                t = t2 * r0;
            } else {
                t = t2 * r1;
            }
            if (t < 1.0f || (n = (int) (3.141592653589793d / Math.acos(1.0d - (0.1d / ((double) t))))) < 3) {
                n = 3;
            } else if (n > 200) {
                n = 200;
            }
            int ia = 0;
            float sa5 = sMin;
            float ta3 = t0 + ((t1 - t0) * sa5);
            float xa3 = x0 + ((x1 - x0) * sa5);
            float ya3 = y0 + ((y1 - y0) * sa5);
            float ra3 = r0 + ((r1 - r0) * sa5);
            if (ta3 < t0) {
                colorA = shading.getColor(t0);
            } else if (ta3 > t1) {
                colorA = shading.getColor(t1);
            } else {
                colorA = shading.getColor(ta3);
            }
            while (ia < 64) {
                int ib = 64;
                float sb = sMax;
                float tb = t0 + ((t1 - t0) * sb);
                if (tb < t0) {
                    colorB = shading.getColor(t0);
                } else if (tb > t1) {
                    colorB = shading.getColor(t1);
                } else {
                    colorB = shading.getColor(tb);
                }
                while (ib - ia > 1) {
                    int k = 0;
                    while (k < nComps && Math.abs(colorB.f70c[k] - colorA.f70c[k]) <= radialColorDelta) {
                        k++;
                    }
                    if (k == nComps && ib < 64) {
                        break;
                    }
                    ib = (ia + ib) / 2;
                    sb = sMin + ((ib / 64.0f) * (sMax - sMin));
                    tb = t0 + ((t1 - t0) * sb);
                    if (tb < t0) {
                        colorB = shading.getColor(t0);
                    } else if (tb > t1) {
                        colorB = shading.getColor(t1);
                    } else {
                        colorB = shading.getColor(tb);
                    }
                }
                float xb = x0 + ((x1 - x0) * sb);
                float yb = y0 + ((y1 - y0) * sb);
                float rb = r0 + ((r1 - r0) * sb);
                for (int k2 = 0; k2 < nComps; k2++) {
                    colorA.f70c[k2] = (colorA.f70c[k2] + colorB.f70c[k2]) / 2;
                }
                this.state.setFillColor(colorA);
                this.out.updateFillColor(this.state);
                if (enclosed) {
                    this.state.moveTo(xa3 + ra3, ya3);
                    for (int k3 = 1; k3 < n; k3++) {
                        float angle = (float) (((double) ((k3 / n) * 2.0f)) * 3.141592653589793d);
                        this.state.lineTo((float) (((double) xa3) + (((double) ra3) * Math.cos(angle))), (float) (((double) ya3) + (((double) ra3) * Math.sin(angle))));
                    }
                    this.state.closePath();
                    this.state.moveTo(xb + rb, yb);
                    for (int k4 = 1; k4 < n; k4++) {
                        float angle2 = (float) (((double) ((-(k4 / n)) * 2.0f)) * 3.141592653589793d);
                        this.state.lineTo((float) (((double) xb) + (((double) rb) * Math.cos(angle2))), (float) (((double) yb) + (((double) rb) * Math.sin(angle2))));
                    }
                    this.state.closePath();
                } else {
                    this.state.moveTo((float) (((double) xa3) + (((double) ra3) * Math.cos(((double) (alpha + theta)) + 1.5707963267948966d))), (float) (((double) ya3) + (((double) ra3) * Math.sin(((double) (alpha + theta)) + 1.5707963267948966d))));
                    for (int k5 = 0; k5 < n; k5++) {
                        float angle3 = (float) ((((double) (alpha + theta)) + 1.5707963267948966d) - (((double) (k5 / n)) * (((double) (2.0f * theta)) + 3.141592653589793d)));
                        this.state.lineTo((float) (((double) xb) + (((double) rb) * Math.cos(angle3))), (float) (((double) yb) + (((double) rb) * Math.sin(angle3))));
                    }
                    for (int k6 = 0; k6 < n; k6++) {
                        float angle4 = (float) ((((double) (alpha - theta)) - 1.5707963267948966d) + ((((double) k6) / ((double) n)) * (((double) (2.0f * theta)) - 3.141592653589793d)));
                        this.state.lineTo((float) (((double) xa3) + (((double) ra3) * Math.cos(angle4))), (float) (((double) ya3) + (((double) ra3) * Math.sin(angle4))));
                    }
                    this.state.closePath();
                    this.state.moveTo((float) (((double) xa3) + (((double) ra3) * Math.cos(((double) (alpha + theta)) + 1.5707963267948966d))), (float) (((double) ya3) + (((double) ra3) * Math.sin(((double) (alpha + theta)) + 1.5707963267948966d))));
                    for (int k7 = 0; k7 < n; k7++) {
                        float angle5 = (float) (((double) (alpha + theta)) + 1.5707963267948966d + (((double) (k7 / n)) * (((double) ((-2.0f) * theta)) + 3.141592653589793d)));
                        this.state.lineTo((float) (((double) xb) + (((double) rb) * Math.cos(angle5))), (float) (((double) yb) + (((double) rb) * Math.sin(angle5))));
                    }
                    for (int k8 = 0; k8 < n; k8++) {
                        float angle6 = (float) ((((double) (alpha - theta)) - 1.5707963267948966d) + ((((double) k8) / ((double) n)) * (((double) (2.0f * theta)) + 3.141592653589793d)));
                        this.state.lineTo((float) (((double) xa3) + (((double) ra3) * Math.cos(angle6))), (float) (((double) ya3) + (((double) ra3) * Math.sin(angle6))));
                    }
                    this.state.closePath();
                }
                this.out.fill(this.state, false);
                this.state.clearPath();
                ia = ib;
                xa3 = xb;
                ya3 = yb;
                ra3 = rb;
                colorA = colorB;
            }
            if (enclosed) {
                if ((shading.getExtend0() && r0 <= r1) || (shading.getExtend1() && r1 < r0)) {
                    if (r0 <= r1) {
                        ta2 = t0;
                        ra2 = r0;
                        xa2 = x0;
                        ya2 = y0;
                    } else {
                        ta2 = t1;
                        ra2 = r1;
                        xa2 = x1;
                        ya2 = y1;
                    }
                    GfxColor colorA2 = shading.getColor(ta2);
                    this.state.setFillColor(colorA2);
                    this.out.updateFillColor(this.state);
                    this.state.moveTo(xa2 + ra2, ya2);
                    for (int k9 = 1; k9 < n; k9++) {
                        float angle7 = (float) (((double) ((k9 / n) * 2.0f)) * 3.141592653589793d);
                        this.state.lineTo((float) (((double) xa2) + (((double) ra2) * Math.cos(angle7))), (float) (((double) ya2) + (((double) ra2) * Math.sin(angle7))));
                    }
                    this.state.closePath();
                    this.out.fill(this.state, false);
                    this.state.clearPath();
                }
                if ((shading.getExtend0() && r0 > r1) || (shading.getExtend1() && r1 >= r0)) {
                    if (r0 > r1) {
                        ta = t0;
                        ra = r0;
                        xa = x0;
                        ya = y0;
                    } else {
                        ta = t1;
                        ra = r1;
                        xa = x1;
                        ya = y1;
                    }
                    GfxColor colorA3 = shading.getColor(ta);
                    this.state.setFillColor(colorA3);
                    this.out.updateFillColor(this.state);
                    this.state.moveTo(cbb.xMin, cbb.yMin);
                    this.state.lineTo(cbb.xMin, cbb.yMax);
                    this.state.lineTo(cbb.xMax, cbb.yMax);
                    this.state.lineTo(cbb.xMax, cbb.yMin);
                    this.state.closePath();
                    this.state.moveTo(xa + ra, ya);
                    for (int k10 = 1; k10 < n; k10++) {
                        float angle8 = (float) (((double) ((k10 / n) * 2.0f)) * 3.141592653589793d);
                        this.state.lineTo((float) (((double) xa) + (((double) ra) * Math.cos(angle8))), (float) (((double) ya) + (((double) ra) * Math.sin(angle8))));
                    }
                    this.state.closePath();
                    this.out.fill(this.state, false);
                    this.state.clearPath();
                }
            }
        }
    }

    void doGouraudTriangleShFill(GfxGouraudTriangleShading shading) {
        for (int i = 0; i < shading.getNTriangles() && !this.out.cancelled(); i++) {
            float x0 = shading.getTriangleX(i, 0);
            float y0 = shading.getTriangleY(i, 0);
            GfxColor color0 = shading.getTriangleColor(i, 0);
            float x1 = shading.getTriangleX(i, 1);
            float y1 = shading.getTriangleY(i, 1);
            GfxColor color1 = shading.getTriangleColor(i, 1);
            float x2 = shading.getTriangleX(i, 2);
            float y2 = shading.getTriangleY(i, 2);
            GfxColor color2 = shading.getTriangleColor(i, 2);
            gouraudFillTriangle(x0, y0, color0, x1, y1, color1, x2, y2, color2, shading.getColorSpace().getNComps(), 0);
        }
    }

    void gouraudFillTriangle(float x0, float y0, GfxColor color0, float x1, float y1, GfxColor color1, float x2, float y2, GfxColor color2, int nComps, int depth) {
        int i = 0;
        while (i < nComps && Math.abs(color0.f70c[i] - color1.f70c[i]) <= gouraudColorDelta && Math.abs(color1.f70c[i] - color2.f70c[i]) <= gouraudColorDelta) {
            i++;
        }
        if (i == nComps || depth == 5) {
            this.state.setFillColor(color0);
            this.out.updateFillColor(this.state);
            this.state.moveTo(x0, y0);
            this.state.lineTo(x1, y1);
            this.state.lineTo(x2, y2);
            this.state.closePath();
            this.out.fill(this.state, false);
            this.state.clearPath();
            return;
        }
        float x01 = 0.5f * (x0 + x1);
        float y01 = 0.5f * (y0 + y1);
        float x12 = 0.5f * (x1 + x2);
        float y12 = 0.5f * (y1 + y2);
        float x20 = 0.5f * (x2 + x0);
        float y20 = 0.5f * (y2 + y0);
        GfxColor color01 = new GfxColor();
        GfxColor color12 = new GfxColor();
        GfxColor color20 = new GfxColor();
        for (int i2 = 0; i2 < nComps; i2++) {
            color01.f70c[i2] = (color0.f70c[i2] + color1.f70c[i2]) / 2;
            color12.f70c[i2] = (color1.f70c[i2] + color2.f70c[i2]) / 2;
            color20.f70c[i2] = (color2.f70c[i2] + color0.f70c[i2]) / 2;
        }
        gouraudFillTriangle(x0, y0, color0, x01, y01, color01, x20, y20, color20, nComps, depth + 1);
        gouraudFillTriangle(x01, y01, color01, x1, y1, color1, x12, y12, color12, nComps, depth + 1);
        gouraudFillTriangle(x01, y01, color01, x12, y12, color12, x20, y20, color20, nComps, depth + 1);
        gouraudFillTriangle(x20, y20, color20, x12, y12, color12, x2, y2, color2, nComps, depth + 1);
    }

    void doPatchMeshShFill(GfxPatchMeshShading shading) {
        int start;
        if (shading.getNPatches() >= 256) {
            start = 4;
        } else if (shading.getNPatches() >= 64) {
            start = 3;
        } else if (shading.getNPatches() >= 16) {
            start = 2;
        } else if (shading.getNPatches() >= 4) {
            start = 1;
        } else {
            start = 0;
        }
        for (int i = 0; i < shading.getNPatches() && !this.out.cancelled(); i++) {
            fillPatch(shading.getPatch(i), shading, start);
        }
    }

    void fillPatch(GfxPatchMeshShading.GfxPatch patch, GfxPatchMeshShading shading, int depth) {
        float[][] xx = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 4, 8);
        float[][] yy = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 4, 8);
        int nComps = shading.getColorSpace().getNComps();
        GfxColor c00 = shading.getColor(patch.color[0][0]);
        GfxColor c01 = shading.getColor(patch.color[0][1]);
        GfxColor c10 = shading.getColor(patch.color[1][0]);
        GfxColor c11 = shading.getColor(patch.color[1][1]);
        int i = 0;
        while (i < nComps && Math.abs(c00.f70c[i] - c01.f70c[i]) <= patchColorDelta && Math.abs(c01.f70c[i] - c11.f70c[i]) <= patchColorDelta && Math.abs(c11.f70c[i] - c10.f70c[i]) <= patchColorDelta && Math.abs(c10.f70c[i] - c00.f70c[i]) <= patchColorDelta) {
            i++;
        }
        if (i == nComps || depth == 5) {
            this.state.setFillColor(c00);
            this.out.updateFillColor(this.state);
            this.state.moveTo(patch.f85x[0][0], patch.f86y[0][0]);
            this.state.curveTo(patch.f85x[0][1], patch.f86y[0][1], patch.f85x[0][2], patch.f86y[0][2], patch.f85x[0][3], patch.f86y[0][3]);
            this.state.curveTo(patch.f85x[1][3], patch.f86y[1][3], patch.f85x[2][3], patch.f86y[2][3], patch.f85x[3][3], patch.f86y[3][3]);
            this.state.curveTo(patch.f85x[3][2], patch.f86y[3][2], patch.f85x[3][1], patch.f86y[3][1], patch.f85x[3][0], patch.f86y[3][0]);
            this.state.curveTo(patch.f85x[2][0], patch.f86y[2][0], patch.f85x[1][0], patch.f86y[1][0], patch.f85x[0][0], patch.f86y[0][0]);
            this.state.closePath();
            this.out.fill(this.state, false);
            this.state.clearPath();
            return;
        }
        GfxPatchMeshShading.GfxPatch patch00 = new GfxPatchMeshShading.GfxPatch();
        GfxPatchMeshShading.GfxPatch patch01 = new GfxPatchMeshShading.GfxPatch();
        GfxPatchMeshShading.GfxPatch patch10 = new GfxPatchMeshShading.GfxPatch();
        GfxPatchMeshShading.GfxPatch patch11 = new GfxPatchMeshShading.GfxPatch();
        for (int i2 = 0; i2 < 4; i2++) {
            xx[i2][0] = patch.f85x[i2][0];
            yy[i2][0] = patch.f86y[i2][0];
            xx[i2][1] = 0.5f * (patch.f85x[i2][0] + patch.f85x[i2][1]);
            yy[i2][1] = 0.5f * (patch.f86y[i2][0] + patch.f86y[i2][1]);
            float xxm = 0.5f * (patch.f85x[i2][1] + patch.f85x[i2][2]);
            float yym = 0.5f * (patch.f86y[i2][1] + patch.f86y[i2][2]);
            xx[i2][6] = 0.5f * (patch.f85x[i2][2] + patch.f85x[i2][3]);
            yy[i2][6] = 0.5f * (patch.f86y[i2][2] + patch.f86y[i2][3]);
            xx[i2][2] = 0.5f * (xx[i2][1] + xxm);
            yy[i2][2] = 0.5f * (yy[i2][1] + yym);
            xx[i2][5] = 0.5f * (xx[i2][6] + xxm);
            yy[i2][5] = 0.5f * (yy[i2][6] + yym);
            float[] fArr = xx[i2];
            float[] fArr2 = xx[i2];
            float f = 0.5f * (xx[i2][2] + xx[i2][5]);
            fArr2[4] = f;
            fArr[3] = f;
            float[] fArr3 = yy[i2];
            float[] fArr4 = yy[i2];
            float f2 = 0.5f * (yy[i2][2] + yy[i2][5]);
            fArr4[4] = f2;
            fArr3[3] = f2;
            xx[i2][7] = patch.f85x[i2][3];
            yy[i2][7] = patch.f86y[i2][3];
        }
        for (int i3 = 0; i3 < 4; i3++) {
            patch00.f85x[0][i3] = xx[0][i3];
            patch00.f86y[0][i3] = yy[0][i3];
            patch00.f85x[1][i3] = 0.5f * (xx[0][i3] + xx[1][i3]);
            patch00.f86y[1][i3] = 0.5f * (yy[0][i3] + yy[1][i3]);
            float xxm2 = 0.5f * (xx[1][i3] + xx[2][i3]);
            float yym2 = 0.5f * (yy[1][i3] + yy[2][i3]);
            patch10.f85x[2][i3] = 0.5f * (xx[2][i3] + xx[3][i3]);
            patch10.f86y[2][i3] = 0.5f * (yy[2][i3] + yy[3][i3]);
            patch00.f85x[2][i3] = 0.5f * (patch00.f85x[1][i3] + xxm2);
            patch00.f86y[2][i3] = 0.5f * (patch00.f86y[1][i3] + yym2);
            patch10.f85x[1][i3] = 0.5f * (patch10.f85x[2][i3] + xxm2);
            patch10.f86y[1][i3] = 0.5f * (patch10.f86y[2][i3] + yym2);
            patch00.f85x[3][i3] = 0.5f * (patch00.f85x[2][i3] + patch10.f85x[1][i3]);
            patch00.f86y[3][i3] = 0.5f * (patch00.f86y[2][i3] + patch10.f86y[1][i3]);
            patch10.f85x[0][i3] = patch00.f85x[3][i3];
            patch10.f86y[0][i3] = patch00.f86y[3][i3];
            patch10.f85x[3][i3] = xx[3][i3];
            patch10.f86y[3][i3] = yy[3][i3];
        }
        for (int i4 = 4; i4 < 8; i4++) {
            patch01.f85x[0][i4 - 4] = xx[0][i4];
            patch01.f86y[0][i4 - 4] = yy[0][i4];
            patch01.f85x[1][i4 - 4] = 0.5f * (xx[0][i4] + xx[1][i4]);
            patch01.f86y[1][i4 - 4] = 0.5f * (yy[0][i4] + yy[1][i4]);
            float xxm3 = 0.5f * (xx[1][i4] + xx[2][i4]);
            float yym3 = 0.5f * (yy[1][i4] + yy[2][i4]);
            patch11.f85x[2][i4 - 4] = 0.5f * (xx[2][i4] + xx[3][i4]);
            patch11.f86y[2][i4 - 4] = 0.5f * (yy[2][i4] + yy[3][i4]);
            patch01.f85x[2][i4 - 4] = 0.5f * (patch01.f85x[1][i4 - 4] + xxm3);
            patch01.f86y[2][i4 - 4] = 0.5f * (patch01.f86y[1][i4 - 4] + yym3);
            patch11.f85x[1][i4 - 4] = 0.5f * (patch11.f85x[2][i4 - 4] + xxm3);
            patch11.f86y[1][i4 - 4] = 0.5f * (patch11.f86y[2][i4 - 4] + yym3);
            patch01.f85x[3][i4 - 4] = 0.5f * (patch01.f85x[2][i4 - 4] + patch11.f85x[1][i4 - 4]);
            patch01.f86y[3][i4 - 4] = 0.5f * (patch01.f86y[2][i4 - 4] + patch11.f86y[1][i4 - 4]);
            patch11.f85x[0][i4 - 4] = patch01.f85x[3][i4 - 4];
            patch11.f86y[0][i4 - 4] = patch01.f86y[3][i4 - 4];
            patch11.f85x[3][i4 - 4] = xx[3][i4];
            patch11.f86y[3][i4 - 4] = yy[3][i4];
        }
        for (int i5 = 0; i5 < nComps; i5++) {
            patch00.color[0][0][i5] = patch.color[0][0][i5];
            patch00.color[0][1][i5] = (patch.color[0][0][i5] + patch.color[0][1][i5]) / 2.0d;
            patch01.color[0][0][i5] = patch00.color[0][1][i5];
            patch01.color[0][1][i5] = patch.color[0][1][i5];
            patch01.color[1][1][i5] = (patch.color[0][1][i5] + patch.color[1][1][i5]) / 2.0d;
            patch11.color[0][1][i5] = patch01.color[1][1][i5];
            patch11.color[1][1][i5] = patch.color[1][1][i5];
            patch11.color[1][0][i5] = (patch.color[1][1][i5] + patch.color[1][0][i5]) / 2.0d;
            patch10.color[1][1][i5] = patch11.color[1][0][i5];
            patch10.color[1][0][i5] = patch.color[1][0][i5];
            patch10.color[0][0][i5] = (patch.color[1][0][i5] + patch.color[0][0][i5]) / 2.0d;
            patch00.color[1][0][i5] = patch10.color[0][0][i5];
            patch00.color[1][1][i5] = (patch00.color[1][0][i5] + patch01.color[1][1][i5]) / 2.0d;
            patch01.color[1][0][i5] = patch00.color[1][1][i5];
            patch11.color[0][0][i5] = patch00.color[1][1][i5];
            patch10.color[0][1][i5] = patch00.color[1][1][i5];
        }
        fillPatch(patch00, shading, depth + 1);
        fillPatch(patch10, shading, depth + 1);
        fillPatch(patch01, shading, depth + 1);
        fillPatch(patch11, shading, depth + 1);
    }

    private void doEndPath() {
        if (this.state.isCurPt() && this.clip != 0) {
            this.state.clip();
            if (this.clip == 1) {
                this.out.clip(this.state);
            } else if (this.clip == 2) {
                this.out.eoClip(this.state);
            }
        }
        this.clip = 0;
        this.state.clearPath();
    }

    private void opClip(PDFObject[] args, int numArgs) {
        this.clip = 1;
    }

    private void opEOClip(PDFObject[] args, int numArgs) {
        this.clip = 2;
    }

    private void opBeginText(PDFObject[] args, int numArgs) {
        this.state.setTextMat(1.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f);
        this.state.textMoveTo(0.0f, 0.0f);
        this.out.updateTextMat(this.state);
        this.out.updateTextPos(this.state);
        this.fontChanged = true;
    }

    private void opEndText(PDFObject[] args, int numArgs) {
        this.out.endTextObject(this.state);
    }

    private void opSetCharSpacing(PDFObject[] args, int numArgs) {
        this.state.setCharSpace(args[0].floatValue());
        this.out.updateCharSpace(this.state);
    }

    private void opSetFont(PDFObject[] args, int numArgs) {
        GfxFont font = this.res.lookupFont((String) args[0].obj);
        if (font != null) {
            this.state.setFont(font, args[1].floatValue());
            this.fontChanged = true;
        }
    }

    private void opSetTextLeading(PDFObject[] args, int numArgs) {
        this.state.setLeading(args[0].floatValue());
    }

    private void opSetTextRender(PDFObject[] args, int numArgs) {
        this.state.setRender(args[0].intValue());
        this.out.updateRender(this.state);
    }

    private void opSetTextRise(PDFObject[] args, int numArgs) {
        this.state.setRise(args[0].floatValue());
        this.out.updateRise(this.state);
    }

    private void opSetWordSpacing(PDFObject[] args, int numArgs) {
        this.state.setWordSpace(args[0].floatValue());
        this.out.updateWordSpace(this.state);
    }

    private void opSetHorizScaling(PDFObject[] args, int numArgs) {
        this.state.setHorizScaling(args[0].floatValue());
        this.out.updateHorizScaling(this.state);
        this.fontChanged = true;
    }

    private void opTextMove(PDFObject[] args, int numArgs) {
        float tx = this.state.getLineX() + args[0].floatValue();
        float ty = this.state.getLineY() + args[1].floatValue();
        this.state.textMoveTo(tx, ty);
        this.out.updateTextPos(this.state);
    }

    private void opTextMoveSet(PDFObject[] args, int numArgs) {
        float tx = this.state.getLineX() + args[0].floatValue();
        float ty = args[1].floatValue();
        this.state.setLeading(-ty);
        this.state.textMoveTo(tx, ty + this.state.getLineY());
        this.out.updateTextPos(this.state);
    }

    private void opSetTextMatrix(PDFObject[] args, int numArgs) {
        this.state.setTextMat(args[0].floatValue(), args[1].floatValue(), args[2].floatValue(), args[3].floatValue(), args[4].floatValue(), args[5].floatValue());
        this.state.textMoveTo(0.0f, 0.0f);
        this.out.updateTextMat(this.state);
        this.out.updateTextPos(this.state);
        this.fontChanged = true;
    }

    private void opTextNextLine(PDFObject[] args, int numArgs) {
        float tx = this.state.getLineX();
        float ty = this.state.getLineY() - this.state.getLeading();
        this.state.textMoveTo(tx, ty);
        this.out.updateTextPos(this.state);
    }

    private void opShowText(PDFObject[] args, int numArgs) {
        if (this.state.getFont() == null) {
            PDFError.error(getPos(), "No font in show");
            return;
        }
        if (this.fontChanged) {
            this.out.updateFont(this.state);
            this.fontChanged = false;
        }
        this.out.beginStringOp(this.state);
        doShowText(((PDFString) args[0].obj).getString());
        this.out.endStringOp(this.state);
    }

    private void opMoveShowText(PDFObject[] args, int numArgs) {
        if (this.state.getFont() == null) {
            PDFError.error(getPos(), "No font in move/show");
            return;
        }
        if (this.fontChanged) {
            this.out.updateFont(this.state);
            this.fontChanged = false;
        }
        float tx = this.state.getLineX();
        float ty = this.state.getLineY() - this.state.getLeading();
        this.state.textMoveTo(tx, ty);
        this.out.updateTextPos(this.state);
        this.out.beginStringOp(this.state);
        doShowText(((PDFString) args[0].obj).getString());
        this.out.endStringOp(this.state);
    }

    private void opMoveSetShowText(PDFObject[] args, int numArgs) {
        if (this.state.getFont() == null) {
            PDFError.error(getPos(), "No font in move/set/show");
            return;
        }
        if (this.fontChanged) {
            this.out.updateFont(this.state);
            this.fontChanged = false;
        }
        this.state.setWordSpace(args[0].floatValue());
        this.state.setCharSpace(args[1].floatValue());
        float tx = this.state.getLineX();
        float ty = this.state.getLineY() - this.state.getLeading();
        this.state.textMoveTo(tx, ty);
        this.out.updateWordSpace(this.state);
        this.out.updateCharSpace(this.state);
        this.out.updateTextPos(this.state);
        this.out.beginStringOp(this.state);
        doShowText(((PDFString) args[2].obj).getString());
        this.out.endStringOp(this.state);
    }

    private void opShowSpaceText(PDFObject[] args, int numArgs) {
        GfxFont font = this.state.getFont();
        if (font == null) {
            PDFError.error(getPos(), "No font in show/space");
            return;
        }
        if (this.fontChanged) {
            this.out.updateFont(this.state);
            this.fontChanged = false;
        }
        this.out.beginStringOp(this.state);
        if (this.out.fastText()) {
            showSpaceTextStringFast(args, numArgs);
            return;
        }
        int wMode = this.state.getFont().getWMode();
        float fontSize = Math.abs(this.state.getFontSize());
        PDFArray a = (PDFArray) args[0].obj;
        int len = a.getLength();
        for (int i = 0; i < len; i++) {
            Object obj = a.get(i);
            if (obj instanceof Number) {
                float shift = ((Number) obj).floatValue();
                if (wMode != 0) {
                    this.state.textShift(0.0f, ((-shift) * fontSize) / 1000.0f);
                } else {
                    this.state.textShift(((-shift) * fontSize) / 1000.0f, 0.0f);
                }
            } else if (obj instanceof PDFString) {
                doShowText(((PDFString) obj).getString());
            } else {
                PDFError.error(getPos(), "Element of show/space array must be number or string");
            }
        }
        this.out.endStringOp(this.state);
    }

    private void showSpaceTextStringFast(PDFObject[] args, int numArgs) {
        int totalNumChars;
        int[] u = new int[8];
        this.out.beginString(this.state, null);
        Gfx8BitFont font = (Gfx8BitFont) this.state.getFont();
        float fontSize = Math.abs(this.state.getFontSize());
        PDFArray a = (PDFArray) args[0].obj;
        int len = a.getLength();
        FPoint startPoint = new FPoint(this.state.getCurX(), this.state.getCurY());
        int totalNumChars2 = 0;
        float maxTdx = 0.0f;
        float tdx = 0.0f;
        for (int i = 0; i < len; i++) {
            Object obj = a.getFast(i);
            if (obj instanceof Number) {
                int shift = ((Number) obj).intValue();
                tdx -= shift * fontSize;
            } else if (obj instanceof PDFString) {
                String s = ((PDFString) obj).getString();
                int numChars = s.length();
                int j = 0;
                while (true) {
                    totalNumChars = totalNumChars2;
                    if (j >= numChars) {
                        break;
                    }
                    int glyph = s.charAt(j) & 255;
                    font.getCharUnicode(glyph, u);
                    int glyphWidth = (int) (font.getWidth(glyph) * fontSize);
                    this.textBuffer[totalNumChars] = (char) u[0];
                    this.glyphBuffer[totalNumChars] = (char) glyph;
                    totalNumChars2 = totalNumChars + 1;
                    this.xPtsBuffer[totalNumChars] = startPoint.f52x + this.state.textTransformDeltaX(tdx / 1000.0f);
                    tdx += glyphWidth;
                    maxTdx = tdx;
                    j++;
                }
                totalNumChars2 = totalNumChars;
            } else {
                PDFError.error(getPos(), "Element of show/space array must be number or string");
            }
        }
        this.xPtsBuffer[totalNumChars2] = startPoint.f52x + this.state.textTransformDeltaX(maxTdx / 1000.0f);
        this.out.drawStringFast(this.state, this.textBuffer, this.glyphBuffer, this.xPtsBuffer, startPoint.f53y, totalNumChars2);
        this.state.shift(this.state.textTransformDeltaX(tdx / 1000.0f), 0.0f);
        this.out.endString(this.state);
    }

    private void doShowText(String s) {
        float dx;
        float dy;
        GfxFont font = this.state.getFont();
        float fontSize = this.state.getFontSize();
        int wMode = font.getWMode();
        if (this.out.useDrawChar()) {
            this.out.beginString(this.state, s);
        }
        if (font.getType() == 5) {
            doShowTextType3(s, font);
        } else if (this.out.useDrawChar()) {
            float riseY = this.state.getRise();
            int i = 0;
            int len = s.length();
            float startPointX = this.state.getCurX();
            float startPointY = this.state.getCurY();
            float[] textMat = this.state.getTextMat();
            float offsetY = 0.0f;
            float offsetX = 0.0f;
            while (len > 0) {
                font.getNextChar(this.gfxFontChar, s, i, len);
                if (this.gfxFontChar.uLen == 0) {
                    this.gfxFontChar.f75u[0] = this.gfxFontChar.code;
                    this.gfxFontChar.uLen = 1;
                }
                if (wMode != 0) {
                    dx = (this.gfxFontChar.f72dx * fontSize) / 1000.0f;
                    dy = ((this.gfxFontChar.f73dy * fontSize) / 1000.0f) + this.state.getCharSpace();
                    if (this.gfxFontChar.f74n == 1 && s.charAt(i) == ' ') {
                        dy += this.state.getWordSpace();
                    }
                } else {
                    float dx2 = ((this.gfxFontChar.f72dx * fontSize) / 1000.0f) + this.state.getCharSpace();
                    if (this.gfxFontChar.f74n == 1 && s.charAt(i) == ' ') {
                        dx2 += this.state.getWordSpace();
                    }
                    dx = dx2 * this.state.getHorizScaling();
                    dy = (this.gfxFontChar.f73dy * fontSize) / 1000.0f;
                }
                float tdX = (textMat[0] * dx) + (textMat[2] * dy);
                float tdY = (textMat[1] * dx) + (textMat[3] * dy);
                float originX = (this.gfxFontChar.originX * fontSize) / 1000.0f;
                float originY = (this.gfxFontChar.originY * fontSize) / 1000.0f;
                float tOriginX = (textMat[0] * originX) + (textMat[2] * originY);
                float tOriginY = (textMat[1] * originX) + (textMat[3] * originY);
                float tOffsetX = (textMat[0] * offsetX) + (textMat[2] * (offsetY + riseY));
                float tOffsetY = (textMat[1] * offsetX) + (textMat[3] * (offsetY + riseY));
                this.out.drawChar(this.state, startPointX + tOffsetX, startPointY + tOffsetY, tdX, tdY, tOriginX, tOriginY, (char) this.gfxFontChar.code, this.gfxFontChar.f74n, (char) this.gfxFontChar.f75u[0]);
                offsetX += dx;
                offsetY += dy;
                i += this.gfxFontChar.f74n;
                len -= this.gfxFontChar.f74n;
            }
            float tOffsetX2 = (textMat[0] * offsetX) + (textMat[2] * offsetY);
            float tOffsetY2 = (textMat[1] * offsetX) + (textMat[3] * offsetY);
            this.state.shift(tOffsetX2, tOffsetY2);
        }
        if (this.out.useDrawChar()) {
            this.out.endString(this.state);
        }
    }

    private void doShowTextType3(String s, GfxFont font) {
        float[] oldCTM = new float[6];
        float[] newCTM = new float[6];
        float fontSize = this.state.getFontSize();
        float[] mat = this.state.getfloatCTM();
        for (int i = 0; i < 6; i++) {
            oldCTM[i] = mat[i];
        }
        float[] mat2 = this.state.getTextMat();
        newCTM[0] = (mat2[0] * oldCTM[0]) + (mat2[1] * oldCTM[2]);
        newCTM[1] = (mat2[0] * oldCTM[1]) + (mat2[1] * oldCTM[3]);
        newCTM[2] = (mat2[2] * oldCTM[0]) + (mat2[3] * oldCTM[2]);
        newCTM[3] = (mat2[2] * oldCTM[1]) + (mat2[3] * oldCTM[3]);
        newCTM[0] = newCTM[0] * fontSize;
        newCTM[1] = newCTM[1] * fontSize;
        newCTM[2] = newCTM[2] * fontSize;
        newCTM[3] = newCTM[3] * fontSize;
        newCTM[0] = newCTM[0] * this.state.getHorizScaling();
        newCTM[2] = newCTM[2] * this.state.getHorizScaling();
        float[] fmat = font.getFontMatrix();
        newCTM[0] = (fmat[0] * newCTM[0]) + (fmat[1] * newCTM[2]);
        newCTM[1] = (fmat[0] * newCTM[1]) + (fmat[1] * newCTM[3]);
        newCTM[2] = (fmat[2] * newCTM[0]) + (fmat[3] * newCTM[2]);
        newCTM[3] = (fmat[2] * newCTM[1]) + (fmat[3] * newCTM[3]);
        this.out.beginString(this.state, s);
        float curX = this.state.getCurX();
        float curY = this.state.getCurY();
        float lineX = this.state.getLineX();
        float lineY = this.state.getLineY();
        int i2 = 0;
        int len = s.length();
        while (len > 0) {
            font.getNextChar(this.gfxFontChar, s, i2, len);
            float dx = ((this.gfxFontChar.f72dx * this.state.getFontSize()) / 1000.0f) + this.state.getCharSpace();
            if (this.gfxFontChar.f74n == 1 && s.charAt(i2) == ' ') {
                dx += this.state.getWordSpace();
            }
            float dx2 = dx * this.state.getHorizScaling();
            float dy = (this.gfxFontChar.f73dy * this.state.getFontSize()) / 1000.0f;
            FPoint td = this.state.textTransformDelta(dx2, dy);
            this.out.drawCharType3(this.state, curX, curY, td.f52x, td.f53y, 0.0f, 0.0f, (char) this.gfxFontChar.code, this.gfxFontChar.f74n, (char) this.gfxFontChar.f75u[0], newCTM);
            curX += td.f52x;
            curY += td.f53y;
            this.state.moveTo(curX, curY);
            this.state.textSetPos(lineX, lineY);
            i2 += this.gfxFontChar.f74n;
            len -= this.gfxFontChar.f74n;
        }
        this.out.endString(this.state);
    }

    private void opXObject(PDFObject[] args, int numArgs) {
        Bitmap bm;
        boolean bSmallTransform = this.out.isSmallTransform(this.state);
        String name = (String) args[0].obj;
        Object obj1 = this.res.lookupXObject(name);
        if (obj1 != null) {
            if (!(obj1 instanceof PDFStream)) {
                PDFError.error(getPos(), "XObject '" + name + "' is wrong type");
                return;
            }
            PDFStream str = (PDFStream) obj1;
            Object obj2 = str.getDict().lookup("/Subtype");
            if (obj2 == "/Image") {
                if (this.out.needNonText()) {
                    if (bSmallTransform) {
                        this.out.incNumSmallImages();
                    }
                    Object refObj = this.res.lookupXObjectNF(name);
                    if (this.state.getRender() < 4) {
                        doImage(refObj, str, false, true);
                        return;
                    }
                    ImageObj imgObj = doImage(refObj, str, false, false);
                    if (imgObj != null) {
                        ((RenderOutputDev) this.out).finalizeLoadingObjs();
                        Vector<RenderObj> tempObjs = ((RenderOutputDev) this.out).getObjs();
                        XYRect bbox = null;
                        Enumeration<RenderObj> en = tempObjs.elements();
                        while (en.hasMoreElements()) {
                            RenderObj ro = en.nextElement();
                            if (ro.getFlag((char) 2)) {
                                if (bbox == null) {
                                    bbox = new XYRect(ro.userBBox);
                                } else {
                                    bbox.union(ro.userBBox);
                                }
                            }
                        }
                        if (bbox != null && imgObj.encImgObj != null && imgObj.encImgObj.getBitmap() == null) {
                            try {
                                EncodedImage encImg = imgObj.encImgObj.makeEncodedImage(null, imgObj.userBBox.width, imgObj.userBBox.height, 8, 8, 0, 0);
                                imgObj.encImgObj.setEncodedImage(encImg);
                                int textX = bbox.f166x + (bbox.width / 2);
                                int textY = bbox.f167y + (bbox.height / 2);
                                float imageXPct = (textX - imgObj.userBBox.f166x) / imgObj.userBBox.width;
                                float imageYPct = (textY - imgObj.userBBox.f167y) / imgObj.userBBox.height;
                                float imageXPct2 = Math.min(Math.max(0.0f, imageXPct), 0.99f);
                                float imageYPct2 = Math.min(Math.max(0.0f, imageYPct), 0.99f);
                                if (bbox.f166x < imgObj.userBBox.f166x + imgObj.userBBox.width && bbox.f166x + bbox.width > imgObj.userBBox.f166x && bbox.f167y < imgObj.userBBox.f167y + imgObj.userBBox.height && bbox.f167y + bbox.height > imgObj.userBBox.f167y && (bm = imgObj.encImgObj.getBitmap()) != null) {
                                    int pixelX = (int) (bm.getWidth() * imageXPct2);
                                    int pixelY = (int) (bm.getHeight() * imageYPct2);
                                    int color = bm.getPixel(pixelX, pixelY) & ViewCompat.MEASURED_SIZE_MASK;
                                    Enumeration<RenderObj> en2 = tempObjs.elements();
                                    while (en2.hasMoreElements()) {
                                        RenderObj ro2 = en2.nextElement();
                                        if (ro2.getFlag((char) 2)) {
                                            ro2.clearFlag((char) 2);
                                            ro2.color = color;
                                        }
                                    }
                                    return;
                                }
                                return;
                            } catch (Exception e) {
                                return;
                            }
                        }
                        return;
                    }
                    return;
                }
                return;
            }
            if (obj2 == "/Form") {
                Object refObj2 = this.res.lookupXObjectNF(name);
                if (this.out.useDrawForm() && (refObj2 instanceof PDFRef)) {
                    this.out.drawForm((PDFRef) refObj2);
                    return;
                } else {
                    doForm(str);
                    return;
                }
            }
            if (obj2 == "/PS") {
                Object obj3 = str.getDict().lookup("/Level1");
                this.out.psXObject(str, obj3 instanceof PDFStream ? (PDFStream) obj3 : null);
            } else if ((obj2 instanceof String) && ((String) obj2).startsWith(Account.DIR_ROOT)) {
                PDFError.error(getPos(), "Unknown XObject subtype '" + ((String) obj2) + "'");
            } else {
                PDFError.error(getPos(), "XObject subtype is missing or wrong type");
            }
        }
    }

    private ImageObj doImage(Object ref, PDFStream str, boolean inlineImg, boolean bAddToList) {
        GfxColorSpace colorSpace;
        ImageObj imgObj;
        GfxColorSpace maskColorSpace;
        Object obj2;
        Object obj3;
        int[] maskColors = new int[64];
        PDFStream.ImageParams imgParams = str.getImageParams();
        int bits = imgParams.bits;
        PDFDict dict = str.getDict();
        Object obj1 = dict.lookup("/Width");
        if (obj1 == null) {
            obj1 = dict.lookup("/W");
        }
        if (!(obj1 instanceof Integer)) {
            PDFError.error(getPos(), "Bad image parameters");
            return null;
        }
        int width = ((Integer) obj1).intValue();
        Object obj4 = dict.lookup("/Height");
        if (obj4 == null) {
            obj4 = dict.lookup("/H");
        }
        if (!(obj4 instanceof Integer)) {
            PDFError.error(getPos(), "Bad image parameters");
            return null;
        }
        int height = ((Integer) obj4).intValue();
        Object obj5 = dict.lookup("/ImageMask");
        if (obj5 == null) {
            obj5 = dict.lookup("/IM");
        }
        boolean mask = false;
        if (obj5 instanceof Boolean) {
            mask = ((Boolean) obj5).booleanValue();
        } else if (obj5 != null) {
            PDFError.error(getPos(), "Bad image parameters");
            return null;
        }
        if (bits == 0) {
            Object obj6 = dict.lookup("/BitsPerComponent");
            if (obj6 == null) {
                obj6 = dict.lookup("/BPC");
            }
            if (obj6 instanceof Integer) {
                bits = ((Integer) obj6).intValue();
            } else if (mask) {
                bits = 1;
            } else {
                PDFError.error(getPos(), "Bad image parameters");
                return null;
            }
        }
        if (mask) {
            if (bits != 1) {
                PDFError.error(getPos(), "Bad image parameters");
                return null;
            }
            boolean invert = false;
            Object obj7 = dict.lookup("/Decode");
            if (obj7 == null) {
                obj7 = dict.lookup("/D");
            }
            if (obj7 instanceof PDFArray) {
                Object obj8 = ((PDFArray) obj7).get(0);
                if ((obj8 instanceof Integer) && ((Integer) obj8).intValue() == 1) {
                    invert = true;
                }
            } else if (obj7 != null) {
                PDFError.error(getPos(), "Bad image parameters");
                return null;
            }
            imgObj = this.out.drawImageMask(this.state, ref, str, width, height, invert, inlineImg, bAddToList);
        } else {
            Object obj9 = dict.lookupNF("/ColorSpace");
            if (obj9 == null) {
                obj9 = dict.lookupNF("/CS");
            }
            if ((obj9 instanceof String) && ((String) obj9).startsWith(Account.DIR_ROOT) && (obj3 = this.res.lookupColorSpaceNF((String) obj9)) != null) {
                obj9 = obj3;
            }
            if (obj9 instanceof PDFRef) {
                colorSpace = this.res.getColorSpaceViaRefCache((PDFRef) obj9);
            } else if (obj9 != null) {
                colorSpace = this.res.getColorSpaceViaNameCache(obj9);
            } else if (imgParams.csMode == 1) {
                colorSpace = new GfxDeviceGrayColorSpace();
            } else if (imgParams.csMode == 2) {
                colorSpace = new GfxDeviceRGBColorSpace();
            } else if (imgParams.csMode == 3) {
                colorSpace = new GfxDeviceCMYKColorSpace();
            } else {
                colorSpace = null;
            }
            if (colorSpace == null) {
                PDFError.error(getPos(), "Bad image parameters");
                return null;
            }
            Object obj10 = dict.lookup("/Decode");
            if (obj10 == null) {
                obj10 = dict.lookup("/D");
            }
            try {
                int hash = GfxImageColorMap.makeHashCode(bits, obj10, colorSpace);
                GfxImageColorMap colorMap = this.xref.colorMapCacheGet(hash);
                if (colorMap == null) {
                    colorMap = new GfxImageColorMap(bits, obj10, colorSpace);
                    this.xref.colorMapCachePut(hash, colorMap);
                }
                boolean haveSoftMask = false;
                int haveExplicitMask = 0;
                int haveColorKeyMask = 0;
                PDFStream maskStr = null;
                int maskHeight = 0;
                int maskWidth = 0;
                boolean maskInvert = false;
                GfxImageColorMap maskColorMap = null;
                Object maskObj = dict.lookup("/Mask");
                Object smaskObj = dict.lookup("/SMask");
                if (smaskObj instanceof PDFStream) {
                    if (inlineImg) {
                        PDFError.error(getPos(), "Bad image parameters");
                        return null;
                    }
                    maskStr = (PDFStream) smaskObj;
                    PDFDict maskDict = maskStr.getDict();
                    Object obj11 = maskDict.lookup("/Width");
                    if (obj11 == null) {
                        obj11 = maskDict.lookup("/W");
                    }
                    if (!(obj11 instanceof Integer)) {
                        PDFError.error(getPos(), "Bad image parameters");
                        return null;
                    }
                    maskWidth = ((Integer) obj11).intValue();
                    Object obj12 = maskDict.lookup("/Height");
                    if (obj12 == null) {
                        obj12 = maskDict.lookup("/H");
                    }
                    if (!(obj12 instanceof Integer)) {
                        PDFError.error(getPos(), "Bad image parameters");
                        return null;
                    }
                    maskHeight = ((Integer) obj12).intValue();
                    Object obj13 = maskDict.lookup("/BitsPerComponent");
                    if (obj13 == null) {
                        obj13 = maskDict.lookup("/BPC");
                    }
                    if (!(obj13 instanceof Integer)) {
                        PDFError.error(getPos(), "Bad image parameters");
                        return null;
                    }
                    int maskBits = ((Integer) obj13).intValue();
                    Object obj14 = maskDict.lookupNF("/ColorSpace");
                    if (obj14 == null) {
                        obj14 = maskDict.lookupNF("/CS");
                    }
                    if ((obj14 instanceof String) && ((String) obj14).startsWith(Account.DIR_ROOT) && (obj2 = this.res.lookupColorSpaceNF((String) obj14)) != null) {
                        obj14 = obj2;
                    }
                    if (obj14 instanceof PDFRef) {
                        maskColorSpace = this.res.getColorSpaceViaRefCache((PDFRef) obj14);
                    } else {
                        maskColorSpace = this.res.getColorSpaceViaNameCache(obj14);
                    }
                    if (maskColorSpace == null || maskColorSpace.getMode() != 0) {
                        PDFError.error(getPos(), "Bad image parameters");
                        return null;
                    }
                    Object obj15 = maskDict.lookup("/Decode");
                    if (obj15 == null) {
                        obj15 = maskDict.lookup("/D");
                    }
                    try {
                        int hash2 = GfxImageColorMap.makeHashCode(maskBits, obj15, maskColorSpace);
                        maskColorMap = this.xref.colorMapCacheGet(hash2);
                        if (maskColorMap == null) {
                            GfxImageColorMap maskColorMap2 = new GfxImageColorMap(maskBits, obj15, maskColorSpace);
                            try {
                                this.xref.colorMapCachePut(hash2, maskColorMap2);
                                maskColorMap = maskColorMap2;
                            } catch (SyntaxException e) {
                                exc = e;
                                PDFError.error(getPos(), exc.getMessage());
                                return null;
                            }
                        }
                        haveSoftMask = true;
                    } catch (SyntaxException e2) {
                        exc = e2;
                    }
                } else if (maskObj instanceof PDFArray) {
                    PDFArray a = (PDFArray) maskObj;
                    for (int i = 0; i < a.getLength() && i < 64; i++) {
                        Object obj16 = a.get(i);
                        if (obj16 instanceof Integer) {
                            maskColors[i] = ((Integer) obj16).intValue();
                        } else {
                            maskColors[i] = 0;
                        }
                    }
                    haveColorKeyMask = 1;
                } else if (maskObj instanceof PDFStream) {
                    if (inlineImg) {
                        PDFError.error(getPos(), "Bad image parameters");
                        return null;
                    }
                    maskStr = (PDFStream) maskObj;
                    PDFDict maskDict2 = maskStr.getDict();
                    Object obj17 = maskDict2.lookup("/Width");
                    if (obj17 == null) {
                        obj17 = maskDict2.lookup("/W");
                    }
                    if (!(obj17 instanceof Integer)) {
                        PDFError.error(getPos(), "Bad image parameters");
                        return null;
                    }
                    maskWidth = ((Integer) obj17).intValue();
                    Object obj18 = maskDict2.lookup("/Height");
                    if (obj18 == null) {
                        obj18 = maskDict2.lookup("/H");
                    }
                    if (!(obj18 instanceof Integer)) {
                        PDFError.error(getPos(), "Bad image parameters");
                        return null;
                    }
                    maskHeight = ((Integer) obj18).intValue();
                    Object obj19 = maskDict2.lookup("/ImageMask");
                    if (obj19 == null) {
                        obj19 = maskDict2.lookup("/IM");
                    }
                    if (!(obj19 instanceof Boolean) || !((Boolean) obj19).booleanValue()) {
                        PDFError.error(getPos(), "Bad image parameters");
                        return null;
                    }
                    maskInvert = false;
                    Object obj20 = maskDict2.lookup("/Decode");
                    if (obj20 == null) {
                        obj20 = maskDict2.lookup("/D");
                    }
                    if (obj20 instanceof PDFArray) {
                        Object obj21 = ((PDFArray) obj20).get(0);
                        if ((obj21 instanceof Integer) && ((Integer) obj21).intValue() == 1) {
                            maskInvert = true;
                        }
                    } else if (obj20 != null) {
                        PDFError.error(getPos(), "Bad image parameters");
                        return null;
                    }
                    GfxColorSpace maskColorSpace2 = new GfxDeviceGrayColorSpace();
                    try {
                        GfxImageColorMap maskColorMap3 = new GfxImageColorMap(1, null, maskColorSpace2);
                        try {
                            maskColorMap3.decodeLow[0] = 1.0d;
                            maskColorMap3.decodeRange[0] = -1.0d;
                            maskColorMap3.lookup[0][0] = GfxColor.dblToCol(1.0d);
                            maskColorMap3.lookup[0][1] = GfxColor.dblToCol(0.0d);
                            maskColorMap = maskColorMap3;
                        } catch (SyntaxException e3) {
                            maskColorMap = maskColorMap3;
                        }
                    } catch (SyntaxException e4) {
                    }
                    haveExplicitMask = 1;
                }
                if (haveSoftMask) {
                    imgObj = this.out.drawSoftMaskedImage(this.out.pdfObserver, this.state, ref, str, width, height, colorMap, maskStr, maskWidth, maskHeight, maskColorMap, bAddToList);
                } else if (haveExplicitMask != 0) {
                    if (width == maskWidth && height == maskHeight) {
                        imgObj = this.out.drawMaskedImage(this.state, ref, str, width, height, colorMap, maskStr, maskWidth, maskHeight, maskInvert, bAddToList);
                    } else {
                        imgObj = this.out.drawSoftMaskedImage(this.out.pdfObserver, this.state, ref, str, width, height, colorMap, maskStr, maskWidth, maskHeight, maskColorMap, bAddToList);
                    }
                } else {
                    if (this.state.getBlendMode() != 0) {
                        haveColorKeyMask = 0;
                    }
                    imgObj = this.out.drawImage(this.state, ref, str, width, height, colorMap, haveColorKeyMask != 0 ? maskColors : null, inlineImg, bAddToList);
                }
            } catch (SyntaxException exc) {
                PDFError.error(getPos(), exc.getMessage());
                return null;
            }
        }
        int i2 = width * height;
        if (i2 > 1000) {
        }
        return imgObj;
    }

    private void doForm(PDFStream str) {
        PDFDict resDict;
        float[] m = new float[6];
        float[] bbox = new float[4];
        if (this.formDepth <= 20) {
            PDFDict dict = str.getDict();
            Object obj1 = dict.lookup("/FormType");
            if (obj1 != null && ((!(obj1 instanceof Number) || ((Number) obj1).floatValue() != 1.0d) && (!(obj1 instanceof Integer) || ((Integer) obj1).intValue() != 1))) {
                PDFError.error(getPos(), "Unknown form type");
                return;
            }
            Object obj2 = dict.lookup("/BBox");
            if (!(obj2 instanceof PDFArray) || ((PDFArray) obj2).getLength() != 4) {
                PDFError.error(getPos(), "Bad form bounding box");
                return;
            }
            PDFArray bboxArray = (PDFArray) obj2;
            for (int i = 0; i < 4; i++) {
                Object obj3 = bboxArray.get(i);
                if (!(obj3 instanceof Number)) {
                    PDFError.error(getPos(), "Bad form bounding box");
                    return;
                }
                bbox[i] = ((Number) obj3).floatValue();
            }
            Object obj4 = dict.lookup("/Matrix");
            if ((obj4 instanceof PDFArray) && ((PDFArray) obj4).getLength() == 6) {
                PDFArray matrix = (PDFArray) obj4;
                for (int i2 = 0; i2 < 6; i2++) {
                    Object obj5 = matrix.get(i2);
                    if (!(obj5 instanceof Number)) {
                        PDFError.error(getPos(), "Bad form bounding box");
                        return;
                    }
                    m[i2] = ((Number) obj5).floatValue();
                }
            } else {
                m[0] = 1.0f;
                m[1] = 0.0f;
                m[2] = 0.0f;
                m[3] = 1.0f;
                m[4] = 0.0f;
                m[5] = 0.0f;
            }
            Object obj6 = dict.lookup("/Resources");
            if (obj6 instanceof PDFDict) {
                resDict = (PDFDict) obj6;
            } else {
                resDict = null;
            }
            boolean knockout = false;
            boolean zBooleanValue = false;
            boolean transpGroup = false;
            GfxColorSpace blendingColorSpace = null;
            Object obj7 = dict.lookup("/Group");
            if ((obj7 instanceof PDFDict) && ((PDFDict) obj7).lookup("/S") == "/Transparency") {
                transpGroup = true;
                Object obj8 = ((PDFDict) obj7).lookup("/CS");
                if (obj8 != null) {
                    blendingColorSpace = GfxColorSpace.parse(obj8);
                }
                Object obj9 = ((PDFDict) obj7).lookup("/I");
                if (obj9 instanceof Boolean) {
                    zBooleanValue = ((Boolean) obj9).booleanValue();
                }
                Object obj10 = ((PDFDict) obj7).lookup("/K");
                if (obj10 instanceof Boolean) {
                    knockout = ((Boolean) obj10).booleanValue();
                }
            }
            this.formDepth++;
            opBeginMarkedContent(null, 0);
            doForm1(str, resDict, m, bbox, transpGroup, false, blendingColorSpace, zBooleanValue, knockout, false, null, null);
            opEndMarkedContent(null, 0);
            this.formDepth--;
        }
    }

    void doForm1(PDFStream str, PDFDict resDict, float[] matrix, float[] bbox, boolean transpGroup, boolean softMask, GfxColorSpace blendingColorSpace, boolean isolated, boolean knockout, boolean alpha, Function transferFunc, GfxColor backdropColor) {
        float[] oldBaseMatrix = new float[6];
        pushResources(resDict);
        saveState();
        this.state.clearPath();
        ((RenderOutputDev) this.out).finalizeLoadingObjs();
        Parser oldParser = this.parser;
        this.state.concatCTM(matrix[0], matrix[1], matrix[2], matrix[3], matrix[4], matrix[5]);
        this.out.updateCTM(this.state, matrix[0], matrix[1], matrix[2], matrix[3], matrix[4], matrix[5]);
        this.state.moveTo(bbox[0], bbox[1]);
        this.state.lineTo(bbox[2], bbox[1]);
        this.state.lineTo(bbox[2], bbox[3]);
        this.state.lineTo(bbox[0], bbox[3]);
        this.state.closePath();
        this.state.clip();
        this.out.clip(this.state);
        this.state.clearPath();
        if (softMask || transpGroup) {
            if (this.state.getBlendMode() != 0) {
                this.state.setBlendMode(0);
                this.out.updateBlendMode(this.state);
            }
            if (this.state.getFillOpacity() != 1.0d) {
                this.state.setFillOpacity(1.0d);
                this.out.updateFillOpacity(this.state);
            }
            if (this.state.getStrokeOpacity() != 1.0d) {
                this.state.setStrokeOpacity(1.0d);
                this.out.updateStrokeOpacity(this.state);
            }
            this.out.clearSoftMask(this.state);
            this.out.beginTransparencyGroup(this.state, bbox, blendingColorSpace, isolated, knockout, softMask);
        }
        for (int i = 0; i < 6; i++) {
            oldBaseMatrix[i] = this.baseMatrix[i];
            this.baseMatrix[i] = this.state.getfloatCTM()[i];
        }
        display(str, false);
        if (softMask || transpGroup) {
            this.out.endTransparencyGroup(this.state);
        }
        for (int i2 = 0; i2 < 6; i2++) {
            this.baseMatrix[i2] = oldBaseMatrix[i2];
        }
        this.parser = oldParser;
        restoreState();
        popResources();
        if (softMask) {
            this.out.setSoftMask(this.state, bbox, alpha, transferFunc, backdropColor);
        } else if (transpGroup) {
            this.out.paintTransparencyGroup(this.state, bbox);
        }
    }

    private void opBeginImage(PDFObject[] args, int numArgs) {
        PDFStream str = buildImageStream();
        if (str != null) {
            if (this.out.isSmallTransform(this.state)) {
                this.out.incNumSmallImages();
            }
            doImage(null, str, true, true);
            str.close();
        }
    }

    private PDFStream buildImageStream() {
        PDFDict dict = new PDFDict(this.xref);
        PDFObject obj = new PDFObject();
        this.parser.getObj(obj);
        while (true) {
            if ((obj.type == 5 && obj.obj == "ID") || obj.type == 12) {
                break;
            }
            if (obj.type != 4) {
                PDFError.error(getPos(), "Inline image dictionary key must be a name object");
            } else {
                String key = (String) obj.obj;
                this.parser.getObj(obj);
                if (obj.type == 12 || obj.type == 13) {
                    break;
                }
                dict.add(key, obj);
            }
            this.parser.getObj(obj);
        }
        if (obj.type == 12) {
            PDFError.error(getPos(), "End of file in inline image");
            return null;
        }
        ByteArrayOutputStream bos = new ByteArrayOutputStream(1024);
        Lexer lex = this.parser.getLexer();
        int c0 = 0;
        int c1 = lex.getRawChar();
        int c2 = lex.getRawChar();
        int length = 0;
        while (c2 != -1) {
            if (c1 == 69 && c2 == 73 && Lexer.isSpace(lex.lookRawChar())) {
                if (!Lexer.isSpace(c0)) {
                    c1 = c2;
                    c2 = lex.getRawChar();
                    int c3 = lex.lookRawChar();
                    if ((Lexer.isSpace(c3) && c3 != 0) || c3 == 81) {
                        break;
                    }
                    bos.write(69);
                    length++;
                } else {
                    break;
                }
            }
            bos.write((byte) c1);
            length++;
            c0 = c1;
            c1 = c2;
            c2 = lex.getRawChar();
        }
        byte[] buf = bos.toByteArray();
        PDFStream str = new MemStream(buf, 0, length - 1, dict);
        return str.addFilters(dict);
    }

    private void opImageData(PDFObject[] args, int numArgs) {
        PDFError.error(getPos(), "Internal: got 'ID' operator");
    }

    private void opEndImage(PDFObject[] args, int numArgs) {
        PDFError.error(getPos(), "Internal: got 'EI' operator");
    }

    private void opSetCharWidth(PDFObject[] args, int numArgs) {
        this.out.type3D0(this.state, args[0].floatValue(), args[1].floatValue());
    }

    private void opSetCacheDevice(PDFObject[] args, int numArgs) {
        this.out.type3D1(this.state, args[0].floatValue(), args[1].floatValue(), args[2].floatValue(), args[3].floatValue(), args[4].floatValue(), args[5].floatValue());
    }

    private void opBeginIgnoreUndef(PDFObject[] args, int numArgs) {
        this.ignoreUndef++;
    }

    private void opEndIgnoreUndef(PDFObject[] args, int numArgs) {
        if (this.ignoreUndef > 0) {
            this.ignoreUndef--;
        }
    }

    private void opBeginMarkedContent(PDFObject[] args, int numArgs) {
        RenderOutputDev renderOut = (RenderOutputDev) this.out;
        XYRect largeUserBBox = new XYRect(-100000, -100000, 200000, 200000);
        MarkObj newMarkObj = new MarkObj(largeUserBBox, true, this.formDepth);
        renderOut.addLoadingObj(newMarkObj);
    }

    private void opEndMarkedContent(PDFObject[] args, int numArgs) {
        RenderOutputDev renderOut = (RenderOutputDev) this.out;
        XYRect largeUserBBox = new XYRect(-100000, -100000, 200000, 200000);
        MarkObj newMarkObj = new MarkObj(largeUserBBox, false, this.formDepth);
        renderOut.addLoadingObj(newMarkObj);
    }

    private void opMarkPoint(PDFObject[] args, int numArgs) {
    }

    /* JADX WARN: Code duplicated, block: B:138:0x06eb  */
    void drawAnnot(Object str, String type, AnnotBorderStyle borderStyle, float xMin, float yMin, float xMax, float yMax, int groupNum) {
        float annotY1;
        float annotY2;
        float yOffset;
        float sx;
        float sy;
        float[] m = new float[6];
        float[] bbox = new float[4];
        ((RenderOutputDev) this.out).beginRenderGroup(1, groupNum);
        float[] ctm = this.state.getfloatCTM();
        float[] btm = this.baseMatrix;
        float det = 1.0f / ((ctm[0] * ctm[3]) - (ctm[1] * ctm[2]));
        float[] ictm = {ctm[3] * det, (-ctm[1]) * det, (-ctm[2]) * det, ctm[0] * det, ((ctm[2] * ctm[5]) - (ctm[3] * ctm[4])) * det, ((ctm[1] * ctm[4]) - (ctm[0] * ctm[5])) * det};
        float x = (btm[0] * xMin) + (btm[2] * yMin) + btm[4];
        float y = (btm[1] * xMin) + (btm[3] * yMin) + btm[5];
        float annotX0 = (ictm[0] * x) + (ictm[2] * y) + ictm[4];
        float annotY0 = (ictm[1] * x) + (ictm[3] * y) + ictm[5];
        float x2 = (btm[0] * xMax) + (btm[2] * yMax) + btm[4];
        float y2 = (btm[1] * xMax) + (btm[3] * yMax) + btm[5];
        float annotX1 = (ictm[0] * x2) + (ictm[2] * y2) + ictm[4];
        float annotY3 = (ictm[1] * x2) + (ictm[3] * y2) + ictm[5];
        if (annotX0 > annotX1) {
            annotX0 = annotX1;
            annotX1 = annotX0;
        }
        if (annotY0 > annotY3) {
            annotY0 = annotY3;
            annotY1 = annotY0;
        } else {
            annotY1 = annotY3;
        }
        if (str instanceof PDFStream) {
            PDFDict dict = ((PDFStream) str).getDict();
            Object bboxObj = dict.lookup("/BBox");
            if (!(bboxObj instanceof PDFArray)) {
                PDFError.error(getPos(), "Bad form bounding box");
                return;
            }
            for (int i = 0; i < 4; i++) {
                Object obj1 = ((PDFArray) bboxObj).get(i);
                if (obj1 instanceof Number) {
                    bbox[i] = ((Number) obj1).floatValue();
                } else {
                    bbox[i] = 0.0f;
                }
            }
            Object matrixObj = dict.lookup("/Matrix");
            if (matrixObj instanceof PDFArray) {
                for (int i2 = 0; i2 < 6; i2++) {
                    Object obj2 = ((PDFArray) matrixObj).get(i2);
                    if (obj2 instanceof Number) {
                        m[i2] = ((Number) obj2).floatValue();
                    } else {
                        m[i2] = 0.0f;
                    }
                }
            } else {
                m[0] = 1.0f;
                m[1] = 0.0f;
                m[2] = 0.0f;
                m[3] = 1.0f;
                m[4] = 0.0f;
                m[5] = 0.0f;
            }
            float formX0 = (bbox[0] * m[0]) + (bbox[1] * m[2]) + m[4];
            float formY0 = (bbox[0] * m[1]) + (bbox[1] * m[3]) + m[5];
            float formX1 = (bbox[2] * m[0]) + (bbox[3] * m[2]) + m[4];
            float formY1 = (bbox[2] * m[1]) + (bbox[3] * m[3]) + m[5];
            if (formX0 > formX1) {
                formX0 = formX1;
                formX1 = formX0;
            }
            if (formY0 > formY1) {
                formY0 = formY1;
                formY1 = formY0;
            }
            if (formX1 == formX0) {
                sx = 1.0f;
            } else {
                sx = (annotX1 - annotX0) / (formX1 - formX0);
            }
            if (formY1 == formY0) {
                sy = 1.0f;
            } else {
                sy = (annotY1 - annotY0) / (formY1 - formY0);
            }
            m[0] = m[0] * sx;
            m[2] = m[2] * sx;
            m[4] = ((m[4] - formX0) * sx) + annotX0;
            m[1] = m[1] * sy;
            m[3] = m[3] * sy;
            m[5] = ((m[5] - formY0) * sy) + annotY0;
            Object resObj = dict.lookup("/Resources");
            PDFDict resDict = resObj instanceof PDFDict ? (PDFDict) resObj : null;
            doForm1((PDFStream) str, resDict, m, bbox, false, false, null, false, false, false, null, null);
            annotY2 = annotY1;
        } else if (str instanceof Vector) {
            boolean isHighlight = type.equals("/Highlight");
            boolean isUnderline = type.equals("/Underline") || type.equals("/Squiggly");
            boolean isStrikeOut = type.equals("/StrikeOut");
            if ((isHighlight || isUnderline || isStrikeOut) && borderStyle != null && borderStyle.getWidth() > 0.0d) {
                if (isHighlight) {
                    if (this.state.getFillColorSpace().getMode() != 2) {
                        this.state.setFillPattern(null);
                        this.state.setFillColorSpace(new GfxDeviceRGBColorSpace());
                        this.out.updateFillColorSpace(this.state);
                    }
                } else if (this.state.getStrokeColorSpace().getMode() != 2) {
                    this.state.setStrokePattern(null);
                    this.state.setStrokeColorSpace(new GfxDeviceRGBColorSpace());
                    this.out.updateStrokeColorSpace(this.state);
                }
                GfxColor color = new GfxColor();
                color.f70c[0] = GfxColor.dblToCol(borderStyle.getColorR());
                color.f70c[1] = GfxColor.dblToCol(borderStyle.getColorG());
                color.f70c[2] = GfxColor.dblToCol(borderStyle.getColorB());
                if (isHighlight) {
                    this.state.setFillColor(color);
                    this.out.updateFillColor(this.state);
                    if (this.state.getFillOpacity() == 1.0d) {
                        this.state.setBlendMode(1);
                    }
                } else {
                    this.state.setStrokeColor(color);
                    this.out.updateStrokeColor(this.state);
                }
                Vector<PDFRectangle> quadPoints = (Vector) str;
                int numPoints = quadPoints.size();
                annotY2 = annotY1;
                for (int i3 = 0; i3 < numPoints; i3++) {
                    this.state.clearPath();
                    PDFRectangle rect = quadPoints.elementAt(i3);
                    float quadXMin = rect.f149x1 / 100.0f;
                    float quadYMin = rect.f151y1 / 100.0f;
                    float quadXMax = rect.f150x2 / 100.0f;
                    float quadYMax = rect.f152y2 / 100.0f;
                    float x3 = (btm[0] * quadXMin) + (btm[2] * quadYMin) + btm[4];
                    float y3 = (btm[1] * quadXMin) + (btm[3] * quadYMin) + btm[5];
                    annotX0 = (ictm[0] * x3) + (ictm[2] * y3) + ictm[4];
                    annotY0 = (ictm[1] * x3) + (ictm[3] * y3) + ictm[5];
                    float x4 = (btm[0] * quadXMax) + (btm[2] * quadYMax) + btm[4];
                    float y4 = (btm[1] * quadXMax) + (btm[3] * quadYMax) + btm[5];
                    annotX1 = (ictm[0] * x4) + (ictm[2] * y4) + ictm[4];
                    annotY2 = (ictm[1] * x4) + (ictm[3] * y4) + ictm[5];
                    if (annotX0 > annotX1) {
                        annotX0 = annotX1;
                        annotX1 = annotX0;
                    }
                    if (annotY0 > annotY2) {
                        annotY0 = annotY2;
                        annotY2 = annotY0;
                    }
                    if (this.out.upsideDown()) {
                        float y5 = annotY0;
                        annotY0 = annotY2;
                        annotY2 = y5;
                    }
                    if (isHighlight) {
                        float xOffset = (annotY0 - annotY2) / 4.0f;
                        float x0Inset = annotX0 + xOffset;
                        float x1Inset = annotX1 - xOffset;
                        this.state.moveTo(x0Inset, annotY0);
                        this.state.lineTo(x1Inset, annotY0);
                        this.state.curveTo(x1Inset + xOffset, annotY0 - xOffset, x1Inset + xOffset, annotY2 + xOffset, x1Inset, annotY2);
                        this.state.lineTo(annotX0, annotY2);
                        this.state.curveTo(x0Inset - xOffset, annotY2 + xOffset, x0Inset - xOffset, annotY0 - xOffset, x0Inset, annotY0);
                        this.state.closePath();
                        this.out.fill(this.state, false);
                    } else {
                        float height = Math.abs(annotY2 - annotY0);
                        if (isStrikeOut) {
                            yOffset = (43.0f * height) / 100.0f;
                        } else {
                            yOffset = (13.0f * height) / 100.0f;
                        }
                        float annotY = annotY2 + yOffset;
                        this.state.moveTo(annotX0, annotY);
                        this.state.lineTo(annotX1, annotY);
                        this.out.stroke(this.state);
                    }
                }
            } else {
                annotY2 = annotY1;
            }
        } else {
            annotY2 = annotY1;
        }
        if (type.equals("/Link") && borderStyle != null && borderStyle.getWidth() > 0.0d) {
            if (this.state.getStrokeColorSpace().getMode() != 2) {
                this.state.setStrokePattern(null);
                this.state.setStrokeColorSpace(new GfxDeviceRGBColorSpace());
                this.out.updateStrokeColorSpace(this.state);
            }
            GfxColor color2 = new GfxColor();
            color2.f70c[0] = GfxColor.dblToCol(borderStyle.getColorR());
            color2.f70c[1] = GfxColor.dblToCol(borderStyle.getColorG());
            color2.f70c[2] = GfxColor.dblToCol(borderStyle.getColorB());
            this.state.setStrokeColor(color2);
            this.out.updateStrokeColor(this.state);
            float x5 = ((btm[0] + btm[2]) * ictm[0]) + ((btm[1] + btm[3]) * ictm[2]);
            float y6 = ((btm[0] + btm[2]) * ictm[1]) + ((btm[1] + btm[3]) * ictm[3]);
            float x6 = (float) Math.sqrt(0.5d * ((double) ((x5 * x5) + (y6 * y6))));
            this.state.setLineWidth((float) (((double) x6) * borderStyle.getWidth() * 100.0d));
            this.out.updateLineWidth(this.state);
            double[] dash = borderStyle.getDash();
            if (borderStyle.getType() == 2 && dash.length > 0) {
                float[] dash2 = new float[dash.length];
                for (int i4 = 0; i4 < dash.length; i4++) {
                    dash2[i4] = (float) (((double) x6) * dash[i4] * 100.0d);
                }
                this.state.setLineDash(dash2, 0.0f);
                this.out.updateLineDash(this.state);
            }
            this.state.clearPath();
            this.state.moveTo(annotX0, this.out.upsideDown() ? annotY2 : annotY0);
            this.state.lineTo(annotX1, this.out.upsideDown() ? annotY2 : annotY0);
            if (borderStyle.getType() != 5) {
                this.state.lineTo(annotX1, this.out.upsideDown() ? annotY0 : annotY2);
                this.state.lineTo(annotX0, this.out.upsideDown() ? annotY0 : annotY2);
                this.state.closePath();
            }
            this.out.stroke(this.state);
        }
        ((RenderOutputDev) this.out).endRenderGroup();
    }

    void saveState() {
        this.out.saveState(this.state);
        this.state = this.state.save();
    }

    void restoreState() {
        this.state = this.state.restore();
        this.out.restoreState(this.state);
    }

    void pushResources(PDFDict resDict) {
        this.res = new GfxResources(this.xref, resDict, this.res, this.out, 0, 0);
    }

    void popResources() {
        this.res = this.res.getNext();
    }

    GfxState getState() {
        return this.state;
    }
}
